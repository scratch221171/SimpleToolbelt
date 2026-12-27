package net.scratch221171.simpletoolbelt.mixin;

import net.minecraft.client.gui.Gui;
import net.minecraft.resources.ResourceLocation;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudLayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Shadow
    @Final
    private static ResourceLocation HOTBAR_SELECTION_SPRITE;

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
