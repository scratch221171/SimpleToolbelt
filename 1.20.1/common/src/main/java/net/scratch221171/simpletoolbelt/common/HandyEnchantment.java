package net.scratch221171.simpletoolbelt.common;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public class HandyEnchantment extends Enchantment {
    public HandyEnchantment(EnchantmentCategory category) {
        super(Rarity.COMMON, category, EquipmentSlot.values());
    }

    @Override
    public int getMinCost(int level) {
        return 10;
    }

    @Override
    public int getMaxCost(int level) {
        return 50;
    }
}
