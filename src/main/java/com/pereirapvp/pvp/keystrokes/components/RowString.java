package com.pereirapvp.pvp.keystrokes.components;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;

import net.minecraft.client.gui.GuiGraphics;

public class RowString {

    private final RenderableButtonString button;

    private final int x;
    private int y;
    private final int width;
    private final int height;

    public RowString(int x, int y, int width, int height, String text, String typeButton) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.button = createRenderableButton(text);
    }

    private RenderableButtonString createRenderableButton(String text) {
        return new RenderableButtonString(
                x,
                y,
                width,
                height,
                false,
                text,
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
