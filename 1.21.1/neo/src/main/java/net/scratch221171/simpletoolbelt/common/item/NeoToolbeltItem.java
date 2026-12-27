package net.scratch221171.simpletoolbelt.common.item;

import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import org.jspecify.annotations.NonNull;

public class NeoToolbeltItem extends ToolbeltItem {
    public NeoToolbeltItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(@NonNull ItemStack stack) {
        return this == STItems.NETHERITE_TOOLBELT.get();
    }

    @Override
    public @NonNull ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.copyWithCount(1);
    }
}
