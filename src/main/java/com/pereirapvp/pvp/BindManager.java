package com.pereirapvp.pvp;

import com.mojang.blaze3d.platform.InputConstants;
import com.pereirapvp.pvp.configmenu.ConfigScreenPereira;
import com.pereirapvp.pvp.freelook.FreeLook;
import com.pereirapvp.pvp.hitbox.Hitbox;
import com.pereirapvp.pvp.keystrokes.KeystrokeOverlay;
import com.pereirapvp.pvp.keystrokes.PositionGui;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.message.QuickMessagesConfig;
import com.pereirapvp.pvp.message.SendMessage;
import com.pereirapvp.pvp.sprint.Sprint;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;

/** Registers the mod's key bindings and runs the per-tick input handling. */
public final class BindManager {

    public static final Logger LOGGER = LogManager.getLogger("pereirapvp");

    private static KeyMapping positionKey;
    private static KeyMapping openConfigKey;

    private BindManager() {}

    public static void init() {
        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pereirapvp.openconfig",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.pereirapvp.main"));

        positionKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.pereirapvp.openposition",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.pereirapvp.main"));

        ClientTickEvents.END_CLIENT_TICK.register(BindManager::onClientTick);
    }

    private static void onClientTick(Minecraft client) {
        if (client.player == null) {
            return;
        }

        if (positionKey.consumeClick()) {
            client.setScreen(new PositionGui(Component.literal("Positioning"), null));
        }
        if (openConfigKey.consumeClick()) {
            client.setScreen(new ConfigScreenPereira());
        }

        KeystrokesConfig config = KeystrokesConfig.get();
        if (config.autoLogEnabled) {
            SendMessage.autoLog(config.autoLogPassword);
        }

        long window = client.getWindow().getWindow();
        // Keys typed into chat or any other screen must not trigger quick messages or FreeLook.
        boolean inGame = client.screen == null;

        if (inGame) {
            for (int key : QuickMessagesConfig.getQuickMessages().keySet()) {
                SendMessage.handleKeyPress(key, InputConstants.isKeyDown(window, key));
            }
        }
        FreeLook.instance.toggleHold(inGame && isFreeLookKeyDown(window, config));

        Sprint.handleAutoToggleSprint(client);
        Hitbox.tick(client);
        KeystrokeOverlay.tick(client);
    }

    private static boolean isFreeLookKeyDown(long window, KeystrokesConfig config) {
        if (!config.enableFreeLook || config.freeLookKey < 0) {
            return false;
        }
        if (config.freeLookKey >= 1000) {
            return GLFW.glfwGetMouseButton(window, config.freeLookKey - 1000) == GLFW.GLFW_PRESS;
        }
        return InputConstants.isKeyDown(window, config.freeLookKey);
    }
}
