package net.scratch221171.simpletoolbelt.mixin;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.ToggleKeyMapping;
import net.scratch221171.simpletoolbelt.client.keymap.RadialMenuMovement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** ToggleKeyMappingはisDownを上書きしている */
@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin {
    @Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
    private void simpletoolbelt$keepMovingInRadialMenu(CallbackInfoReturnable<Boolean> cir) {
        if (RadialMenuMovement.isHeldInRadialMenu((KeyMapping) (Object) this)) cir.setReturnValue(true);
    }
}
