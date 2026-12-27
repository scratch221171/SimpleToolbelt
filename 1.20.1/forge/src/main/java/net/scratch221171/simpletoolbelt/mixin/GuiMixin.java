package net.scratch221171.simpletoolbelt.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.resources.ResourceLocation;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Gui.class)
public abstract class GuiMixin {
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
