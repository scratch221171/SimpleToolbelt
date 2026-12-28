package net.scratch221171.simpletoolbelt.client.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(
            method = "render",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/Gui;renderHotbar(FLnet/minecraft/client/gui/GuiGraphics;)V",
                            shift = At.Shift.AFTER))
    private void simpletoolbelt$renderHudAboveHotbar(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        ToolbeltHudLayer.render(graphics);
    }

    @ModifyArg(
            method = "renderHotbar",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"),
            index = 6)
    private int simpletoolbelt$hideSelectionWhileHudIsSelected(
            ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        return u == 0 && v == 22 && ToolbeltHudLayer.replacesHotbarSelection() ? 0 : height;
    }
}
