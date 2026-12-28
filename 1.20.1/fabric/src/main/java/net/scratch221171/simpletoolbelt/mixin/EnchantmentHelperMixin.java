package net.scratch221171.simpletoolbelt.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.scratch221171.simpletoolbelt.common.HandyEnchantment;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** エンチャント台はcanEnchantを使わず、カテゴリだけで判定する */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @WrapOperation(
            method = "getAvailableEnchantmentResults",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/world/item/enchantment/EnchantmentCategory;canEnchant(Lnet/minecraft/world/item/Item;)Z"))
    private static boolean simpletoolbelt$offerHandyOnlyToBelts(
            EnchantmentCategory category, Item item, Operation<Boolean> original, @Local Enchantment enchantment) {
        return enchantment instanceof HandyEnchantment ? item instanceof ToolbeltItem : original.call(category, item);
    }
}
