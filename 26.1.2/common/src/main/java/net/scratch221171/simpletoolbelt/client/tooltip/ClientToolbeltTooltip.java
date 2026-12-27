package net.scratch221171.simpletoolbelt.client.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.client.gui.GhostItemRenderer;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import org.jspecify.annotations.NonNull;

public class ClientToolbeltTooltip implements ClientTooltipComponent {

    private static final int SLOT_SIZE = 18;
    private final int rows;
    private final int columns;
    private final int totalSlots;

    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");

    private final ToolbeltContents contents;

    public ClientToolbeltTooltip(ToolbeltTooltip tooltip) {
        this.contents = tooltip.contents();
        this.columns = ToolbeltItem.getPageSize(tooltip.stack());
        this.rows = Math.ceilDiv(contents.totalSize(), columns);
        this.totalSlots = contents.totalSize();
    }

    @Override
    public int getHeight(@NonNull Font font) {
        return rows * SLOT_SIZE + 2;
    }

    @Override
    public int getWidth(@NonNull Font font) {
        return columns * SLOT_SIZE;
    }

    @Override
    public void extractImage(
            @NonNull Font font, int x, int y, int width, int height, @NonNull GuiGraphicsExtractor guiGraphics) {
        for (int i = 0; i < totalSlots; i++) {
            int sx = x + (i % columns) * SLOT_SIZE;
            int sy = y + (i / columns) * SLOT_SIZE;
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_SPRITE, sx, sy, SLOT_SIZE, SLOT_SIZE);
            ItemStack init = contents.getInitial(i);
            ItemStack cur = contents.getCurrent(i);
            if (!cur.isEmpty()) {
                guiGraphics.item(cur, sx + 1, sy + 1);
                guiGraphics.itemDecorations(font, cur, sx + 1, sy + 1);
            } else if (!init.isEmpty()) {
                GhostItemRenderer.extract(guiGraphics, init, sx + 1, sy + 1, true);
            }
        }
    }
}
