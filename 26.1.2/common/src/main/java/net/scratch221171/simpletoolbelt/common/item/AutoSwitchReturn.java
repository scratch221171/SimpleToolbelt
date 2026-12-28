package net.scratch221171.simpletoolbelt.common.item;

import com.google.common.collect.MapMaker;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.ToolMatcher;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltStorage;
import org.jspecify.annotations.Nullable;

/** 自動切り替えで出したツールをしまい、元の持ち物に戻す。記録は掘り終わるまでの一時的なもので、ほかの用途には使わない */
public final class AutoSwitchReturn {
    /** 死亡や再接続でインスタンスが変わると記録も消えるよう、同一性で比べる */
    private static final Map<ServerPlayer, AutoSwitchReturn> RECORDS =
            new MapMaker().weakKeys().makeMap();

    private final ResourceKey<Level> dimension;
    private final int previousSelected;
    private final StashedHand original;
    private final int toolHotbarSlot;
    private final UUID beltId;
    private final int toolBeltSlot;
    private final ItemStack tool;
    private boolean isWaitingForDelayedBreak;

    private AutoSwitchReturn(
            ServerPlayer player, int previousSelected, StashedHand original, UUID beltId, int toolBeltSlot) {
        this.dimension = player.level().dimension();
        this.previousSelected = previousSelected;
        this.original = original;
        this.toolHotbarSlot = player.getInventory().getSelectedSlot();
        this.beltId = beltId;
        this.toolBeltSlot = toolBeltSlot;
        this.tool = player.getMainHandItem().copy();
    }

    static void remember(
            ServerPlayer player, int previousSelected, StashedHand stashed, UUID beltId, int toolBeltSlot) {
        AutoSwitchReturn last = RECORDS.get(player);
        boolean isSameMining = last != null && last.isContinuedBy(player, previousSelected, stashed.stack(), beltId);
        RECORDS.put(
                player,
                isSameMining
                        ? new AutoSwitchReturn(
                                player,
                                last.previousSelected,
                                last.isHoldingOriginal() ? stashed : last.original,
                                beltId,
                                toolBeltSlot)
                        : new AutoSwitchReturn(player, previousSelected, stashed, beltId, toolBeltSlot));
    }

    static void forget(ServerPlayer player) {
        RECORDS.remove(player);
    }

    public static void onStartMining(ServerPlayer player) {
        AutoSwitchReturn last = RECORDS.get(player);
        if (last != null) last.isWaitingForDelayedBreak = false;
    }

    public static void onFinishMining(ServerPlayer player) {
        AutoSwitchReturn last = RECORDS.get(player);
        if (last == null) return;
        // 今ツールをしまうと、壊れるのが遅くなったうえにドロップを失う
        if (player.gameMode instanceof DelayedBreak gameMode && gameMode.simpletoolbelt$isBreakDelayed()) {
            last.isWaitingForDelayedBreak = true;
        } else {
            finish(player);
        }
    }

    public static void onNoDelayedBreak(ServerPlayer player) {
        AutoSwitchReturn last = RECORDS.get(player);
        if (last != null && last.isWaitingForDelayedBreak) finish(player);
    }

    private static void finish(ServerPlayer player) {
        AutoSwitchReturn last = RECORDS.remove(player);
        if (last == null || !player.isAlive() || player.isSpectator()) return;
        if (last.dimension != player.level().dimension()) return;
        STUtils.findBelt(player, last.beltId)
                .ifPresent(belt -> last.returnToOriginal(
                        player, ToolbeltStorage.get(player).resolve(player, last.beltId, belt)));
    }

    private boolean isContinuedBy(ServerPlayer player, int selectedBefore, ItemStack heldBefore, UUID nextBeltId) {
        return dimension == player.level().dimension()
                && beltId.equals(nextBeltId)
                && toolHotbarSlot == selectedBefore
                && toolHotbarSlot == player.getInventory().getSelectedSlot()
                && isToolOrBroken(tool, heldBefore);
    }

    private boolean isHoldingOriginal() {
        return original.beltSlot() == toolBeltSlot;
    }

    private static boolean isToolOrBroken(ItemStack reservation, ItemStack held) {
        return held.isEmpty() || ToolMatcher.canReturn(reservation, held);
    }

    private void returnToOriginal(ServerPlayer player, ToolbeltContents stored) {
        Inventory inv = player.getInventory();
        ItemStack held = player.getMainHandItem();
        ItemStack reservation = stored.getInitial(toolBeltSlot);
        if (inv.getSelectedSlot() != toolHotbarSlot
                || reservation.isEmpty()
                || !stored.getCurrent(toolBeltSlot).isEmpty()
                || !isToolOrBroken(reservation, held)) return;

        if (!isHoldingOriginal()) {
            ToolbeltContents result = swapToolForOriginal(inv, stored, held);
            if (result == null) return;
            ToolbeltItem.save(player, beltId, result);
            ToolbeltItem.playSound(player, SoundEvents.BUNDLE_INSERT);
        }
        if (previousSelected != toolHotbarSlot) {
            inv.setSelectedSlot(previousSelected);
            player.connection.send(new ClientboundSetHeldSlotPacket(previousSelected));
        }
    }

    /** @return 元の持ち物が、しまった場所に見つからなければ、何も動かさずにnull */
    @Nullable private ToolbeltContents swapToolForOriginal(Inventory inv, ToolbeltContents stored, ItemStack held) {
        ItemStack returned = ItemStack.EMPTY;
        ToolbeltContents result = stored;
        if (original.beltSlot() != StashedHand.NOT_IN_BELT) {
            ItemStack inBelt = stored.getCurrent(original.beltSlot());
            if (!ToolMatcher.canReturn(original.stack(), inBelt)) return null;
            returned = inBelt.copy();
            result = result.withTakenOut(original.beltSlot());
        } else if (!original.stack().isEmpty()) {
            returned = removeFromInventory(inv);
            if (returned.isEmpty()) return null;
        }

        if (!held.isEmpty()) result = result.withReturned(toolBeltSlot, held);
        inv.setItem(toolHotbarSlot, returned);
        return result;
    }

    private ItemStack removeFromInventory(Inventory inv) {
        ItemStack removed = ItemStack.EMPTY;
        for (MainInventoryInserter.Placement placement : original.inventoryPlacements()) {
            if (!ToolMatcher.canReturn(original.stack(), inv.getItem(placement.slot()))) continue;
            ItemStack part = inv.removeItem(placement.slot(), placement.count());
            if (removed.isEmpty()) removed = part;
            else removed.grow(part.getCount());
        }
        return removed;
    }
}
