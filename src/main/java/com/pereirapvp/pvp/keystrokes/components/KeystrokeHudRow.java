package com.pereirapvp.pvp.keystrokes.components;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** A horizontal row of key boxes. A {@code null} key leaves an empty slot. */
public class KeystrokeHudRow {

    private static final int SEPARATOR_SIZE = 1;

    private final RenderableButton[] buttons;
    private final int x;
    private final int width;
    private final int height;

    public KeystrokeHudRow(int x, int y, int width, int height, KeyMapping... keyBindings) {
        this.x = x;
        this.width = width;
        this.height = height;
        this.buttons = createButtons(y, keyBindings);
    }

    public void setY(int y) {
        for (RenderableButton button : buttons) {
            if (button != null) {
                button.y = y;
            }
        }
    }

    public int getHeight() {
        return height;
    }

    private RenderableButton[] createButtons(int y, KeyMapping[] keyBindings) {
        int count = keyBindings.length;
        RenderableButton[] result = new RenderableButton[count];

        int buttonWidth = (width - (count - 1) * SEPARATOR_SIZE) / count;

        KeystrokesConfig config = KeystrokesConfig.get();
        KeyMapping jumpKey = Minecraft.getInstance().options.keyJump;

        for (int i = 0; i < count; i++) {
            KeyMapping keyBinding = keyBindings[i];
            if (keyBinding == null) {
                continue;
            }

            boolean forceBackground = count > 1 || keyBinding.equals(jumpKey);
            result[i] = new RenderableButton(
                    x + i * (buttonWidth + SEPARATOR_SIZE),
                    y,
                    buttonWidth,
                    height,
                    true,
                    keyBinding,
                    forceBackground || config.showIndependentAtkButtonBackground,
                    config);
        }
        return result;
    }

    public void render(GuiGraphics context) {
        for (RenderableButton button : buttons) {
            if (button != null) {
                button.render(context);
            }
        }
    }
}
