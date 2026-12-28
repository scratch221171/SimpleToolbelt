package net.scratch221171.simpletoolbelt.common.item;

import com.google.common.collect.MapMaker;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.ToolMatcher;
import net.scratch221171.simpletoolbelt.common.registry.STDataComponents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltStorage;
import org.jspecify.annotations.Nullable;

/** ラジアルメニューかホットキーで持ち替える直前の状態に戻す。戻れるのは1つ前までで、持ち替えた道具が手から離れると記録も消える */
public final class SelectionReturn {
    /** 死亡や再接続でインスタンスが変わると記録も消えるよう、同一性で比べる */
    private static final Map<ServerPlayer, SelectionReturn> RECORDS =
            new MapMaker().weakKeys().makeMap();

    private final int previousSelected;
    /** 素手だったなら空 */
    private final ItemStack previous;

    /** 固定スロットに持ち替えると、手持ちは退避されずに元のスロットに残る */
    @Nullable private final StashedHand stashedPrevious;

    private final UUID beltId;
    private final int toolHotbarSlot;
    private final ItemStack tool;

    private SelectionReturn(
            ServerPlayer player, int previousSelected, ItemStack previous, StashedHand stashed, UUID beltId) {
        this.previousSelected = previousSelected;
        this.previous = previous;
        this.beltId = beltId;
        this.toolHotbarSlot = player.getInventory().getSelectedSlot();
        this.tool = player.getMainHandItem().copy();
        this.stashedPrevious = previousSelected == toolHotbarSlot && !previous.isEmpty() ? stashed : null;
    }

    /** @param stashed 持ち替え先のスロットから退避したもの */
    static void remember(
            ServerPlayer player, int previousSelected, ItemStack previous, StashedHand stashed, UUID beltId) {
        RECORDS.put(player, new SelectionReturn(player, previousSelected, previous, stashed, beltId));
    }

    public static void forget(ServerPlayer player) {
        RECORDS.remove(player);
    }

    /** サーバーが選択スロットを変えると、クライアントは同じ番号を送り返してくる。それはホットバーの移動とみなさない */
    public static void onHotbarSlotSelected(ServerPlayer player) {
        SelectionReturn last = RECORDS.get(player);
        if (last != null && player.getInventory().getSelectedSlot() != last.toolHotbarSlot) forget(player);
    }

    public static void onItemsMoved(ServerPlayer player) {
        SelectionReturn last = RECORDS.get(player);
        if (last != null && !last.isHoldingTool(player)) forget(player);
    }

    public static void returnToPrevious(ServerPlayer player) {
        SelectionReturn last = RECORDS.get(player);
        if (last == null || !player.isAlive() || player.isSpectator()) return;
        if (player.getInventory().getSelectedSlot() != last.toolHotbarSlot || last.isHoldingOtherBeltTool(player))
            return;

        STUtils.findBelt(player, last.beltId).ifPresent(belt -> {
            ToolbeltContents stored = ToolbeltStorage.get(player).resolve(player, last.beltId, belt);
            ToolbeltContents result = last.previous.isEmpty()
                    ? last.returnToEmptyHand(player, stored)
                    : last.returnToItem(player, stored);
            if (result == null) return;

            forget(player);
            AutoSwitchReturn.forget(player);
            if (result != stored) ToolbeltItem.save(player, last.beltId, result);
            ToolbeltItem.playSound(player, SoundEvents.BUNDLE_INSERT);
        });
    }

    private boolean isHoldingTool(ServerPlayer player) {
        return ToolMatcher.canReturn(tool, player.getMainHandItem());
    }

    /** 自動切り替えで出した道具など */
    private boolean isHoldingOtherBeltTool(ServerPlayer player) {
        ToolbeltStorage storage = ToolbeltStorage.get(player);
        return !isHoldingTool(player)
                && STUtils.findAnyBeltWithCondition(player, belt -> {
                            UUID id = belt.get(STDataComponents.BELT_ID.get());
                            ToolbeltContents contents = id == null ? null : storage.getOrNull(id);
                            return contents != null
                                    && ToolMatcher.findReturnSlot(contents, player.getMainHandItem()) >= 0;
                        })
                        .isPresent();
    }

    /** @return 戻れなければ、何も動かさずにnull */
    @Nullable private ToolbeltContents returnToEmptyHand(ServerPlayer player, ToolbeltContents stored) {
        Inventory inv = player.getInventory();
        ToolbeltContents result = stored;
        if (!player.getMainHandItem().isEmpty()) {
            result = stowTool(player, stored);
            if (result == stored) return null;
        }
        if (previousSelected != toolHotbarSlot && inv.getItem(previousSelected).isEmpty()) {
            ToolbeltItem.reselect(player, previousSelected);
        }
        return result;
    }

    /** @return 戻れなければ、何も動かさずにnull */
    @Nullable private ToolbeltContents returnToItem(ServerPlayer player, ToolbeltContents stored) {
        Inventory inv = player.getInventory();
        if (stashedPrevious != null) {
            if (stashedPrevious.beltSlot() != StashedHand.NOT_IN_BELT) {
                if (canReturnTo(stored.getCurrent(stashedPrevious.beltSlot())))
                    return pullFromBelt(player, stored, stashedPrevious.beltSlot());
            } else {
                List<ItemStack> backup = copyMainInventory(inv);
                ItemStack taken = stashedPrevious.takeFromInventory(inv);
                if (!taken.isEmpty()) return equip(player, stored, stored, taken, backup);
            }
        }

        int hotbarSlot = findInHotbar(inv);
        if (hotbarSlot >= 0) {
            ToolbeltContents result = stowTool(player, stored);
            ToolbeltItem.reselect(player, hotbarSlot);
            return result;
        }

        int beltOffset = Inventory.INVENTORY_SIZE;
        int found = ToolMatcher.findMostSimilar(
                previous,
                IntStream.range(Inventory.getSelectionSize(), beltOffset + stored.totalSize()),
                i -> i < beltOffset ? inv.getItem(i) : stored.getCurrent(i - beltOffset));
        if (found < 0) return null;
        if (found >= beltOffset) return pullFromBelt(player, stored, found - beltOffset);

        List<ItemStack> backup = copyMainInventory(inv);
        return equip(player, stored, stored, inv.removeItemNoUpdate(found), backup);
    }

    private boolean canReturnTo(ItemStack stack) {
        return ToolMatcher.canReturn(previous, stack);
    }

    private int findInHotbar(Inventory inv) {
        if (previousSelected != toolHotbarSlot && canReturnTo(inv.getItem(previousSelected))) return previousSelected;
        return ToolMatcher.findMostSimilar(
                previous,
                IntStream.range(0, Inventory.getSelectionSize()).filter(slot -> slot != toolHotbarSlot),
                inv::getItem);
    }

    /** 予約が消えているなど、戻せなければそのまま持たせておく */
    private ToolbeltContents stowTool(ServerPlayer player, ToolbeltContents stored) {
        int slot = findToolSlot(player, stored);
        if (slot < 0) return stored;

        ItemStack held = player.getMainHandItem();
        player.getInventory().setItem(toolHotbarSlot, ItemStack.EMPTY);
        return stored.withReturned(slot, held);
    }

    private int findToolSlot(ServerPlayer player, ToolbeltContents stored) {
        return isHoldingTool(player) ? ToolMatcher.findReturnSlot(stored, player.getMainHandItem()) : -1;
    }

    @Nullable private ToolbeltContents pullFromBelt(ServerPlayer player, ToolbeltContents stored, int slot) {
        ItemStack taken = stored.getCurrent(slot).copy();
        return equip(player, stored, stored.withTakenOut(slot), taken, copyMainInventory(player.getInventory()));
    }

    /**
     * @param stored takenを取り出す前の中身。取り出して空いた枠に、持ち替えた道具が戻らないようにする
     * @param backup takenを取り出す前のインベントリ
     */
    @Nullable private ToolbeltContents equip(
            ServerPlayer player,
            ToolbeltContents stored,
            ToolbeltContents afterTaking,
            ItemStack taken,
            List<ItemStack> backup) {
        Inventory inv = player.getInventory();
        ItemStack held = player.getMainHandItem();
        int toolSlot = findToolSlot(player, stored);
        ToolbeltContents result = afterTaking;
        if (toolSlot >= 0) {
            result = afterTaking.withReturned(toolSlot, held);
        } else if (!held.isEmpty() && new MainInventoryInserter(inv, toolHotbarSlot).insertAllOrNothing(held) == null) {
            for (int i = 0; i < backup.size(); i++) inv.setItem(i, backup.get(i));
            return null;
        }
        inv.setItem(toolHotbarSlot, taken);
        return result;
    }

    private static List<ItemStack> copyMainInventory(Inventory inv) {
        return IntStream.range(0, Inventory.INVENTORY_SIZE)
                .mapToObj(slot -> inv.getItem(slot).copy())
                .toList();
    }
}
