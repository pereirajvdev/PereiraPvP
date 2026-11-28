package com.pereirapvp.pvp.hitbox;

import net.minecraft.client.Minecraft;

/** Hitbox display toggle, driven by the config screen. */
public final class Hitbox {

    public static boolean showHitbox = false;

    /** The value last pushed to the renderer, so vanilla's F3+B is not overridden every tick. */
    private static boolean applied = false;

    private Hitbox() {}

    /** Pushes the toggle to the entity renderer, but only when it changed. */
    public static void tick(Minecraft client) {
        if (showHitbox != applied) {
            client.getEntityRenderDispatcher().setRenderHitBoxes(showHitbox);
            applied = showHitbox;
        }
    }
}
