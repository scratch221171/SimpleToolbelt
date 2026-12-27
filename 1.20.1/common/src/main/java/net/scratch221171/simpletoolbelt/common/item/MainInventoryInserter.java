package net.scratch221171.simpletoolbelt.common.item;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

final class MainInventoryInserter {
    private final Inventory inventory;
    private final int excludedSlot;

    MainInventoryInserter(Inventory inventory, int excludedSlot) {
        this.inventory = inventory;
        this.excludedSlot = excludedSlot;
    }

    boolean insertAllOrNothing(ItemStack stack) {
        if (freeSpaceFor(stack) < stack.getCount()) return false;

        ItemStack remaining = stack.copy();
        if (remaining.isStackable()) fillSlots(remaining, false);
        fillSlots(remaining, true);
        inventory.setChanged();
        return true;
    }

    private int freeSpaceFor(ItemStack stack) {
        int space = 0;
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            space += freeSpaceAt(slot, stack);
        }
        return space;
    }

    private void fillSlots(ItemStack remaining, boolean emptySlots) {
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE && !remaining.isEmpty(); slot++) {
            ItemStack existing = inventory.getItem(slot);
            int moved = Math.min(freeSpaceAt(slot, remaining), remaining.getCount());
            if (existing.isEmpty() != emptySlots || moved == 0) continue;

            inventory.setItem(slot, remaining.copyWithCount(existing.getCount() + moved));
            remaining.shrink(moved);
        }
    }

    private int freeSpaceAt(int slot, ItemStack stack) {
        ItemStack existing = inventory.getItem(slot);
        if (slot == excludedSlot || !inventory.canPlaceItem(slot, stack)) return 0;
        if (!existing.isEmpty() && !ItemStack.isSameItemSameTags(existing, stack)) return 0;
        return Math.max(0, Math.min(inventory.getMaxStackSize(), stack.getMaxStackSize()) - existing.getCount());
    }
}
