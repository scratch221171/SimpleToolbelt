package net.scratch221171.simpletoolbelt.common.item;

import java.util.List;
import net.minecraft.world.item.ItemStack;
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

    StashedHand withContents(ToolbeltContents newContents) {
        return new StashedHand(stack, newContents, beltSlot, inventoryPlacements);
    }
}
