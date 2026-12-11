package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Random;

/** Hieu ung 3D co thoi gian song: vong tron, tru sang, manh vo, vet chem, hon ma. */
final class Effects3D {
    private Effects3D() {}

    private static final int RING = 0, PILLAR = 1, SHARD = 2, SLASH = 3, GHOST = 4;
    private static final Random R = new Random();

    private static final class E {
        int type, style, age, life;
        double x, y, z, vx, vy, vz, a, b, c, d, yaw, off;
    }

    private static final ArrayList<E> LIST = new ArrayList<>();

    private static E make(int type, double x, double y, double z, int life, int delay) {
        E e = new E();
        e.type = type; e.x = x; e.y = y; e.z = z; e.life = Math.max(2, life); e.age = -delay;
        e.off = R.nextDouble() * 2;
        return e;
    }

    private static void add(E e) {
        if (LIST.size() < 160) LIST.add(e);
    }

    static void ring(double x, double y, double z, double r0, double r1, double th, int life, int style, int delay) {
        E e = make(RING, x, y, z, life, delay);
        e.a = r0; e.b = r1; e.c = th; e.style = style;
        add(e);
    }

    static void pillar(double x, double y, double z, double radius, double height, int life, int delay) {
        E e = make(PILLAR, x, y, z, life, delay);
        e.a = radius; e.b = height;
        add(e);
    }

    static void shard(double x, double y, double z, double vx, double vy, double vz, double size, int life) {
        E e = make(SHARD, x, y, z, life, 0);
        e.vx = vx; e.vy = vy; e.vz = vz; e.a = size;
        e.yaw = R.nextDouble() * Math.PI * 2;
        e.d = 0.15 + R.nextDouble() * 0.3;
        add(e);
    }

    static void slash(double x, double y, double z) {
        E e = make(SLASH, x, y, z, 9, 0);
        e.a = 0.55 + R.nextDouble() * 0.25;                 // ban kinh
        e.b = R.nextDouble() * Math.PI * 2;                 // huong ngang
        e.c = (R.nextDouble() - 0.5) * 1.6;                 // nghieng
        add(e);
    }

    static void ghost(double x, double y, double z, int life) {
        E e = make(GHOST, x, y, z, life, 0);
        e.yaw = R.nextDouble() * Math.PI * 2;
        add(e);
    }

    // ------------------------------------------------------------ nguon sinh hieu ung
    static void jumpCircle(double x, double y, double z) {
        Module m = ModuleManager.JUMP;
        ring(x, y, z, 0.3, m.num("Radius"), 0.14, (int) m.num("Duration"), (int) m.num("Circle Type"), 0);
    }

    static void death(LivingEntity le, int effect) {
        double x = le.getX(), y = le.getY(), z = le.getZ();
        if (effect == 0) { // soul rise
            ghost(x, y, z, 50);
            ring(x, y + 0.03, z, 0.2, 1.4, 0.10, 24, 0, 0);
            pillar(x, y, z, 0.3, 3.0, 34, 0);
        } else if (effect == 1) { // shatter
            for (int i = 0; i < 22; i++) {
                double a = R.nextDouble() * Math.PI * 2, sp = 0.06 + R.nextDouble() * 0.12;
                shard(x, y + le.getHeight() * 0.5, z, Math.cos(a) * sp, 0.1 + R.nextDouble() * 0.18,
                        Math.sin(a) * sp, 0.06 + R.nextDouble() * 0.08, 30 + R.nextInt(14));
            }
            ring(x, y + 0.03, z, 0.2, 1.8, 0.12, 20, 0, 0);
        } else { // shockwave
            ring(x, y + 0.03, z, 0.2, 2.4, 0.12, 22, 0, 0);
            ring(x, y + 0.03, z, 0.2, 2.4, 0.12, 22, 0, 5);
            ring(x, y + 0.03, z, 0.2, 2.4, 0.12, 22, 0, 10);
            pillar(x, y, z, 0.25, 4.0, 22, 0);
            for (int i = 0; i < 8; i++) {
                double a = R.nextDouble() * Math.PI * 2, sp = 0.05 + R.nextDouble() * 0.1;
                shard(x, y + 0.2, z, Math.cos(a) * sp, 0.12 + R.nextDouble() * 0.14, Math.sin(a) * sp, 0.06, 26);
            }
        }
    }

    static void hit(Entity t) {
        Module m = ModuleManager.HIT;
        int mode = (int) m.num("Hit Effect");
        double x = t.getX(), y = t.getY() + t.getHeight() * 0.6, z = t.getZ();
        if (mode == 0 || mode == 2) slash(x, y, z);
        if (mode == 1 || mode == 2) {
            int n = (int) m.num("Amount");
            for (int i = 0; i < n; i++) {
                double th = R.nextDouble() * Math.PI * 2, ph = Math.acos(2 * R.nextDouble() - 1);
                double sp = 0.08 + R.nextDouble() * 0.14;
                shard(x, y, z, Math.sin(ph) * Math.cos(th) * sp, Math.cos(ph) * sp + 0.04,
                        Math.sin(ph) * Math.sin(th) * sp, 0.04 + R.nextDouble() * 0.05, 14 + R.nextInt(8));
            }
        }
    }

    // ------------------------------------------------------------ cap nhat moi tick
    static void update() {
        for (E e : LIST) {
            e.age++;
            if (e.age <= 0) continue;
            if (e.type == SHARD) {
                e.x += e.vx; e.y += e.vy; e.z += e.vz;
                e.vy -= 0.025;
                e.vx *= 0.97; e.vz *= 0.97;
            } else if (e.type == GHOST) {
                e.y += 0.035;
            }
        }
        LIST.removeIf(e -> e.age >= e.life);
    }

    // ------------------------------------------------------------ ve
    static void render(DrawContext c, FxRender.Cam cam, double frac) {
        if (LIST.isEmpty()) return;
        Mesh m = new Mesh(c, cam);
        for (E e : LIST) {
            if (e.age < 0) continue;
            double u = Math.max(0, Math.min(1, (e.age + frac) / e.life));
            switch (e.type) {
                case RING -> drawRing(m, e, u);
                case PILLAR -> drawPillar(m, e, u);
                case SHARD -> drawShard(m, e, u);
                case SLASH -> drawSlash(m, e, u);
                default -> drawGhost(m, e, u);
            }
        }
        m.flush();
    }

    private static double[] pt(double x, double y, double z, double a, double rad) {
        return new double[]{x + Math.cos(a) * rad, y, z + Math.sin(a) * rad};
    }

    private static void annulus(Mesh m, double x, double y, double z, double R0, double th, float al, double off) {
        int n = 36;
        for (int i = 0; i < n; i++) {
            double a0 = i * Math.PI * 2 / n, a1 = (i + 1) * Math.PI * 2 / n;
            double[] o0 = pt(x, y, z, a0, R0 + th / 2), o1 = pt(x, y, z, a1, R0 + th / 2);
            double[] i0 = pt(x, y, z, a0, Math.max(0.01, R0 - th / 2)), i1 = pt(x, y, z, a1, Math.max(0.01, R0 - th / 2));
            int rgb = Models.acc(i / (double) n * 2 + off);
            m.tri(o0, o1, i1, rgb, al);
            m.tri(o0, i1, i0, rgb, al);
        }
    }

    private static void drawRing(Mesh m, E e, double u) {
        if (e.style == 2) { // pulse: 3 vong lech pha
            for (int k = 0; k < 3; k++) {
                double uk = u - k * 0.18;
                if (uk < 0 || uk > 1) continue;
                double rk = e.a + (e.b - e.a) * (1 - Math.pow(1 - uk, 2.2));
                annulus(m, e.x, e.y, e.z, rk, e.c * (1 - 0.5 * uk), (float) Math.pow(1 - uk, 1.4) * 0.95f, k * 0.4);
            }
            return;
        }
        double ease = 1 - Math.pow(1 - u, 2.2);
        double r0 = e.a + (e.b - e.a) * ease;
        float al = (float) Math.pow(1 - u, 1.4);
        double th = e.c * (1 - 0.5 * u);
        annulus(m, e.x, e.y, e.z, r0, th, al * 0.95f, 0);
        annulus(m, e.x, e.y + 0.005, e.z, r0, th * 3.2, al * 0.18f, 0.3);
        if (e.style == 1) { // rune
            annulus(m, e.x, e.y, e.z, r0 * 0.78, th * 0.55, al * 0.9f, 0.6);
            double rot = u * 3.0;
            for (int i = 0; i < 12; i++) {
                double a = rot + i * Math.PI / 6;
                double[] p1 = pt(e.x, e.y, e.z, a - 0.05, r0 * 0.8), p2 = pt(e.x, e.y, e.z, a + 0.05, r0 * 0.8);
                double[] p3 = pt(e.x, e.y, e.z, a, r0 * 0.97);
                m.tri(p1, p2, p3, Models.acc(i / 12.0 * 2), al);
            }
            double rot2 = -u * 2.0;
            for (int i = 0; i < 6; i++) {
                double[] a = pt(e.x, e.y + 0.01, e.z, rot2 + i * Math.PI / 3, r0 * 0.78);
                double[] b = pt(e.x, e.y + 0.01, e.z, rot2 + (i + 2) * Math.PI / 3, r0 * 0.78);
                m.line(a, b, Models.mix(Models.acc(i * 0.3), 0xFFFFFF, 0.4), al, 0.02);
            }
        }
    }

    private static void drawPillar(Mesh m, E e, double u) {
        int sides = 8, segs = 6;
        double r = e.a * (1 - 0.5 * u), h = e.b * (0.4 + 0.6 * Math.min(1, u * 3));
        for (int s = 0; s < segs; s++) {
            double y0 = e.y + s * h / segs, y1 = e.y + (s + 1) * h / segs;
            float al = (float) ((1 - s / (double) segs) * (1 - u) * 0.6);
            for (int i = 0; i < sides; i++) {
                double a0 = i * Math.PI * 2 / sides, a1 = (i + 1) * Math.PI * 2 / sides;
                int rgb = Models.mix(Models.acc(i / (double) sides * 2 + e.off), 0xFFFFFF, 0.35);
                double[] p0 = pt(e.x, y0, e.z, a0, r), p1 = pt(e.x, y0, e.z, a1, r);
                double[] p2 = pt(e.x, y1, e.z, a1, r), p3 = pt(e.x, y1, e.z, a0, r);
                m.quad(p0, p1, p2, p3, rgb, al);
            }
        }
    }

    private static void drawShard(Mesh m, E e, double u) {
        Mesh.Xf xf = new Mesh.Xf(e.x + e.vx * 0, e.y, e.z, e.yaw, 1.0);
        float al = (float) (1 - u * u);
        int rgb = Models.mix(Models.acc(e.off), 0xFFFFFF, 0.2);
        m.part(xf, 0, 0, 0, 0, 0, 0, e.a, e.a * 1.4, e.a, e.d * (e.age + 1), e.d * 0.6 * (e.age + 1), rgb, al);
    }

    private static void drawSlash(Mesh m, E e, double u) {
        double grow = Math.min(1, u / 0.4);
        double a0 = -1.2, a1 = a0 + 2.4 * grow;
        double cphi = Math.cos(e.b), sphi = Math.sin(e.b);
        double[] e1 = {cphi, 0, sphi};
        double cps = Math.cos(e.c), sps = Math.sin(e.c);
        double[] e2 = {-sphi * sps, cps, cphi * sps};
        int n = 14;
        float al = (float) Math.pow(1 - u, 1.5);
        double w = 0.16 * e.a;
        double[] pi = null, po = null;
        for (int i = 0; i <= n; i++) {
            double k = i / (double) n;
            double a = a0 + (a1 - a0) * k;
            double ro = e.a, ri = e.a - w * Math.sin(Math.PI * k);
            double ca = Math.cos(a), sa = Math.sin(a);
            double[] o = {e.x + (e1[0] * ca + e2[0] * sa) * ro, e.y + (e1[1] * ca + e2[1] * sa) * ro, e.z + (e1[2] * ca + e2[2] * sa) * ro};
            double[] in = {e.x + (e1[0] * ca + e2[0] * sa) * ri, e.y + (e1[1] * ca + e2[1] * sa) * ri, e.z + (e1[2] * ca + e2[2] * sa) * ri};
            if (pi != null) {
                int rgb = Models.mix(Models.acc(k * 2 + e.off), 0xFFFFFF, 0.55);
                m.quad(po, o, in, pi, rgb, al);
                m.line(po, o, 0xFFFFFF, al, 0.03);
            }
            pi = in;
            po = o;
        }
    }

    private static void drawGhost(Mesh m, E e, double u) {
        Mesh.Xf xf = new Mesh.Xf(e.x, e.y, e.z, e.yaw + u * 1.5, 1.0);
        Pets.ghost(m, xf, e.age, true, (float) Math.max(0.05, 0.85 * (1 - u * u)));
    }
}
