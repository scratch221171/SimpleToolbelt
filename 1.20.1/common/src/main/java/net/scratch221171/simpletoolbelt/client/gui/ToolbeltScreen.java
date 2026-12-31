package net.scratch221171.simpletoolbelt.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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

    private static final ResourceLocation NORMAL_TEXTURE = STUtils.id("textures/gui/toolbelt/normal_toolbelt.png");
    private static final ResourceLocation NETHERITE_TEXTURE =
            STUtils.id("textures/gui/toolbelt/netherite_toolbelt.png");
    private static final ResourceLocation BUTTON = STUtils.id("textures/gui/toolbelt/button/button.png");
    private static final ResourceLocation BUTTON_HIGHLIGHTED =
            STUtils.id("textures/gui/toolbelt/button/button_highlighted.png");
    private static final ResourceLocation BUTTON_SELECTED =
            STUtils.id("textures/gui/toolbelt/button/button_selected.png");
    static final ResourceLocation STOW = STUtils.id("textures/gui/toolbelt/button/stow.png");
    public static final ResourceLocation KEY = STUtils.id("textures/gui/toolbelt/button/key.png");

    private final ResourceLocation texture;

    public ToolbeltScreen(ToolbeltMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        if (menu.getPageSize() == 4) texture = NORMAL_TEXTURE;
        else texture = NETHERITE_TEXTURE;
        imageWidth = 176;
        imageHeight = BASE_HEIGHT + (menu.getTotalPages() - 1) * 18;
        inventoryLabelY = imageHeight - 94;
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
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int rows = menu.getTotalPages();
        int x = leftPos, y = topPos;
        // 上部（ベルト1行目より上
        guiGraphics.blit(texture, x, y, 0, 0, imageWidth, 19);
        // ベルトのスロット行をページ数分だけ繰り返す
        for (int r = 0; r < rows; r++) {
            guiGraphics.blit(texture, x, y + 19 + r * 18, 0, 19, imageWidth, 18);
        }
        // 下部（インベントリ側
        guiGraphics.blit(texture, x, y + 19 + rows * 18, 0, 37, imageWidth, BASE_HEIGHT - 37);

        ToolbeltContents synced = menu.getClientContents();
        // 開いている間に枠が増えることがあり、増えた分のスロットはこのメニューにない
        for (int i = 0; i < menu.getTotalSize(); i++) {
            Slot slot = menu.getSlot(i);
            ItemStack init = synced.getInitial(i);
            if (!slot.hasItem() && !init.isEmpty()) {
                GhostItemRenderer.render(guiGraphics, init, leftPos + slot.x, topPos + slot.y, true);
            }
        }
    }

    @Override
    public void render(@NonNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        renderTooltip(guiGraphics, mouseX, mouseY);
    }

    class BeltStowButton extends AbstractButton {
        private boolean isPressed = false;

        public BeltStowButton(int x, int y, int width, int height, Component message) {
            super(x, y, width, height, message);
            setTooltip(Tooltip.create(message));
        }

        @Override
        public void onPress() {
            STClientPlatform.INSTANCE.sendToServer(
                    new SelectBeltSlotPayload(menu.getBeltId(), SelectBeltSlotPayload.STOW_INDEX));
            isPressed = true;
        }

        @Override
        public void onRelease(double mouseX, double mouseY) {
            isPressed = false;
        }

        @Override
        protected void updateWidgetNarration(@NonNull NarrationElementOutput narrationElementOutput) {
            defaultButtonNarrationText(narrationElementOutput);
        }

        @Override
        public void renderWidget(@NonNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            ResourceLocation resourcelocation;
            if (isPressed) {
                resourcelocation = BUTTON_SELECTED;
            } else if (isHovered()) {
                resourcelocation = BUTTON_HIGHLIGHTED;
            } else {
                resourcelocation = BUTTON;
            }

            guiGraphics.blit(resourcelocation, getX(), getY(), 0, 0, width, height, width, height);
            guiGraphics.blit(STOW, getX() + 2, getY() + 2, 0, 0, 12, 12, 12, 12);
        }
    }

    class BeltKeyMapButton extends AbstractButton {
        public BeltKeyMapButton(int x, int y, int width, int height, Component message) {
            super(x, y, width, height, message);
            setTooltip(Tooltip.create(message));
        }

        @Override
        public void onPress() {
            if (ToolbeltScreen.this.minecraft != null) {
                ToolbeltScreen.this.minecraft.setScreen(new KeyMapScreen(ToolbeltScreen.this, menu));
            }
        }

        @Override
        protected void updateWidgetNarration(@NonNull NarrationElementOutput narrationElementOutput) {
            defaultButtonNarrationText(narrationElementOutput);
        }

        @Override
        public void renderWidget(@NonNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            guiGraphics.blit(
                    isHovered() ? BUTTON_HIGHLIGHTED : BUTTON, getX(), getY(), 0, 0, width, height, width, height);
            guiGraphics.blit(KEY, getX() + 1, getY() + 2, 0, 0, 13, 10, 13, 10);
        }
    }
}
