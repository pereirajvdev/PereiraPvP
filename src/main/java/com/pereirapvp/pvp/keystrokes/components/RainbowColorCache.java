package com.pereirapvp.pvp.keystrokes.components;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;

import net.minecraft.client.Minecraft;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Animated rainbow text colors. Each HUD component type owns one instance, which keeps its own animation
 * clock; colors are cached per text and recomputed every few frames.
 */
final class RainbowColorCache {

    private final Map<String, Integer> colors = new HashMap<>();
    private long clock = 0;
    private int framesSkipped = 0;

    /** Call once per rendered component; advances the animation every few calls. */
    void advance() {
        // ToDo (kept from the original): the 7 should depend on how many components are drawn.
        int framesToSkip = (5 + 1 - KeystrokesConfigConstants.RAINBOW_SPEED) * 7;
        if (framesToSkip <= framesSkipped) {
            colors.clear();
            clock += 1000 / Math.max(Minecraft.getInstance().getFps(), 60);
            framesSkipped = 0;
        }
        framesSkipped++;
    }

    int color(String text, int width, double offset) {
        Integer cached = colors.get(text);
        if (cached != null) {
            return cached;
        }
        float hue = (float) (clock % 1000L / 1000.0)
                + (float) (width + offset / width * (KeystrokesConfigConstants.RAINBOW_OFFSET / 10.0));
        int color = Color.HSBtoRGB(hue, 1.0f, 1.0f);
        colors.put(text, color);
        return color;
    }
}
