package com.pereirapvp.pvp.hitbox;

import net.minecraft.client.Minecraft;

public class Hitbox {
    public static boolean showHitbox = false;
    /**
	 * Renderiza a Hitbox de uma entidade.
	 */
	public static void renderHitboxes(Minecraft client) {
		if (showHitbox && client.player != null && client.level != null) {
			// Exemplo: Renderizar hitboxes de entidades próximas
			// Pega a lista das entidades próximas do jogador
			client.level.getEntities(client.player, client.player.getBoundingBox().inflate(10)).forEach(entity -> {
				renderEntityHitbox(true); // Chama a função para desenhar a hitbox da entidade
			});
		} else if (!showHitbox) {
			renderEntityHitbox(false);
		}
	}

	public static void renderEntityHitbox(boolean isToRender) {
		Minecraft client = Minecraft.getInstance();

		// Inicia a renderização usando o EntityRenderDispatcher
		client.getEntityRenderDispatcher().setRenderHitBoxes(isToRender);
	}
}
