package com.pereirapvp.pvp.mixins;

import com.pereirapvp.pvp.cps.ClickMod;
import com.pereirapvp.pvp.freelook.FreeLook;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;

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
    // ==============================================
    // CLICK REGISTER
    // ==============================================
    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void onAttack(CallbackInfoReturnable<Boolean> cir) {
        KeystrokesConfig config = KeystrokesConfig.loadConfig();
        
        if (!config.limitCPSEnabled) {
            ClickMod.registerLeftClick();
            return;
        }

        if (!ClickMod.canLeftClick()) {
            cir.setReturnValue(false);
            cir.cancel();
            return;
        }
        
        ClickMod.registerLeftClick();
    }


    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void onItemUse(CallbackInfo ci) {
        KeystrokesConfig config = KeystrokesConfig.loadConfig();

        if (!config.limitCPSEnabled) {
            ClickMod.registerRightClick();
            return;
        }

        if (!ClickMod.canRightClick()) {
            ci.cancel();
            return;
        }

        ClickMod.registerRightClick();
    }

    // ==============================================
    // FREE LOOK
    // ==============================================
    @Inject(at = @At("HEAD"), method = "clearClientLevel")
    private void onClearClientLevel(Screen screen, CallbackInfo ci) {
        FreeLook.instance.onWorldUnload();
    }

    @Inject(at = @At("HEAD"), method = "setLevel")
    private void onSetLevel(ClientLevel level, ReceivingLevelScreen.Reason reason, CallbackInfo ci) {
        FreeLook.instance.onWorldUnload();
    }

    @Inject(at = @At("HEAD"), method = "tick", cancellable = true)
    private void onTick(CallbackInfo ci) {
        if (FreeLook.instance.getConfig().timerSpeed == 0) {
            ci.cancel();
        }
    }
}
