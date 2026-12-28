package net.scratch221171.simpletoolbelt.common.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import org.jspecify.annotations.NonNull;

public class ForgeToolbeltItem extends ToolbeltItem {
    public ForgeToolbeltItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasCraftingRemainingItem(@NonNull ItemStack stack) {
        return this == STItems.NETHERITE_TOOLBELT.get();
    }

    @Override
    public @NonNull ItemStack getCraftingRemainingItem(ItemStack stack) {
        return hasCraftingRemainingItem(stack) ? stack.copyWithCount(1) : ItemStack.EMPTY;
    }

    /** 金床で付けられるかどうかの判定にも使われる */
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return super.canApplyAtEnchantingTable(stack, enchantment) || enchantment == Enchantments.MENDING;
    }
}
