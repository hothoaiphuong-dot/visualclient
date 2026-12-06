package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Cac hieu ung visual dung hat (particle) o phia client.
 * Khong gui packet, khong thay doi gameplay / co che game.
 */
public final class Fx {
    public static final String[] STYLES = {"Dust (Theme)", "End Rod", "Flame", "Soul Fire", "Hearts"};

    private static final Random R = new Random();
    private static final Set<Integer> DEAD = new HashSet<>();
    private static int tick;
    private static double phase;

    // Hinh dang 1 canh (x = ra ngoai, y = len/xuong)
    static final double[][] WING = {
            {0.1, 0.1}, {0.4, 0.4}, {0.8, 0.65}, {1.2, 0.75}, {1.6, 0.7}, {1.9, 0.5},
            {1.7, 0.2}, {1.4, 0.25}, {1.45, -0.1}, {1.1, 0.0}, {1.1, -0.35}, {0.75, -0.2},
            {0.7, -0.6}, {0.4, -0.4}, {0.2, -0.7}, {0.1, -0.3}
    };

    private Fx() {}

    // ------------------------------------------------------------ helpers
    private static int style(Module m) {
        return (int) m.num("Style");
    }

    private static float f(Module m, String n) {
        return (float) m.num(n);
    }

    private static int col(float off) {
        return Gfx.accent(off) & 0xFFFFFF;
    }

    public static long ticks;

    private static void spawn(MinecraftClient mc, int style, double x, double y, double z,
                              double vx, double vy, double vz, int rgb, float scale, int life) {
        if ((int) ModuleManager.THEME.num("Effect Engine") == 0) { // Overlay: tu ve len man hinh
            FxRender.add(style, x, y, z, vx, vy, vz, rgb, scale, life);
            return;
        }
        ParticleEffect e = switch (style) {
            case 1 -> ParticleTypes.END_ROD;
            case 2 -> ParticleTypes.FLAME;
            case 3 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 4 -> ParticleTypes.HEART;
            default -> new DustParticleEffect(rgb & 0xFFFFFF, scale);
        };
        Particle p = mc.particleManager.addParticle(e, x, y, z, vx, vy, vz);
        if (p != null && life > 0) p.setMaxAge(life);
    }

    // ------------------------------------------------------------ tick
    public static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null || mc.isPaused()) return;
        tick++;
        ticks++;
        phase += 0.35;
        FxRender.lastTick = System.nanoTime();
        FxRender.update();
        if (ModuleManager.THEME.bool("Debug Info") && tick % 100 == 1 && mc.player != null) {
            Vec3d lk = mc.player.getRotationVec(1f);
            spawn(mc, 0, mc.player.getX() + lk.x * 3, mc.player.getEyeY() + lk.y * 3,
                    mc.player.getZ() + lk.z * 3, 0, 0, 0, 0xFFE14A, 2.5f, 100);
        }
        ClientPlayerEntity p = mc.player;

        if (ModuleManager.DEATH.enabled) deaths(mc);
        if (p.isSpectator()) return;

        if (ModuleManager.TRAIL.enabled) trail(mc, p);
        if (ModuleManager.AURA.enabled) handAura(mc, p);
        if (ModuleManager.HALO.enabled) halo(mc, p);
        if (ModuleManager.WINGS.enabled) wings(mc, p);
        if (ModuleManager.RINGS.enabled) stepRings(mc, p);
        if (ModuleManager.FLIES.enabled) fireflies(mc, p);
    }

    // ------------------------------------------------------------ player trail
    private static boolean firstPerson(MinecraftClient mc) {
        return mc.options.getPerspective().isFirstPerson();
    }

    private static void trail(MinecraftClient mc, ClientPlayerEntity p) {
        Module m = ModuleManager.TRAIL;
        Vec3d v = p.getVelocity();
        boolean moving = v.horizontalLength() > 0.03 || (!p.isOnGround() && v.lengthSquared() > 0.01);
        if (!moving) return;
        int n = (int) m.num("Density");
        boolean fp = firstPerson(mc) && m.bool("First Person");
        double hl = Math.max(0.0001, v.horizontalLength());
        double dx = v.x / hl, dz = v.z / hl; // huong di chuyen
        for (int i = 0; i < n; i++) {
            if (fp) {
                // goc nhin thu nhat: hat nam o hai ben phia truoc, bay vut qua man hinh khi ban chay
                double side = R.nextBoolean() ? 1 : -1;
                double ahead = 1.0 + R.nextDouble() * 1.8, lat = 0.5 + R.nextDouble() * 1.0;
                spawn(mc, style(m),
                        p.getX() + dx * ahead - dz * lat * side,
                        p.getEyeY() - 0.8 + R.nextDouble() * 1.0,
                        p.getZ() + dz * ahead + dx * lat * side,
                        0, 0, 0, col(R.nextFloat() * 2f), f(m, "Size") * 0.8f, 14);
            } else {
                spawn(mc, style(m),
                        p.getX() + (R.nextDouble() - 0.5) * 0.5,
                        p.getY() + 0.1 + R.nextDouble() * 1.0,
                        p.getZ() + (R.nextDouble() - 0.5) * 0.5,
                        0, 0.01, 0, col(R.nextFloat() * 2f), f(m, "Size"), 0);
            }
        }
    }

    // ------------------------------------------------------------ hand aura
    private static void handAura(MinecraftClient mc, ClientPlayerEntity p) {
        Module m = ModuleManager.AURA;
        Vec3d look = p.getRotationVec(1f);
        double yaw = Math.toRadians(p.getYaw());
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
        double side = p.getMainArm() == Arm.RIGHT ? 1 : -1;
        Vec3d eye = p.getEyePos();
        double hx = eye.x + look.x * 0.5 + rx * 0.38 * side;
        double hy = eye.y + look.y * 0.5 - 0.32;
        double hz = eye.z + look.z * 0.5 + rz * 0.38 * side;
        int n = (int) m.num("Density");
        for (int i = 0; i < n; i++) {
            double a = phase * 2 + i * Math.PI * 2 / n;
            double r = 0.13;
            spawn(mc, style(m),
                    hx + rx * Math.cos(a) * r,
                    hy + Math.sin(a) * r,
                    hz + rz * Math.cos(a) * r,
                    0, 0.004, 0, col(i * 0.3f), f(m, "Size") * 0.8f, 6);
        }
    }

    // ------------------------------------------------------------ halo
    private static void halo(MinecraftClient mc, ClientPlayerEntity p) {
        Module m = ModuleManager.HALO;
        if (m.bool("Model")) return; // model 3D duoc ve rieng
        int n = (int) m.num("Points");
        boolean fp = firstPerson(mc) && m.bool("First Person");
        // goc nhin thu nhat: vong lon hon, nam phia tren tam nhin nen luon thay o mep tren man hinh
        double r = fp ? Math.max(0.9, m.num("Radius") * 2.2) : m.num("Radius");
        double y = fp ? p.getEyeY() + 0.45 : p.getY() + p.getHeight() + m.num("Height");
        for (int i = 0; i < n; i++) {
            double a = phase * 0.6 + i * Math.PI * 2 / n;
            spawn(mc, style(m),
                    p.getX() + Math.cos(a) * r, y, p.getZ() + Math.sin(a) * r,
                    0, 0, 0, col(i / (float) n * 2f), f(m, "Size") * (fp ? 0.7f : 1f), 4);
        }
    }

    // ------------------------------------------------------------ wings
    private static void wings(MinecraftClient mc, ClientPlayerEntity p) {
        Module m = ModuleManager.WINGS;
        if (m.bool("Model")) return; // model 3D duoc ve rieng
        boolean fp = firstPerson(mc) && m.bool("First Person");
        int n = (int) m.num("Density");
        if (fp) n = Math.max(3, n / 2);
        float size = f(m, "Size");
        double yaw = Math.toRadians(fp ? p.getYaw() : p.getBodyYaw());
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
        boolean sneak = p.isSneaking();
        double base = fp ? 0.15 : (sneak ? 0.15 : 0.55);
        double amp = p.isOnGround() ? 0.15 : 0.45;
        double ang = base + amp * Math.sin(tick * 0.12 * m.num("Flap Speed"));
        double cy = fp ? p.getEyeY() - 0.75 : p.getY() + (sneak ? 1.1 : 1.3);

        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < n; i++) {
                int s = R.nextInt(WING.length);
                double[] a = WING[s], b = WING[(s + 1) % WING.length];
                double t = R.nextDouble();
                double px = a[0] + (b[0] - a[0]) * t;
                double py = a[1] + (b[1] - a[1]) * t;
                if (R.nextFloat() < 0.45f) { // to day canh
                    double k = 0.25 + 0.75 * R.nextDouble();
                    px = 0.1 + (px - 0.1) * k;
                    py *= k;
                }
                double out = px * size;
                double wx, back;
                if (fp) { // goc nhin thu nhat: canh nam o hai ben, hoi lech ra phia truoc de luon vao tam nhin
                    wx = side * (0.55 + out * Math.cos(ang));
                    back = -1.4 + out * Math.sin(ang);
                } else {
                    wx = side * (0.18 + out * Math.cos(ang));
                    back = 0.18 + out * Math.sin(ang);
                }
                spawn(mc, style(m),
                        p.getX() + rx * wx - fx * back,
                        cy + py * size,
                        p.getZ() + rz * wx - fz * back,
                        0, 0, 0, col((float) px * 0.8f), (fp ? 0.55f : 0.8f) * size, 4);
            }
        }
    }

    // ------------------------------------------------------------ step rings
    private static void stepRings(MinecraftClient mc, ClientPlayerEntity p) {
        Module m = ModuleManager.RINGS;
        if (!p.isOnGround()) return;
        if (m.bool("Only Sprinting") && !p.isSprinting()) return;
        if (p.getVelocity().horizontalLength() < 0.05) return;
        if (tick % (p.isSprinting() ? 4 : 7) != 0) return;
        float size = f(m, "Size");
        int pts = 14;
        for (int i = 0; i < pts; i++) {
            double a = i * Math.PI * 2 / pts;
            spawn(mc, style(m), p.getX(), p.getY() + 0.05, p.getZ(),
                    Math.cos(a) * 0.07 * size, 0.0, Math.sin(a) * 0.07 * size,
                    col(i / (float) pts * 2f), 0.8f, 10);
        }
    }

    // ------------------------------------------------------------ fireflies
    private static void fireflies(MinecraftClient mc, ClientPlayerEntity p) {
        Module m = ModuleManager.FLIES;
        int n = (int) m.num("Density");
        for (int i = 0; i < n; i++) {
            spawn(mc, style(m),
                    p.getX() + (R.nextDouble() - 0.5) * 14,
                    p.getY() - 0.5 + R.nextDouble() * 4.5,
                    p.getZ() + (R.nextDouble() - 0.5) * 14,
                    (R.nextDouble() - 0.5) * 0.01, 0.004 + R.nextDouble() * 0.006, (R.nextDouble() - 0.5) * 0.01,
                    col(R.nextFloat() * 2f), 0.7f, 30 + R.nextInt(30));
        }
    }

    // ------------------------------------------------------------ death animation
    private static void deaths(MinecraftClient mc) {
        Module m = ModuleManager.DEATH;
        double range = m.num("Range");
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le)) continue;
            if (le.deathTime <= 0 || !DEAD.add(le.getId())) continue;
            if (m.bool("Players Only") && !(e instanceof PlayerEntity)) continue;
            if (e.squaredDistanceTo(mc.player) > range * range) continue;
            death(mc, le, m);
        }
        if (DEAD.size() > 256) DEAD.clear();
    }

    private static void death(MinecraftClient mc, LivingEntity le, Module m) {
        double cx = le.getX(), cz = le.getZ(), by = le.getY();
        double cy = by + le.getHeight() * 0.5;
        int st = style(m);
        int effect = (int) m.num("Effect");
        if (effect == 0) { // soul rise: xoan oc bay len
            for (int i = 0; i < 56; i++) {
                double t = i / 56.0, a = t * Math.PI * 6, r = 0.55 * (1 - t * 0.5);
                spawn(mc, st, cx + Math.cos(a) * r, by + t * 2.4, cz + Math.sin(a) * r,
                        0, 0.04, 0, col((float) t * 2f), 1f, 0);
            }
        } else if (effect == 1) { // burst: no hinh cau
            for (int i = 0; i < 80; i++) {
                double th = R.nextDouble() * Math.PI * 2, ph = Math.acos(2 * R.nextDouble() - 1);
                double sp = 0.12 + R.nextDouble() * 0.18;
                spawn(mc, st, cx, cy, cz,
                        Math.sin(ph) * Math.cos(th) * sp, Math.cos(ph) * sp + 0.05, Math.sin(ph) * Math.sin(th) * sp,
                        col(R.nextFloat() * 2f), 1f, 0);
            }
        } else { // ring wave: vong song lan ra
            for (int i = 0; i < 48; i++) {
                double a = i * Math.PI * 2 / 48;
                spawn(mc, st, cx, by + 0.1, cz, Math.cos(a) * 0.18, 0.02, Math.sin(a) * 0.18,
                        col(i / 48f * 2f), 1f, 0);
            }
        }
    }

    // ------------------------------------------------------------ hit sparks
    public static void hit(Entity target) {
        Module m = ModuleManager.HIT;
        if (m == null || !m.enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) return;
        int n = (int) m.num("Amount");
        double cy = target.getY() + target.getHeight() * 0.6;
        for (int i = 0; i < n; i++) {
            double th = R.nextDouble() * Math.PI * 2, ph = Math.acos(2 * R.nextDouble() - 1);
            double sp = 0.1 + R.nextDouble() * 0.2;
            spawn(mc, style(m), target.getX(), cy, target.getZ(),
                    Math.sin(ph) * Math.cos(th) * sp, Math.cos(ph) * sp, Math.sin(ph) * Math.sin(th) * sp,
                    col(R.nextFloat() * 2f), 0.9f, 0);
        }
    }
}
