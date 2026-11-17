package com.pereirapvp.pvp.keystrokes;

import com.pereirapvp.pvp.keystrokes.config.*;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.Window;

public class KeystrokesPositionDefault {

    /* =====================================================
     * Reset position mode (EXCLUSIVE)
     * ===================================================== */
    public enum ResetPositionMode {
        LEFT,
        CENTER
    }

    public static ResetPositionMode resetPositionMode = ResetPositionMode.LEFT;

    public static KeystrokesConfigConstants configConstants;
    /* =====================================================
     * Button positions and sizes
     * ===================================================== */

    // === PREDEFINIDOS (LEFT) ===
    private static final int DEFAULT_ATK_X = 10;
    private static final int DEFAULT_ATK_Y = 120;

    private static final int DEFAULT_DISTANCE_X = 10;
    private static final int DEFAULT_DISTANCE_Y = 160;

    private static final int DEFAULT_REACH_X = 10;
    private static final int DEFAULT_REACH_Y = 200;

    // === POSIÇÕES ATUAIS ===
    public static int atkButtonX = DEFAULT_ATK_X;
    public static int atkButtonY = DEFAULT_ATK_Y;
    public static int atkButtonWidth = KeystrokesConfigConstants.ATKBUTTON_ROW_WIDTH;
    public static int atkButtonHeight = KeystrokesConfigConstants.ATKBUTTON_ROW_HEIGHT_NORMAL;

    public static int distanceButtonX = DEFAULT_DISTANCE_X;
    public static int distanceButtonY = DEFAULT_DISTANCE_Y;
    public static int distanceButtonWidth = KeystrokesConfigConstants.DISTANCEBUTTON_ROW_WIDTH;
    public static int distanceButtonHeight = KeystrokesConfigConstants.DISTANCEBUTTON_ROW_HEIGHT_NORMAL;

    public static int reachButtonX = DEFAULT_REACH_X;
    public static int reachButtonY = DEFAULT_REACH_Y;
    public static int reachButtonWidth = KeystrokesConfigConstants.REACHBUTTON_ROW_WIDTH;
    public static int reachButtonHeight = KeystrokesConfigConstants.REACHBUTTON_ROW_HEIGHT_NORMAL;

    public static int coordButtonX;
    public static int coordButtonY;
    public static int coordButtonWidth = KeystrokesConfigConstants.COORDBUTTON_ROW_WIDTH;
    public static int coordButtonHeight = KeystrokesConfigConstants.COORDBUTTON_ROW_HEIGHT_NORMAL;

    public static int cardinalButtonX;
    public static int cardinalButtonY;
    public static int cardinalButtonWidth = KeystrokesConfigConstants.CARDINALBUTTON_ROW_WIDTH;
    public static int cardinalButtonHeight = KeystrokesConfigConstants.CARDINALBUTTON_ROW_HEIGHT_NORMAL;

    /* =====================================================
     * Position logic
     * ===================================================== */

    /** Top center (cardinal + coord) */
    private static void updateTopCenter() {
        Minecraft client = Minecraft.getInstance();
        if (client == null) return;

        Window window = client.getWindow();
        int windowWidth = window.getGuiScaledWidth();

        int topMargin = 5;
        int spacing = 2;

        cardinalButtonX = (windowWidth - cardinalButtonWidth) / 2;
        cardinalButtonY = topMargin;

        coordButtonX = (windowWidth - coordButtonWidth) / 2;
        coordButtonY = cardinalButtonY + cardinalButtonHeight + spacing;
    }

    /** LEFT = valores predefinidos */
    private static void applyLeftDefaults() {
        atkButtonX = DEFAULT_ATK_X;
        atkButtonY = DEFAULT_ATK_Y;

        distanceButtonX = DEFAULT_DISTANCE_X;
        distanceButtonY = DEFAULT_DISTANCE_Y;

        reachButtonX = DEFAULT_REACH_X;
        reachButtonY = DEFAULT_REACH_Y;

        updateTopCenter();
    }

    /** CENTER = recalcula atk/distance/reach */
    private static void applyCenterLayout() {
        Minecraft client = Minecraft.getInstance();
        if (client == null) return;

        Window window = client.getWindow();
        int windowWidth = window.getGuiScaledWidth();
        int windowHeight = window.getGuiScaledHeight();

        int spacing = 30;

        int totalHeight =
                atkButtonHeight +
                spacing +
                distanceButtonHeight +
                spacing +
                reachButtonHeight;

        int startY = (windowHeight - totalHeight) / 2;

        atkButtonX = (windowWidth - atkButtonWidth) / 2;
        atkButtonY = startY;

        distanceButtonX = (windowWidth - distanceButtonWidth) / 2;
        distanceButtonY = atkButtonY + atkButtonHeight + spacing;

        reachButtonX = (windowWidth - reachButtonWidth) / 2;
        reachButtonY = distanceButtonY + distanceButtonHeight + spacing;

        updateTopCenter();
    }

    /* =====================================================
     * Apply & Save
     * ===================================================== */

    public static void setResetPositionMode(ResetPositionMode mode) {
        if (resetPositionMode == mode) return;

        resetPositionMode = mode;

        if (mode == ResetPositionMode.LEFT) {
            applyLeftDefaults();
        } else {
            applyCenterLayout();
        }

        saveDefault();
    }

    public static void saveDefault() {
        KeystrokesConfig config = KeystrokesConfig.loadConfig();

        config.atkButtonX = atkButtonX;
        config.atkButtonY = atkButtonY;

        config.distanceButtonX = distanceButtonX;
        config.distanceButtonY = distanceButtonY;

        config.reachButtonX = reachButtonX;
        config.reachButtonY = reachButtonY;

        config.coordButtonX = coordButtonX;
        config.coordButtonY = coordButtonY;

        config.cardinalButtonX = cardinalButtonX;
        config.cardinalButtonY = cardinalButtonY;

        config.saveConfig();
    }

    /* =====================================================
     * Shortcuts
     * ===================================================== */

    public static void resetLEFTPosition() {
        setResetPositionMode(ResetPositionMode.LEFT);
    }

    public static void resetCenterPosition() {
        setResetPositionMode(ResetPositionMode.CENTER);
    }
}