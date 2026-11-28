package com.pereirapvp.pvp.keystrokes.components;

import com.pereirapvp.pvp.cps.ClickRateController;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;

/** A key box in the HUD: shows the key name (or CPS for the mouse buttons) and reacts to key presses. */
public class RenderableButton {

    private static final String JUMP_MARKER = "{jumpKey}";
    private static final RainbowColorCache RAINBOW = new RainbowColorCache();

    private final int x;
    /** Mutable because {@link KeystrokeHudRow} lays its buttons out after creating them. */
    public int y;
    private final int width;
    private final int height;

    private final boolean changeBackground;
    private final boolean backgroundOn;

    private final KeyMapping key;
    private final String displayText;
    private final KeystrokesConfig config;

    public RenderableButton(int x, int y, int width, int height, boolean changeBackground, KeyMapping key,
                            boolean backgroundOn, KeystrokesConfig config) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.changeBackground = changeBackground;
        this.key = key;
        this.backgroundOn = backgroundOn;
        this.config = config;
        this.displayText = resolveDisplayText();
    }

    public void render(GuiGraphics context) {
        Minecraft client = Minecraft.getInstance();
        boolean pressed = key.isDown();

        int fillColor;
        if (isRunningW(client)) {
            fillColor = config.sprintBackgroundColor;
        } else if (!backgroundOn) {
            fillColor = 0x00000000;
        } else if (changeBackground && pressed) {
            fillColor = KeystrokesConfigConstants.PRESSED_BACKGROUND_COLOR;
        } else {
            fillColor = config.backgroundColor;
        }

        int textColor;
        if (config.rainbowMode) {
            RAINBOW.advance();
            textColor = RAINBOW.color(displayText, width, x);
        } else if (changeBackground && pressed) {
            textColor = KeystrokesConfigConstants.PRESSED_KEY_COLOR;
        } else {
            textColor = config.keyColor;
        }

        if (KeystrokesConfigConstants.ROUNDED_BACKGROUND) {
            HudRenderPrimitives.roundedRect(context.pose(), fillColor, x, y, width, height, HudRenderPrimitives.CORNER_RADIUS);
        } else {
            context.fill(RenderType.guiOverlay(), x, y, x + width, y + height, fillColor);
        }

        if (JUMP_MARKER.equals(displayText)) {
            renderJump(context, textColor);
            return;
        }

        float lineX = width / 2F + x - client.font.width(displayText) / 2F;
        float lineY = height / 2F + y - client.font.lineHeight / 2F;
        HudRenderPrimitives.text(context, displayText, lineX, lineY, textColor, config.keyShadow);
    }

    /** The space bar is drawn as a horizontal bar instead of text. */
    private void renderJump(GuiGraphics context, int textColor) {
        int barWidth = (int) (width * 0.6);
        float centerX = width / 2F + x;
        float centerY = height / 2F + y;
        context.fill(Math.round(centerX - barWidth / 2F), (int) centerY - 1,
                Math.round(centerX + barWidth / 2F), (int) centerY, textColor);
    }

    private String resolveDisplayText() {
        Minecraft client = Minecraft.getInstance();
        if (key.equals(client.options.keyAttack)) {
            return cpsText(ClickRateController.getLeftCps());
        }
        if (key.equals(client.options.keyUse)) {
            return cpsText(ClickRateController.getRightCps());
        }
        if (key.equals(client.options.keyJump)) {
            return JUMP_MARKER;
        }
        String text = key.getTranslatedKeyMessage().getString().toUpperCase();
        return text.length() > 3 ? text.substring(0, 3) : text;
    }

    private String cpsText(int clicks) {
        boolean show = config.cpsType == KeystrokesConfig.CpsType.ALWAYS
                || (config.cpsType == KeystrokesConfig.CpsType.ON_CLICK && clicks != 0);
        return show ? clicks + " cps" : "";
    }

    /** True for the forward key while the player is really sprinting; it is then drawn with the sprint color. */
    private boolean isRunningW(Minecraft client) {
        return client.player != null
                && key.equals(client.options.keyUp)
                && client.player.isSprinting();
    }
}
