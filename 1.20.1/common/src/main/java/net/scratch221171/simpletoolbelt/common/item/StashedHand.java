package net.scratch221171.simpletoolbelt.common.item;

import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.ToolMatcher;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;

/**
 * 手から退避したアイテムと、その行き先
 *
 * @param contents 退避した後のベルトの中身
 * @param beltSlot ベルトの枠に戻したのでなければ{@link #NOT_IN_BELT}
 */
record StashedHand(
        ItemStack stack,
        ToolbeltContents contents,
        int beltSlot,
        List<MainInventoryInserter.Placement> inventoryPlacements) {
    static final int NOT_IN_BELT = -1;

    static StashedHand empty(ToolbeltContents contents) {
        return new StashedHand(ItemStack.EMPTY, contents, NOT_IN_BELT, List.of());
    }

    /** しまった場所から、しまった個数まで取り出す。使って減っていれば残りだけ */
    ItemStack takeFromInventory(Inventory inv) {
        ItemStack removed = ItemStack.EMPTY;
        for (MainInventoryInserter.Placement placement : inventoryPlacements) {
            if (!ToolMatcher.canReturn(stack, inv.getItem(placement.slot()))) continue;
            ItemStack part = inv.removeItem(placement.slot(), placement.count());
            if (removed.isEmpty()) removed = part;
            else removed.grow(part.getCount());
        }
        return removed;
    }

    StashedHand withContents(ToolbeltContents newContents) {
        return new StashedHand(stack, newContents, beltSlot, inventoryPlacements);
    }
}
