package com.pereirapvp.pvp.freelook;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.concurrent.TimeUnit;

public class FreeLook {

    public static final FreeLook instance = new FreeLook();

    private final static int REMEMBER_STATE_DELAY_MS = 400;

    private final Minecraft mc = Minecraft.getInstance();
    private final Quaternionf rotation = new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F);
    private final Vector3f forwards = new Vector3f(0.0F, 0.0F, 1.0F);
    private final Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);
    private final Vector3f left = new Vector3f(1.0F, 0.0F, 0.0F);
    private final FreeLookConfig config = new FreeLookConfig();
    private boolean active;
    private CameraType oldCameraType;
    private ClientInput playerInput;
    private double x, y, z;
    private float yRot, xRot;
    private double forwardVelocity;
    private double leftVelocity;
    private double upVelocity;
    private long lastTime;
    private boolean gameRendererPicking;
    private long dontMoveFreeCamBefore;

    private double lastMouseX = 0.0;
    private double lastMouseY = 0.0;

    private FreeLook() {}

    public boolean isActive() {return active;}

    public double getX() {return x;}
    public double getY() {return y;}
    public double getZ() {return z;}
    public float getXRot() {return xRot;}
    public float getYRot() {return yRot;}

    public Vec3 getPos() {return new Vec3(x, y, z);}
    public BlockPos getBlockPos() {return new BlockPos((int) x, (int) y, (int) z);}

    public FreeLookConfig getConfig() {return config;}

    public void toggle() {
        if (active) {disable();
        } else { enable();}
    }

    public void toggleHold(boolean isPressed) {
        if (isPressed) { enable(); // Ativa o FreeLook quando a tecla é pressionada
        } else { disable(); // Desativa o FreeLook quando a tecla é solta
        }
    }

    public void enable() {
        if (active) {return;}

        Entity entity = mc.getCameraEntity();
        if (entity == null) {return;}

        active = true;
        oldCameraType = mc.options.getCameraType();
        playerInput = mc.player.input;
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (oldCameraType.isFirstPerson() != mc.options.getCameraType().isFirstPerson()) {
            mc.gameRenderer.checkEntityPostEffect(mc.options.getCameraType().isFirstPerson() ? mc.getCameraEntity() : null);
        }

        if (config.rememberInputState) {
            dontMoveFreeCamBefore = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(REMEMBER_STATE_DELAY_MS);
        }

        float partialTicks = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 pos = entity.getEyePosition(partialTicks);
        x = pos.x;
        y = pos.y;
        z = pos.z;
        yRot = entity.getViewYRot(partialTicks);
        xRot = entity.getViewXRot(partialTicks);

        calculateVectors();

        double distance = -2;
        x += (double)this.forwards.x() * distance;
        y += (double)this.forwards.y() * distance;
        z += (double)this.forwards.z() * distance;

        forwardVelocity = 0;
        leftVelocity = 0;
        upVelocity = 0;
        lastTime = 0;
    }

    public void disable() {
        assert mc.player != null;

        if (!active) {return;}

        active = false;
        CameraType cameraType = mc.options.getCameraType();
        mc.options.setCameraType(oldCameraType);
        mc.player.input = playerInput;
        if (cameraType.isFirstPerson() != mc.options.getCameraType().isFirstPerson()) {
            mc.gameRenderer.checkEntityPostEffect(mc.options.getCameraType().isFirstPerson() ? mc.getCameraEntity() : null);
        }
        oldCameraType = null;
    }

    public boolean onPlayerTurn(double yRot, double xRot) {
        return !active;
    }

    public void onRenderTickStart(DeltaTracker delta) {
        if (!active) {return;}

        // Certifique-se de que a perspectiva do jogador não seja alterada
        disableKey(mc.options.keyTogglePerspective);

        if (lastTime == 0) {
            lastTime = System.nanoTime();
            return;
        }

        long currTime = System.nanoTime();
        float frameTime = (currTime - lastTime) / 1e9f;
        lastTime = currTime;

        double slowdown = Math.pow(config.slowdownFactor, frameTime);
        float forwardImpulse = 0;
        float leftImpulse = 0;
        float upImpulse = 0;

        // Captura movimento do mouse
        double currentX = mc.mouseHandler.xpos();
        double currentY = mc.mouseHandler.ypos();
        double mouseX = currentX - lastMouseX;
        double mouseY = currentY - lastMouseY;
        lastMouseX = currentX;
        lastMouseY = currentY;

        // Aplica o movimento baseado no mouse
        applyMouseMovement(mouseX, mouseY, frameTime);

        forwardVelocity = combineMovement(forwardVelocity, forwardImpulse, frameTime, config.acceleration, slowdown);
        leftVelocity = combineMovement(leftVelocity, leftImpulse, frameTime, config.acceleration, slowdown);
        upVelocity = combineMovement(upVelocity, upImpulse, frameTime, config.acceleration, slowdown);

        double dx = (double) this.forwards.x() * forwardVelocity + (double) this.left.x() * leftVelocity;
        double dy = (double) this.forwards.y() * forwardVelocity + upVelocity + (double) this.left.y() * leftVelocity;
        double dz = (double) this.forwards.z() * forwardVelocity + (double) this.left.z() * leftVelocity;
        dx *= frameTime;
        dy *= frameTime;
        dz *= frameTime;
        double speed = new Vec3(dx, dy, dz).length() / frameTime;
        if (speed > config.maxSpeed) {
            double factor = config.maxSpeed / speed;
            forwardVelocity *= factor;
            leftVelocity *= factor;
            upVelocity *= factor;
            dx *= factor;
            dy *= factor;
            dz *= factor;
        }
        applyEyeLock(delta.getGameTimeDeltaPartialTick(true));

        if (!config.rememberInputState || dontMoveFreeCamBefore < currTime) {
            x += dx;
            y += dy;
            z += dz;
        }

        // Mantém a distância da câmera ao jogador constante
        keepFixedDistanceToPlayer(delta.getGameTimeDeltaPartialTick(true));

        applyEyeLock(delta.getGameTimeDeltaPartialTick(true));
    }

    public void applyMouseMovement(double mouseX, double mouseY, float frameTime) {
        double mouseSpeedFactor = 0.5; // Fator para ajustar a sensibilidade do movimento do mouse
        double dx = mouseX * mouseSpeedFactor * frameTime;
        double dy = mouseY * mouseSpeedFactor * frameTime;

        // Calcula movimento lateral e vertical com base nos vetores da câmera
        this.x += left.x() * dx + up.x() * dy; // Mover lateralmente
        this.y += left.y() * dx + up.y() * dy; // Mover verticalmente
        this.z += left.z() * dx + up.z() * dy; // Mover lateralmente
    }

    private void keepFixedDistanceToPlayer(float partialTicks) {
        Entity player = mc.player; // Jogador como referência
        if (player == null) {
            return;
        }

        // Posição atual do jogador (nos olhos, dependendo do tick parcial)
        Vec3 playerPos = player.getEyePosition(partialTicks);

        // Calcula a diferença entre o player e a câmera
        double dx = x - playerPos.x;
        double dy = y - playerPos.y;
        double dz = z - playerPos.z;

        // Calcula a distância atual da câmera ao jogador
        double currentDistance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        // Se a distância atual não for igual à distância fixa, ajuste
        if (currentDistance != FreeLookConfig.fixedDistanceToPlayer) {
            // Normaliza o vetor direção (dx, dy, dz)
            double scale = FreeLookConfig.fixedDistanceToPlayer / currentDistance;
            dx *= scale;
            dy *= scale;
            dz *= scale;

            // Recalcula a posição da câmera para manter a distância fixa
            x = playerPos.x + dx;
            y = playerPos.y + dy;
            z = playerPos.z + dz;
        }
    }

    public void onClientTickStart() {
        if (active) {
            disableKey(mc.options.keyTogglePerspective);
            playerInput.tick();
        }
    }

    public void onWorldUnload() {
        disable();
    }

    private void applyEyeLock(float partialTicks) {
        Entity entity = mc.getCameraEntity();
        if (entity == null) {
            return;
        }

        Vec3 pos = entity.getEyePosition(partialTicks);
        double dx = x - pos.x;
        double dy = y - pos.y;
        double dz = z - pos.z;
        this.xRot = (float) (Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) / Math.PI * 180);
        this.yRot = (float) (Math.atan2(dz, dx) / Math.PI * 180 + 90);
        this.xRot = Mth.clamp(this.xRot, -90, 90);
        calculateVectors();
    }

    private void calculateVectors() {
        rotation.rotationYXZ(-yRot * ((float)Math.PI / 180F), (config.spectatorMovement ? 0 : xRot) * ((float)Math.PI / 180F), 0.0F);
        forwards.set(0.0F, 0.0F, 1.0F).rotate(rotation);
        up.set(0.0F, 1.0F, 0.0F).rotate(rotation);
        left.set(1.0F, 0.0F, 0.0F).rotate(rotation);
    }

    private double combineMovement(double velocity, double impulse, double frameTime, double acceleration, double slowdown) {
        if (impulse != 0) {
            if (impulse > 0 && velocity < 0) {
                velocity = 0;
            }
            if (impulse < 0 && velocity > 0) {
                velocity = 0;
            }
            velocity += acceleration * impulse * frameTime;
        } else {
            velocity *= slowdown;
        }
        return velocity;
    }

    private void disableKey(KeyMapping key) {
        key.setDown(false);
    }
}