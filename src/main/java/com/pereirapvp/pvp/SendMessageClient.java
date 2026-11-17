package com.pereirapvp.pvp;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class SendMessageClient {

    private static String lastMessage = null;

    private SendMessageClient() {
        // util class
    }

    /**
     * Envia mensagem no chat do cliente.
     * Se for igual à anterior, não envia.
     */
    public static void sendMessage(String message) {
        if (message == null) return;

        // evita spam de mensagem repetida
        if (message.equals(lastMessage)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) return;

        lastMessage = message;

        // false = adiciona no chat normalmente (não substitui action bar)
        mc.player.displayClientMessage(Component.literal(message), false);
    }
}
