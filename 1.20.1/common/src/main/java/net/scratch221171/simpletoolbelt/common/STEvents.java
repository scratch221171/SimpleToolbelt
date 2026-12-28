package net.scratch221171.simpletoolbelt.common;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.item.AutoSwitchReturn;
import net.scratch221171.simpletoolbelt.common.item.STItemData;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.registry.STEnchantments;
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

            STUtils.findAnyBeltWithCondition(
                            player,
                            stack -> EnchantmentHelper.getItemEnchantmentLevel(STEnchantments.HANDY.get(), stack) > 0)
                    .ifPresent(belt -> {
                        ToolbeltStorage storage = ToolbeltStorage.get(player.server);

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
        int slot = inv.selected;
        ItemStack original = inv.items.get(slot);
        // BlockState#getDestroyProgressはプレイヤーのmainhandを参照するので、やむを得ず仮配置
        try {
            inv.items.set(slot, tool);
            return state.getDestroyProgress(player, level, pos);
        } finally {
            inv.items.set(slot, original);
        }
    }

    /** @return 修理に使わなかった経験値 */
    public static int repairBeltTools(ServerPlayer player, int xp) {
        if (xp <= 0) return xp;
        ToolbeltStorage storage = ToolbeltStorage.get(player.server);
        return STUtils.findAnyBeltWithCondition(
                        player, belt -> hasMending(belt) && containsRepairableTool(storage, belt))
                .flatMap(STItemData::getBeltId)
                .map(beltId -> repairToolsInSlotOrder(storage, beltId, xp))
                .orElse(xp);
    }

    private static int repairToolsInSlotOrder(ToolbeltStorage storage, UUID beltId, int xp) {
        ToolbeltContents before = storage.getOrNull(beltId);
        ToolbeltContents repaired = before;
        int remainingXp = xp;
        for (int i = 0; i < before.totalSize() && remainingXp > 0; i++) {
            ItemStack tool = before.getCurrent(i);
            if (!isRepairable(tool)) continue;

            int repairable = getRepairableDurability(tool, remainingXp);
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

    private static int getRepairableDurability(ItemStack tool, int xp) {
        int durability = (int) (xp * STPlatform.INSTANCE.getXpRepairRatio(tool));
        return durability;
    }

    private static boolean containsRepairableTool(ToolbeltStorage storage, ItemStack belt) {
        return STItemData.getBeltId(belt)
                .map(storage::getOrNull)
                .filter(contents -> contents.current().stream().anyMatch(STEvents::isRepairable))
                .isPresent();
    }

    private static boolean isRepairable(ItemStack tool) {
        return tool.isDamaged() && hasMending(tool);
    }

    private static boolean hasMending(ItemStack stack) {
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MENDING, stack) > 0;
    }
}
