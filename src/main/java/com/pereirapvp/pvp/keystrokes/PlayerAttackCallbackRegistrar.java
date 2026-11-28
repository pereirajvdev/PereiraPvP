package com.pereirapvp.pvp.keystrokes;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;

public final class PlayerAttackCallbackRegistrar {

    private PlayerAttackCallbackRegistrar() {}

    public static void init() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            // The event is shared with the integrated server; only the client side may touch HUD state.
            if (world.isClientSide) {
                KeystrokeOverlay.handleAttackEvent(player, entity);
            }
            return InteractionResult.PASS;
        });
    }
}
