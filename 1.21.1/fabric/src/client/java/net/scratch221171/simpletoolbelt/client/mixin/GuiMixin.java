package net.scratch221171.simpletoolbelt.client.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Unique private static final LayeredDraw.Layer simpletoolbelt$HUD = new ToolbeltHudLayer();

    @Inject(
            method = "renderHotbarAndDecorations",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/Gui;renderItemHotbar(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V",
                            shift = At.Shift.AFTER))
    private void simpletoolbelt$renderHudAboveHotbar(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, LayeredDraw.Z_SEPARATION);
        simpletoolbelt$HUD.render(graphics, delta);
        graphics.pose().popPose();
    }
}
