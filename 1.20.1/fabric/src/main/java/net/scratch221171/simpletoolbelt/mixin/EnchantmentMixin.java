package net.scratch221171.simpletoolbelt.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.scratch221171.simpletoolbelt.common.HandyEnchantment;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 金床で付けられるかどうかの判定 */
@Mixin(Enchantment.class)
public abstract class EnchantmentMixin {
    @Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true)
    private void simpletoolbelt$decideForBelts(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        boolean isBelt = stack.getItem() instanceof ToolbeltItem;
        if ((Object) this instanceof HandyEnchantment) {
            cir.setReturnValue(isBelt);
        } else if (isBelt && (Object) this == Enchantments.MENDING) {
            cir.setReturnValue(true);
        }
    }
}
