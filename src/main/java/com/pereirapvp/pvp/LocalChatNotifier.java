package com.pereirapvp.pvp;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Prints local-only messages in the player's chat. */
public final class LocalChatNotifier {

    private LocalChatNotifier() {}

    public static void sendMessage(String message) {
        Minecraft mc = Minecraft.getInstance();
        if (message == null || mc.player == null) {
            return;
        }
        // false = regular chat line (not the action bar)
        mc.player.displayClientMessage(Component.literal(message), false);
    }
}
