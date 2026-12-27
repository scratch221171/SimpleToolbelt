package net.scratch221171.simpletoolbelt.common.item;

import java.util.Optional;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.client.STClientEvents;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import org.jspecify.annotations.NonNull;

public class FabricToolbeltItem extends ToolbeltItem {
    public FabricToolbeltItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack getRecipeRemainder(ItemStack stack) {
        return this == STItems.NETHERITE_TOOLBELT.get() ? stack.copyWithCount(1) : ItemStack.EMPTY;
    }

    @Override
    public @NonNull Optional<TooltipComponent> getTooltipImage(@NonNull ItemStack stack) {
        return STClientEvents.createBeltContentsTooltip(stack);
    }
}
