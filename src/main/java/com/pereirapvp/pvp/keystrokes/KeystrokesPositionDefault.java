package com.pereirapvp.pvp.keystrokes;

import com.mojang.blaze3d.platform.Window;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;

import net.minecraft.client.Minecraft;

/** Preset layouts for the independent HUD elements (the "Reset Position" buttons in the config screen). */
public final class KeystrokesPositionDefault {

    public enum ResetPositionMode {
        LEFT,
        CENTER
    }

    /** The preset currently in effect, or {@code null} when positions were set by hand. */
    public static ResetPositionMode resetPositionMode = null;

    private static final int DEFAULT_ATK_X = 10;
    private static final int DEFAULT_ATK_Y = 120;
    private static final int DEFAULT_DISTANCE_X = 10;
    private static final int DEFAULT_DISTANCE_Y = 160;
    private static final int DEFAULT_REACH_X = 10;
    private static final int DEFAULT_REACH_Y = 200;

    private KeystrokesPositionDefault() {}

    public static void setResetPositionMode(ResetPositionMode mode) {
        KeystrokesConfig config = KeystrokesConfig.get();

        switch (mode) {
            case LEFT -> applyLeftDefaults(config);
            case CENTER -> applyCenterLayout(config);
        }
        resetPositionMode = mode;
        config.save();
    }

    /** Called after the user drags elements around, so the presets can be applied again. */
    public static void markCustomPosition() {
        resetPositionMode = null;
    }

    private static void applyLeftDefaults(KeystrokesConfig config) {
        config.atkButtonX = DEFAULT_ATK_X;
        config.atkButtonY = DEFAULT_ATK_Y;
        config.distanceButtonX = DEFAULT_DISTANCE_X;
        config.distanceButtonY = DEFAULT_DISTANCE_Y;
        config.reachButtonX = DEFAULT_REACH_X;
        config.reachButtonY = DEFAULT_REACH_Y;

        placeTopCenter(config);
    }

    private static void applyCenterLayout(KeystrokesConfig config) {
        Window window = Minecraft.getInstance().getWindow();
        int windowWidth = window.getGuiScaledWidth();
        int windowHeight = window.getGuiScaledHeight();

        int atkH = KeystrokesConfigConstants.ATKBUTTON_ROW_HEIGHT_NORMAL;
        int distanceH = KeystrokesConfigConstants.DISTANCEBUTTON_ROW_HEIGHT_NORMAL;
        int reachH = KeystrokesConfigConstants.REACHBUTTON_ROW_HEIGHT_NORMAL;
        int spacing = 30;

        int startY = (windowHeight - (atkH + spacing + distanceH + spacing + reachH)) / 2;

        config.atkButtonX = (windowWidth - KeystrokesConfigConstants.ATKBUTTON_ROW_WIDTH) / 2;
        config.atkButtonY = startY;

        config.distanceButtonX = (windowWidth - KeystrokesConfigConstants.DISTANCEBUTTON_ROW_WIDTH) / 2;
        config.distanceButtonY = config.atkButtonY + atkH + spacing;

        config.reachButtonX = (windowWidth - KeystrokesConfigConstants.REACHBUTTON_ROW_WIDTH) / 2;
        config.reachButtonY = config.distanceButtonY + distanceH + spacing;

        placeTopCenter(config);
    }

    /** Cardinal direction and coordinates stacked at the top center of the screen. */
    private static void placeTopCenter(KeystrokesConfig config) {
        int windowWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        int topMargin = 5;
        int spacing = 2;

        config.cardinalButtonX = (windowWidth - KeystrokesConfigConstants.CARDINALBUTTON_ROW_WIDTH) / 2;
        config.cardinalButtonY = topMargin;

        config.coordButtonX = (windowWidth - KeystrokesConfigConstants.COORDBUTTON_ROW_WIDTH) / 2;
        config.coordButtonY = config.cardinalButtonY + KeystrokesConfigConstants.CARDINALBUTTON_ROW_HEIGHT_NORMAL + spacing;
    }
}
