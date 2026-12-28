package net.scratch221171.simpletoolbelt.common;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.item.AutoSwitchReturn;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.common.storage.SyncedClientSettings;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltStorage;
import net.scratch221171.simpletoolbelt.config.ServerConfig;
import net.scratch221171.simpletoolbelt.platform.STPlatform;

public class STEvents {

    public static void onLogout(ServerPlayer player) {
        SyncedClientSettings.remove(player);
    }

    public static void onStartDestroyBlock(ServerPlayer player, Level level, BlockPos pos) {
        AutoSwitchReturn.onStartMining(player);
        if (ServerConfig.Item.ALLOW_AUTO_SWITCH.getAsBoolean()
                && STPlatform.INSTANCE.isAutoSwitchEnabled(player)
                && SyncedClientSettings.AutoSwitchSettings.get(player).allows(player.getMainHandItem())
                && !player.getAbilities().instabuild) {
            ItemStack tool = player.getMainHandItem();
            BlockState state = level.getBlockState(pos);
            float bare = progressWith(player, ItemStack.EMPTY, state, level, pos);
            if (isSuitableTool(player, tool, state, level, pos, bare)) return;

            Holder<Enchantment> holder = player.level()
                    .registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(STResourceKeys.Enchantments.HANDY);
            STUtils.findAnyBeltWithCondition(
                            player, stack -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack) > 0)
                    .ifPresent(belt -> {
                        ToolbeltStorage storage = ToolbeltStorage.get(player);

                        UUID beltId = storage.ensureId(player, belt);
                        ToolbeltContents stored = storage.resolve(player, beltId, belt);
                        for (int i = 0; i < stored.totalSize(); i++) {
                            if (isSuitableTool(player, stored.getCurrent(i), state, level, pos, bare)) {
                                ToolbeltItem.autoSwitch(
                                        player,
                                        beltId,
                                        stored,
                                        i,
                                        Component.translatable(
                                                Const.LangKey.Item.AUTO_SWITCH_FAILED,
                                                Component.translatable(Const.LangKey.Item.INVENTORY_FULL)));
                                return;
                            }
                        }
                    });
        }
    }

    private static boolean isSuitableTool(
            ServerPlayer player, ItemStack candidate, BlockState state, Level level, BlockPos pos, float bareProgress) {
        if (candidate.isEmpty()) {
            return false;
        }
        if (state.requiresCorrectToolForDrops() && !candidate.isCorrectToolForDrops(state)) {
            return false;
        }
        return progressWith(player, candidate, state, level, pos) > bareProgress;
    }

    private static float progressWith(
            ServerPlayer player, ItemStack tool, BlockState state, Level level, BlockPos pos) {
        Inventory inv = player.getInventory();
        int slot = inv.getSelectedSlot();
        ItemStack original = inv.getNonEquipmentItems().get(slot);
        // BlockState#getDestroyProgressはプレイヤーのmainhandを参照するので、やむを得ず仮配置
        try {
            inv.getNonEquipmentItems().set(slot, tool);
            return state.getDestroyProgress(player, level, pos);
        } finally {
            inv.getNonEquipmentItems().set(slot, original);
        }
    }

    /** @return 修理に使わなかった経験値 */
    public static int repairBeltTools(ServerPlayer player, int xp) {
        if (xp <= 0) return xp;
        ToolbeltStorage storage = ToolbeltStorage.get(player);
        return STUtils.findAnyBeltWithCondition(
                        player, belt -> hasMending(belt) && containsRepairableTool(storage, belt))
                .flatMap(STEvents::getBeltId)
                .map(beltId -> repairToolsInSlotOrder(player, storage, beltId, xp))
                .orElse(xp);
    }

    private static int repairToolsInSlotOrder(ServerPlayer player, ToolbeltStorage storage, UUID beltId, int xp) {
        ToolbeltContents before = storage.getOrNull(beltId);
        ToolbeltContents repaired = before;
        int remainingXp = xp;
        for (int i = 0; i < before.totalSize() && remainingXp > 0; i++) {
            ItemStack tool = before.getCurrent(i);
            if (!isRepairable(tool)) continue;

            int repairable = getRepairableDurability(player, tool, remainingXp);
            int repair = Math.min(repairable, tool.getDamageValue());
            if (repair <= 0) continue;

            ItemStack repairedTool = tool.copy();
            repairedTool.setDamageValue(tool.getDamageValue() - repair);
            repaired = repaired.withCurrent(i, repairedTool);
            remainingXp -= (int) ((long) repair * remainingXp / repairable);
        }
        if (repaired != before) storage.set(beltId, repaired);
        return remainingXp;
    }

    private static int getRepairableDurability(ServerPlayer player, ItemStack tool, int xp) {
        int durability = (int) (xp * STPlatform.INSTANCE.getXpRepairRatio(tool));
        return EnchantmentHelper.modifyDurabilityToRepairFromXp(player.level(), tool, durability);
    }

    private static boolean containsRepairableTool(ToolbeltStorage storage, ItemStack belt) {
        return getBeltId(belt)
                .map(storage::getOrNull)
                .filter(contents -> contents.current().stream().anyMatch(STEvents::isRepairable))
                .isPresent();
    }

    private static boolean isRepairable(ItemStack tool) {
        return tool.isDamaged() && hasMending(tool);
    }

    private static boolean hasMending(ItemStack stack) {
        return EnchantmentHelper.has(stack, EnchantmentEffectComponents.REPAIR_WITH_XP);
    }

    private static Optional<UUID> getBeltId(ItemStack belt) {
        return Optional.ofNullable(belt.get(STDataComponents.BELT_ID.get()));
    }
}
