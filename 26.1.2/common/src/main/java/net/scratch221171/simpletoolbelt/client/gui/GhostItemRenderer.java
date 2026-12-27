package net.scratch221171.simpletoolbelt.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.common.STUtils;

public final class GhostItemRenderer {

    private static final Identifier GUI_OVERLAY = STUtils.id("textures/gui/toolbelt/overlay.png");
    private static final Identifier HUD_OVERLAY = STUtils.id("textures/hud/overlay.png");

    private GhostItemRenderer() {}

    public static void extract(GuiGraphicsExtractor g, ItemStack stack, int x, int y, boolean isGui) {
        g.item(stack, x, y);
        g.blit(RenderPipelines.GUI_TEXTURED, isGui ? GUI_OVERLAY : HUD_OVERLAY, x, y, 0, 0, 16, 16, 16, 16);
    }
}
