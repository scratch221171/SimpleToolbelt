package net.scratch221171.simpletoolbelt.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.STKeyMappings;
import net.scratch221171.simpletoolbelt.client.keymap.RadialMenuMovement;
import net.scratch221171.simpletoolbelt.client.keymap.ToolbeltKeyMap;
import net.scratch221171.simpletoolbelt.client.network.ClientBeltCache;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.network.SelectBeltSlotPayload;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.config.ClientConfig;

public class ToolbeltRadialMenuScreen extends RadialBeltScreen {

    private static final Map<UUID, Integer> LAST_PAGE = new HashMap<>();

    public ToolbeltRadialMenuScreen(UUID uuid) {
        super(Component.translatable(Const.LangKey.Screen.RADIAL_MENU_SCREEN_TITLE), uuid);
        if (ClientConfig.Behaviour.RadialMenu.REMEMBER_PAGE.getAsBoolean()) {
            pageIndex = LAST_PAGE.getOrDefault(uuid, 0);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return ClientConfig.Behaviour.RadialMenu.PAUSE_GAME.getAsBoolean();
    }

    @Override
    public void removed() {
        LAST_PAGE.put(beltId, pageIndex);
        super.removed();
    }

    @Override
    public void onClose() {
        RadialMenuMovement.keepWhile(super::onClose);
    }

    @Override
    protected OptionalInt findPageSize(Player player) {
        return STUtils.findBelt(player, beltId).stream()
                .mapToInt(ToolbeltItem::getPageSize)
                .findFirst();
    }

    @Override
    protected Optional<ToolbeltContents> readContents() {
        return ClientBeltCache.read(beltId);
    }

    @Override
    protected boolean showsUnusedSlots() {
        return ClientConfig.Appearance.Screen.ToolbeltRadialMenu.SHOW_UNUSED_SLOTS.getAsBoolean();
    }

    @Override
    protected Optional<Component> keyLabel(int slot) {
        return ClientConfig.Appearance.Screen.ToolbeltRadialMenu.SHOW_KEY_BINDINGS.getAsBoolean()
                ? ToolbeltKeyMap.getKey(beltId, slot).map(InputConstants.Key::getDisplayName)
                : Optional.empty();
    }

    @Override
    protected void renderForeground(GuiGraphics g, int mouseX, int mouseY) {
        hoveredSlot().ifPresent(slot -> {
            if (slot == SelectBeltSlotPayload.STOW_INDEX) {
                g.renderTooltip(
                        font,
                        Component.translatable(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW_ALL),
                        mouseX,
                        mouseY);
            } else {
                readContents().ifPresent(contents -> renderSlotTooltip(g, contents, slot, mouseX, mouseY));
            }
        });
    }

    private void renderSlotTooltip(GuiGraphics g, ToolbeltContents contents, int slot, int mouseX, int mouseY) {
        ItemStack initial = contents.getInitial(slot);
        ItemStack current = contents.getCurrent(slot);
        if (!current.isEmpty()) {
            g.renderTooltip(font, current, mouseX, mouseY);
        } else if (!initial.isEmpty()) {
            switch (ClientConfig.Behaviour.RadialMenu.ALREADY_TAKEN_OUT.get()) {
                case DO_NOTHING -> {}
                case FIND_AND_STOW ->
                    g.renderTooltip(
                            font,
                            Component.translatable(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW),
                            mouseX,
                            mouseY);
                case FIND_AND_EQUIP -> g.renderTooltip(font, initial, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (STKeyMappings.OPEN_RADIAL_MENU.matches(keyCode, scanCode)) {
            confirmSelection();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        // サイドボタン対応
        if (STKeyMappings.OPEN_RADIAL_MENU.matchesMouse(button)) {
            confirmSelection();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void confirmSelection() {
        hoveredSlot()
                .ifPresent(slot -> STClientPlatform.INSTANCE.sendToServer(new SelectBeltSlotPayload(beltId, slot)));
        onClose();
    }
}
