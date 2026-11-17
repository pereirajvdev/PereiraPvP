package com.pereirapvp.pvp.keystrokes.components;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;

import net.minecraft.client.gui.GuiGraphics;

public class RowNumber {

    private final RenderableButtonNumber button;

    private final int x;
    private int y;
    private final int width;
    private final int height;

    private final int distance;
    private final String typeButton;

    public RowNumber(int x, int y, int width, int height, int distance, String typeButton) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.distance = distance;
        this.typeButton = typeButton;
        this.button = createRenderableButton();
    }

    private RenderableButtonNumber createRenderableButton() {
        return new RenderableButtonNumber(
                x,
                y,
                width,
                height,
                true,
                distance,
                typeButton,
                KeystrokesConfig.loadConfig()
        );
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
        button.y = y;
    }

    public int getHeight() {
        return height;
    }

    public void render(GuiGraphics context) {
        button.render(context);
    }
}
