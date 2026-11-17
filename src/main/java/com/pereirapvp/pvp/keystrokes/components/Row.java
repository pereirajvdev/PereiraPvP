package com.pereirapvp.pvp.keystrokes.components;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class Row {

    private static final int SEPARATOR_SIZE = 1;

    private final RenderableButton[] buttons;
    private final int x;
    private final int width;
    private final int height;

    private int y;

    public Row(int x, int y, int width, int height, KeyMapping... keyBindings) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.buttons = createRenderableButtons(keyBindings);
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
        for (RenderableButton button : buttons) {
            if (button != null) {
                button.y = y;
            }
        }
    }

    public int getHeight() {
        return height;
    }

    /* ===============================
       INTERNALS
       =============================== */

    private RenderableButton[] createRenderableButtons(KeyMapping[] keyBindings) {
        int count = keyBindings.length;
        RenderableButton[] result = new RenderableButton[count];

        int separators = count - 1;
        int buttonWidth = (width - separators * SEPARATOR_SIZE) / count;

        KeystrokesConfig config = KeystrokesConfig.loadConfig();
        KeyMapping jumpKey = Minecraft.getInstance().options.keyJump;

        for (int i = 0; i < count; i++) {
            KeyMapping keyBinding = keyBindings[i];
            if (keyBinding == null) continue;

            int buttonX = x + i * (buttonWidth + SEPARATOR_SIZE);
            boolean forceBackground =
                    count > 1 || keyBinding.equals(jumpKey);

            result[i] = new RenderableButton(
                    buttonX,
                    y,
                    buttonWidth,
                    height,
                    true,
                    keyBinding,
                    forceBackground || config.showIndependentAtkButtonBackground,
                    config
            );
        }

        return result;
    }

    /* ===============================
       RENDER
       =============================== */

    public void render(GuiGraphics context) {
        for (RenderableButton button : buttons) {
            if (button != null) {
                button.render(context);
            }
        }
    }
}