package net.scratch221171.simpletoolbelt.client.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudLayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Unique private static final LayeredDraw.Layer simpletoolbelt$HUD = new ToolbeltHudLayer();

    @Shadow
    @Final
    private static ResourceLocation HOTBAR_SELECTION_SPRITE;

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

    @ModifyArg(
            method = "renderItemHotbar",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"),
            index = 4)
    private int simpletoolbelt$hideSelectionWhileHudIsSelected(
            ResourceLocation sprite, int x, int y, int width, int height) {
        return sprite.equals(HOTBAR_SELECTION_SPRITE) && ToolbeltHudLayer.replacesHotbarSelection() ? 0 : height;
    }
}
