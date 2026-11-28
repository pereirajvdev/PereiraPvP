package com.pereirapvp.pvp.keystrokes.components;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;

/** A HUD box showing a distance in meters (nearest player or last attack reach). */
public class RenderableButtonNumber {

    private static final RainbowColorCache RAINBOW = new RainbowColorCache();

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    private final boolean backgroundOn;
    private final double distance;
    private final boolean highlightWhenClose;
    private final String displayText;
    private final KeystrokesConfig config;

    /**
     * @param distance           raw distance in blocks, used for the "close" highlight
     * @param displayText        text to draw, normally {@link #formatMeters(double)} of the distance
     * @param highlightWhenClose use the "close" text color when within attack distance
     */
    public RenderableButtonNumber(int x, int y, int width, int height, boolean backgroundOn, double distance,
                                  String displayText, boolean highlightWhenClose, KeystrokesConfig config) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.backgroundOn = backgroundOn;
        this.distance = distance;
        this.displayText = displayText;
        this.highlightWhenClose = highlightWhenClose;
        this.config = config;
    }

    /** Formats a raw distance; the 0.3 block offset compensates for the hitbox, as before. */
    public static String formatMeters(double rawDistance) {
        double shown = rawDistance - .3 < 0 ? 0 : rawDistance - .3;
        return String.format("%.2f m", shown);
    }

    public void render(GuiGraphics context) {
        int fillColor = backgroundOn ? config.backgroundColor : 0x00000000;

        int textColor;
        if (config.rainbowMode) {
            RAINBOW.advance();
            textColor = RAINBOW.color(displayText, width, x);
        } else if (highlightWhenClose && distance < KeystrokesConfigConstants.DISTANCE_TO_ATTACK) {
            textColor = config.keyColorDistanceClose;
        } else {
            textColor = config.keyColorDistanceFar;
        }

        if (KeystrokesConfigConstants.ROUNDED_BACKGROUND) {
            HudRenderPrimitives.roundedRect(context.pose(), fillColor, x, y, width, height, HudRenderPrimitives.CORNER_RADIUS);
        } else {
            context.fill(RenderType.guiOverlay(), x, y, x + width, y + height, fillColor);
        }

        Minecraft client = Minecraft.getInstance();
        float lineX = width / 2F + x - client.font.width(displayText) / 2F;
        float lineY = height / 2F + y - client.font.lineHeight / 2F;
        HudRenderPrimitives.text(context, displayText, lineX, lineY, textColor, config.keyShadow);
    }
}
