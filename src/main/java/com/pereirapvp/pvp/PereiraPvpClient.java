package com.pereirapvp.pvp;

import com.pereirapvp.pvp.cps.ClickRateController;
import com.pereirapvp.pvp.freelook.FreeLook;
import com.pereirapvp.pvp.keystrokes.KeystrokeOverlay;
import com.pereirapvp.pvp.keystrokes.PlayerAttackCallbackRegistrar;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.message.QuickMessagesConfig;
import com.pereirapvp.pvp.message.ChatMessageSender;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class PereiraPvpClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Load everything up front so no feature depends on a screen having been opened.
        KeystrokesConfig.get();
        QuickMessagesConfig.load();

        ClientFeatureController.init();
        PlayerAttackCallbackRegistrar.init();
        HudRenderCallback.EVENT.register(new KeystrokeOverlay());

        ClientTickEvents.START_CLIENT_TICK.register(client -> FreeLook.instance.onClientTickStart());

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> resetSessionState());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> resetSessionState());
    }

    /** Clears per-connection state so nothing carries over between servers or worlds. */
    private static void resetSessionState() {
        ChatMessageSender.resetConnectionState();
        ClickRateController.reset();
        KeystrokeOverlay.resetState();
        FreeLook.instance.onWorldUnload();
    }
}
