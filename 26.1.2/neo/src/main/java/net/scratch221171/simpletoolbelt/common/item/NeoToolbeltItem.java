package net.scratch221171.simpletoolbelt.common.item;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class NeoToolbeltItem extends ToolbeltItem {
    public NeoToolbeltItem(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(@NonNull ItemInstance instance) {
        if (this != STItems.NETHERITE_TOOLBELT.get()) return null;
        return switch (instance) {
            case ItemStack stack -> ItemStackTemplate.fromNonEmptyStack(stack).withCount(1);
            case ItemStackTemplate template -> template.withCount(1);
            default -> null;
        };
    }

    @Override
    public boolean supportsEnchantment(@NonNull ItemStack stack, @NonNull Holder<Enchantment> enchantment) {
        return super.supportsEnchantment(stack, enchantment) || enchantment.is(Enchantments.MENDING);
    }
}
