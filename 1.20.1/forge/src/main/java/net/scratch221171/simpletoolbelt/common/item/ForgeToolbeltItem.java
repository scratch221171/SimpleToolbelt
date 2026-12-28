package net.scratch221171.simpletoolbelt.common.item;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.scratch221171.simpletoolbelt.common.energy.BeltEnergyStorage;
import net.scratch221171.simpletoolbelt.common.registry.STItems;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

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

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        LazyOptional<IEnergyStorage> energy = LazyOptional.of(() -> new BeltEnergyStorage(stack));
        return new ICapabilityProvider() {
            @Override
            public <T> @NonNull LazyOptional<T> getCapability(
                    @NonNull Capability<T> capability, @Nullable Direction side) {
                return ForgeCapabilities.ENERGY.orEmpty(capability, energy);
            }
        };
    }
}
