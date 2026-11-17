package com.pereirapvp.pvp.keystrokes;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResult;

public final class KeystrokesCallback {

    private KeystrokesCallback() {
        // impede instanciação
    }

    public static void init() {
        registerAttackCallback();
    }

    private static void registerAttackCallback() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (player instanceof Player && entity instanceof Player) {
                KeystrokeOverlay.handleAttackEvent(player, entity);
            }
            return InteractionResult.PASS;
        });
    }
}
