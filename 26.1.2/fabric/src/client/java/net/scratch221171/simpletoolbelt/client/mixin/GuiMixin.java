package net.scratch221171.simpletoolbelt.client.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.Gui;
import net.minecraft.resources.Identifier;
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
    private static Identifier HOTBAR_SELECTION_SPRITE;

    @ModifyArg(
            method = "extractItemHotbar",
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"),
            index = 5)
    private int simpletoolbelt$hideSelectionWhileHudIsSelected(
            RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height) {
        return sprite.equals(HOTBAR_SELECTION_SPRITE) && ToolbeltHudLayer.replacesHotbarSelection() ? 0 : height;
    }
}
