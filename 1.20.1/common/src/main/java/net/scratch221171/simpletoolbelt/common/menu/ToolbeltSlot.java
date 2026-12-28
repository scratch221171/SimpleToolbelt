package net.scratch221171.simpletoolbelt.common.menu;

import java.util.function.Supplier;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.ToolMatcher;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import org.jspecify.annotations.NonNull;

public class ToolbeltSlot extends Slot {
    private final Supplier<ItemStack> initial;

    public ToolbeltSlot(Container container, int index, int x, int y, Supplier<ItemStack> initial) {
        super(container, index, x, y);
        this.initial = initial;
    }

    public ItemStack getReservation() {
        return initial.get();
    }

    @Override
    public boolean mayPlace(@NonNull ItemStack stack) {
        if (stack.getItem() instanceof ToolbeltItem) {
            return false;
        }
        // 入れ替えれば予約も新しい道具になる。空なら取り出し中なので、予約を誤って消さないように守る
        if (hasItem()) return true;
        ItemStack init = initial.get();
        if (!init.isEmpty()) {
            return ToolMatcher.canReturn(init, stack);
        }
        return true;
    }
}
