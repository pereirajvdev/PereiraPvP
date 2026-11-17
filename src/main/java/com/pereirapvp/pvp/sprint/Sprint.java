package com.pereirapvp.pvp.sprint;

import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;

import net.minecraft.client.Minecraft;

public class Sprint {
    // Ativação automática do Sprint no evento de Tick
	public static void handleAutoToggleSprint(Minecraft client){
		KeystrokesConfig config = KeystrokesConfig.loadConfig();
		if (config.sprintEnabled && client.player != null) {
			boolean isSprinting = client.player.isSprinting();
			boolean isMovingForward = client.options.keyUp.isDown();

			if (isMovingForward && !isSprinting) {
				client.player.setSprinting(true); // Ativa o Sprint
			} else if (!isMovingForward && isSprinting) {
				client.player.setSprinting(false); // Desativa o Sprint ao soltar a tecla
			}
		}
	}
}
