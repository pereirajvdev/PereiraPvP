package com.pereirapvp.pvp.mixins;

import com.pereirapvp.pvp.freelook.FreeLook;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class MixinCamera {

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    // Skips the vanilla position/rotation calculation while FreeLook is active; the rest of setup() still runs
    // up to the injection point.
    @Inject(
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isPassenger()Z"),
            method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
            cancellable = true)
    private void pereirapvp$onSetup(BlockGetter level, Entity entity, boolean detached, boolean mirrored,
                                    float partialTicks, CallbackInfo ci) {
        FreeLook freeLook = FreeLook.instance;
        if (freeLook.isActive()) {
            setRotation(freeLook.getYRot(), freeLook.getXRot());
            setPosition(freeLook.getX(), freeLook.getY(), freeLook.getZ());
            ci.cancel();
        }
    }
}
