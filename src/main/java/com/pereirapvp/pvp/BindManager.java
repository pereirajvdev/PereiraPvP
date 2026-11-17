package com.pereirapvp.pvp;

import com.pereirapvp.pvp.configmenu.ConfigScreenPereira;
import com.pereirapvp.pvp.freelook.FreeLook;
import com.pereirapvp.pvp.hitbox.Hitbox;
import com.pereirapvp.pvp.keystrokes.*;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.message.QuickMessagesConfig;
import com.pereirapvp.pvp.message.SendMessage;
import com.pereirapvp.pvp.sprint.Sprint;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import com.mojang.blaze3d.platform.InputConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;

public class BindManager implements ModInitializer {

    public static BindManager instance;
    public static KeystrokesConfig config;

    public static final Logger LOGGER = LogManager.getLogger("pereirapvp");

    private static KeyMapping positionKey;
    private static KeyMapping openConfigKey;

    @Override
    public void onInitialize() {
        instance = this;
        config = KeystrokesConfig.loadConfig();

        HudRenderCallback.EVENT.register(new KeystrokeOverlay());
        registerKeybindings();
        KeystrokesCallback.init();

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    /* =========================
       RELOAD PÚBLICO
       ========================= */

    public static void reload() {
        // Recarrega configs
        config = KeystrokesConfig.loadConfig();
        QuickMessagesConfig.load();

        // Sincroniza SendMessage (IMPORTANTE)
        SendMessage.syncFromConfig();
    }

    /* =========================
       KEYBINDINGS
       ========================= */

    private void registerKeybindings() {
        openConfigKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.pereirapvp.openconfig",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.pereirapvp.main"
            )
        );

        positionKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.pereirapvp.openposition",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "category.pereirapvp.main"
            )
        );
    }

    /* =========================
       CLIENT TICK
       ========================= */

    private void onClientTick(Minecraft client) {
        if (client.player == null) return;

        if (positionKey.consumeClick()) {
            client.setScreen(new PositionGui(Component.literal("Positioning"), null));
        }

        if (openConfigKey.consumeClick()) {
            client.setScreen(new ConfigScreenPereira());
        }

        if (config.autoLogEnabled) {
            SendMessage.autoLog(config.autoLogPassword);
        }

        long window = client.getWindow().getWindow();

        for (Integer key : QuickMessagesConfig.getQuickMessages().keySet()) {
            boolean down = InputConstants.isKeyDown(window, key);
            SendMessage.handleKeyPress(key, down);
        }

        boolean isFreeLookKeyPressed = false;

        if (config.enableFreeLook && config.freeLookKey >= 0) {

            if (config.freeLookKey >= 1000) {
                int mouseKey = config.freeLookKey - 1000;
                isFreeLookKeyPressed =
                    GLFW.glfwGetMouseButton(
                        client.getWindow().getWindow(),
                        mouseKey
                    ) == GLFW.GLFW_PRESS;
            } else {
                isFreeLookKeyPressed =
                    InputConstants.isKeyDown(
                        client.getWindow().getWindow(),
                        config.freeLookKey
                    );
            }
        }

        // Chama toggleHold com base se a tecla está pressionada ou não
        FreeLook.instance.toggleHold(isFreeLookKeyPressed);

        Sprint.handleAutoToggleSprint(client);
        Hitbox.renderHitboxes(client);
    }
}