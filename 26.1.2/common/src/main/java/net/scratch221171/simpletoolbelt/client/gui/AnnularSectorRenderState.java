package net.scratch221171.simpletoolbelt.client.gui;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

record AnnularSectorRenderState(
        Matrix3x2fc pose,
        float centerX,
        float centerY,
        float innerRadius,
        float outerRadius,
        float startDegrees,
        float endDegrees,
        int segments,
        int color)
        implements GuiElementRenderState {

    AnnularSectorRenderState {
        pose = new Matrix3x2f(pose);
    }

    @Override
    public void buildVertices(@NonNull VertexConsumer consumer) {
        for (int segment = 0; segment < segments; segment++) {
            addVertex(consumer, segment, innerRadius);
            addVertex(consumer, segment + 1, innerRadius);
            addVertex(consumer, segment + 1, outerRadius);
            addVertex(consumer, segment, outerRadius);
        }
    }

    private void addVertex(VertexConsumer consumer, int segment, float radius) {
        double angle = Math.toRadians(startDegrees + (endDegrees - startDegrees) * segment / segments);
        float x = centerX + radius * (float) Math.sin(angle);
        float y = centerY - radius * (float) Math.cos(angle);
        consumer.addVertexWith2DPose(pose, x, y).setColor(color);
    }

    @Override
    public @NonNull RenderPipeline pipeline() {
        return RenderPipelines.GUI;
    }

    @Override
    public @NonNull TextureSetup textureSetup() {
        return TextureSetup.noTexture();
    }

    @Override
    public @Nullable ScreenRectangle scissorArea() {
        return null;
    }

    @Override
    public @NonNull ScreenRectangle bounds() {
        int diameter = Mth.ceil(outerRadius * 2);
        return new ScreenRectangle(
                        Mth.floor(centerX - outerRadius), Mth.floor(centerY - outerRadius), diameter, diameter)
                .transformMaxBounds(pose);
    }
}
