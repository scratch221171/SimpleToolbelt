package net.scratch221171.simpletoolbelt.common.item;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

final class MainInventoryInserter {
    private final Inventory inventory;
    private final int[] excludedSlots;

    MainInventoryInserter(Inventory inventory, int... excludedSlots) {
        this.inventory = inventory;
        this.excludedSlots = excludedSlots;
    }

    record Placement(int slot, int count) {}

    /** @return 入れた場所。全部は入らないなら、何も入れずにnull */
    @Nullable List<Placement> insertAllOrNothing(ItemStack stack) {
        if (freeSpaceFor(stack) < stack.getCount()) return null;

        List<Placement> placements = new ArrayList<>();
        ItemStack remaining = stack.copy();
        if (remaining.isStackable()) fillSlots(remaining, false, placements);
        fillSlots(remaining, true, placements);
        inventory.setChanged();
        return placements;
    }

    private int freeSpaceFor(ItemStack stack) {
        int space = 0;
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            space += freeSpaceAt(slot, stack);
        }
        return space;
    }

    private void fillSlots(ItemStack remaining, boolean emptySlots, List<Placement> placements) {
        for (int slot = 0; slot < Inventory.INVENTORY_SIZE && !remaining.isEmpty(); slot++) {
            ItemStack existing = inventory.getItem(slot);
            int moved = Math.min(freeSpaceAt(slot, remaining), remaining.getCount());
            if (existing.isEmpty() != emptySlots || moved == 0) continue;

            inventory.setItem(slot, remaining.copyWithCount(existing.getCount() + moved));
            remaining.shrink(moved);
            placements.add(new Placement(slot, moved));
        }
    }

    private int freeSpaceAt(int slot, ItemStack stack) {
        ItemStack existing = inventory.getItem(slot);
        if (IntStream.of(excludedSlots).anyMatch(excluded -> excluded == slot)) return 0;
        if (!inventory.canPlaceItem(slot, stack)) return 0;
        if (!existing.isEmpty() && !ItemStack.isSameItemSameTags(existing, stack)) return 0;
        return Math.max(0, Math.min(inventory.getMaxStackSize(), stack.getMaxStackSize()) - existing.getCount());
    }
}
