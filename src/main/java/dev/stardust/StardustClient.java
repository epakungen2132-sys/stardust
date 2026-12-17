package dev.stardust;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

public final class StardustClient implements ClientModInitializer {
    private static final float BIG_FALL_DISTANCE = 4.0F;
    private static final int LANDING_RING_PARTICLES = 24;

    private boolean wasAirborne;
    private float greatestFallDistance;
    private int ticks;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(Minecraft client) {
        LocalPlayer player = client.player;
        ClientLevel level = client.level;
        if (player == null || level == null) {
            wasAirborne = false;
            greatestFallDistance = 0.0F;
            ticks = 0;
            return;
        }

        ticks++;
        if (player.isSprinting() && ticks % 2 == 0) {
            spawnSprintSparkles(level, player);
        }
        if (player.isCrouching()) {
            spawnSneakingFlames(level, player);
        }

        if (!player.onGround()) {
            wasAirborne = true;
            greatestFallDistance = Math.max(greatestFallDistance, player.fallDistance);
        } else {
            if (wasAirborne && greatestFallDistance >= BIG_FALL_DISTANCE) {
                spawnLandingRing(level, player);
            }
            wasAirborne = false;
            greatestFallDistance = 0.0F;
        }
    }

    private void spawnSprintSparkles(ClientLevel level, LocalPlayer player) {
        Vec3 movement = player.getDeltaMovement();
        double horizontalSpeed = Math.sqrt(movement.x * movement.x + movement.z * movement.z);
        Vec3 behind;
        if (horizontalSpeed > 0.001) {
            behind = new Vec3(-movement.x / horizontalSpeed, 0.0, -movement.z / horizontalSpeed);
        } else {
            double yaw = Math.toRadians(player.getYRot());
            behind = new Vec3(Math.sin(yaw), 0.0, -Math.cos(yaw));
        }

        double baseX = player.getX() + behind.x * 0.65;
        double baseY = player.getY() + 0.45;
        double baseZ = player.getZ() + behind.z * 0.65;
        for (int i = 0; i < 2; i++) {
            double spread = (i == 0 ? -0.16 : 0.16);
            level.addParticle(ParticleTypes.END_ROD,
                    baseX - behind.z * spread,
                    baseY + i * 0.12,
                    baseZ + behind.x * spread,
                    0.0, 0.025, 0.0);
        }
    }

    private void spawnLandingRing(ClientLevel level, LocalPlayer player) {
        double radius = 1.2;
        for (int i = 0; i < LANDING_RING_PARTICLES; i++) {
            double angle = (Math.PI * 2.0 * i) / LANDING_RING_PARTICLES;
            double xDirection = Math.cos(angle);
            double zDirection = Math.sin(angle);
            level.addParticle(ParticleTypes.END_ROD,
                    player.getX() + xDirection * radius,
                    player.getY() + 0.08,
                    player.getZ() + zDirection * radius,
                    xDirection * 0.035, 0.025, zDirection * 0.035);
        }
    }

    private void spawnSneakingFlames(ClientLevel level, LocalPlayer player) {
        double phase = ticks * 0.22;
        double height = player.getBbHeight();
        for (int i = 0; i < 2; i++) {
            double progress = (i + 1.0) / 3.0;
            double angle = phase + i * Math.PI;
            double xDirection = Math.cos(angle);
            double zDirection = Math.sin(angle);
            double radius = 0.42;
            level.addParticle(ParticleTypes.FLAME,
                    player.getX() + xDirection * radius,
                    player.getY() + height * progress,
                    player.getZ() + zDirection * radius,
                    xDirection * 0.01, 0.025, zDirection * 0.01);
        }
    }
}
