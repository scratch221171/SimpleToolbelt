package net.scratch221171.simpletoolbelt.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.menu.ToolbeltMenu;
import net.scratch221171.simpletoolbelt.common.network.SelectBeltSlotPayload;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import org.jspecify.annotations.NonNull;

public class ToolbeltScreen extends AbstractContainerScreen<ToolbeltMenu> {

    private static final int BASE_HEIGHT = 133;

    private static final Identifier NORMAL_TEXTURE = STUtils.id("textures/gui/toolbelt/normal_toolbelt.png");
    private static final Identifier NETHERITE_TEXTURE = STUtils.id("textures/gui/toolbelt/netherite_toolbelt.png");
    private static final Identifier BUTTON = STUtils.id("textures/gui/toolbelt/button/button.png");
    private static final Identifier BUTTON_HIGHLIGHTED =
            STUtils.id("textures/gui/toolbelt/button/button_highlighted.png");
    private static final Identifier BUTTON_SELECTED = STUtils.id("textures/gui/toolbelt/button/button_selected.png");
    static final Identifier STOW = STUtils.id("textures/gui/toolbelt/button/stow.png");
    public static final Identifier KEY = STUtils.id("textures/gui/toolbelt/button/key.png");

    private final Identifier texture;

    public ToolbeltScreen(ToolbeltMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, BASE_HEIGHT + (menu.getTotalPages() - 1) * 18);
        if (menu.getPageSize() == 4) texture = NORMAL_TEXTURE;
        else texture = NETHERITE_TEXTURE;
    }

    @Override
    protected void init() {
        super.init();
        // ToolbeltMenuのToolbeltSlotとの辻褄あわせ
        int x = leftPos + 152;
        int y = topPos + 20;
        addRenderableWidget(new BeltStowButton(
                x, y, 16, 16, Component.translatable(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW_ALL)));
        addRenderableWidget(
                new BeltKeyMapButton(x, topPos + 4, 16, 14, Component.translatable(Const.LangKey.Screen.KEYMAP_OPEN)));
    }

    @Override
    public void extractBackground(
            @NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
        int rows = menu.getTotalPages();
        int x = leftPos, y = topPos;
        // 上部（ベルト1行目より上
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, imageWidth, 19, 256, 256);
        // ベルトのスロット行をページ数分だけ繰り返す
        for (int r = 0; r < rows; r++) {
            guiGraphics.blit(
                    RenderPipelines.GUI_TEXTURED, texture, x, y + 19 + r * 18, 0, 19, imageWidth, 18, 256, 256);
        }
        // 下部（インベントリ側
        guiGraphics.blit(
                RenderPipelines.GUI_TEXTURED,
                texture,
                x,
                y + 19 + rows * 18,
                0,
                37,
                imageWidth,
                BASE_HEIGHT - 37,
                256,
                256);

        ToolbeltContents synced = menu.getClientContents();
        // 開いている間に枠が増えることがあり、増えた分のスロットはこのメニューにない
        for (int i = 0; i < menu.getTotalSize(); i++) {
            Slot slot = menu.getSlot(i);
            ItemStack init = synced.getInitial(i);
            if (!slot.hasItem() && !init.isEmpty()) {
                GhostItemRenderer.extract(guiGraphics, init, leftPos + slot.x, topPos + slot.y, true);
            }
        }
    }

    class BeltStowButton extends AbstractButton {
        private boolean isPressed = false;

        public BeltStowButton(int x, int y, int width, int height, Component message) {
            super(x, y, width, height, message);
            setTooltip(Tooltip.create(message));
        }

        @Override
        public void onPress(@NonNull InputWithModifiers input) {
            STClientPlatform.INSTANCE.sendToServer(
                    new SelectBeltSlotPayload(menu.getBeltId(), SelectBeltSlotPayload.STOW_INDEX));
            isPressed = true;
        }

        @Override
        public void onRelease(@NonNull MouseButtonEvent event) {
            isPressed = false;
        }

        @Override
        protected void updateWidgetNarration(@NonNull NarrationElementOutput narrationElementOutput) {
            defaultButtonNarrationText(narrationElementOutput);
        }

        @Override
        protected void extractContents(
                @NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
            Identifier resourcelocation;
            if (isPressed) {
                resourcelocation = BUTTON_SELECTED;
            } else if (isHovered()) {
                resourcelocation = BUTTON_HIGHLIGHTED;
            } else {
                resourcelocation = BUTTON;
            }

            guiGraphics.blit(
                    RenderPipelines.GUI_TEXTURED, resourcelocation, getX(), getY(), 0, 0, width, height, width, height);
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, STOW, getX() + 2, getY() + 2, 0, 0, 12, 12, 12, 12);
        }
    }

    class BeltKeyMapButton extends AbstractButton {
        public BeltKeyMapButton(int x, int y, int width, int height, Component message) {
            super(x, y, width, height, message);
            setTooltip(Tooltip.create(message));
        }

        @Override
        public void onPress(@NonNull InputWithModifiers input) {
            if (ToolbeltScreen.this.minecraft != null) {
                ToolbeltScreen.this.minecraft.setScreen(new KeyMapScreen(ToolbeltScreen.this, menu));
            }
        }

        @Override
        protected void updateWidgetNarration(@NonNull NarrationElementOutput narrationElementOutput) {
            defaultButtonNarrationText(narrationElementOutput);
        }

        @Override
        protected void extractContents(
                @NonNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
            guiGraphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    isHovered() ? BUTTON_HIGHLIGHTED : BUTTON,
                    getX(),
                    getY(),
                    0,
                    0,
                    width,
                    height,
                    width,
                    height);
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, KEY, getX() + 1, getY() + 2, 0, 0, 13, 10, 13, 10);
        }
    }
}
