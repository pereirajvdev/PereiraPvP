package com.pereirapvp.pvp.keystrokes.components;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.pereirapvp.pvp.cps.ClickMod;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.*;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;


/**
 * Represents a renderable button within the overlay, capable of displaying text,
 * reacting to key presses, and supporting various visual styles (e.g., rounded corners, rainbow effects).
 */
public class RenderableButton {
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

    private final boolean changeBackground; // Nova variável (opcional)
    private final boolean backgroundOn;

    // Associated key binding that triggers the button
    private final KeyMapping key;
    // Text to display on the button, resolved based on the key binding
    private final String displayText;
    public static KeystrokesConfig config;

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
     * @param key    The key binding that this button corresponds to.
     */
    public RenderableButton(int x, int y, int width, int height, boolean changeBackground, KeyMapping key, boolean backgroundOn, KeystrokesConfig config) {
        this.x = x; // Set the X-coordinate
        this.y = y; // Set the Y-coordinate
        this.width = width; // Set the width
        this.height = height; // Set the height
        this.changeBackground = changeBackground;
        this.key = key; // Assign the key binding
        this.backgroundOn = backgroundOn;
        this.displayText = getDisplayText(key); // Determine the display text based on the key
        RenderableButton.config = config;
    }

    public void render(GuiGraphics context)
    {
        Minecraft client = Minecraft.getInstance();

        boolean isPressed = key.isDown();
    int fillColor;

    // PRIORIDADE MÁXIMA: W + player correndo
    if (isRunningW()) {
        fillColor = config.sprintBackgroundColor;

    } else if (changeBackground && backgroundOn) {
        fillColor = isPressed
                ? KeystrokesConfigConstants.PRESSED_BACKGROUND_COLOR
                : config.backgroundColor;

    } else if (!backgroundOn) {
        fillColor = 0x00000000;

    } else {
        fillColor = config.backgroundColor;
    }


        // Decide a cor do texto com base na configuração de changeBackground
        int textColor;
        if (config.rainbowMode) {
            maybeClearRainbowCache();
            textColor = getRainbowColor(this.x);
        } else if (changeBackground && isPressed) {
            textColor = KeystrokesConfigConstants.PRESSED_KEY_COLOR; // Cor do texto pressionado
        } else {
            textColor = config.keyColor; // Sempre usa a cor padrão do texto
        }


        if (KeystrokesConfigConstants.ROUNDED_BACKGROUND)
        {
            renderRoundedRectangle(context.pose(), fillColor, x, y, width, height, ROUNDED_CORNER_RADIUS, ROUNDED_CORNER_SAMPLES);
        }
        else
        {
            context.fill(RenderType.guiOverlay(), x, y, x + width, y + height, fillColor);
        }

        if (displayText.equals("{jumpKey}"))
        {
            renderJump(context, this, textColor);
            return;
        }
        
        if (displayText.contains("\n"))
        {
            String[] splitText = displayText.split("\n", 2);
            String firstLine = splitText[0];
            String secondLine = splitText[1];
            float firstLineX = width / 2F + x - client.font.width(firstLine) / 2F;
            float secondLineX = width / 2F + x - client.font.width(secondLine) / 2F;
            float lineY = height / 2F + y - client.font.lineHeight * 2 / 2F;

            renderText(context, firstLine, firstLineX, lineY, textColor);
            renderText(context, secondLine, secondLineX, lineY + client.font.lineHeight, textColor);
            return;
        }

        int letterWidth = client.font.width(displayText);
        float lineX = width / 2F + x - letterWidth / 2F;
        float lineY = height / 2F + y - client.font.lineHeight / 2F;

        renderText(context, displayText, lineX, lineY, textColor);
    }

    private static void renderJump(GuiGraphics context, RenderableButton button, int textColor)
    {
        int letterWidth = (int) (button.width * 0.6);
        float lineX = button.width / 2F + button.x;
        float lineY = button.height / 2F + button.y;
        context.fill(Math.round(lineX - letterWidth / 2F), (int) lineY - 1, Math.round(lineX + letterWidth / 2F), (int) lineY, textColor);
    }

    private static void renderText(GuiGraphics context, String text, float lineX, float lineY, int textColor)
    {
        if (config.keyShadow)
        {
            context.drawString(Minecraft.getInstance().font, Component.nullToEmpty(text), (int) lineX, (int) lineY, textColor);
            return;
        }
        context.drawString(Minecraft.getInstance().font, text, (int) lineX, (int) lineY, textColor, false);
    }

    private static String getDisplayText(KeyMapping key)
    {
        if (key.equals(Minecraft.getInstance().options.keyAttack))
        {
            return getDisplayTextForUseOrAttackKey(key, ClickMod.getLeftCps(), "text.keystrokes.lmb");
        }
        else if (key.equals(Minecraft.getInstance().options.keyUse))
        {
            return getDisplayTextForUseOrAttackKey(key, ClickMod.getRightCps(), "text.keystrokes.rmb");
        }
        else if (key.equals(Minecraft.getInstance().options.keyJump))
        {
            return "{jumpKey}";
        }
        else
        {
            String text = key.getTranslatedKeyMessage().getString().toUpperCase();

            // Checa o comprimento do texto e limita a 3 caracteres, se necessário
            return text.length() > 3 ? text.substring(0, 3) : text;
        }
    }

    private static String getDisplayTextForUseOrAttackKey(KeyMapping key, int clicks, String label) {
        if (!shouldRenderCps(clicks)) {
            // Se não houver necessidade de renderizar os CPS, retorna uma string vazia
            return "";
        } else {
            // Exibe apenas os CPS sem informações adicionais
            return String.valueOf(clicks)+" cps";
        }
    }

    private static boolean shouldRenderCps(int clicks)
    {
        return config.cpsType == KeystrokesConfig.CpsType.ALWAYS || (config.cpsType == KeystrokesConfig.CpsType.ON_CLICK && clicks != 0);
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

    private boolean isRunningW() {
        Minecraft client = Minecraft.getInstance();

        if (client.player == null) return false;

        // Apenas a tecla W
        if (!key.equals(client.options.keyUp)) return false;

        // Estado REAL do player
        return client.player.isSprinting();
    }

}