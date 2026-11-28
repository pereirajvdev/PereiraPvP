package com.pereirapvp.pvp.keystrokes;

import com.pereirapvp.pvp.keystrokes.components.KeystrokeHudRow;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

import java.util.ArrayList;
import java.util.List;

/** Builds the main keystrokes block, so the HUD and the position editor always show the same layout. */
public final class KeystrokeRows {

    private KeystrokeRows() {}

    /** Rows of the block with its top-left corner at ({@code x}, {@code topY}), already stacked vertically. */
    public static List<KeystrokeHudRow> build(Minecraft client, KeystrokesConfig config, int x, int topY) {
        Options o = client.options;
        int width = KeystrokesConfigConstants.ROW_WIDTH;
        int normal = KeystrokesConfigConstants.ROW_HEIGHT_NORMAL;
        int small = KeystrokesConfigConstants.ROW_HEIGHT_SMALL;

        List<KeystrokeHudRow> rows = new ArrayList<>(4);
        if (config.showMovement) {
            rows.add(new KeystrokeHudRow(x, 0, width, normal, null, o.keyUp, null));
            rows.add(new KeystrokeHudRow(x, 0, width, normal, o.keyLeft, o.keyDown, o.keyRight));
        }
        if (config.showJump) {
            rows.add(new KeystrokeHudRow(x, 0, width, small, o.keyJump));
        }
        if (config.showClick) {
            rows.add(new KeystrokeHudRow(x, 0, width, normal, o.keyAttack, o.keyUse));
        }

        int y = topY;
        for (KeystrokeHudRow row : rows) {
            row.setY(y);
            y += row.getHeight() + KeystrokesConfigConstants.ROW_SEPARATOR_SIZE;
        }
        return rows;
    }

    /** Total height of the block for the given config (0 when nothing is shown). */
    public static int totalHeight(KeystrokesConfig config) {
        int normal = KeystrokesConfigConstants.ROW_HEIGHT_NORMAL;
        int count = 0;
        int height = 0;
        if (config.showMovement) {
            count += 2;
            height += 2 * normal;
        }
        if (config.showJump) {
            count++;
            height += KeystrokesConfigConstants.ROW_HEIGHT_SMALL;
        }
        if (config.showClick) {
            count++;
            height += normal;
        }
        return count == 0 ? 0 : height + (count - 1) * KeystrokesConfigConstants.ROW_SEPARATOR_SIZE;
    }
}
