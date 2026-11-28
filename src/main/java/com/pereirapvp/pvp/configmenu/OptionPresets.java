package com.pereirapvp.pvp.configmenu;

import com.pereirapvp.pvp.LocalChatNotifier;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;

/** One-click presets for vanilla game options, used by the config screen. */
final class OptionPresets {

    private OptionPresets() {}

    /** Turns off camera effects and movement helpers that get in the way during PvP. */
    static void applyPvp() {
        Options options = Minecraft.getInstance().options;

        options.bobView().set(false);
        options.fovEffectScale().set(0.0D);
        options.damageTiltStrength().set(0.0D);
        options.smoothCamera = false;

        options.autoJump().set(false);

        options.entityShadows().set(false);

        options.save();
        LocalChatNotifier.sendMessage("§a[PvP Configs] §7applied successfully!");
    }

    /** Lowers distances and effects for a higher frame rate. */
    static void applyVisual() {
        Options options = Minecraft.getInstance().options;

        options.renderDistance().set(6);
        options.simulationDistance().set(5);
        options.entityDistanceScaling().set(0.5D);

        options.graphicsMode().set(GraphicsStatus.FAST);
        options.ambientOcclusion().set(false);
        options.cloudStatus().set(CloudStatus.OFF);
        options.particles().set(ParticleStatus.MINIMAL);
        options.biomeBlendRadius().set(0);
        options.mipmapLevels().set(0);

        options.screenEffectScale().set(0.0D);
        options.fovEffectScale().set(0.0D);
        options.damageTiltStrength().set(0.0D);
        options.darknessEffectScale().set(0.0D);

        options.enableVsync().set(false);
        options.framerateLimit().set(260);

        options.rawMouseInput().set(true);

        options.directionalAudio().set(false);

        options.save();
        LocalChatNotifier.sendMessage("§a[Visual Configs] §7FPS preset applied!");
    }
}
