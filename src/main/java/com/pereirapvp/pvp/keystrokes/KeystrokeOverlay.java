package com.pereirapvp.pvp.keystrokes;

import com.pereirapvp.pvp.keystrokes.components.RenderableButton;
import com.pereirapvp.pvp.keystrokes.components.RenderableButtonNumber;
import com.pereirapvp.pvp.keystrokes.components.RenderableButtonString;
import com.pereirapvp.pvp.keystrokes.components.KeystrokeHudRow;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfig;
import com.pereirapvp.pvp.keystrokes.config.KeystrokesConfigConstants;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * The keystrokes HUD. Values that change slowly (nearest player, FPS, coordinates) are computed once and
 * cached as text, so a frame only draws.
 */
public class KeystrokeOverlay implements HudRenderCallback {

    /** Players whose bounding box is within this many blocks of ours count as "nearby". */
    private static final double NEARBY_RADIUS = 6.0;

    // Distance to the nearest player, refreshed every client tick.
    private static double nearestDistance = 0.0;
    private static String nearestText = RenderableButtonNumber.formatMeters(0);

    // Distance of the last attack on a player.
    private static double reachDistance = 0.0;
    private static String reachText = RenderableButtonNumber.formatMeters(0);

    private static String coord = "x y z";
    private static int lastX = Integer.MIN_VALUE, lastY = Integer.MIN_VALUE, lastZ = Integer.MIN_VALUE;

    private static String cardinal = "N";

    private static String fps = "0 fps";
    private static int lastFps = -1;

    public static String getCoord() { return coord; }
    public static String getCardinal() { return cardinal; }

    @Override
    public void onHudRender(GuiGraphics context, DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.options.hideGui || client.getDebugOverlay().showDebugScreen()) {
            return;
        }
        KeystrokesConfig config = KeystrokesConfig.get();

        double guiScale = client.getWindow().getGuiScale();
        int x = (int) (config.keystrokesX / guiScale);
        int y = (int) (config.keystrokesY / guiScale);
        for (KeystrokeHudRow row : KeystrokeRows.build(client, config, x, y)) {
            row.render(context);
        }

        if (config.showIndependentAtk) {
            new RenderableButton(
                    config.atkButtonX, config.atkButtonY,
                    KeystrokesConfigConstants.ATKBUTTON_ROW_WIDTH, KeystrokesConfigConstants.ATKBUTTON_ROW_HEIGHT_NORMAL,
                    config.showIndependentAtkButtonBackground,
                    client.options.keyAttack,
                    config.showIndependentAtkButtonBackground,
                    config).render(context);
        }
        if (config.showDistance && client.player != null && client.level != null) {
            new RenderableButtonNumber(
                    config.distanceButtonX, config.distanceButtonY,
                    KeystrokesConfigConstants.DISTANCEBUTTON_ROW_WIDTH, KeystrokesConfigConstants.DISTANCEBUTTON_ROW_HEIGHT_NORMAL,
                    config.showDistanceButtonBackground, nearestDistance, nearestText, true, config).render(context);
        }
        if (config.showReach) {
            new RenderableButtonNumber(
                    config.reachButtonX, config.reachButtonY,
                    KeystrokesConfigConstants.REACHBUTTON_ROW_WIDTH, KeystrokesConfigConstants.REACHBUTTON_ROW_HEIGHT_NORMAL,
                    config.showReachButtonBackground, reachDistance, reachText, false, config).render(context);
        }
        if (config.showCoord) {
            updateCoord(client.player);
            new RenderableButtonString(
                    config.coordButtonX, config.coordButtonY,
                    KeystrokesConfigConstants.COORDBUTTON_ROW_WIDTH, KeystrokesConfigConstants.COORDBUTTON_ROW_HEIGHT_NORMAL,
                    config.showCoordButtonBackground, coord, config).render(context);
        }
        if (config.showCardinal) {
            updateCardinal(client.player);
            new RenderableButtonString(
                    config.cardinalButtonX, config.cardinalButtonY,
                    KeystrokesConfigConstants.CARDINALBUTTON_ROW_WIDTH, KeystrokesConfigConstants.CARDINALBUTTON_ROW_HEIGHT_NORMAL,
                    config.showCardinalButtonBackground, cardinal, config).render(context);
        }
        if (config.showFps) {
            updateFps(client);
            new RenderableButtonString(
                    config.fpsButtonX, config.fpsButtonY,
                    KeystrokesConfigConstants.FPSBUTTON_ROW_WIDTH, KeystrokesConfigConstants.FPSBUTTON_ROW_HEIGHT_NORMAL,
                    config.showFpsButtonBackground, fps, config).render(context);
        }
    }

    /** Per-tick update of the nearest-player distance. */
    public static void tick(Minecraft client) {
        LocalPlayer self = client.player;
        if (self == null || client.level == null) {
            return;
        }

        AABB nearby = self.getBoundingBox().inflate(NEARBY_RADIUS);
        double best = Double.MAX_VALUE;
        for (AbstractClientPlayer other : client.level.players()) {
            if (other != self && nearby.intersects(other.getBoundingBox())) {
                best = Math.min(best, self.distanceTo(other));
            }
        }

        double distance = best == Double.MAX_VALUE ? 0.0 : best;
        if (distance != nearestDistance) {
            nearestDistance = distance;
            nearestText = RenderableButtonNumber.formatMeters(distance);
        }
    }

    /** Called when the local player attacks an entity; records the reach if the target is another player. */
    public static void handleAttackEvent(Player attacker, Entity target) {
        if (target instanceof Player && target != attacker) {
            reachDistance = attacker.distanceTo(target);
            reachText = RenderableButtonNumber.formatMeters(reachDistance);
        }
    }

    /** Forgets values that belong to the previous world or server. */
    public static void resetState() {
        nearestDistance = 0.0;
        nearestText = RenderableButtonNumber.formatMeters(0);
        reachDistance = 0.0;
        reachText = RenderableButtonNumber.formatMeters(0);
        lastX = lastY = lastZ = Integer.MIN_VALUE;
        coord = "x y z";
    }

    private static void updateCoord(LocalPlayer player) {
        if (player == null) {
            return;
        }
        int x = (int) player.getX();
        int y = (int) player.getY();
        int z = (int) player.getZ();
        if (x != lastX || y != lastY || z != lastZ) {
            lastX = x;
            lastY = y;
            lastZ = z;
            coord = "x " + x + ", y " + y + ", z " + z;
        }
    }

    private static void updateCardinal(LocalPlayer player) {
        if (player == null) {
            return;
        }
        float yaw = (player.getYRot() % 360 + 360) % 360;
        if (yaw >= 45 && yaw < 135) {
            cardinal = "W";
        } else if (yaw >= 135 && yaw < 225) {
            cardinal = "N";
        } else if (yaw >= 225 && yaw < 315) {
            cardinal = "E";
        } else {
            cardinal = "S";
        }
    }

    private static void updateFps(Minecraft client) {
        int current = client.getFps();
        if (current != lastFps) {
            lastFps = current;
            fps = current + " fps";
        }
    }
}
