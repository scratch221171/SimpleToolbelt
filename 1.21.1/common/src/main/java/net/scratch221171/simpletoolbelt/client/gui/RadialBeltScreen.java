package net.scratch221171.simpletoolbelt.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.Arrays;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.function.IntConsumer;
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
import net.scratch221171.simpletoolbelt.Const;
import net.scratch221171.simpletoolbelt.common.STUtils;
import net.scratch221171.simpletoolbelt.common.item.MenuOpenerItem;
import net.scratch221171.simpletoolbelt.common.network.SelectBeltSlotPayload;
import net.scratch221171.simpletoolbelt.common.storage.ToolbeltContents;
import net.scratch221171.simpletoolbelt.config.ClientConfig;
import org.joml.Matrix4f;
import org.jspecify.annotations.NonNull;
import org.lwjgl.glfw.GLFW;

/** ベルトのスロットを1ページずつ輪に並べ、マウスの方向で選ばせる画面 */
public abstract class RadialBeltScreen extends Screen {

    public static final int ICON_SIZE = 16;
    public static final ResourceLocation SELECTED_FRAME_SPRITE = STUtils.id("textures/hud/selected_frame.png");
    public static final ResourceLocation FRAME_SPRITE = STUtils.id("textures/hud/frame.png");
    public static final ResourceLocation EMPTY_SPRITE = STUtils.id("textures/hud/empty.png");

    private static final int HIGHLIGHT_COLOR = 0x50FFFFFF;
    private static final int SECTOR_SEGMENTS = 12;
    private static final int STOW_SEGMENTS = 48;
    private static final int ABOVE_KEY_LABELS_Z = 100;

    protected final UUID beltId;
    protected int pageIndex = 0;

    private final float wheelRadius, innerDeadzoneRadius, outerStowZoneRadius;
    private HoverState hoverState = HoverState.noAction();
    private int pageSize = 8;
    private int[] visibleSlots = new int[0];
    private int tickCount = 0;
    private double scrollAccumulator = 0;

    protected RadialBeltScreen(Component title, UUID beltId) {
        super(title);
        this.beltId = beltId;
        this.wheelRadius = (float) ClientConfig.Appearance.Screen.ToolbeltRadialMenu.WHEEL_RADIUS.getAsDouble();
        this.innerDeadzoneRadius =
                (float) ClientConfig.Appearance.Screen.ToolbeltRadialMenu.INNER_DEADZONE_RADIUS.getAsDouble();
        this.outerStowZoneRadius =
                (float) ClientConfig.Appearance.Screen.ToolbeltRadialMenu.OUTER_STOW_ZONE_RADIUS.getAsDouble();
    }

    /** ベルトが手元からなくなっていれば空 */
    protected abstract OptionalInt findPageSize(Player player);

    protected abstract Optional<ToolbeltContents> readContents();

    protected abstract boolean showsUnusedSlots();

    protected abstract Optional<Component> keyLabel(int slot);

    protected abstract void renderForeground(GuiGraphics g, int mouseX, int mouseY);

    protected boolean isHoverLocked() {
        return false;
    }

    protected int highlightColor() {
        return HIGHLIGHT_COLOR;
    }

    protected Optional<Component> centerText() {
        int pages = totalPages();
        return pages > 1
                ? Optional.of(Component.translatable(Const.LangKey.Screen.RADIAL_MENU_PAGE_INDEX, pageIndex + 1, pages))
                : Optional.empty();
    }

    protected boolean isInStowZone(double mouseX, double mouseY) {
        return Math.hypot(mouseX - centerX(), mouseY - centerY()) > stowThreshold();
    }

    /** 全てしまう操作なら {@link SelectBeltSlotPayload#STOW_INDEX} */
    protected final OptionalInt hoveredSlot() {
        return switch (hoverState.action()) {
            case SELECT -> OptionalInt.of(pageIndex * pageSize + hoverState.index());
            case STOW -> OptionalInt.of(SelectBeltSlotPayload.STOW_INDEX);
            case NO_ACTION -> OptionalInt.empty();
        };
    }

    protected final int centerX() {
        return width / 2;
    }

    protected final int centerY() {
        return height / 2;
    }

    protected final float stowThreshold() {
        double ratio = ClientConfig.Appearance.Screen.ToolbeltRadialMenu.MAX_RADIUS_RATIO.getAsDouble();
        return ratio > 0 ? (float) Math.min(outerStowZoneRadius, Math.min(width, height) * ratio) : outerStowZoneRadius;
    }

    private int totalPages() {
        return readContents().map(ToolbeltContents::totalSize).orElse(0) / pageSize;
    }

    @Override
    public void tick() {
        tickCount++;
    }

    @Override
    public void render(@NonNull GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = this.minecraft;
        if (mc == null || mc.player == null) return;

        OptionalInt foundPageSize = findPageSize(mc.player);
        if (foundPageSize.isEmpty()) {
            onClose();
            return;
        }
        pageSize = foundPageSize.getAsInt();
        updateVisibleSlots();
        if (!isHoverLocked()) updateHover(mc, mouseX, mouseY);

        if (ClientConfig.Appearance.Screen.ToolbeltRadialMenu.ENABLE_BLUR.getAsBoolean()) {
            renderBackground(g, mouseX, mouseY, partialTick);
        } else {
            renderMenuBackground(g);
        }
        if (ClientConfig.Appearance.Screen.ToolbeltRadialMenu.ENABLE_HIGHLIGHT.getAsBoolean()) {
            renderHoverHighlight(g);
        }
        centerText()
                .ifPresent(text -> g.drawString(
                        font, text, centerX() - font.width(text) / 2, centerY() - font.lineHeight / 2, 0xFFFFFF));
        readContents().ifPresent(contents -> renderSlots(g, mc, contents));

        g.pose().pushPose();
        g.pose().translate(0, 0, ABOVE_KEY_LABELS_Z);
        renderForeground(g, mouseX, mouseY);
        g.pose().popPose();
    }

    private void updateHover(Minecraft mc, int mouseX, int mouseY) {
        HoverState previous = hoverState;
        hoverState = hoverAt(mouseX, mouseY);
        if (!hoverState.equals(previous)) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), 2f, 0.1f));
        }
    }

    private HoverState hoverAt(int mouseX, int mouseY) {
        if (isInStowZone(mouseX, mouseY)) return HoverState.stow();

        float dx = mouseX - centerX();
        float dy = mouseY - centerY();
        if (Math.hypot(dx, dy) < innerDeadzoneRadius || visibleSlots.length == 0) return HoverState.noAction();

        double angleDeg = Math.toDegrees(Math.atan2(dx, -dy));
        if (angleDeg < 0) angleDeg += 360;
        int pos = Math.floorMod(Math.round((float) angleDeg / (360.0 / visibleSlots.length)), visibleSlots.length);
        return HoverState.select(visibleSlots[pos]);
    }

    private void renderSlots(GuiGraphics g, Minecraft mc, ToolbeltContents contents) {
        float smoothPartial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        double progress = Math.clamp((tickCount + smoothPartial) / 10.0, 0.0, 1.0);
        double animatedRad = wheelRadius - 5 * (Math.pow(1 - progress, 8));
        renderAtVisibleSlots(g, animatedRad, slot -> renderSlot(g, contents, slot));
        // 長いキー名が隣のスロットに隠れないよう、全スロットの後に描く
        renderAtVisibleSlots(
                g, animatedRad, slot -> keyLabel(slot).ifPresent(label -> renderKeyLabel(g, mc, label, 0, 0)));
    }

    private void renderAtVisibleSlots(GuiGraphics g, double radius, IntConsumer renderer) {
        for (int j = 0; j < visibleSlots.length; j++) {
            double angleRad = Math.toRadians(j * 360.0 / visibleSlots.length);
            double x = centerX() + (radius * Math.sin(angleRad)) - ICON_SIZE / 2.0;
            double y = centerY() - (radius * Math.cos(angleRad)) - ICON_SIZE / 2.0;

            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            renderer.accept(pageIndex * pageSize + visibleSlots[j]);
            g.pose().popPose();
        }
    }

    private void renderSlot(GuiGraphics g, ToolbeltContents contents, int slot) {
        ItemStack initial = contents.getInitial(slot);
        ItemStack current = contents.getCurrent(slot);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if (!current.isEmpty()) {
            blitCentered(g, FRAME_SPRITE, 22);
            if (hoveredSlot().equals(OptionalInt.of(slot))) blitCentered(g, SELECTED_FRAME_SPRITE, 24);
            ItemStack displayStack = MenuOpenerItem.getDisplayStack(current);
            g.renderItem(displayStack, 0, 0);
            g.renderItemDecorations(font, displayStack, 0, 0);
        } else if (!initial.isEmpty()) {
            blitCentered(g, FRAME_SPRITE, 22);
            GhostItemRenderer.render(g, initial, 0, 0, false);
        } else {
            blitCentered(g, EMPTY_SPRITE, 10);
        }
        RenderSystem.disableBlend();
    }

    protected static void blitCentered(GuiGraphics g, ResourceLocation sprite, int size) {
        int offset = -(size - ICON_SIZE) / 2;
        g.blit(sprite, offset, offset, 0, 0, size, size, size, size);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE && pageIndex != 0) {
            turnToPage(0);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY == 0) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        if (isHoverLocked()) return true;

        if (scrollAccumulator != 0 && Math.signum(scrollY) != Math.signum(scrollAccumulator)) {
            scrollAccumulator = 0;
        }
        scrollAccumulator += scrollY;
        int steps = (int) scrollAccumulator;
        if (steps == 0) {
            return true;
        }
        scrollAccumulator -= steps;

        int pages = totalPages();
        if (pages > 1) turnToPage(Math.floorMod(pageIndex + (steps > 0 ? -1 : 1), pages));
        return true;
    }

    private void turnToPage(int page) {
        tickCount = 0;
        pageIndex = page;
        Minecraft.getInstance()
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), 1.5f, 0.1f));
    }

    private void updateVisibleSlots() {
        // ネザライト化の直後など、キャッシュが1ページ分に満たない間は同期を待つ
        ToolbeltContents contents =
                readContents().filter(c -> c.totalSize() >= pageSize).orElse(null);
        if (contents == null) {
            visibleSlots = new int[0];
            return;
        }
        pageIndex = Math.min(pageIndex, contents.totalSize() / pageSize - 1);
        boolean showUnused = showsUnusedSlots();
        int[] buf = new int[pageSize];
        int n = 0;
        for (int i = 0; i < pageSize; i++) {
            int slot = pageIndex * pageSize + i;
            if (showUnused
                    || !contents.getCurrent(slot).isEmpty()
                    || !contents.getInitial(slot).isEmpty()) {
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
        TooltipRenderUtil.renderTooltipBackground(g, -width, 0, width, height, 400);
        g.pose().translate(0f, 0f, 400f);
        g.drawString(mc.font, label, -width, 0, 0xFFFFFFFF);
        g.pose().popPose();
    }

    private void renderHoverHighlight(GuiGraphics g) {
        if (hoverState.action() == HoverState.HoverAction.STOW) {
            float far = (float) Math.hypot(width, height);
            drawAnnularSector(g, stowThreshold(), far, 0f, 360f, STOW_SEGMENTS);
        } else if (hoverState.action() == HoverState.HoverAction.SELECT) {
            int pos = Arrays.binarySearch(visibleSlots, hoverState.index());
            if (pos < 0) return;
            float step = 360f / visibleSlots.length;
            float center = pos * step;
            drawAnnularSector(
                    g,
                    innerDeadzoneRadius,
                    stowThreshold(),
                    center - step / 2,
                    center + step / 2,
                    SECTOR_SEGMENTS * 8 / visibleSlots.length);
        }
    }

    private void drawAnnularSector(GuiGraphics g, float rIn, float rOut, float startDeg, float endDeg, int segments) {
        g.flush();
        Matrix4f matrix = g.pose().last().pose();
        int color = highlightColor();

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
            buf.addVertex(matrix, centerX() + rIn * sin, centerY() - rIn * cos, 0f)
                    .setColor(color);
            buf.addVertex(matrix, centerX() + rOut * sin, centerY() - rOut * cos, 0f)
                    .setColor(color);
        }
        BufferUploader.drawWithShader(buf.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private record HoverState(HoverAction action, int index) {

        static HoverState noAction() {
            return new HoverState(HoverAction.NO_ACTION, -1);
        }

        static HoverState select(int index) {
            return new HoverState(HoverAction.SELECT, index);
        }

        static HoverState stow() {
            return new HoverState(HoverAction.STOW, -1);
        }

        enum HoverAction {
            NO_ACTION,
            SELECT,
            STOW
        }
    }
}
