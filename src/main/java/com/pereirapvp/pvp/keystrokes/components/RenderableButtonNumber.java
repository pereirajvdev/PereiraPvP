package com.pereirapvp.pvp.keystrokes.components;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.*;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;


/**
 * Represents a renderable button within the overlay, capable of displaying text,
 * reacting to key presses, and supporting various visual styles (e.g., rounded corners, rainbow effects).
 */
public class RenderableButtonNumber {
    // Radius of the rounded corners for rendering the button
    private static final int ROUNDED_CORNER_RADIUS = 1;
    // Number of samples used for rounding the button corners
    private static final int ROUNDED_CORNER_SAMPLES = 40;

    // The X-coordinate of the button's position
    private final int x;
    // The Y-coordinate of the button's position (modifiable)
    public int y;
    // The button's width in pixels
    private final int width;
    // The button's height in pixels
    private final int height;

    private final boolean backgroundOn; // Nova variável (opcional)

    private final double distance;

    String typeButton;

    String displayText;
    private KeystrokesConfig config;

    // Cache for storing rainbow colors for each button to optimize rendering
    private static final Map<String, Integer> cachedRainbowColors = new HashMap<>();

    // Tracks the last used time for rainbow mode animations
    private static long lastUsedRainbowMillis = 0;
    // Number of frames skipped during rainbow mode rendering
    private static int rainbowFramesSkipped = 0;

    // Pre-calculated cache for rendering rounded corners
    private static final float[][] cornerCache = new float[4][3];

    /**
     * Constructs a RenderableButton with the specified position, dimensions, and associated key binding.
     *
     * @param x      The X-coordinate of the button's top-left corner.
     * @param y      The Y-coordinate of the button's top-left corner.
     * @param width  The width of the button in pixels.
     * @param height The height of the button in pixels.
     * @param distance The distance that this button corresponds to.
     */
    public RenderableButtonNumber(int x, int y, int width, int height, boolean backgroundOn, double distance, String typeButton, KeystrokesConfig config) {
        this.x = x; // Set the X-coordinate
        this.y = y; // Set the Y-coordinate
        this.width = width; // Set the width
        this.height = height; // Set the height
        this.backgroundOn = backgroundOn;
        this.distance = distance; // Assign the key binding
        this.typeButton = typeButton;
        double distanceToText = distance-.3 < 0 ? 0 : distance - .3;
        this.displayText = String.format("%.2f m", distanceToText);
        this.config = config;
    }

    public void render(GuiGraphics context)
    {
        int fillColor = this.backgroundOn ? config.backgroundColor : 0x00000000; // Sempre usa a cor padrão, ignorando o estado pressionado

        // Decide a cor do texto com base na configuração de changeBackground
        int textColor;
        if (config.rainbowMode) {
            maybeClearRainbowCache();
            textColor = getRainbowColor(this.x);
        } else if (distance < KeystrokesConfigConstants.DISTANCE_TO_ATTACK && "distance".equals(typeButton)) {
            textColor = config.keyColorDistanceClose;
        } else {
            textColor = config.keyColorDistanceFar;
        }

        if (KeystrokesConfigConstants.ROUNDED_BACKGROUND)
        {
            renderRoundedRectangle(context.pose(), fillColor, x, y, width, height, ROUNDED_CORNER_RADIUS, ROUNDED_CORNER_SAMPLES);
        }
        else
        {
            context.fill(RenderType.guiOverlay(), x, y, x + width, y + height, fillColor);
        }

        Minecraft client = Minecraft.getInstance();

        int letterWidth = client.font.width(displayText);
        float lineX = width / 2F + x - letterWidth / 2F;
        float lineY = height / 2F + y - client.font.lineHeight / 2F;

        renderText(context, displayText, lineX, lineY, textColor);
    }



    private void renderText(GuiGraphics context, String text, float lineX, float lineY, int textColor)
    {
        if (config.keyShadow)
        {
            context.drawString(Minecraft.getInstance().font, Component.nullToEmpty(text), (int) lineX, (int) lineY, textColor);
            return;
        }
        context.drawString(Minecraft.getInstance().font, text, (int) lineX, (int) lineY, textColor, false);
    }

    public int getRainbowColor(double offset)
    {
        if (cachedRainbowColors.containsKey(this.displayText))
        {
            return cachedRainbowColors.get(this.displayText);
        }

        float hue = (float) (lastUsedRainbowMillis % 1000L / 1000.0) + (float) (this.width + offset / this.width * (KeystrokesConfigConstants.RAINBOW_OFFSET / 10.0));
        int newColor = Color.HSBtoRGB(hue, 1.0f, 1.0f);
        cachedRainbowColors.put(this.displayText, newColor);
        return newColor;
    }

    public void maybeClearRainbowCache()
    {
        //ToDo: this 7 should be dynamic, based on amount of keys displayed
        int framesToSkip = (5 + 1 - KeystrokesConfigConstants.RAINBOW_SPEED) * 7;
        if (framesToSkip <= rainbowFramesSkipped)
        {
            cachedRainbowColors.clear();
            lastUsedRainbowMillis += 1000 / Math.max(Minecraft.getInstance().getFps(), 60);
            rainbowFramesSkipped = 0;
        }
        rainbowFramesSkipped++;
    }

    private static void renderRoundedRectangle(PoseStack stack, int color, float x, float y, float width, float height, float radius, float samples)
    {
        renderRoundedRectangle(stack, x, y, width, height, radius, radius, radius, radius, color, samples);
    }

    private static void renderRoundedRectangle(PoseStack matrices, float x, float y, float width, float height, float radiusTL, float radiusTR, float radiusBL, float radiusBR, int color, float samples)
    {
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShader(CoreShaders.POSITION_COLOR);

        BufferBuilder bufferBuilder = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);

        float endX = x + width;
        float endY = y + height;

        fillCornerCache(radiusBR, endX - radiusBR, endY - radiusBR, 0);
        fillCornerCache(radiusTR, endX - radiusTR, y + radiusTR, 1);
        fillCornerCache(radiusTL, x + radiusTL, y + radiusTL, 2);
        fillCornerCache(radiusBL, x + radiusBL, endY - radiusBL, 3);

        for (int i = 0; i < 4; i++)
        {
            float[] current = cornerCache[i];
            float radius = current[0];
            for (float angle = i * 90; angle <= (i + 1) * 90; angle += 90 / samples)
            {
                float radianAngle = (float) Math.toRadians(angle);
                float sin = (float) (Math.sin(radianAngle) * radius);
                float cos = (float) (Math.cos(radianAngle) * radius);

                bufferBuilder.addVertex(matrices.last().pose(), current[1] + sin, current[2] + cos, 0).setColor(color);
            }
        }

        BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void fillCornerCache(float a, float b, float c, int i)
    {
        cornerCache[i][0] = a;
        cornerCache[i][1] = b;
        cornerCache[i][2] = c;
    }
}