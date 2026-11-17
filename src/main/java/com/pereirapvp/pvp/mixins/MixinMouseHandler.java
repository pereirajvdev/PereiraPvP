package com.pereirapvp.pvp.mixins;

import com.pereirapvp.pvp.freelook.FreeLook;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// inject with priority 100 to be before other mod that can redirect
@Mixin(value = MouseHandler.class, priority = 100)
public abstract class MixinMouseHandler {

    @Inject(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"), cancellable = true)
    private void interceptMouseUpdate(CallbackInfo ci) {
        // Verificar se estamos no modo de terceira pessoa livre
        if (FreeLook.instance.isActive()) {
            ci.cancel();
        }
    }
}