package com.pereirapvp.pvp.keystrokes.components;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CoreShaders;

import org.joml.Matrix4f;

/** Drawing helpers shared by the HUD components. */
final class HudRenderPrimitives {

    /** Corner radius in GUI pixels. */
    static final float CORNER_RADIUS = 1.0F;

    // The radius is one pixel, so a handful of segments per corner is visually identical to many.
    private static final int CORNER_SEGMENTS = 4;
    private static final int POINTS_PER_CORNER = CORNER_SEGMENTS + 1;
    private static final float[] SIN = new float[4 * POINTS_PER_CORNER];
    private static final float[] COS = new float[4 * POINTS_PER_CORNER];

    static {
        for (int corner = 0; corner < 4; corner++) {
            for (int s = 0; s < POINTS_PER_CORNER; s++) {
                double angle = Math.toRadians(corner * 90.0 + s * 90.0 / CORNER_SEGMENTS);
                SIN[corner * POINTS_PER_CORNER + s] = (float) Math.sin(angle);
                COS[corner * POINTS_PER_CORNER + s] = (float) Math.cos(angle);
            }
        }
    }

    private HudRenderPrimitives() {}

    /** Draws {@code text} at the given position, with or without the vanilla drop shadow. */
    static void text(GuiGraphics context, String text, float x, float y, int color, boolean shadow) {
        context.drawString(Minecraft.getInstance().font, text, (int) x, (int) y, color, shadow);
    }

    /** Filled rectangle with rounded corners (ARGB color). */
    static void roundedRect(PoseStack pose, int color, float x, float y, float width, float height, float radius) {
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShader(CoreShaders.POSITION_COLOR);

        BufferBuilder buffer = Tesselator.getInstance()
                .begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        Matrix4f matrix = pose.last().pose();

        float endX = x + width;
        float endY = y + height;

        addCorner(buffer, matrix, color, 0, endX - radius, endY - radius, radius); // bottom right
        addCorner(buffer, matrix, color, 1, endX - radius, y + radius, radius);    // top right
        addCorner(buffer, matrix, color, 2, x + radius, y + radius, radius);       // top left
        addCorner(buffer, matrix, color, 3, x + radius, endY - radius, radius);    // bottom left

        BufferUploader.drawWithShader(buffer.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void addCorner(BufferBuilder buffer, Matrix4f matrix, int color, int corner,
                                  float centerX, float centerY, float radius) {
        int base = corner * POINTS_PER_CORNER;
        for (int s = 0; s < POINTS_PER_CORNER; s++) {
            buffer.addVertex(matrix, centerX + SIN[base + s] * radius, centerY + COS[base + s] * radius, 0)
                    .setColor(color);
        }
    }
}
