package com.pereirapvp.pvp.mixins;

import com.pereirapvp.pvp.freelook.FreeLook;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class MixinGameRenderer {

    @Inject(at = @At("HEAD"), method = "render")
    private void pereirapvp$onRender(DeltaTracker delta, boolean tick, CallbackInfo ci) {
        FreeLook.instance.onRenderTickStart(delta);
    }
}
