package com.pereirapvp.pvp.mixins;

import com.pereirapvp.pvp.cps.ClickRateController;
import com.pereirapvp.pvp.freelook.FreeLook;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {

    // ---- CPS limiter / counter ----

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void pereirapvp$onAttack(CallbackInfoReturnable<Boolean> cir) {
        if (!ClickRateController.allowLeftClick()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void pereirapvp$onItemUse(CallbackInfo ci) {
        if (!ClickRateController.allowRightClick()) {
            ci.cancel();
        }
    }

    // ---- FreeLook must not survive a world change ----

    @Inject(method = "clearClientLevel", at = @At("HEAD"))
    private void pereirapvp$onClearClientLevel(Screen screen, CallbackInfo ci) {
        FreeLook.instance.onWorldUnload();
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void pereirapvp$onSetLevel(ClientLevel level, ReceivingLevelScreen.Reason reason, CallbackInfo ci) {
        FreeLook.instance.onWorldUnload();
    }
}
