package net.scratch221171.simpletoolbelt.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.keymap.ToolbeltKeyMap;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.menu.ToolbeltMenu;
import net.scratch221171.simpletoolbelt.common.network.SelectBeltSlotPayload;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import org.jspecify.annotations.NonNull;
import org.lwjgl.glfw.GLFW;

public class KeyMapScreen extends RadialBeltScreen {

    private static final int NONE = Integer.MIN_VALUE;
    private static final int STOW_SLOT = SelectBeltSlotPayload.STOW_INDEX;
    private static final int LISTENING_HIGHLIGHT_COLOR = 0x50FFFF55;
    private static final int TITLE_Y = 10;
    private static final int STOW_ICON_SIZE = 12;
    private static final int STOW_ICON_GAP = 28;
    private static final int STOW_ICON_MIN_X = 36;
    private static final int TOOLTIP_WIDTH = 170;

    private final Screen parent;
    private final ToolbeltMenu menu;
    private int listening = NONE;

    public KeyMapScreen(Screen parent, ToolbeltMenu menu) {
        super(Component.translatable(Const.LangKey.Screen.KEYMAP_TITLE), menu.getBeltId());
        this.parent = parent;
        this.menu = menu;
    }

    @Override
    protected OptionalInt findPageSize(Player player) {
        return OptionalInt.of(menu.getPageSize());
    }

    @Override
    protected Optional<ToolbeltContents> readContents() {
        return Optional.of(menu.getClientContents());
    }

    @Override
    protected boolean showsUnusedSlots() {
        return true;
    }

    @Override
    protected boolean isHoverLocked() {
        return isListening();
    }

    private boolean isListening() {
        return listening != NONE;
    }

    @Override
    protected int highlightColor() {
        return isListening() ? LISTENING_HIGHLIGHT_COLOR : super.highlightColor();
    }

    @Override
    protected Optional<Component> centerText() {
        return isListening()
                ? Optional.of(Component.translatable(Const.LangKey.Screen.KEYMAP_PRESS_KEY)
                        .withStyle(ChatFormatting.YELLOW))
                : super.centerText();
    }

    @Override
    protected Optional<Component> keyLabel(int slot) {
        Optional<InputConstants.Key> key = ToolbeltKeyMap.getKey(beltId, slot);
        MutableComponent name = key.map(k -> k.getDisplayName().copy())
                .orElse(Component.empty())
                .withStyle(ChatFormatting.WHITE);
        if (slot == listening) {
            return Optional.of(Component.literal("> ")
                    .append(name.withStyle(ChatFormatting.UNDERLINE))
                    .append(" <")
                    .withStyle(ChatFormatting.YELLOW));
        }
        return key.map(k -> conflicts(k).isEmpty()
                ? name
                : Component.literal("[ ").append(name).append(" ]").withStyle(ChatFormatting.RED));
    }

    private int stowIconX() {
        return Math.max(STOW_ICON_MIN_X, (int) (centerX() - stowThreshold()) - STOW_ICON_GAP - ICON_SIZE);
    }

    private int stowIconY() {
        return centerY() - ICON_SIZE / 2;
    }

    @Override
    protected boolean isInStowZone(double mouseX, double mouseY) {
        boolean isOverStowIcon = mouseX >= stowIconX()
                && mouseX < stowIconX() + ICON_SIZE
                && mouseY >= stowIconY()
                && mouseY < stowIconY() + ICON_SIZE;
        return isOverStowIcon || super.isInStowZone(mouseX, mouseY);
    }

    @Override
    protected void extractForeground(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.centeredText(font, title, centerX(), TITLE_Y, 0xFFFFFFFF);
        extractStowIcon(g);
        if (!isListening()) {
            hoveredSlot()
                    .ifPresent(slot -> g.setTooltipForNextFrame(
                            tooltipLines(slot).stream()
                                    .flatMap(line -> font.split(line, TOOLTIP_WIDTH).stream())
                                    .toList(),
                            mouseX,
                            mouseY));
        }
    }

    private void extractStowIcon(GuiGraphicsExtractor g) {
        g.pose().pushMatrix();
        g.pose().translate(stowIconX(), stowIconY());
        blitCentered(g, FRAME_SPRITE, 22);
        if (hoveredSlot().equals(OptionalInt.of(STOW_SLOT))) blitCentered(g, SELECTED_FRAME_SPRITE, 24);
        blitCentered(g, ToolbeltScreen.STOW, STOW_ICON_SIZE);
        keyLabel(STOW_SLOT).ifPresent(label -> extractKeyLabel(g, Minecraft.getInstance(), label, 0, 0));
        g.pose().popMatrix();
    }

    private List<Component> tooltipLines(int slot) {
        List<Component> lines = new ArrayList<>();
        if (slot == STOW_SLOT) {
            lines.add(Component.translatable(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW_ALL));
        } else {
            ItemStack reservedFor = menu.getClientContents().getInitial(slot);
            if (!reservedFor.isEmpty()) lines.add(reservedFor.getHoverName());
        }

        Optional<InputConstants.Key> key = ToolbeltKeyMap.getKey(beltId, slot);
        key.map(KeyMapScreen::conflicts)
                .filter(hits -> !hits.isEmpty())
                .ifPresent(hits ->
                        lines.add(Component.translatable("controls.keybinds.duplicateKeybinds", conflictNames(hits))
                                .withStyle(ChatFormatting.RED)));
        lines.add(Component.translatable(Const.LangKey.Screen.KEYMAP_ASSIGN).withStyle(ChatFormatting.GRAY));
        if (key.isPresent()) {
            lines.add(Component.translatable(Const.LangKey.Screen.KEYMAP_CLEAR).withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    /** 通常プレイ中（IN_GAME）で、このキーに割り当て済みの他の操作 */
    private static List<KeyMapping> conflicts(InputConstants.Key key) {
        List<KeyMapping> result = new ArrayList<>();
        for (KeyMapping km : Minecraft.getInstance().options.keyMappings) {
            if (!km.isUnbound()
                    && km.saveString().equals(key.getName())
                    && STClientPlatform.INSTANCE.isActiveInGame(km)) {
                result.add(km);
            }
        }
        return result;
    }

    private static Component conflictNames(List<KeyMapping> hits) {
        MutableComponent names = Component.empty();
        for (int i = 0; i < hits.size(); i++) {
            if (i > 0) names.append(", ");
            names.append(Component.translatable(hits.get(i).getName()));
        }
        return names;
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        int button = event.button();
        if (isListening()) {
            if (button >= GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
                ToolbeltKeyMap.bind(InputConstants.Type.MOUSE.getOrCreate(button), beltId, listening);
            }
            listening = NONE;
            return true;
        }
        OptionalInt slot = hoveredSlot();
        if (slot.isPresent() && button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            listening = slot.getAsInt();
            playClickSound();
            return true;
        }
        if (slot.isPresent() && button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            ToolbeltKeyMap.unbind(beltId, slot.getAsInt());
            playClickSound();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static void playClickSound() {
        Minecraft.getInstance()
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1f));
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        if (isListening()) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                ToolbeltKeyMap.unbind(beltId, listening);
            } else {
                ToolbeltKeyMap.bind(InputConstants.getKey(event), beltId, listening);
            }
            listening = NONE;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
