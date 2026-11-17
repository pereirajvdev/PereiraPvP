package com.pereirapvp.pvp.message;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.HashMap;
import java.util.Map;

public class SendMessage {

    /* ===============================
       ESTADO DE INPUT
       =============================== */

    // Estado anterior da tecla (pressionada / solta)
    private static final Map<Integer, Boolean> keyState = new HashMap<>();

    /* ===============================
       RESET / SYNC (CHAMADO NO DONE)
       =============================== */

    public static void syncFromConfig() {
        keyState.clear();
    }

    /* ===============================
       QUICK MESSAGES
       =============================== */

    public static void handleKeyPress(int key, boolean down) {
        boolean last = keyState.getOrDefault(key, false);

        // Edge trigger: só dispara quando a tecla ACABA de ser pressionada
        if (down && !last) {
            sendQuickMessage(key);
        }

        keyState.put(key, down);
    }

    private static void sendQuickMessage(int key) {
        String message = QuickMessagesConfig.getQuickMessages().get(key);
        if (message == null || message.isBlank()) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player != null && player.connection != null) {
            player.connection.sendChat(message);
        }
    }

    /* ===============================
       AUTO LOG
       =============================== */

    private static boolean autoLogSent = false;

    public static void autoLog(String password) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || player.connection == null) return;

        if (!autoLogSent) {
            player.connection.sendChat(password);
            autoLogSent = true;
        }
    }

    public static void resetAutoLog() {
        autoLogSent = false;
    }
}