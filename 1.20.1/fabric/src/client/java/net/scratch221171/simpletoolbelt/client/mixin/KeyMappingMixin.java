package net.scratch221171.simpletoolbelt.client.mixin;

import net.minecraft.client.KeyMapping;
import net.scratch221171.simpletoolbelt.client.keymap.RadialMenuMovement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
    private void simpletoolbelt$keepMovingInRadialMenu(CallbackInfoReturnable<Boolean> cir) {
        if (RadialMenuMovement.isHeldInRadialMenu((KeyMapping) (Object) this)) cir.setReturnValue(true);
    }
}
