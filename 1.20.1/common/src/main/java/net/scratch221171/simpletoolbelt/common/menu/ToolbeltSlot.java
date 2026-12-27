package net.scratch221171.simpletoolbelt.common.menu;

import java.util.function.Supplier;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import org.jspecify.annotations.NonNull;

public class ToolbeltSlot extends Slot {
    private final Supplier<ItemStack> initial;

    public ToolbeltSlot(Container container, int index, int x, int y, Supplier<ItemStack> initial) {
        super(container, index, x, y);
        this.initial = initial;
    }

    public boolean isReservedFor(ItemStack stack) {
        ItemStack init = initial.get();
        return !init.isEmpty() && STUtils.isSameItem(stack, init);
    }

    @Override
    public boolean mayPlace(@NonNull ItemStack stack) {
        if (stack.getItem() instanceof ToolbeltItem) {
            return false;
        }
        ItemStack init = initial.get();
        if (!init.isEmpty()) {
            return STUtils.isSameItem(stack, init);
        }
        return true;
    }
}
