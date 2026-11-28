package com.pereirapvp.pvp.message;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.HashSet;
import java.util.Set;

/** Sends quick messages and the AutoLog password. */
public final class ChatMessageSender {

    /** Keys that were down on the previous tick, used to fire a message once per press. */
    private static final Set<Integer> pressedKeys = new HashSet<>();

    private static boolean autoLogSent = false;

    private ChatMessageSender() {}

    public static void handleKeyPress(int key, boolean down) {
        if (!down) {
            pressedKeys.remove(key);
        } else if (pressedKeys.add(key)) {
            sendQuickMessage(key);
        }
    }

    private static void sendQuickMessage(int key) {
        String message = QuickMessagesConfig.getQuickMessages().get(key);
        if (message != null && !message.isBlank()) {
            send(message);
        }
    }

    /** Sends the AutoLog text once per connection. Does nothing for an empty password. */
    public static void autoLog(String password) {
        if (autoLogSent || password == null || password.isBlank()) {
            return;
        }
        if (send(password)) {
            autoLogSent = true;
        }
    }

    /** Call when joining or leaving a server so the next connection starts clean. */
    public static void resetConnectionState() {
        autoLogSent = false;
        pressedKeys.clear();
    }

    /** Sends text like the vanilla chat box: a leading slash makes it a command. */
    private static boolean send(String text) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.connection == null) {
            return false;
        }
        if (text.startsWith("/")) {
            player.connection.sendCommand(text.substring(1));
        } else {
            player.connection.sendChat(text);
        }
        return true;
    }
}
