package com.pereirapvp.pvp.freelook;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Detached third-person camera that orbits the player at a fixed distance while the player keeps facing
 * the same way. {@link com.pereirapvp.pvp.mixins.MixinCamera} applies the camera pose and
 * {@link com.pereirapvp.pvp.mixins.MixinMouseHandler} stops the mouse from turning the player while active.
 */
public final class FreeLook {

    public static final FreeLook instance = new FreeLook();

    /** Distance from the player's eyes to the camera, in blocks. */
    private static final double CAMERA_DISTANCE = 5.0;
    /** How far the camera moves per pixel of mouse movement per second of frame time. */
    private static final double MOUSE_FACTOR = 0.5;

    private final Minecraft mc = Minecraft.getInstance();
    private final Quaternionf rotation = new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F);
    private final Vector3f forwards = new Vector3f(0.0F, 0.0F, 1.0F);
    private final Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);
    private final Vector3f left = new Vector3f(1.0F, 0.0F, 0.0F);

    private boolean active;
    private CameraType oldCameraType;
    private double x, y, z;
    private float yRot, xRot;
    private long lastTime;
    private double lastMouseX, lastMouseY;

    private FreeLook() {}

    public boolean isActive() { return active; }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public float getXRot() { return xRot; }
    public float getYRot() { return yRot; }

    /** Enables the camera while {@code pressed} is true and restores the normal view when it is released. */
    public void toggleHold(boolean pressed) {
        if (pressed) {
            enable();
        } else {
            disable();
        }
    }

    public void enable() {
        if (active) {
            return;
        }
        Entity entity = mc.getCameraEntity();
        if (entity == null || mc.player == null) {
            return;
        }

        active = true;
        oldCameraType = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        refreshPostEffect(oldCameraType);

        float partialTicks = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 pos = entity.getEyePosition(partialTicks);
        x = pos.x;
        y = pos.y;
        z = pos.z;
        yRot = entity.getViewYRot(partialTicks);
        xRot = entity.getViewXRot(partialTicks);

        calculateVectors();

        x -= forwards.x() * 2.0;
        y -= forwards.y() * 2.0;
        z -= forwards.z() * 2.0;

        lastTime = 0;
    }

    /** Restores the camera type that was active before {@link #enable()}. Safe to call at any time. */
    public void disable() {
        if (!active) {
            return;
        }
        active = false;

        CameraType current = mc.options.getCameraType();
        if (oldCameraType != null) {
            mc.options.setCameraType(oldCameraType);
            refreshPostEffect(current);
        }
        oldCameraType = null;
    }

    private void refreshPostEffect(CameraType previous) {
        CameraType now = mc.options.getCameraType();
        if (previous.isFirstPerson() != now.isFirstPerson()) {
            mc.gameRenderer.checkEntityPostEffect(now.isFirstPerson() ? mc.getCameraEntity() : null);
        }
    }

    public void onWorldUnload() {
        disable();
    }

    /** Runs at the start of each client tick: the perspective key must not change the camera while active. */
    public void onClientTickStart() {
        if (active) {
            while (mc.options.keyTogglePerspective.consumeClick()) {
                // drain queued presses so F5 cannot cycle the camera type under the free camera
            }
        }
    }

    public void onRenderTickStart(DeltaTracker delta) {
        if (!active) {
            return;
        }

        long now = System.nanoTime();
        double mouseX = mc.mouseHandler.xpos();
        double mouseY = mc.mouseHandler.ypos();
        if (lastTime == 0) {
            // First frame: only record the reference so the camera does not jump.
            lastTime = now;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return;
        }

        float frameTime = (now - lastTime) / 1e9f;
        lastTime = now;

        double dx = (mouseX - lastMouseX) * MOUSE_FACTOR * frameTime;
        double dy = (mouseY - lastMouseY) * MOUSE_FACTOR * frameTime;
        lastMouseX = mouseX;
        lastMouseY = mouseY;

        x += left.x() * dx + up.x() * dy;
        y += left.y() * dx + up.y() * dy;
        z += left.z() * dx + up.z() * dy;

        float partialTicks = delta.getGameTimeDeltaPartialTick(true);
        keepFixedDistanceToPlayer(partialTicks);
        applyEyeLock(partialTicks);
    }

    private void keepFixedDistanceToPlayer(float partialTicks) {
        if (mc.player == null) {
            return;
        }
        Vec3 eye = mc.player.getEyePosition(partialTicks);
        double dx = x - eye.x;
        double dy = y - eye.y;
        double dz = z - eye.z;

        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (distance < 1.0E-6) {
            return; // camera exactly on the eyes: no direction to scale along
        }
        double scale = CAMERA_DISTANCE / distance;
        x = eye.x + dx * scale;
        y = eye.y + dy * scale;
        z = eye.z + dz * scale;
    }

    /** Points the camera at the player's eyes. */
    private void applyEyeLock(float partialTicks) {
        Entity entity = mc.getCameraEntity();
        if (entity == null) {
            return;
        }
        Vec3 pos = entity.getEyePosition(partialTicks);
        double dx = x - pos.x;
        double dy = y - pos.y;
        double dz = z - pos.z;
        xRot = Mth.clamp((float) (Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) / Math.PI * 180), -90, 90);
        yRot = (float) (Math.atan2(dz, dx) / Math.PI * 180 + 90);
        calculateVectors();
    }

    private void calculateVectors() {
        rotation.rotationYXZ(-yRot * ((float) Math.PI / 180F), xRot * ((float) Math.PI / 180F), 0.0F);
        forwards.set(0.0F, 0.0F, 1.0F).rotate(rotation);
        up.set(0.0F, 1.0F, 0.0F).rotate(rotation);
        left.set(1.0F, 0.0F, 0.0F).rotate(rotation);
    }
}
