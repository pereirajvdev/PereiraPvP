package com.pereirapvp.pvp.cps;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;

/** Click limiting and CPS counting for the left and right mouse buttons. */
public final class ClickRateController {

    private static final ClickLimiter LEFT = new ClickLimiter();
    private static final ClickLimiter RIGHT = new ClickLimiter();

    private ClickRateController() {}

    /** Called when the game is about to start an attack. Returns false if the click must be dropped. */
    public static boolean allowLeftClick() {
        return allow(LEFT);
    }

    /** Called when the game is about to use an item. Returns false if the click must be dropped. */
    public static boolean allowRightClick() {
        return allow(RIGHT);
    }

    private static boolean allow(ClickLimiter limiter) {
        KeystrokesConfig config = KeystrokesConfig.get();
        if (!config.limitCPSEnabled) {
            limiter.registerClick(0);
            return true;
        }
        if (!limiter.canClick()) {
            return false;
        }
        limiter.registerClick(config.maxCPS);
        return true;
    }

    public static int getLeftCps() {
        return LEFT.clicksPerSecond();
    }

    public static int getRightCps() {
        return RIGHT.clicksPerSecond();
    }

    public static void reset() {
        LEFT.reset();
        RIGHT.reset();
    }
}
