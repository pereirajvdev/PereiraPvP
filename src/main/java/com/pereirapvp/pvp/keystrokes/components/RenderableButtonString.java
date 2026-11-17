package com.pereirapvp.pvp.keystrokes.components;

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
public class RenderableButtonString {
    // The X-coordinate of the button's position
    private final int x;
    // The Y-coordinate of the button's position (modifiable)
    public int y;
    // The button's width in pixels
    private final int width;
    // The button's height in pixels
    private final int height;

    private final boolean backgroundOn; // Nova variável (opcional)

    String typeButton;
    String displayText;
    private KeystrokesConfig config;

    // Cache for storing rainbow colors for each button to optimize rendering
    private static final Map<String, Integer> cachedRainbowColors = new HashMap<>();

    // Tracks the last used time for rainbow mode animations
    private static long lastUsedRainbowMillis = 0;
    // Number of frames skipped during rainbow mode rendering
    private static int rainbowFramesSkipped = 0;

    public static Minecraft client = Minecraft.getInstance();
    
    /**
     * Constructs a RenderableButton with the specified position, dimensions, and associated key binding.
     *
     * @param x      The X-coordinate of the button's top-left corner.
     * @param y      The Y-coordinate of the button's top-left corner.
     * @param width  The width of the button in pixels.
     * @param height The height of the button in pixels.
     * @param str The distance that this button corresponds to.
     */
    public RenderableButtonString(int x, int y, int width, int height, boolean backgroundOn, String str, KeystrokesConfig config) {
        this.x = x; // Set the X-coordinate
        this.y = y; // Set the Y-coordinate
        this.width = width; // Set the width
        this.height = height; // Set the height
        this.backgroundOn = backgroundOn;
        this.displayText = str;
        this.config = config;
    }

    public void render(GuiGraphics context)
    {
        int fillColor = this.backgroundOn ? config.stringBackgroundColor : 0x00000000; // Sempre usa a cor padrão, ignorando o estado pressionado

        // Decide a cor do texto com base na configuração de changeBackground
        int textColor;
        if (config.rainbowMode) {
            maybeClearRainbowCache();
            textColor = getRainbowColor(this.x);
        } else {
            textColor = config.keyColor;
        }

        if (KeystrokesConfigConstants.ROUNDED_BACKGROUND)
        {
            context.fill(RenderType.guiOverlay(), x, y, x + width, y + height, fillColor);
        }
        else
        {
            context.fill(RenderType.guiOverlay(), x, y, x + width, y + height, fillColor);
        }

        int letterWidth = client.font.width(displayText);
        float lineX = width / 2F + x - letterWidth / 2F;
        float lineY = height / 2F + y - client.font.lineHeight / 2F;

        renderText(context, displayText, lineX, lineY, textColor);
    }

    public void renderText(GuiGraphics context, String text, float lineX, float lineY, int textColor)
    {
        if (config.keyShadow)
        {
            context.drawString(client.font, Component.nullToEmpty(text), (int) lineX, (int) lineY, textColor);
            return;
        }
        context.drawString(client.font, text, (int) lineX, (int) lineY, textColor, false);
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
            lastUsedRainbowMillis += 1000 / Math.max(client.getFps(), 60);
            rainbowFramesSkipped = 0;
        }
        rainbowFramesSkipped++;
    }

}