package net.scratch221171.simpletoolbelt.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.STKeyMappings;
import net.scratch221171.simpletoolbelt.client.hud.ToolbeltHudEntries;
import net.scratch221171.simpletoolbelt.client.keymap.PlacementKeys;
import net.scratch221171.simpletoolbelt.client.keymap.RadialMenuMovement;
import net.scratch221171.simpletoolbelt.client.keymap.ToolbeltKeyMap;
import net.scratch221171.simpletoolbelt.client.network.ClientBeltCache;
import net.scratch221171.simpletoolbelt.client.platform.STClientPlatform;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.MenuOpenerItem;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.network.PlaceBeltSlotPayload;
import net.scratch221171.simpletoolbelt.common.network.SelectBeltSlotPayload;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.config.ClientConfig;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ToolbeltRadialMenuScreen extends RadialBeltScreen {

    private static final Map<UUID, Integer> LAST_PAGE = new HashMap<>();
    private static final int HINT_MARGIN = 3;
    private static final float HINT_SCALE = 0.75f;
    private static final int HINT_COLOR = 0xFF808080;

    private boolean hasPlaced = false;

    private InputConstants.@Nullable Key heldPlacementKey = null;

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
    protected void extractForeground(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        extractPlacementHint(g);
        hoveredSlot().ifPresent(slot -> {
            if (slot == SelectBeltSlotPayload.STOW_INDEX) {
                g.setTooltipForNextFrame(
                        font,
                        Component.translatable(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW_ALL),
                        mouseX,
                        mouseY);
            } else {
                readContents().ifPresent(contents -> extractSlotTooltip(g, contents, slot, mouseX, mouseY));
            }
        });
    }

    private Component hint() {
        Component placements = ComponentUtils.formatList(PlacementKeys.hints(), Component.literal("  "));
        // 一度でも配置すると、離しても閉じるだけになる
        if (hasPlaced) return placements;

        MutableComponent hint = Component.translatable(Const.LangKey.Screen.RADIAL_MENU_RELEASE_TO_SELECT);
        return PlacementKeys.hints().isEmpty() ? hint : hint.append(" or ").append(placements);
    }

    private void extractPlacementHint(GuiGraphicsExtractor g) {
        Component hint = hint();
        float y = height - HINT_MARGIN - font.lineHeight * HINT_SCALE;
        g.pose().pushMatrix();
        g.pose().translate(centerX(), y);
        g.pose().scale(HINT_SCALE, HINT_SCALE);
        g.text(font, hint, -font.width(hint) / 2, 0, HINT_COLOR);
        g.pose().popMatrix();
    }

    private void extractSlotTooltip(
            GuiGraphicsExtractor g, ToolbeltContents contents, int slot, int mouseX, int mouseY) {
        ItemStack initial = contents.getInitial(slot);
        ItemStack current = contents.getCurrent(slot);
        if (!current.isEmpty()) {
            g.setTooltipForNextFrame(font, current, mouseX, mouseY);
        } else if (!initial.isEmpty()) {
            switch (ClientConfig.Behaviour.RadialMenu.ALREADY_TAKEN_OUT.get()) {
                case DO_NOTHING -> {}
                case FIND_AND_STOW ->
                    g.setTooltipForNextFrame(
                            font,
                            Component.translatable(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW),
                            mouseX,
                            mouseY);
                case FIND_AND_EQUIP -> g.setTooltipForNextFrame(font, initial, mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        boolean isMenuKey = STKeyMappings.OPEN_RADIAL_MENU.matches(event);
        return !isMenuKey && placeHoveredTool(InputConstants.getKey(event)) || super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        boolean isMenuKey = STKeyMappings.OPEN_RADIAL_MENU.matchesMouse(event);
        return !isMenuKey && placeHoveredTool(InputConstants.Type.MOUSE.getOrCreate(event.button()))
                || super.mouseClicked(event, doubleClick);
    }

    /** @return 配置に使うキーでなければfalse */
    private boolean placeHoveredTool(InputConstants.Key key) {
        OptionalInt target = PlacementKeys.targetSlot(key);
        if (target.isEmpty()) return false;
        // 押したままにしたときの連続入力で、次に合わせた道具まで出さない
        if (key.equals(heldPlacementKey)) return true;

        heldPlacementKey = key;
        hoveredSlot().ifPresent(slot -> {
            if (!canPlace(slot)) return;
            hasPlaced = true;
            ToolbeltHudEntries.forgetLastScrolled();
            STClientPlatform.INSTANCE.sendSelectedHotbarSlotToServer();
            STClientPlatform.INSTANCE.sendToServer(new PlaceBeltSlotPayload(beltId, slot, target.getAsInt()));
        });
        return true;
    }

    private boolean canPlace(int slot) {
        if (slot == SelectBeltSlotPayload.STOW_INDEX) return false;
        return readContents()
                .map(contents ->
                        contents.getCurrent(slot).isEmpty() ? contents.getInitial(slot) : contents.getCurrent(slot))
                .filter(tool -> !tool.isEmpty() && !(tool.getItem() instanceof MenuOpenerItem))
                .isPresent();
    }

    private void onReleased(InputConstants.Key key) {
        if (key.equals(heldPlacementKey)) heldPlacementKey = null;
    }

    @Override
    public boolean keyReleased(@NonNull KeyEvent event) {
        onReleased(InputConstants.getKey(event));
        if (STKeyMappings.OPEN_RADIAL_MENU.matches(event)) {
            confirmSelection();
            return true;
        }
        return super.keyReleased(event);
    }

    @Override
    public boolean mouseReleased(@NonNull MouseButtonEvent event) {
        onReleased(InputConstants.Type.MOUSE.getOrCreate(event.button()));
        // サイドボタン対応
        if (STKeyMappings.OPEN_RADIAL_MENU.matchesMouse(event)) {
            confirmSelection();
            return true;
        }
        return super.mouseReleased(event);
    }

    private void confirmSelection() {
        // 離したときにも持ち替えると、せっかくの配置が崩れる
        if (!hasPlaced) {
            hoveredSlot()
                    .ifPresent(slot -> STClientPlatform.INSTANCE.sendToServer(new SelectBeltSlotPayload(beltId, slot)));
        }
        onClose();
    }
}
