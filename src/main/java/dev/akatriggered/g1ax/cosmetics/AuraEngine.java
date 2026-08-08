package dev.akatriggered.g1ax.cosmetics;

import dev.akatriggered.g1ax.event.Listen;
import dev.akatriggered.g1ax.event.events.TickEvent;
import dev.akatriggered.g1ax.core.Service;
import dev.akatriggered.g1ax.core.ServiceRegistry;
import dev.akatriggered.g1ax.event.EventBus;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.Random;

/**
 * Ultra-High-Density Procedural Aura Particle Engine.
 *
 * <p>Generates rich, multi-layered 3D particle arrangements around the player:
 * 3D Dragon Wings, Quad-Helixes, Floor Rune Circles, Orbit Fields, Crescent Halos,
 * and Solar Flare Coronas.</p>
 */
public final class AuraEngine implements Service {

    public static volatile AuraType equipped = null;
    public static volatile int densityMultiplier = 3;

    private long tick = 0;
    private final Random rng = new Random();

    @Override
    public String name() { return "aura-engine"; }

    @Override
    public void init(ServiceRegistry registry) {
        registry.get(EventBus.class).subscribe(this);
    }

    @Listen
    public void onTick(TickEvent event) {
        AuraType aura = equipped;
        if (aura == null) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.isPaused()) return;

        tick++;
        PlayerEntity player = client.player;
        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();

        // In 1st person perspective, skip particles above eye level so the crosshair is 100% clear
        boolean isFirstPerson = client.options.getPerspective().isFirstPerson();

        // Always spawn a ground magic circle under feet for HIGH & VERY_HIGH auras
        if (aura.intensity == AuraType.Intensity.HIGH || aura.intensity == AuraType.Intensity.VERY_HIGH) {
            spawnGroundRuneCircle(client, aura, px, py, pz);
        }

        if (!isFirstPerson || aura.intensity == AuraType.Intensity.LOW || aura.intensity == AuraType.Intensity.MEDIUM) {
            spawnAura(client, aura, player, px, py, pz);
        }
    }

    private void spawnGroundRuneCircle(MinecraftClient client, AuraType aura, double px, double py, double pz) {
        ParticleEffect p1 = getParticle(aura);
        ParticleEffect p2 = ParticleTypes.END_ROD;

        int mult = Math.max(1, densityMultiplier);
        int points = 16 * mult;
        double radius = 0.95;
        double t = tick * 0.05;

        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2 / points) * i + t;
            double x = px + Math.cos(angle) * radius;
            double z = pz + Math.sin(angle) * radius;
            emit(client, p1, x, py + 0.05, z, 0, 0.01, 0);

            if (i % 4 == 0) {
                emit(client, p2, x, py + 0.05, z, 0, 0.02, 0);
            }
        }
    }

    private void spawnAura(MinecraftClient client, AuraType aura, PlayerEntity player,
                           double px, double py, double pz) {
        double t = tick * 0.09;

        switch (aura.shape) {
            case DUAL_HELIX     -> spawnQuadHelix(client, aura, px, py, pz, t);
            case ORBIT_RINGS    -> spawnOrbitRings(client, aura, px, py, pz, t);
            case ORBIT_FAST     -> spawnOrbitFast(client, aura, px, py, pz, t);
            case FLOATING_WISPS -> spawnFloatingWisps(client, aura, px, py, pz, t);
            case WAVE_RING      -> spawnWaveRing(client, aura, px, py, pz, t);
            case PULSE_RING     -> spawnPulseRing(client, aura, px, py, pz, t);
            case COLUMN_BURST   -> spawnColumnBurst(client, aura, px, py, pz, t);
            case BUBBLE_RISE    -> spawnBubbleRise(client, aura, px, py, pz, t);
            case SNOWFALL       -> spawnSnowfall(client, aura, px, py, pz, t);
            case WING_ARC             -> spawn3DDragonWings(client, aura, player, px, py, pz, t);
            case CRESCENT_ARC         -> spawnCrescentArc(client, aura, player, px, py, pz, t);
            case SPIRAL_CLOUD         -> spawnSpiralCloud(client, aura, px, py, pz, t);
            case RANDOM_BURST         -> spawnRandomBurst(client, aura, px, py, pz, t);
            case HYPER_TESSERACT      -> spawnHyperTesseract(client, aura, px, py, pz, t);
            case BLACK_HOLE_ACCRETION -> spawnBlackHoleAccretion(client, aura, px, py, pz, t);
            case CELESTIAL_ORBIT      -> spawnCelestialOrbit(client, aura, px, py, pz, t);
            case VORTEX_CHAKRA        -> spawnVortexChakra(client, aura, px, py, pz, t);
            case CYBER_MATRIX         -> spawnCyberMatrix(client, aura, px, py, pz, t);
            case HUMAN_SHADOW         -> spawnHumanShadow(client, aura, player, px, py, pz, t);
        }
    }

    // ── 3D Dragon Wings (Detailed Multi-Rib Flapping Wings) ───────────────────

    private void spawn3DDragonWings(MinecraftClient client, AuraType aura, PlayerEntity player,
                                     double px, double py, double pz, double t) {
        ParticleEffect mainP   = getParticle(aura);
        ParticleEffect sparkP  = ParticleTypes.CRIT;
        ParticleEffect glowP   = ParticleTypes.END_ROD;

        float yawRad = (float) Math.toRadians(player.getYaw());
        double fwdX = -Math.sin(yawRad);
        double fwdZ =  Math.cos(yawRad);
        double rightX =  Math.cos(yawRad);
        double rightZ =  Math.sin(yawRad);

        double rootX = px - fwdX * 0.22;
        double rootY = py + 1.15;
        double rootZ = pz - fwdZ * 0.22;

        double flap = Math.sin(t * 2.8) * 0.25;
        int mult = Math.max(1, densityMultiplier);

        for (int side = -1; side <= 1; side += 2) {
            for (int rib = 0; rib < 5; rib++) {
                double ribSpread = 0.2 + rib * 0.2;
                int points = 12 * mult;

                for (int i = 0; i < points; i++) {
                    double progress = (double) i / points;
                    double span = side * (0.12 + progress * (1.0 + ribSpread * 0.35));
                    double height = Math.sin(progress * Math.PI * 0.85) * (0.85 + flap) - rib * 0.14;
                    double backDepth = -progress * (0.32 + rib * 0.1);

                    double wx = rootX + rightX * span + fwdX * backDepth;
                    double wy = rootY + height;
                    double wz = rootZ + rightZ * span + fwdZ * backDepth;

                    emit(client, mainP, wx, wy, wz, 0, 0.01, 0);

                    if (i % 2 == 0) {
                        emit(client, sparkP, wx, wy, wz, 0, 0.015, 0);
                    }

                    if (progress > 0.8 && rib == 0) {
                        emit(client, glowP, wx, wy, wz, 0, 0.025, 0);
                    }
                }
            }
        }
    }

    // ── Quad Helix (Dense 4-Arm Spiral) ──────────────────────────────────────

    private void spawnQuadHelix(MinecraftClient client, AuraType aura,
                                double px, double py, double pz, double t) {
        ParticleEffect mainP  = getParticle(aura);
        ParticleEffect sparkP = ParticleTypes.CRIT;
        ParticleEffect glowP  = ParticleTypes.GLOW;

        int mult = Math.max(1, densityMultiplier);
        int arms = 4;
        int stepsPerArm = 16 * mult;
        double height = 2.1;
        double radius = 0.68;

        for (int arm = 0; arm < arms; arm++) {
            double armOffset = (Math.PI * 2 / arms) * arm;
            for (int i = 0; i < stepsPerArm; i++) {
                double progress = (double) i / stepsPerArm;
                double angle = t * 2.5 + armOffset + progress * Math.PI * 4.0;
                double x = px + Math.cos(angle) * radius;
                double y = py + progress * height;
                double z = pz + Math.sin(angle) * radius;

                emit(client, mainP, x, y, z, 0, 0.03, 0);

                if (i % 2 == 0) {
                    emit(client, sparkP, x, y, z, 0, 0.02, 0);
                }
                if (i % 4 == 0) {
                    emit(client, glowP, x, y, z, 0, 0.01, 0);
                }
            }
        }
    }

    // ── Crescent Arc Halo ────────────────────────────────────────────────────

    private void spawnCrescentArc(MinecraftClient client, AuraType aura, PlayerEntity player,
                                  double px, double py, double pz, double t) {
        ParticleEffect mainP = getParticle(aura);
        ParticleEffect glowP = ParticleTypes.GLOW;

        int mult = Math.max(1, densityMultiplier);
        int points = 20 * mult;
        double radius = 0.8;
        double haloHeight = py + 2.25 + Math.sin(t * 1.5) * 0.12;
        double rot = t * 0.6;

        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 1.5 / (points - 1)) * i - (Math.PI * 0.75) + rot;
            double x = px + Math.cos(angle) * radius;
            double z = pz + Math.sin(angle) * radius;

            emit(client, mainP, x, haloHeight, z, 0, 0.01, 0);

            if (i % 3 == 0) {
                emit(client, glowP, x, haloHeight, z, 0, 0, 0);
            }
        }
    }

    // ── Orbit Rings ──────────────────────────────────────────────────────────

    private void spawnOrbitRings(MinecraftClient client, AuraType aura,
                                 double px, double py, double pz, double t) {
        ParticleEffect mainP  = getParticle(aura);
        ParticleEffect sparkP = ParticleTypes.ENCHANTED_HIT;

        int mult = Math.max(1, densityMultiplier);
        double[] radii = {0.55, 0.85, 1.15};
        double[] heights = {0.35, 1.1, 1.8};
        double[] speeds = {1.3, -1.1, 0.9};
        int pointsPerRing = 16 * mult;

        for (int r = 0; r < radii.length; r++) {
            double angle0 = t * speeds[r];
            double radius = radii[r];
            double h = heights[r];

            for (int i = 0; i < pointsPerRing; i++) {
                double angle = angle0 + (Math.PI * 2 / pointsPerRing) * i;
                double x = px + Math.cos(angle) * radius;
                double z = pz + Math.sin(angle) * radius;

                emit(client, mainP, x, py + h, z, 0, 0, 0);

                if (i % 2 == 0) {
                    emit(client, sparkP, x, py + h, z, 0, 0.01, 0);
                }
            }
        }
    }

    // ── Fast Orbit ───────────────────────────────────────────────────────────

    private void spawnOrbitFast(MinecraftClient client, AuraType aura,
                                double px, double py, double pz, double t) {
        ParticleEffect mainP  = getParticle(aura);
        ParticleEffect sparkP = ParticleTypes.ELECTRIC_SPARK;

        int mult = Math.max(1, densityMultiplier);
        int count = 16 * mult;
        double radius = 0.8;
        double height = 1.1;

        for (int i = 0; i < count; i++) {
            double angle = t * 4.8 + (Math.PI * 2 / count) * i;
            double x = px + Math.cos(angle) * radius;
            double z = pz + Math.sin(angle) * radius;

            emit(client, mainP, x, py + height, z, 0, 0.02, 0);

            double trailA = angle - 0.35;
            double tx = px + Math.cos(trailA) * (radius * 0.88);
            double tz = pz + Math.sin(trailA) * (radius * 0.88);
            emit(client, sparkP, tx, py + height + 0.1, tz, 0, 0.01, 0);
        }
    }

    // ── Floating Wisps ───────────────────────────────────────────────────────

    private void spawnFloatingWisps(MinecraftClient client, AuraType aura,
                                    double px, double py, double pz, double t) {
        ParticleEffect mainP = getParticle(aura);
        int mult = Math.max(1, densityMultiplier);
        int count = 8 * mult;

        for (int i = 0; i < count; i++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            double dist = 0.2 + rng.nextDouble() * 0.8;
            double h = 0.1 + rng.nextDouble() * 2.1;
            double x = px + Math.cos(angle) * dist;
            double z = pz + Math.sin(angle) * dist;

            double vx = (rng.nextDouble() - 0.5) * 0.04;
            double vy = 0.02 + rng.nextDouble() * 0.035;
            double vz = (rng.nextDouble() - 0.5) * 0.04;

            emit(client, mainP, x, py + h, z, vx, vy, vz);
        }
    }

    // ── Wave Ring ────────────────────────────────────────────────────────────

    private void spawnWaveRing(MinecraftClient client, AuraType aura,
                               double px, double py, double pz, double t) {
        ParticleEffect mainP = getParticle(aura);
        int mult = Math.max(1, densityMultiplier);
        int count = 28 * mult;
        double radius = 0.9;

        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2 / count) * i + t * 0.9;
            double wave = Math.sin(angle * 4 + t * 2.5) * 0.3;
            double x = px + Math.cos(angle) * radius;
            double z = pz + Math.sin(angle) * radius;

            emit(client, mainP, x, py + 0.12 + wave, z, 0, 0.02, 0);
        }
    }

    // ── Pulse Ring ───────────────────────────────────────────────────────────

    private void spawnPulseRing(MinecraftClient client, AuraType aura,
                                double px, double py, double pz, double t) {
        ParticleEffect mainP  = getParticle(aura);
        ParticleEffect sparkP = ParticleTypes.FLAME;

        int mult = Math.max(1, densityMultiplier);
        int rings = 3;
        int pointsPerRing = 20 * mult;

        for (int r = 0; r < rings; r++) {
            double phase = (t * 1.4 + r * (Math.PI * 0.6)) % (Math.PI * 2);
            double radius = 0.25 + phase * 0.24;
            if (radius > 1.5) continue;

            double height = 1.0;
            for (int i = 0; i < pointsPerRing; i++) {
                double angle = (Math.PI * 2 / pointsPerRing) * i;
                double x = px + Math.cos(angle) * radius;
                double z = pz + Math.sin(angle) * radius;

                emit(client, mainP, x, py + height, z, 0, 0, 0);
                if (r == 0 && i % 2 == 0) {
                    emit(client, sparkP, x, py + height, z, 0, 0.02, 0);
                }
            }
        }
    }

    // ── Column Burst ─────────────────────────────────────────────────────────

    private void spawnColumnBurst(MinecraftClient client, AuraType aura,
                                  double px, double py, double pz, double t) {
        ParticleEffect mainP = getParticle(aura);
        ParticleEffect lavaP = ParticleTypes.LAVA;

        int mult = Math.max(1, densityMultiplier);
        int count = 14 * mult;
        for (int i = 0; i < count; i++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            double dist = rng.nextDouble() * 0.45;
            double h = rng.nextDouble() * 2.4;
            double x = px + Math.cos(angle) * dist;
            double z = pz + Math.sin(angle) * dist;

            emit(client, mainP, x, py + h, z, 0, 0.07 + rng.nextDouble() * 0.06, 0);

            if (rng.nextFloat() < 0.2f) {
                emit(client, lavaP, x, py + h, z, 0, 0.02, 0);
            }
        }
    }

    // ── Bubble Rise ──────────────────────────────────────────────────────────

    private void spawnBubbleRise(MinecraftClient client, AuraType aura,
                                 double px, double py, double pz, double t) {
        ParticleEffect mainP  = getParticle(aura);
        ParticleEffect sporeP = ParticleTypes.SPORE_BLOSSOM_AIR;

        int mult = Math.max(1, densityMultiplier);
        int count = 8 * mult;
        for (int i = 0; i < count; i++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            double dist = 0.2 + rng.nextDouble() * 0.65;
            double x = px + Math.cos(angle) * dist;
            double z = pz + Math.sin(angle) * dist;

            double vy = 0.045 + rng.nextDouble() * 0.045;
            double vx = (rng.nextDouble() - 0.5) * 0.02;
            double vz = (rng.nextDouble() - 0.5) * 0.02;

            emit(client, mainP, x, py + 0.1, z, vx, vy, vz);
            emit(client, sporeP, x, py + 0.5 + rng.nextDouble() * 1.5, z, vx, vy, vz);
        }
    }

    // ── Snowfall ─────────────────────────────────────────────────────────────

    private void spawnSnowfall(MinecraftClient client, AuraType aura,
                               double px, double py, double pz, double t) {
        ParticleEffect mainP = getParticle(aura);
        int mult = Math.max(1, densityMultiplier);
        int count = 12 * mult;

        for (int i = 0; i < count; i++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            double dist = rng.nextDouble() * 0.95;
            double x = px + Math.cos(angle) * dist;
            double z = pz + Math.sin(angle) * dist;
            double h = 2.5 + rng.nextDouble() * 0.65;

            double vx = (rng.nextDouble() - 0.5) * 0.035;
            double vy = -(0.035 + rng.nextDouble() * 0.035);
            double vz = (rng.nextDouble() - 0.5) * 0.035;

            emit(client, mainP, x, py + h, z, vx, vy, vz);
        }
    }

    // ── Spiral Cloud ─────────────────────────────────────────────────────────

    private void spawnSpiralCloud(MinecraftClient client, AuraType aura,
                                  double px, double py, double pz, double t) {
        ParticleEffect mainP   = getParticle(aura);
        ParticleEffect portalP = ParticleTypes.PORTAL;

        int mult = Math.max(1, densityMultiplier);
        int arms = 3;
        int pointsPerArm = 14 * mult;

        for (int arm = 0; arm < arms; arm++) {
            double armOffset = (Math.PI * 2 / arms) * arm;
            for (int i = 0; i < pointsPerArm; i++) {
                double s = (double) i / pointsPerArm;
                double spiralAngle = t * 1.6 + armOffset + s * Math.PI * 3.8;
                double radius = 0.2 + s * 0.8;
                double height = 0.4 + s * 1.7;

                double x = px + Math.cos(spiralAngle) * radius;
                double z = pz + Math.sin(spiralAngle) * radius;

                emit(client, mainP, x, py + height, z, 0, 0.01, 0);
                if (i % 2 == 0) {
                    emit(client, portalP, x, py + height, z, 0, 0, 0);
                }
            }
        }
    }

    // ── Random Burst ─────────────────────────────────────────────────────────

    private void spawnRandomBurst(MinecraftClient client, AuraType aura,
                                  double px, double py, double pz, double t) {
        ParticleEffect mainP = getParticle(aura);
        int mult = Math.max(1, densityMultiplier);
        int count = 16 * mult;

        for (int i = 0; i < count; i++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            double pitch = (rng.nextDouble() - 0.5) * Math.PI;
            double speed = 0.06 + rng.nextDouble() * 0.16;
            double dist = rng.nextDouble() * 0.9;
            double h = 0.3 + rng.nextDouble() * 1.9;

            double vx = Math.cos(angle) * Math.cos(pitch) * speed;
            double vy = Math.sin(pitch) * speed;
            double vz = Math.sin(angle) * Math.cos(pitch) * speed;

            double x = px + Math.cos(angle) * dist;
            double z = pz + Math.sin(angle) * dist;

            emit(client, mainP, x, py + h, z, vx, vy, vz);
        }
    }

    // ── 4D Hypercube Tesseract Projection ────────────────────────────────────

    private void spawnHyperTesseract(MinecraftClient client, AuraType aura,
                                     double px, double py, double pz, double t) {
        ParticleEffect mainP  = getParticle(aura);
        ParticleEffect sparkP = ParticleTypes.END_ROD;

        int mult = Math.max(1, densityMultiplier);
        int pointsPerEdge = 6 * mult;
        double size = 0.75;
        double centerY = py + 1.1;

        // 16 4D vertices projected to 3D via 4D rotation matrix around XW and YZ planes
        double radXW = t * 1.2;
        double radYZ = t * 0.8;

        for (int i = 0; i < 16; i++) {
            double x4 = ((i & 1) == 0 ? -1 : 1) * size;
            double y4 = ((i & 2) == 0 ? -1 : 1) * size;
            double z4 = ((i & 4) == 0 ? -1 : 1) * size;
            double w4 = ((i & 8) == 0 ? -1 : 1) * size;

            // 4D Rotation in XW plane
            double rx1 = x4 * Math.cos(radXW) - w4 * Math.sin(radXW);
            double rw1 = x4 * Math.sin(radXW) + w4 * Math.cos(radXW);

            // 4D Rotation in YZ plane
            double ry1 = y4 * Math.cos(radYZ) - z4 * Math.sin(radYZ);
            double rz1 = y4 * Math.sin(radYZ) + z4 * Math.cos(radYZ);

            // Perspective projection 4D -> 3D
            double distance = 2.4;
            double wFactor = 1.0 / (distance - rw1 * 0.35);

            double pX = px + rx1 * wFactor;
            double pY = centerY + ry1 * wFactor;
            double pZ = pz + rz1 * wFactor;

            emit(client, mainP, pX, pY, pZ, 0, 0, 0);

            if (i % 2 == 0) {
                emit(client, sparkP, pX, pY, pZ, 0, 0.01, 0);
            }
        }
    }

    // ── Black Hole Accretion Singularity ─────────────────────────────────────

    private void spawnBlackHoleAccretion(MinecraftClient client, AuraType aura,
                                         double px, double py, double pz, double t) {
        ParticleEffect mainP = getParticle(aura);
        ParticleEffect portalP = ParticleTypes.PORTAL;
        ParticleEffect flameP = ParticleTypes.FLAME;

        int mult = Math.max(1, densityMultiplier);
        int points = 24 * mult;
        double centerY = py + 1.0;
        double discRadius = 0.95;

        // Swirling accretion disc
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2 / points) * i + t * 2.2;
            double r = discRadius + Math.sin(angle * 3 + t * 4) * 0.15;
            double x = px + Math.cos(angle) * r;
            double z = pz + Math.sin(angle) * r;

            emit(client, mainP, x, centerY, z, 0, 0.01, 0);

            // Inward gravitational pull towards core
            if (i % 3 == 0) {
                double vx = (px - x) * 0.08;
                double vz = (pz - z) * 0.08;
                emit(client, portalP, x, centerY + 0.1, z, vx, 0.01, vz);
            }
        }

        // Event Horizon Core
        for (int c = 0; c < 6; c++) {
            double ca = rng.nextDouble() * Math.PI * 2;
            double cr = rng.nextDouble() * 0.25;
            emit(client, flameP, px + Math.cos(ca) * cr, centerY, pz + Math.sin(ca) * cr, 0, 0.02, 0);
        }
    }

    // ── Celestial Orbital Planetary System ───────────────────────────────────

    private void spawnCelestialOrbit(MinecraftClient client, AuraType aura,
                                      double px, double py, double pz, double t) {
        ParticleEffect mainP = getParticle(aura);
        ParticleEffect glowP = ParticleTypes.GLOW;
        ParticleEffect sparkP = ParticleTypes.ELECTRIC_SPARK;

        int mult = Math.max(1, densityMultiplier);
        double centerY = py + 1.15;

        // Central Sun Orb
        for (int i = 0; i < 4; i++) {
            double a = rng.nextDouble() * Math.PI * 2;
            double r = rng.nextDouble() * 0.2;
            emit(client, glowP, px + Math.cos(a) * r, centerY, pz + Math.sin(a) * r, 0, 0, 0);
        }

        // 3 Tilted Planetary Orbits
        double[] radii = {0.6, 0.95, 1.3};
        double[] speeds = {2.2, -1.5, 1.1};
        double[] tilts = {0.2, -0.35, 0.45};

        for (int p = 0; p < radii.length; p++) {
            double rad = radii[p];
            double spd = speeds[p];
            double tilt = tilts[p];

            // Orbit path trace
            int pathPoints = 12 * mult;
            for (int i = 0; i < pathPoints; i++) {
                double angle = (Math.PI * 2 / pathPoints) * i;
                double x = px + Math.cos(angle) * rad;
                double y = centerY + Math.sin(angle) * rad * Math.sin(tilt);
                double z = pz + Math.sin(angle) * rad * Math.cos(tilt);

                emit(client, mainP, x, y, z, 0, 0, 0);
            }

            // Revolving Planet Moon
            double planetAngle = t * spd;
            double px1 = px + Math.cos(planetAngle) * rad;
            double py1 = centerY + Math.sin(planetAngle) * rad * Math.sin(tilt);
            double pz1 = pz + Math.sin(planetAngle) * rad * Math.cos(tilt);

            emit(client, sparkP, px1, py1, pz1, 0, 0.02, 0);
        }
    }

    // ── Ascending 7-Tier Chakra Vortex ───────────────────────────────────────

    private void spawnVortexChakra(MinecraftClient client, AuraType aura,
                                   double px, double py, double pz, double t) {
        ParticleEffect mainP = getParticle(aura);
        ParticleEffect sparkP = ParticleTypes.CRIT;

        int mult = Math.max(1, densityMultiplier);
        int tiers = 7;

        for (int tier = 0; tier < tiers; tier++) {
            double height = py + 0.1 + tier * 0.28;
            double radius = 0.3 + (tier % 2 == 0 ? 0.35 : 0.15);
            double speed = (tier % 2 == 0 ? 1.8 : -1.8);
            int points = 10 * mult;

            for (int i = 0; i < points; i++) {
                double angle = t * speed + (Math.PI * 2 / points) * i;
                double x = px + Math.cos(angle) * radius;
                double z = pz + Math.sin(angle) * radius;

                emit(client, mainP, x, height, z, 0, 0.01, 0);

                if (i % 3 == 0) {
                    emit(client, sparkP, x, height, z, 0, 0.02, 0);
                }
            }
        }
    }

    // ── Cyber Digital Matrix Rain ────────────────────────────────────────────

    private void spawnCyberMatrix(MinecraftClient client, AuraType aura,
                                  double px, double py, double pz, double t) {
        ParticleEffect mainP = getParticle(aura);
        ParticleEffect sparkP = ParticleTypes.ELECTRIC_SPARK;

        int mult = Math.max(1, densityMultiplier);
        int columns = 12 * mult;

        for (int i = 0; i < columns; i++) {
            double angle = (Math.PI * 2 / columns) * i;
            double radius = 0.85;
            double x = px + Math.cos(angle) * radius;
            double z = pz + Math.sin(angle) * radius;

            // Matrix rain drop falling down column
            double dropPhase = (t * 2.5 + i * 0.7) % 2.2;
            double height = py + 2.2 - dropPhase;

            emit(client, mainP, x, height, z, 0, -0.04, 0);

            if (rng.nextFloat() < 0.25f) {
                emit(client, sparkP, x, height, z, 0, -0.02, 0);
            }
        }
    }

    // ── Realistic Human Ground Silhouette Shadow ─────────────────────────────

    private void spawnHumanShadow(MinecraftClient client, AuraType aura, PlayerEntity player,
                                  double px, double py, double pz, double t) {
        ParticleEffect mainP  = ParticleTypes.SMOKE;
        ParticleEffect darkP  = ParticleTypes.SQUID_INK;
        ParticleEffect ashP   = ParticleTypes.ASH;

        int mult = Math.max(1, densityMultiplier);
        double groundY = py + 0.04;

        float yawRad = (float) Math.toRadians(player.getYaw());
        double fwdX = -Math.sin(yawRad);
        double fwdZ =  Math.cos(yawRad);
        double rightX =  Math.cos(yawRad);
        double rightZ =  Math.sin(yawRad);

        // 1. Dual Feet Base Footprints
        for (int foot = -1; foot <= 1; foot += 2) {
            double fx = px + rightX * (foot * 0.18);
            double fz = pz + rightZ * (foot * 0.18);
            for (int i = 0; i < 4 * mult; i++) {
                double a = rng.nextDouble() * Math.PI * 2;
                double r = rng.nextDouble() * 0.18;
                emit(client, darkP, fx + Math.cos(a) * r, groundY, fz + Math.sin(a) * r, 0, 0, 0);
            }
        }

        // 2. Torso Shadow Projection (tilted behind player)
        int torsoSteps = 10 * mult;
        for (int i = 0; i < torsoSteps; i++) {
            double progress = (double) i / torsoSteps; // 0..1 extending behind
            double depth = -progress * 0.75;
            double torsoWidth = 0.42 * (1.0 - progress * 0.25);

            for (int w = -3; w <= 3; w++) {
                double side = (w / 3.0) * (torsoWidth / 2.0);
                double sx = px + fwdX * depth + rightX * side;
                double sz = pz + fwdZ * depth + rightZ * side;

                emit(client, mainP, sx, groundY, sz, 0, 0.005, 0);
                if (i % 2 == 0) {
                    emit(client, ashP, sx, groundY, sz, 0, 0, 0);
                }
            }
        }

        // 3. Head Silhouette Circle (behind torso)
        double headDepth = -0.92;
        double headX = px + fwdX * headDepth;
        double headZ = pz + fwdZ * headDepth;
        int headPoints = 8 * mult;
        for (int i = 0; i < headPoints; i++) {
            double a = (Math.PI * 2 / headPoints) * i;
            double r = rng.nextDouble() * 0.22;
            emit(client, darkP, headX + Math.cos(a) * r, groundY, headZ + Math.sin(a) * r, 0, 0.005, 0);
        }

        // 4. Arms Projection (extending outward from shoulders)
        for (int armSide = -1; armSide <= 1; armSide += 2) {
            for (int a = 1; a <= 4 * mult; a++) {
                double progress = (double) a / (4 * mult);
                double ax = px - fwdX * 0.35 + rightX * (armSide * (0.25 + progress * 0.35));
                double az = pz - fwdZ * 0.35 + rightZ * (armSide * (0.25 + progress * 0.35));
                emit(client, mainP, ax, groundY, az, 0, 0.005, 0);
            }
        }
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private void emit(MinecraftClient client, ParticleEffect effect,
                      double x, double y, double z,
                      double vx, double vy, double vz) {
        if (client.particleManager != null) {
            client.particleManager.addParticle(effect, x, y, z, vx, vy, vz);
        }
    }

    private static ParticleEffect getParticle(AuraType aura) {
        return switch (aura.style) {
            case FLAME   -> ParticleTypes.FLAME;
            case SMOKE   -> ParticleTypes.CAMPFIRE_COSY_SMOKE;
            case SOUL    -> ParticleTypes.SOUL;
            case SPARKLE -> ParticleTypes.END_ROD;
            case DRIP    -> ParticleTypes.DRIPPING_WATER;
            case DRAGON  -> ParticleTypes.WITCH;
            case SPARK   -> ParticleTypes.ELECTRIC_SPARK;
        };
    }
}
