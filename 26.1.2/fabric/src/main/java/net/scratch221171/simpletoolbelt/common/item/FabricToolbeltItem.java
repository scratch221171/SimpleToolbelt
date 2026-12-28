package net.scratch221171.simpletoolbelt.common.item;

import java.util.Optional;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.scratch221171.simpletoolbelt.client.STClientEvents;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class FabricToolbeltItem extends ToolbeltItem {
    public FabricToolbeltItem(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemStack stack) {
        return this == STItems.NETHERITE_TOOLBELT.get()
                ? ItemStackTemplate.fromNonEmptyStack(stack).withCount(1)
                : null;
    }

    @Override
    public @NonNull Optional<TooltipComponent> getTooltipImage(@NonNull ItemStack stack) {
        return STClientEvents.createBeltContentsTooltip(stack);
    }
}
