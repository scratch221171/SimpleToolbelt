package net.scratch221171.simpletoolbelt.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.client.STKeyMappings;
import net.scratch221171.simpletoolbelt.client.keymap.ToolbeltKeyMap;
import net.scratch221171.simpletoolbelt.client.network.ClientBeltCache;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.MenuOpenerItem;
import net.scratch221171.simpletoolbelt.common.item.ToolbeltItem;
import net.scratch221171.simpletoolbelt.common.network.SelectBeltSlotPayload;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.config.ClientConfig;
import org.joml.Matrix4f;
import org.jspecify.annotations.NonNull;

public class ToolbeltRadialMenuScreen extends Screen {

    public static final int ICON_SIZE = 16;
    private static final int HIGHLIGHT_COLOR = 0x50FFFFFF;
    private static final int SECTOR_SEGMENTS = 12;
    private static final int STOW_SEGMENTS = 48;

    public static final ResourceLocation SELECTED_FRAME_SPRITE = STUtils.id("textures/hud/selected_frame.png");
    public static final ResourceLocation FRAME_SPRITE = STUtils.id("textures/hud/frame.png");
    public static final ResourceLocation EMPTY_SPRITE = STUtils.id("textures/hud/empty.png");

    private static final Map<UUID, Integer> LAST_PAGE = new HashMap<>();

    private final float wheelRadius, innerDeadzoneRadius, outerStowZoneRadius;
    private HoverState hoverState = HoverState.noAction();
    private int pageIndex;
    private final UUID beltId;
    private int pageSize = 8;
    private int[] visibleSlots = new int[0];
    private int tickCount = 0;
    private double scrollAccumulator = 0;

    public ToolbeltRadialMenuScreen(UUID uuid) {
        super(Component.translatable(Const.LangKey.Screen.RADIAL_MENU_SCREEN_TITLE));
        this.beltId = uuid;
        this.pageIndex =
                ClientConfig.Behaviour.RadialMenu.REMEMBER_PAGE.getAsBoolean() ? LAST_PAGE.getOrDefault(uuid, 0) : 0;
        this.wheelRadius = (float) ClientConfig.Appearance.Screen.ToolbeltRadialMenu.WHEEL_RADIUS.getAsDouble();
        this.innerDeadzoneRadius =
                (float) ClientConfig.Appearance.Screen.ToolbeltRadialMenu.INNER_DEADZONE_RADIUS.getAsDouble();
        this.outerStowZoneRadius =
                (float) ClientConfig.Appearance.Screen.ToolbeltRadialMenu.OUTER_STOW_ZONE_RADIUS.getAsDouble();
    }

    @Override
    public void tick() {
        tickCount++;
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
    public void render(@NonNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = this.minecraft;
        if (mc == null || mc.player == null) return;

        if (!isValid(mc.player)) {
            this.onClose();
            return;
        }
        updateVisibleSlots();

        if (ClientConfig.Appearance.Screen.ToolbeltRadialMenu.ENABLE_BLUR.getAsBoolean()) {
            renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        } else {
            renderMenuBackground(guiGraphics);
        }

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        float dx = mouseX - centerX;
        float dy = mouseY - centerY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        double ratio = ClientConfig.Appearance.Screen.ToolbeltRadialMenu.MAX_RADIUS_RATIO.getAsDouble();
        float stowThreshold = ratio > 0
                ? (float) Math.min(outerStowZoneRadius, Math.min(this.width, this.height) * ratio)
                : outerStowZoneRadius;

        boolean stowHover = distance > stowThreshold;
        if (ClientConfig.Appearance.Screen.ToolbeltRadialMenu.ENABLE_HIGHLIGHT.getAsBoolean()) {
            renderHoverHighlight(guiGraphics, centerX, centerY, stowThreshold, stowHover);
        }

        final HoverState prevHoverState = hoverState;
        if (stowHover) {
            hoverState = HoverState.stow();
            guiGraphics.renderTooltip(
                    font, Component.translatable(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW_ALL), mouseX, mouseY);
        } else if (distance < innerDeadzoneRadius) {
            hoverState = HoverState.noAction();
        } else if (visibleSlots.length == 0) {
            hoverState = HoverState.noAction();
        } else {
            double angleDeg = Math.toDegrees(Math.atan2(dx, -dy));
            if (angleDeg < 0) angleDeg += 360;
            int pos = Math.floorMod(Math.round((float) angleDeg / (360.0 / visibleSlots.length)), visibleSlots.length);
            hoverState = HoverState.select(visibleSlots[pos]);
        }
        if (!hoverState.equals(prevHoverState)) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), 2f, 0.1f));
        }

        ClientBeltCache.read(beltId).ifPresent(cached -> {
            if (cached.totalSize() > 0) {
                int totalPages = cached.totalSize() / pageSize;
                if (totalPages > 1) {
                    Component text = Component.translatable(
                            Const.LangKey.Screen.RADIAL_MENU_PAGE_INDEX, pageIndex + 1, totalPages);
                    guiGraphics.drawString(
                            font, text, centerX - font.width(text) / 2, centerY - font.lineHeight / 2, 16777215);
                }

                PoseStack pose = guiGraphics.pose();
                ItemStack selected = ItemStack.EMPTY;

                float smoothPartial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
                double progress = Math.clamp((tickCount + smoothPartial) / 10.0, 0.0, 1.0);
                double animatedRad = wheelRadius - 5 * (Math.pow(1 - progress, 8));
                for (int j = 0; j < visibleSlots.length; j++) {
                    int i = visibleSlots[j];
                    double angleRad = Math.toRadians(j * 360.0 / visibleSlots.length);
                    double x = centerX + (animatedRad * Math.sin(angleRad)) - ICON_SIZE / 2.0;
                    double y = centerY - (animatedRad * Math.cos(angleRad)) - ICON_SIZE / 2.0;
                    boolean isSelected =
                            hoverState.action() == HoverState.HoverAction.SELECT && i == hoverState.index();
                    ItemStack initStack = cached.getInitial(pageIndex * pageSize + i);
                    ItemStack curStack = cached.getCurrent(pageIndex * pageSize + i);

                    pose.pushPose();
                    pose.translate(x, y, 0);

                    RenderSystem.enableBlend();
                    RenderSystem.defaultBlendFunc();

                    if (curStack.isEmpty()) {
                        if (initStack.isEmpty()) {
                            guiGraphics.blit(
                                    EMPTY_SPRITE, -(10 - ICON_SIZE) / 2, -(10 - ICON_SIZE) / 2, 0, 0, 10, 10, 10, 10);
                        } else {
                            guiGraphics.blit(
                                    FRAME_SPRITE, -(22 - ICON_SIZE) / 2, -(22 - ICON_SIZE) / 2, 0, 0, 22, 22, 22, 22);
                            GhostItemRenderer.render(guiGraphics, initStack, 0, 0, false);
                        }
                    } else {
                        guiGraphics.blit(
                                FRAME_SPRITE, -(22 - ICON_SIZE) / 2, -(22 - ICON_SIZE) / 2, 0, 0, 22, 22, 22, 22);
                        if (isSelected) {
                            guiGraphics.blit(
                                    SELECTED_FRAME_SPRITE,
                                    -(24 - ICON_SIZE) / 2,
                                    -(24 - ICON_SIZE) / 2,
                                    0,
                                    0,
                                    24,
                                    24,
                                    24,
                                    24);
                        }
                        ItemStack displayStack = MenuOpenerItem.getDisplayStack(curStack);
                        guiGraphics.renderItem(displayStack, 0, 0);
                        guiGraphics.renderItemDecorations(this.font, displayStack, 0, 0);
                        if (isSelected) {
                            // ツールチップはMenuOpenerのまま
                            selected = curStack;
                        }
                    }
                    if (ClientConfig.Appearance.Screen.ToolbeltRadialMenu.SHOW_KEY_BINDINGS.getAsBoolean()) {
                        ToolbeltKeyMap.getKey(beltId, pageIndex * pageSize + i)
                                .map(InputConstants.Key::getDisplayName)
                                .ifPresent(label -> renderKeyLabel(guiGraphics, mc, label, 0, 0));
                    }

                    pose.popPose();
                    RenderSystem.disableBlend();
                }

                if (!selected.isEmpty()) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(0, 0, 100);
                    guiGraphics.renderTooltip(this.font, selected, mouseX, mouseY);
                    guiGraphics.pose().popPose();
                } else {
                    if (hoverState.action() == HoverState.HoverAction.SELECT
                            && cached.getCurrent(pageIndex * pageSize + hoverState.index())
                                    .isEmpty()
                            && !cached.getInitial(pageIndex * pageSize + hoverState.index())
                                    .isEmpty()) {
                        switch (ClientConfig.Behaviour.RadialMenu.ALREADY_TAKEN_OUT.get()) {
                            case DO_NOTHING -> {}
                            case FIND_AND_STOW ->
                                guiGraphics.renderTooltip(
                                        font,
                                        Component.translatable(Const.LangKey.Screen.RADIAL_MENU_TOOLTIP_STOW),
                                        mouseX,
                                        mouseY);
                            case FIND_AND_EQUIP ->
                                guiGraphics.renderTooltip(
                                        this.font,
                                        cached.getInitial(pageIndex * pageSize + hoverState.index()),
                                        mouseX,
                                        mouseY);
                        }
                    }
                }
            }
        });
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 2 && pageIndex != 0) {
            tickCount = 0;
            pageIndex = 0;
            Optional.ofNullable(this.minecraft).ifPresent(minecraft -> minecraft
                    .getSoundManager()
                    .play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), 1.5f, 0.1f)));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY == 0) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        if (scrollAccumulator != 0 && Math.signum(scrollY) != Math.signum(scrollAccumulator)) {
            scrollAccumulator = 0;
        }
        scrollAccumulator += scrollY;
        int steps = (int) scrollAccumulator;
        if (steps == 0) {
            return true;
        }
        scrollAccumulator -= steps;

        Minecraft mc = this.minecraft;
        if (mc == null || mc.player == null) return false;
        int pages =
                ClientBeltCache.read(beltId).map(ToolbeltContents::totalSize).orElse(0) / pageSize;
        if (pages > 1) {
            tickCount = 0;
            pageIndex = Math.floorMod(pageIndex + (steps > 0 ? -1 : 1), pages);
            Optional.ofNullable(this.minecraft).ifPresent(minecraft -> minecraft
                    .getSoundManager()
                    .play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), 1.5f, 0.1f)));
        }
        return true;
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
        if (hoverState.action() == HoverState.HoverAction.SELECT) {
            PacketDistributor.sendToServer(
                    new SelectBeltSlotPayload(beltId, pageIndex * pageSize + hoverState.index()));
        } else if (hoverState.action() == HoverState.HoverAction.STOW) {
            PacketDistributor.sendToServer(new SelectBeltSlotPayload(beltId, SelectBeltSlotPayload.STOW_INDEX));
        }
        this.onClose();
    }

    private void updateVisibleSlots() {
        Optional<ToolbeltContents> opt = ClientBeltCache.read(beltId);
        // ネザライト化の直後など、キャッシュが1ページ分に満たない間は同期を待つ
        if (opt.isEmpty() || opt.get().totalSize() < pageSize) {
            visibleSlots = new int[0];
            return;
        }
        ToolbeltContents cached = opt.get();
        int totalPages = cached.totalSize() / pageSize;
        if (pageIndex >= totalPages) {
            pageIndex = Math.max(0, totalPages - 1);
        }
        boolean showUnused = ClientConfig.Appearance.Screen.ToolbeltRadialMenu.SHOW_UNUSED_SLOTS.getAsBoolean();
        int[] buf = new int[pageSize];
        int n = 0;
        for (int i = 0; i < pageSize; i++) {
            int idx = pageIndex * pageSize + i;
            if (showUnused
                    || !cached.getCurrent(idx).isEmpty()
                    || !cached.getInitial(idx).isEmpty()) {
                buf[n++] = i;
            }
        }
        visibleSlots = Arrays.copyOf(buf, n);
    }

    public static void renderKeyLabel(GuiGraphics g, Minecraft mc, Component label, int slotX, int slotY) {

        int width = mc.font.width(label);
        int height = mc.font.lineHeight;

        g.pose().pushPose();
        g.pose().translate(slotX - ICON_SIZE / 2f + 6, slotY - ICON_SIZE / 2f, 0f);
        g.pose().scale(0.75f, 0.75f, 1f);
        TooltipRenderUtil.renderTooltipBackground(
                g, -width, 0, width, height, 400, 0xF0100010, 0xF0100010, 0x505000FF, 0x5028007f);
        g.pose().translate(0f, 0f, 400f);
        g.drawString(mc.font, label, -width, 0, 0xFFFFFFFF);
        g.pose().popPose();
    }

    private void renderHoverHighlight(
            GuiGraphics guiGraphics, int centerX, int centerY, float stowThreshold, boolean stowHover) {
        if (stowHover) {
            float far = (float) Math.hypot(this.width, this.height);
            drawAnnularSector(guiGraphics, centerX, centerY, stowThreshold, far, 0f, 360f, STOW_SEGMENTS);
        } else if (hoverState.action() == HoverState.HoverAction.SELECT) {
            int pos = Arrays.binarySearch(visibleSlots, hoverState.index());
            if (pos < 0) return;
            float step = 360f / visibleSlots.length;
            float center = pos * step;
            drawAnnularSector(
                    guiGraphics,
                    centerX,
                    centerY,
                    innerDeadzoneRadius,
                    stowThreshold,
                    center - step / 2,
                    center + step / 2,
                    SECTOR_SEGMENTS * 8 / visibleSlots.length);
        }
    }

    private static void drawAnnularSector(
            GuiGraphics guiGraphics,
            float cx,
            float cy,
            float rIn,
            float rOut,
            float startDeg,
            float endDeg,
            int segments) {
        guiGraphics.flush();
        Matrix4f matrix = guiGraphics.pose().last().pose();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        BufferBuilder buf =
                Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (int s = 0; s <= segments; s++) {
            double rad = Math.toRadians(startDeg + (endDeg - startDeg) * s / segments);
            float sin = (float) Math.sin(rad);
            float cos = (float) Math.cos(rad);
            buf.addVertex(matrix, cx + rIn * sin, cy - rIn * cos, 0f).setColor(HIGHLIGHT_COLOR);
            buf.addVertex(matrix, cx + rOut * sin, cy - rOut * cos, 0f).setColor(HIGHLIGHT_COLOR);
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private boolean isValid(@NonNull Player player) {
        Optional<ItemStack> optional = STUtils.findBelt(player, this.beltId);
        if (optional.isEmpty()) {
            return false;
        }
        ItemStack beltStack = optional.get();
        pageSize = ToolbeltItem.getPageSize(beltStack);
        return true;
    }

    public record HoverState(HoverAction action, int index) {

        public static HoverState noAction() {
            return new HoverState(HoverAction.NO_ACTION, -1);
        }

        public static HoverState select(int index) {
            return new HoverState(HoverAction.SELECT, index);
        }

        public static HoverState stow() {
            return new HoverState(HoverAction.STOW, -1);
        }

        public HoverAction action() {
            return action;
        }

        public int index() {
            if (action != HoverAction.SELECT) {
                throw new IllegalStateException("Index is only available for SELECT!");
            }

            return index;
        }

        public enum HoverAction {
            NO_ACTION,
            SELECT,
            STOW
        }
    }
}
