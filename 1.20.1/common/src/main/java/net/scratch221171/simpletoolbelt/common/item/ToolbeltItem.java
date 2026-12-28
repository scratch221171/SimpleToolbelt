package net.scratch221171.simpletoolbelt.common.item;

import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.ClientBeltActions;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.menu.ToolbeltMenu;
import net.scratch221171.simpletoolbelt.common.network.SelectBeltSlotPayload;
import net.scratch221171.simpletoolbelt.common.network.SyncBeltContentsPayload;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import net.scratch221171.simpletoolbelt.common.storage.SyncedClientSettings;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltStorage;
import net.scratch221171.simpletoolbelt.config.ServerConfig;
import net.scratch221171.simpletoolbelt.platform.EnergyAmount;
import net.scratch221171.simpletoolbelt.platform.STPlatform;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ToolbeltItem extends Item {

    private static final int NORMAL_BELT_PAGE_SIZE = 4;
    private static final int NETHERITE_BELT_PAGE_SIZE = 8;

    public ToolbeltItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void inventoryTick(
            @NonNull ItemStack stack, @NonNull Level level, @NonNull Entity entity, int slotId, boolean isSelected) {
        if (entity instanceof ServerPlayer player && STItemData.getBeltId(stack).isEmpty()) {
            ToolbeltStorage.get(player.server).ensureId(player, stack);
        }
    }

    @Override
    public @NonNull InteractionResultHolder<ItemStack> use(
            @NonNull Level level, Player player, @NonNull InteractionHand hand) {
        ItemStack beltStack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            openMenu(
                    serverPlayer,
                    ToolbeltStorage.get(serverPlayer.server).ensureId(serverPlayer, beltStack),
                    beltStack);
        }
        return InteractionResultHolder.sidedSuccess(beltStack, level.isClientSide);
    }

    @Override
    public boolean overrideOtherStackedOnMe(
            @NonNull ItemStack beltStack,
            @NonNull ItemStack other,
            @NonNull Slot slot,
            @NonNull ClickAction action,
            @NonNull Player player,
            @NonNull SlotAccess access) {
        // 完成品スロットなど、まだ手に入れていないベルトは開かせない
        if (action != ClickAction.SECONDARY || !other.isEmpty() || !slot.allowModification(player)) return false;
        if (player instanceof ServerPlayer serverPlayer) {
            openMenuNextTick(serverPlayer, beltStack);
        } else {
            ClientBeltActions.requestOpenInCreative(slot);
        }
        return true;
    }

    @Override
    public void appendHoverText(
            @NonNull ItemStack stack,
            @Nullable Level level,
            @NonNull List<Component> tooltipComponents,
            @NonNull TooltipFlag tooltipFlag) {
        if (STPlatform.INSTANCE.isShiftDown(tooltipFlag)) {
            tooltipComponents.add(Component.translatable(
                            Const.LangKey.Item.SHIFT_FOR_MORE_INFO,
                            Component.literal("Shift").withStyle(ChatFormatting.WHITE))
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltipComponents.add(
                    Component.translatable(Const.LangKey.Item.TOOLBELT_HINT).withStyle(ChatFormatting.GRAY));
            int extra = STItemData.getExtraPages(stack);
            if (extra > 0) {
                tooltipComponents.add(Component.translatable(
                                Const.LangKey.Item.EXTRA_PAGE,
                                Component.literal(String.valueOf(extra)).withStyle(ChatFormatting.GOLD))
                        .withStyle(ChatFormatting.GRAY));
            }
            STPlatform.INSTANCE.getEnergy(stack).map(ToolbeltItem::energyLine).ifPresent(tooltipComponents::add);
            tooltipComponents.addAll(ControlSettingsTooltip.lines());
            tooltipComponents.add(Component.literal("UUID: "
                            + STItemData.getBeltId(stack).map(UUID::toString).orElse("undefined"))
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltipComponents.add(Component.translatable(
                            Const.LangKey.Item.SHIFT_FOR_MORE_INFO,
                            Component.literal("Shift").withStyle(ChatFormatting.GRAY))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static Component energyLine(EnergyAmount energy) {
        return Component.translatable(
                        Const.LangKey.Item.ENERGY, highlighted(energy.stored()), highlighted(energy.capacity()))
                .withStyle(ChatFormatting.GRAY);
    }

    private static Component highlighted(long number) {
        return Component.literal(String.format("%,d", number)).withStyle(ChatFormatting.GOLD);
    }

    @Override
    public int getEnchantmentValue() {
        return 10;
    }

    @Override
    public boolean isEnchantable(@NonNull ItemStack stack) {
        return true;
    }

    public static void openMenuNextTick(ServerPlayer player, ItemStack beltStack) {
        UUID id = ToolbeltStorage.get(player.server).ensureId(player, beltStack);
        player.server.tell(new TickTask(player.server.getTickCount(), () -> openMenu(player, id, beltStack)));
    }

    private static void openMenu(ServerPlayer player, UUID id, ItemStack stack) {
        ToolbeltContents contents = ToolbeltStorage.get(player.server).resolve(player, id, stack);
        STPlatform.INSTANCE.openMenu(
                player,
                new SimpleMenuProvider(
                        (containerId, inv, p) -> ToolbeltMenu.forUUID(containerId, inv, id, stack),
                        Component.translatable(Const.LangKey.Screen.TOOLBELT_SCREEN_TITLE)),
                new ToolbeltMenu.OpenData(id, getPageSize(stack), contents.totalSize())::write);
        // 画面を開く通信には大きさの上限があるため、中身は別に送る
        STPlatform.INSTANCE.sendToPlayer(player, new SyncBeltContentsPayload(id, contents));
    }

    public static int getRequiredSize(ItemStack stack) {
        return (getBasePages(stack) + STItemData.getExtraPages(stack)) * getPageSize(stack);
    }

    private static int getBasePages(ItemStack stack) {
        if (stack.is(STItems.TOOLBELT.get())) return ServerConfig.Item.TOOLBELT_BASE_PAGES.getAsInt();
        if (stack.is(STItems.NETHERITE_TOOLBELT.get())) return ServerConfig.Item.NETHERITE_BASE_PAGES.getAsInt();
        return 0;
    }

    /** 総スロット数のうち、基本ページを超える分のページ数 */
    public static int getExtraPages(ItemStack stack, int totalSize) {
        return Math.max(0, totalSize / getPageSize(stack) - getBasePages(stack));
    }

    public static int getPageSize(ItemStack stack) {
        if (stack.is(STItems.TOOLBELT.get())) return NORMAL_BELT_PAGE_SIZE;
        if (stack.is(STItems.NETHERITE_TOOLBELT.get())) return NETHERITE_BELT_PAGE_SIZE;
        throw new IllegalArgumentException("Invalid belt stack!");
    }

    public static void applySelection(ServerPlayer player, UUID beltId, int requestedSlot, Component failed) {
        STUtils.findBelt(player, beltId).ifPresent(belt -> {
            ToolbeltContents stored = ToolbeltStorage.get(player.server).resolve(player, beltId, belt);

            if (requestedSlot == SelectBeltSlotPayload.STOW_INDEX) {
                stored = stowAll(player, stored);
            } else {
                if (requestedSlot < 0 || requestedSlot >= stored.totalSize()) return;

                ToolbeltContents result = selectSlot(player, stored, requestedSlot, failed);
                if (result == null) return;
                stored = result;
            }

            ToolbeltStorage.update(player, beltId, stored);
            ToolbeltMenu.refreshIfOpen(player, beltId, stored);
        });
    }

    public static void equipByScroll(ServerPlayer player, UUID beltId, int slot) {
        STUtils.findBelt(player, beltId).ifPresent(belt -> {
            ToolbeltContents stored = ToolbeltStorage.get(player.server).resolve(player, beltId, belt);
            if (slot < 0 || slot >= stored.totalSize()) return;

            Component failed = Component.translatable(Const.LangKey.Item.INVENTORY_FULL);
            ItemStack current = stored.getCurrent(slot);
            ItemStack initial = stored.getInitial(slot);
            ToolbeltContents result;
            if (!current.isEmpty()) {
                if (current.getItem() instanceof MenuOpenerItem) return;
                result = takeOut(player, stored, slot, current, failed, true);
            } else if (!initial.isEmpty()) {
                result = findAndEquip(player, stored, initial, failed, true);
            } else {
                return;
            }
            if (result == null) return;

            ToolbeltStorage.update(player, beltId, result);
            ToolbeltMenu.refreshIfOpen(player, beltId, result);
        });
    }

    public static void stowForcedHotbarSlot(ServerPlayer player, UUID beltId) {
        int hotbarIndex =
                SyncedClientSettings.ForcedHotbarSlotSettings.get(player).slot() - 1;
        if (!Inventory.isHotbarSlot(hotbarIndex)) return;
        STUtils.findBelt(player, beltId).ifPresent(belt -> {
            ToolbeltContents stored = ToolbeltStorage.get(player.server).resolve(player, beltId, belt);
            ItemStack tool = player.getInventory().getItem(hotbarIndex);
            int slot = findEmptySlotReservedFor(stored, tool);
            if (slot < 0) return;

            player.getInventory().setItem(hotbarIndex, ItemStack.EMPTY);
            ToolbeltContents result = stored.withCurrent(slot, tool);
            ToolbeltStorage.update(player, beltId, result);
            ToolbeltMenu.refreshIfOpen(player, beltId, result);
        });
    }

    private static int findEmptySlotReservedFor(ToolbeltContents stored, ItemStack stack) {
        if (stack.isEmpty()) return -1;
        for (int i = 0; i < stored.totalSize(); i++) {
            if (stored.getCurrent(i).isEmpty() && STUtils.isSameItem(stored.getInitial(i), stack)) return i;
        }
        return -1;
    }

    /** 「取り出し済みだが戻していない」スロットを全てインベントリから回収する */
    private static ToolbeltContents stowAll(ServerPlayer player, ToolbeltContents stored) {
        boolean stowedAny = false;
        for (int i = 0; i < stored.totalSize(); i++) {
            if (!stored.getInitial(i).isEmpty() && stored.getCurrent(i).isEmpty()) {
                stored = findAndStow(player, stored, i);
                if (!stored.getCurrent(i).isEmpty()) stowedAny = true;
            }
        }
        if (stowedAny) playSound(player, SoundEvents.BUNDLE_INSERT);

        return stored;
    }

    /** 通常のスロット選択 */
    @Nullable private static ToolbeltContents selectSlot(
            ServerPlayer player, ToolbeltContents stored, int slot, Component failed) {
        ItemStack current = stored.getCurrent(slot);
        if (!current.isEmpty()) {
            return takeOut(player, stored, slot, current, failed, false);
        }

        ItemStack initial = stored.getInitial(slot);
        if (initial.isEmpty()) return null;

        return switch (SyncedClientSettings.AlreadyTakenOutSettings.get(player).getMode()) {
            case DO_NOTHING -> stored;
            case FIND_AND_STOW -> {
                stored = findAndStow(player, stored, slot);
                playSound(player, SoundEvents.BUNDLE_INSERT);
                yield stored;
            }
            case FIND_AND_EQUIP -> findAndEquip(player, stored, initial, failed, false);
        };
    }

    /** 取り出し */
    @Nullable private static ToolbeltContents takeOut(
            ServerPlayer player,
            ToolbeltContents stored,
            int slot,
            ItemStack current,
            Component failed,
            boolean byScroll) {
        if (current.getItem() instanceof MenuOpenerItem) {
            MenuOpenerItem.use((ServerLevel) player.level(), player, current);
            return stored;
        }

        int originalSelected = player.getInventory().selected;
        if (!byScroll) applyForcedHotbarSlot(player);

        ToolbeltContents next = stashMainHand(player, stored);
        if (next == null) {
            if (!byScroll) {
                player.getInventory().selected = originalSelected;
                player.connection.send(new ClientboundSetCarriedItemPacket(originalSelected));
            }
            player.displayClientMessage(failed, true);
            return null;
        }

        player.setItemInHand(InteractionHand.MAIN_HAND, current.copy());
        if (!byScroll) playSound(player, SoundEvents.BUNDLE_REMOVE_ONE);
        return next.withCurrent(slot, ItemStack.EMPTY);
    }

    @Nullable private static ToolbeltContents findAndEquip(
            ServerPlayer player, ToolbeltContents stored, ItemStack initial, Component failed, boolean byScroll) {
        // すでに持っているなら何もしない
        if (STUtils.isSameItem(initial, player.getMainHandItem())) return stored;

        Inventory inv = player.getInventory();
        int found = findInInventory(inv, initial);
        if (found < 0) return stored;

        // メインハンドが変わる
        if (!byScroll) applyForcedHotbarSlot(player);

        // 移動先に既に目的のアイテムがあるなら完了
        if (STUtils.isSameItem(initial, player.getMainHandItem())) return stored;

        ItemStack foundStack = inv.getItem(found);
        inv.setItem(found, ItemStack.EMPTY);

        ToolbeltContents next = stashMainHand(player, stored);
        // 理論上は起きないが念のため
        if (next == null) {
            inv.setItem(found, foundStack);
            player.displayClientMessage(failed, true);
            return null;
        }

        player.setItemInHand(InteractionHand.MAIN_HAND, foundStack);
        if (!byScroll) playSound(player, SoundEvents.BUNDLE_REMOVE_ONE);
        return next;
    }

    /**
     * メインハンドを退避する
     * ベルトに該当するinitialがあれば戻し、なければインベントリへ挿入
     * 挿入に失敗するとnull
     */
    @Nullable private static ToolbeltContents stashMainHand(ServerPlayer player, ToolbeltContents stored) {
        ItemStack hand = player.getMainHandItem();
        if (hand.isEmpty()) return stored;

        int reserved = findEmptySlotReservedFor(stored, hand);
        if (reserved >= 0) return stored.withCurrent(reserved, hand.copy());

        Inventory inv = player.getInventory();
        return new MainInventoryInserter(inv, inv.selected).insertAllOrNothing(hand) ? stored : null;
    }

    private static ToolbeltContents findAndStow(Player player, ToolbeltContents stored, int slot) {
        Inventory inv = player.getInventory();
        int found = findInInventory(inv, stored.getInitial(slot));
        if (found < 0) return stored;

        ToolbeltContents next = stored.withCurrent(slot, inv.getItem(found));
        inv.setItem(found, ItemStack.EMPTY);
        return next;
    }

    private static int findInInventory(Inventory inv, ItemStack target) {
        for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) {
            if (STUtils.isSameItem(target, inv.getItem(i))) return i;
        }
        return -1;
    }

    private static void applyForcedHotbarSlot(ServerPlayer player) {
        SyncedClientSettings.ForcedHotbarSlotSettings.get(player).apply(player);
    }

    private static void playSound(ServerPlayer player, SoundEvent sound) {
        player.playNotifySound(sound, SoundSource.PLAYERS, 1, 1);
    }
}
