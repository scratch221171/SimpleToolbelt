package net.scratch221171.simpletoolbelt.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.gui.GhostItemRenderer;
import net.scratch221171.simpletoolbelt.client.gui.RadialBeltScreen;
import net.scratch221171.simpletoolbelt.client.gui.ToolbeltScreen;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.MenuOpenerItem;
import net.scratch221171.simpletoolbelt.config.ClientConfig;

public final class ToolbeltHudLayer {
    public static final Identifier ID = STUtils.id("toolbelt_hud");
    private static final int ITEM = 16;
    private static final int PITCH = 21;
    private static final int HOTBAR_SLOT = 20;
    private static final int RESERVED_ICON_COLOR = ARGB.white(0.55f);
    private static final int NO_HOTKEYS_FRAME_COLOR = ARGB.white(0.7f);
    private static final int BADGE = 8;
    private static final int BADGE_OFFSET = -3;
    private static final Identifier BELT_ICON = STUtils.id("textures/item/toolbelt.png");

    public static void extract(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !isVisible(mc)) return;

        // ホットバー左端: w/2 - 91, オフハンド: 29
        int right = g.guiWidth() / 2 - 91 - 29 - 7 + ClientConfig.Appearance.Hud.X_OFFSET.getAsInt();
        int y = g.guiHeight() - 19 + ClientConfig.Appearance.Hud.Y_OFFSET.getAsInt();

        if (ToolbeltHudEntries.needsHotkeyForScrollAccess()) {
            extractNoHotkeysHint(g, mc, right - PITCH + 3, y);
            return;
        }

        var entries = ToolbeltHudEntries.listHotkeySlotsInBeltOrder(player);
        if (entries.isEmpty()) return;
        int highlighted = ToolbeltHudEntries.highlightedIndex(entries, player);

        if (ToolbeltHudEntries.isScrollAccessActive(entries, player)) {
            extractSlotReservedForBelt(g, player);
        }

        var pose = g.pose();
        for (int i = 0; i < entries.size(); i++) {
            var entry = entries.get(i);
            var initStack = entry.initial();
            var curStack = entry.current();

            int x = right - (entries.size() - i) * PITCH + 3; // +3: 枠の左端からアイテム原点まで

            pose.pushMatrix();
            pose.translate(x, y);

            if (curStack.isEmpty()) {
                if (initStack.isEmpty()) {
                    g.blit(
                            RenderPipelines.GUI_TEXTURED,
                            RadialBeltScreen.EMPTY_SPRITE,
                            -(10 - ITEM) / 2,
                            -(10 - ITEM) / 2,
                            0,
                            0,
                            10,
                            10,
                            10,
                            10);
                } else {
                    g.blit(
                            RenderPipelines.GUI_TEXTURED,
                            RadialBeltScreen.FRAME_SPRITE,
                            -(22 - ITEM) / 2,
                            -(22 - ITEM) / 2,
                            0,
                            0,
                            22,
                            22,
                            22,
                            22);
                    GhostItemRenderer.extract(g, initStack, 0, 0, false);
                }
            } else {
                g.blit(
                        RenderPipelines.GUI_TEXTURED,
                        RadialBeltScreen.FRAME_SPRITE,
                        -(22 - ITEM) / 2,
                        -(22 - ITEM) / 2,
                        0,
                        0,
                        22,
                        22,
                        22,
                        22);

                ItemStack displayStack = MenuOpenerItem.getDisplayStack(curStack);
                g.item(displayStack, 0, 0);
                g.itemDecorations(mc.font, displayStack, 0, 0);
            }

            if (i == highlighted) {
                g.blit(
                        RenderPipelines.GUI_TEXTURED,
                        RadialBeltScreen.SELECTED_FRAME_SPRITE,
                        -(24 - ITEM) / 2,
                        -(24 - ITEM) / 2,
                        0,
                        0,
                        24,
                        24,
                        24,
                        24);
            }

            RadialBeltScreen.extractKeyLabel(g, mc, entry.key().getDisplayName(), 0, 0);
            pose.popMatrix();
        }
    }

    private static void extractNoHotkeysHint(GuiGraphicsExtractor g, Minecraft mc, int x, int y) {
        g.blit(
                RenderPipelines.GUI_TEXTURED,
                RadialBeltScreen.FRAME_SPRITE,
                x - 3,
                y - 3,
                0,
                0,
                22,
                22,
                22,
                22,
                NO_HOTKEYS_FRAME_COLOR);
        g.blit(RenderPipelines.GUI_TEXTURED, ToolbeltScreen.KEY, x + 1, y + 3, 0, 0, 13, 10, 13, 10);
        RadialBeltScreen.extractKeyLabel(g, mc, Component.translatable(Const.LangKey.Screen.HUD_NO_HOTKEYS), x, y);
    }

    private static boolean isVisible(Minecraft mc) {
        return ClientConfig.Appearance.Hud.ENABLED.getAsBoolean()
                && !mc.options.hideGui
                && !mc.player.isSpectator()
                && !(mc.screen instanceof RadialBeltScreen);
    }

    /** HUD の枠を選んでいる間は、ホットバー側の選択枠を消して枠が2つ見えないようにする */
    public static boolean replacesHotbarSelection() {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !isVisible(mc)) return false;
        var entries = ToolbeltHudEntries.listHotkeySlotsInBeltOrder(player);
        return ToolbeltHudEntries.isScrollAccessActive(entries, player)
                && ToolbeltHudEntries.highlightedIndex(entries, player) >= 0;
    }

    private static void extractSlotReservedForBelt(GuiGraphicsExtractor g, Player player) {
        int fixed = ToolbeltHudEntries.fixedHotbarIndex();
        int x = g.guiWidth() / 2 - 88 + fixed * HOTBAR_SLOT;
        int y = g.guiHeight() - 19;
        if (player.getInventory().getItem(fixed).isEmpty()) {
            extractEmptySlotIcon(g, x, y);
        } else {
            extractBadge(g, x + BADGE_OFFSET, y + BADGE_OFFSET);
        }
    }

    private static void extractEmptySlotIcon(GuiGraphicsExtractor g, int x, int y) {
        g.blit(RenderPipelines.GUI_TEXTURED, BELT_ICON, x, y, 0, 0, ITEM, ITEM, ITEM, ITEM, RESERVED_ICON_COLOR);
    }

    private static void extractBadge(GuiGraphicsExtractor g, int x, int y) {
        g.blit(RenderPipelines.GUI_TEXTURED, BELT_ICON, x, y, 0, 0, BADGE, BADGE, ITEM, ITEM, ITEM, ITEM);
    }
}
