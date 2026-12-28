package net.scratch221171.simpletoolbelt.common.item;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.ClientBeltActions;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.ToolMatcher;
import net.scratch221171.simpletoolbelt.common.menu.ToolbeltMenu;
import net.scratch221171.simpletoolbelt.common.network.SelectBeltSlotPayload;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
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
    private static final int ENCHANTMENT_VALUE = 10;

    public ToolbeltItem(Properties properties) {
        super(properties.stacksTo(1).enchantable(ENCHANTMENT_VALUE));
    }

    @Override
    public void inventoryTick(
            @NonNull ItemStack stack,
            @NonNull ServerLevel level,
            @NonNull Entity entity,
            @Nullable EquipmentSlot slot) {
        if (entity instanceof ServerPlayer player && !stack.has(STDataComponents.BELT_ID.get())) {
            ToolbeltStorage.get(player).ensureId(player, stack);
        }
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, Player player, @NonNull InteractionHand hand) {
        ItemStack beltStack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            openMenu(serverPlayer, ToolbeltStorage.get(serverPlayer).ensureId(serverPlayer, beltStack), beltStack);
        }
        return InteractionResult.SUCCESS;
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
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        if (!other.isEmpty()) return insertCarried(beltStack, other, slot, player, access);
        if (player instanceof ServerPlayer serverPlayer) {
            openMenuNextTick(serverPlayer, beltStack);
        } else {
            ClientBeltActions.requestOpenInCreative(slot);
        }
        return true;
    }

    /** クライアントは中身を正確に知らないので、結果を予測せずサーバーからの同期に任せる */
    private static boolean insertCarried(
            ItemStack beltStack, ItemStack carried, Slot slot, Player player, SlotAccess access) {
        if (player instanceof ServerPlayer serverPlayer) {
            int inserted = insertIntoBelt(serverPlayer, beltStack, carried);
            if (inserted > 0) access.set(carried.copyWithCount(carried.getCount() - inserted));
        } else {
            ClientBeltActions.requestInsertInCreative(slot, carried);
        }
        return true;
    }

    /** @return 入った数 */
    public static int insertIntoBelt(ServerPlayer player, ItemStack beltStack, ItemStack stack) {
        if (stack.getItem() instanceof ToolbeltItem) return 0;

        ToolbeltStorage storage = ToolbeltStorage.get(player);
        UUID id = storage.ensureId(player, beltStack);
        ItemStack remaining = stack.copy();
        ToolbeltContents result = insert(storage.resolve(player, id, beltStack), remaining);
        int inserted = stack.getCount() - remaining.getCount();
        if (inserted > 0) {
            save(player, id, result);
            playSound(player, SoundEvents.BUNDLE_INSERT);
        }
        return inserted;
    }

    /** @param remaining 入った分だけ減る */
    private static ToolbeltContents insert(ToolbeltContents contents, ItemStack remaining) {
        int reserved = ToolMatcher.findReturnSlot(contents, remaining);
        if (reserved >= 0) return contents.withReturned(reserved, remaining.copyAndClear());

        for (int i = 0; i < contents.totalSize() && !remaining.isEmpty(); i++) {
            ItemStack current = contents.getCurrent(i);
            if (!ItemStack.isSameItemSameComponents(current, remaining)) continue;
            int moved = Math.min(remaining.getCount(), current.getMaxStackSize() - current.getCount());
            if (moved <= 0) continue;
            contents = contents.withReturned(i, current.copyWithCount(current.getCount() + moved));
            remaining.shrink(moved);
        }
        for (int i = 0; i < contents.totalSize() && !remaining.isEmpty(); i++) {
            if (!contents.getCurrent(i).isEmpty() || !contents.getInitial(i).isEmpty()) continue;
            contents = contents.withReturned(i, remaining.copyAndClear());
        }
        return contents;
    }

    @Override
    public void appendHoverText(
            @NonNull ItemStack stack,
            Item.@NonNull TooltipContext context,
            @NonNull TooltipDisplay display,
            @NonNull Consumer<Component> tooltip,
            @NonNull TooltipFlag tooltipFlag) {
        if (STPlatform.INSTANCE.isShiftDown(tooltipFlag)) {
            tooltip.accept(Component.translatable(
                            Const.LangKey.Item.SHIFT_FOR_MORE_INFO,
                            Component.literal("Shift").withStyle(ChatFormatting.WHITE))
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.accept(
                    Component.translatable(Const.LangKey.Item.TOOLBELT_HINT).withStyle(ChatFormatting.GRAY));
            tooltip.accept(
                    Component.translatable(Const.LangKey.Item.INSERT_HINT).withStyle(ChatFormatting.GRAY));
            int extra = stack.getOrDefault(STDataComponents.EXTRA_PAGES.get(), 0);
            if (extra > 0) {
                tooltip.accept(Component.translatable(
                                Const.LangKey.Item.EXTRA_PAGE,
                                Component.literal(String.valueOf(extra)).withStyle(ChatFormatting.GOLD))
                        .withStyle(ChatFormatting.GRAY));
            }
            STPlatform.INSTANCE.getEnergy(stack).map(ToolbeltItem::energyLine).ifPresent(tooltip);
            ControlSettingsTooltip.lines().forEach(tooltip);
            tooltip.accept(Component.literal("UUID: " + stack.getOrDefault(STDataComponents.BELT_ID.get(), "undefined"))
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.accept(Component.translatable(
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

    public static void openMenuNextTick(ServerPlayer player, ItemStack beltStack) {
        UUID id = ToolbeltStorage.get(player).ensureId(player, beltStack);
        MinecraftServer server = player.level().getServer();
        server.schedule(new TickTask(server.getTickCount(), () -> openMenu(player, id, beltStack)));
    }

    private static void openMenu(ServerPlayer player, UUID id, ItemStack stack) {
        ToolbeltContents contents = ToolbeltStorage.get(player).resolve(player, id, stack);
        STPlatform.INSTANCE.openMenu(
                player,
                new SimpleMenuProvider(
                        (containerId, inv, p) -> ToolbeltMenu.forUUID(containerId, inv, id, stack),
                        Component.translatable(Const.LangKey.Screen.TOOLBELT_SCREEN_TITLE)),
                new ToolbeltMenu.OpenData(id, getPageSize(stack), contents),
                ToolbeltMenu.OpenData.STREAM_CODEC);
    }

    public static int getRequiredSize(ItemStack stack) {
        return (getBasePages(stack) + stack.getOrDefault(STDataComponents.EXTRA_PAGES.get(), 0)) * getPageSize(stack);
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
        AutoSwitchReturn.forget(player);
        STUtils.findBelt(player, beltId).ifPresent(belt -> {
            ToolbeltContents stored = ToolbeltStorage.get(player).resolve(player, beltId, belt);

            if (requestedSlot == SelectBeltSlotPayload.STOW_INDEX) {
                SelectionReturn.forget(player);
                stored = stowAll(player, stored);
            } else {
                if (requestedSlot < 0 || requestedSlot >= stored.totalSize()) return;

                int previousSelected = player.getInventory().getSelectedSlot();
                ItemStack previous = player.getMainHandItem().copy();
                Selection selection = selectSlot(player, stored, requestedSlot, failed);
                if (selection == null) return;
                stored = selection.contents();
                if (selection.stashed() != null) {
                    SelectionReturn.remember(player, previousSelected, previous, selection.stashed(), beltId);
                }
            }

            save(player, beltId, stored);
        });
    }

    /** @param stashed 持ち替えたときに退避したもの。手持ちが変わっていなければnull */
    private record Selection(
            ToolbeltContents contents, @Nullable StashedHand stashed) {
        static Selection unchanged(ToolbeltContents contents) {
            return new Selection(contents, null);
        }

        static Selection equipped(StashedHand stashed) {
            return new Selection(stashed.contents(), stashed);
        }
    }

    public static void autoSwitch(
            ServerPlayer player, UUID beltId, ToolbeltContents stored, int slot, Component failed) {
        int previousSelected = player.getInventory().getSelectedSlot();
        StashedHand stashed = takeOut(player, stored, slot, failed, false);
        if (stashed == null) return;

        AutoSwitchReturn.remember(player, previousSelected, stashed, beltId, slot);
        save(player, beltId, stashed.contents());
    }

    /** 選択中のスロットを変えずに、道具を指定の場所へ出す */
    public static void place(ServerPlayer player, UUID beltId, int slot, int targetSlot) {
        if (!Inventory.isHotbarSlot(targetSlot) && targetSlot != Inventory.SLOT_OFFHAND) return;
        AutoSwitchReturn.forget(player);
        STUtils.findBelt(player, beltId).ifPresent(belt -> {
            ToolbeltContents stored = ToolbeltStorage.get(player).resolve(player, beltId, belt);
            if (slot < 0 || slot >= stored.totalSize()) return;

            ItemStack held = player.getMainHandItem();
            StashedHand stashed = place(player, stored, slot, targetSlot);
            if (stashed == null) return;
            if (targetSlot == player.getInventory().getSelectedSlot()) {
                SelectionReturn.remember(player, targetSlot, stashed.stack(), stashed, beltId);
            } else if (player.getMainHandItem() != held) {
                SelectionReturn.onItemsMoved(player);
            }
            save(player, beltId, stashed.contents());
            playSound(player, SoundEvents.BUNDLE_REMOVE_ONE);
        });
    }

    /** @return 何も動かさなかったらnull */
    @Nullable private static StashedHand place(ServerPlayer player, ToolbeltContents stored, int slot, int targetSlot) {
        Inventory inv = player.getInventory();
        ItemStack tool = stored.getCurrent(slot).copy();
        if (tool.getItem() instanceof MenuOpenerItem) return null;

        boolean isInBelt = !tool.isEmpty();
        int takenFrom = isInBelt ? targetSlot : ToolMatcher.findItemFor(stored, slot, inv, targetSlot);
        if (!isInBelt) {
            if (takenFrom < 0 || takenFrom == targetSlot) return null;
            tool = inv.getItem(takenFrom);
            if (tool.getItem() instanceof MenuOpenerItem) return null;
            inv.setItem(takenFrom, ItemStack.EMPTY);
        }

        StashedHand stashed = stash(inv, targetSlot, stored, slot);
        if (stashed == null) {
            if (!isInBelt) inv.setItem(takenFrom, tool);
            player.sendOverlayMessage(Component.translatable(Const.LangKey.Item.INVENTORY_FULL));
            return null;
        }

        inv.setItem(targetSlot, tool);
        return isInBelt ? stashed.withContents(stashed.contents().withTakenOut(slot)) : stashed;
    }

    static void save(ServerPlayer player, UUID beltId, ToolbeltContents contents) {
        ToolbeltStorage.update(player, beltId, contents);
        ToolbeltMenu.refreshIfOpen(player, beltId, contents);
    }

    public static void pickFromBelt(ServerPlayer player, ItemStack stack) {
        if (player.isSpectator() || player.getAbilities().instabuild) return;
        ToolbeltStorage storage = ToolbeltStorage.get(player);
        STUtils.findAnyBeltWithCondition(player, belt -> findSlotContaining(storage, belt, stack) >= 0)
                .ifPresent(belt -> applySelection(
                        player,
                        storage.ensureId(player, belt),
                        findSlotContaining(storage, belt, stack),
                        Component.translatable(Const.LangKey.Item.INVENTORY_FULL)));
        SelectionReturn.forget(player);
    }

    private static int findSlotContaining(ToolbeltStorage storage, ItemStack belt, ItemStack stack) {
        return Optional.ofNullable(belt.get(STDataComponents.BELT_ID.get()))
                .map(storage::getOrNull)
                .map(contents -> contents.findCurrent(stack))
                .orElse(-1);
    }

    public static void equipByScroll(ServerPlayer player, UUID beltId, int slot) {
        AutoSwitchReturn.forget(player);
        SelectionReturn.forget(player);
        STUtils.findBelt(player, beltId).ifPresent(belt -> {
            ToolbeltContents stored = ToolbeltStorage.get(player).resolve(player, beltId, belt);
            if (slot < 0 || slot >= stored.totalSize()) return;

            Component failed = Component.translatable(Const.LangKey.Item.INVENTORY_FULL);
            ItemStack current = stored.getCurrent(slot);
            ItemStack initial = stored.getInitial(slot);
            Selection result;
            if (!current.isEmpty()) {
                if (current.getItem() instanceof MenuOpenerItem) return;
                StashedHand stashed = takeOut(player, stored, slot, failed, true);
                result = stashed == null ? null : Selection.equipped(stashed);
            } else if (!initial.isEmpty()) {
                result = findAndEquip(player, stored, slot, failed, true);
            } else {
                return;
            }
            if (result != null) save(player, beltId, result.contents());
        });
    }

    public static void stowForcedHotbarSlot(ServerPlayer player, UUID beltId) {
        int hotbarIndex =
                SyncedClientSettings.ForcedHotbarSlotSettings.get(player).slot() - 1;
        if (!Inventory.isHotbarSlot(hotbarIndex)) return;
        STUtils.findBelt(player, beltId).ifPresent(belt -> {
            ToolbeltContents stored = ToolbeltStorage.get(player).resolve(player, beltId, belt);
            ItemStack tool = player.getInventory().getItem(hotbarIndex);
            int slot = ToolMatcher.findReturnSlot(stored, tool);
            if (slot < 0) return;

            player.getInventory().setItem(hotbarIndex, ItemStack.EMPTY);
            save(player, beltId, stored.withReturned(slot, tool));
        });
    }

    /** 「取り出し済みだが戻していない」スロットを全てインベントリから回収する */
    private static ToolbeltContents stowAll(ServerPlayer player, ToolbeltContents stored) {
        ToolbeltContents before = stored;
        ToolbeltContents lastPass;
        // 枠が埋まると、ほかの枠に戻るはずだったアイテムの行き先が変わる
        do {
            lastPass = stored;
            for (int i = 0; i < stored.totalSize(); i++) {
                if (stored.getCurrent(i).isEmpty()) stored = findAndStow(player, stored, i);
            }
        } while (stored != lastPass);
        if (stored != before) playSound(player, SoundEvents.BUNDLE_INSERT);

        return stored;
    }

    /** 通常のスロット選択 */
    @Nullable private static Selection selectSlot(ServerPlayer player, ToolbeltContents stored, int slot, Component failed) {
        ItemStack current = stored.getCurrent(slot);
        if (current.getItem() instanceof MenuOpenerItem) {
            MenuOpenerItem.use(player.level(), player, current);
            return Selection.unchanged(stored);
        }
        if (!current.isEmpty()) {
            StashedHand stashed = takeOut(player, stored, slot, failed, false);
            return stashed == null ? null : Selection.equipped(stashed);
        }

        ItemStack initial = stored.getInitial(slot);
        if (initial.isEmpty()) return null;

        return switch (SyncedClientSettings.AlreadyTakenOutSettings.get(player).getMode()) {
            case DO_NOTHING -> Selection.unchanged(stored);
            case FIND_AND_STOW -> {
                SelectionReturn.forget(player);
                stored = findAndStow(player, stored, slot);
                playSound(player, SoundEvents.BUNDLE_INSERT);
                yield Selection.unchanged(stored);
            }
            case FIND_AND_EQUIP -> findAndEquip(player, stored, slot, failed, false);
        };
    }

    /** 取り出し */
    @Nullable private static StashedHand takeOut(
            ServerPlayer player, ToolbeltContents stored, int slot, Component failed, boolean byScroll) {
        int originalSelected = player.getInventory().getSelectedSlot();
        if (!byScroll) applyForcedHotbarSlot(player);

        StashedHand stashed = stashMainHand(player, stored, slot);
        if (stashed == null) {
            if (!byScroll) reselect(player, originalSelected);
            player.sendOverlayMessage(failed);
            return null;
        }

        player.setItemInHand(InteractionHand.MAIN_HAND, stored.getCurrent(slot).copy());
        if (!byScroll) playSound(player, SoundEvents.BUNDLE_REMOVE_ONE);
        return stashed.withContents(stashed.contents().withTakenOut(slot));
    }

    @Nullable private static Selection findAndEquip(
            ServerPlayer player, ToolbeltContents stored, int slot, Component failed, boolean byScroll) {
        Inventory inv = player.getInventory();
        int found = ToolMatcher.findItemFor(stored, slot, inv);
        // すでに持っているなら何もしない
        if (found < 0 || found == inv.getSelectedSlot()) return Selection.unchanged(stored);

        int originalSelected = inv.getSelectedSlot();
        // メインハンドが変わる
        if (!byScroll) applyForcedHotbarSlot(player);

        // 移動先に既に目的のアイテムがあるなら完了
        found = ToolMatcher.findItemFor(stored, slot, inv);
        if (found == inv.getSelectedSlot()) return Selection.equipped(StashedHand.empty(stored));

        ItemStack foundStack = inv.getItem(found);
        inv.setItem(found, ItemStack.EMPTY);

        StashedHand stashed = stashMainHand(player, stored, slot);
        // オフハンドから出すときは、空いた場所に手持ちを入れられない
        if (stashed == null) {
            inv.setItem(found, foundStack);
            if (!byScroll) reselect(player, originalSelected);
            player.sendOverlayMessage(failed);
            return null;
        }

        player.setItemInHand(InteractionHand.MAIN_HAND, foundStack);
        if (!byScroll) playSound(player, SoundEvents.BUNDLE_REMOVE_ONE);
        return Selection.equipped(stashed);
    }

    /**
     * メインハンドを退避する
     * ベルトに該当するinitialがあれば戻し、なければインベントリへ挿入
     * 挿入に失敗するとnull
     *
     * @param equippingSlot これから手に持つアイテムの枠。戻し先にはしない
     */
    @Nullable private static StashedHand stashMainHand(ServerPlayer player, ToolbeltContents stored, int equippingSlot) {
        return stash(player.getInventory(), player.getInventory().getSelectedSlot(), stored, equippingSlot);
    }

    @Nullable private static StashedHand stash(Inventory inv, int inventorySlot, ToolbeltContents stored, int equippingSlot) {
        ItemStack stack = inv.getItem(inventorySlot).copy();
        if (stack.isEmpty()) return StashedHand.empty(stored);

        int reserved = ToolMatcher.findReturnSlot(stored.withInitial(equippingSlot, ItemStack.EMPTY), stack);
        if (reserved >= 0) return new StashedHand(stack, stored.withReturned(reserved, stack), reserved, List.of());

        // 素手だった選択中のスロットに入ると、手持ちが変わってしまう
        List<MainInventoryInserter.Placement> placements =
                new MainInventoryInserter(inv, inventorySlot, inv.getSelectedSlot()).insertAllOrNothing(stack);
        return placements == null ? null : new StashedHand(stack, stored, StashedHand.NOT_IN_BELT, placements);
    }

    private static ToolbeltContents findAndStow(Player player, ToolbeltContents stored, int slot) {
        Inventory inv = player.getInventory();
        int found = ToolMatcher.findItemFor(stored, slot, inv);
        if (found < 0) return stored;

        ToolbeltContents next = stored.withReturned(slot, inv.getItem(found));
        inv.setItem(found, ItemStack.EMPTY);
        return next;
    }

    static void reselect(ServerPlayer player, int hotbarSlot) {
        player.getInventory().setSelectedSlot(hotbarSlot);
        player.connection.send(new ClientboundSetHeldSlotPacket(hotbarSlot));
    }

    private static void applyForcedHotbarSlot(ServerPlayer player) {
        SyncedClientSettings.ForcedHotbarSlotSettings.get(player).apply(player);
    }

    static void playSound(ServerPlayer player, SoundEvent sound) {
        player.connection.send(new ClientboundSoundPacket(
                BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
                SoundSource.PLAYERS,
                player.getX(),
                player.getY(),
                player.getZ(),
                1,
                1,
                player.getRandom().nextLong()));
    }
}
