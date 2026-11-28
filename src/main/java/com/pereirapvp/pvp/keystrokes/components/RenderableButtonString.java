package com.pereirapvp.pvp.keystrokes.components;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;

/** A HUD box showing plain text (coordinates, cardinal direction, FPS). Its background is never rounded. */
public class RenderableButtonString {

    private static final RainbowColorCache RAINBOW = new RainbowColorCache();

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    private final boolean backgroundOn;
    private final String displayText;
    private final KeystrokesConfig config;

    public RenderableButtonString(int x, int y, int width, int height, boolean backgroundOn, String text,
                                  KeystrokesConfig config) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.backgroundOn = backgroundOn;
        this.displayText = text;
        this.config = config;
    }

    public void render(GuiGraphics context) {
        int fillColor = backgroundOn ? config.stringBackgroundColor : 0x00000000;

        int textColor;
        if (config.rainbowMode) {
            RAINBOW.advance();
            textColor = RAINBOW.color(displayText, width, x);
        } else {
            textColor = config.keyColor;
        }

        context.fill(RenderType.guiOverlay(), x, y, x + width, y + height, fillColor);

        Minecraft client = Minecraft.getInstance();
        float lineX = width / 2F + x - client.font.width(displayText) / 2F;
        float lineY = height / 2F + y - client.font.lineHeight / 2F;
        HudRenderPrimitives.text(context, displayText, lineX, lineY, textColor, config.keyShadow);
    }
}
