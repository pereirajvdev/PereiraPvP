package com.pereirapvp.pvp.sprint;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Automatic sprint while the forward key is held. */
public final class Sprint {

    /** Vanilla refuses to start a sprint at or below this food level. */
    private static final int MIN_FOOD_TO_SPRINT = 6;

    private Sprint() {}

    public static void handleAutoToggleSprint(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.screen != null || !KeystrokesConfig.get().sprintEnabled) {
            return;
        }
        // Stopping is left to vanilla, which clears the sprint when the forward key is released.
        if (client.options.keyUp.isDown() && !player.isSprinting() && canSprint(player)) {
            player.setSprinting(true);
        }
    }

    private static boolean canSprint(LocalPlayer player) {
        return !player.isUsingItem()
                && !player.isPassenger()
                && (player.getFoodData().getFoodLevel() > MIN_FOOD_TO_SPRINT || player.getAbilities().mayfly);
    }
}
