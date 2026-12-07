package dev.visual.client.fx;

import dev.visual.client.Perf;
import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Model 3D cho Wings va Halo: tao tu cac tam giac to day (mang canh, long vu, tinh the) + xuong,
 * chieu len man hinh moi frame. Chi hien o goc nhin thu ba.
 */
final class Models {
    private Models() {}

    static void render(DrawContext c, MinecraftClient mc, FxRender.Cam cam, double frac) {
        ClientPlayerEntity p = mc.player;
        if (p == null || p.isSpectator() || p.isInvisible()) return;
        if (mc.options.getPerspective().isFirstPerson()) return; // khong hien o goc nhin thu nhat
        if (ModuleManager.WINGS.enabled) wings(c, cam, frac, p);
        if (ModuleManager.HALO.enabled) halo(c, cam, frac, p);
    }

    // ------------------------------------------------------------ tien ich mau / hinh hoc
    private static int acc(double x) {
        return Gfx.accent((float) x * 0.5f) & 0xFFFFFF;
    }

    private static int mix(int a, int b, double t) {
        return Gfx.lerp(0xFF000000 | a, 0xFF000000 | b, (float) t) & 0xFFFFFF;
    }

    private static double[] lerp3(double[] a, double[] b, double t) {
        return new double[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    // ------------------------------------------------------------ Rig: 1 canh (khong gian canh -> the gioi)
    private static final class Rig {
        final DrawContext c;
        final FxRender.Cam cam;
        final int side, step;
        final double size, ang, t, wave, fx, fz, rx, rz, cy;
        final float alpha;
        final boolean glow;

        Rig(DrawContext c, FxRender.Cam cam, int side, double size, double ang, double t, double wave,
            float alpha, double cy) {
            this.c = c; this.cam = cam; this.side = side; this.size = size; this.ang = ang; this.t = t;
            this.wave = wave; this.alpha = alpha; this.cy = cy;
            this.fx = cam.bfx; this.fz = cam.bfz; this.rx = cam.brx; this.rz = cam.brz;
            this.step = Perf.modelLow() ? 2 : 1;
            this.glow = Perf.glowLevel() > 0 && !Perf.modelLow();
        }

        /** px = ra ngoai, py = len, pz = do day (ra sau). Co song lan truyen ve phia dau canh. */
        double[] P(double px, double py, double pz) {
            double a = ang + wave * 0.10 * px * Math.sin(t - px * 1.1);
            double ca = Math.cos(a), sa = Math.sin(a);
            double lat = side * (0.18 + px * size * ca - pz * size * sa);
            double back = 0.18 + px * size * sa + pz * size * ca;
            return new double[]{cam.feetX + rx * lat - fx * back, cy + py * size, cam.feetZ + rz * lat - fz * back};
        }

        void tri(double[] a, double[] b, double[] d, int rgb, float al) {
            FxRender.tri(c, cam, a, b, d, rgb, Math.min(1f, al * alpha), step);
        }

        void edge(double[] a, double[] b, int rgb, float al, double th) {
            if (glow) FxRender.line(c, cam, a, b, rgb, 0.18f * alpha, th * 3.2);
            FxRender.line(c, cam, a, b, rgb, Math.min(1f, al), th);
        }
    }

    private static void wings(DrawContext c, FxRender.Cam cam, double frac, ClientPlayerEntity p) {
        Module m = ModuleManager.WINGS;
        int type = (int) m.num("Wing Type");
        double wave = m.num("Animation");
        boolean sneak = p.isSneaking();
        double base = sneak ? 0.2 : 0.5;
        double amp = p.isOnGround() ? 0.15 : 0.45;
        double t = (Fx.ticks + frac) * 0.12 * m.num("Flap Speed");
        double ang = base + amp * Math.sin(t) * Math.max(0.3, wave);
        double cy = cam.feetY + (sneak ? 1.1 : 1.3);
        float alpha = (float) (m.num("Opacity") / 100.0);
        for (int side = -1; side <= 1; side += 2) {
            Rig r = new Rig(c, cam, side, m.num("Size"), ang, t, wave, alpha, cy);
            switch (type) {
                case 0 -> dragon(r, t);
                case 1 -> shadow(r, t);
                case 2 -> angel(r, t);
                case 3 -> butterfly(r, t);
                default -> crystal(r, t);
            }
        }
    }

    // ------------------------------------------------------------ DRAGON: canh doi, xuong + mang + 5 ngon
    private static void dragon(Rig r, double t) {
        double s = 0.8, w = r.wave;
        double wy = 0.85 * s + 0.15 * w * Math.sin(t - 0.5);
        double[] S = r.P(0.05, 0.05, 0);
        double[] E = r.P(0.8 * s, 0.55 * s + 0.1 * w * Math.sin(t), 0.04);
        double[] Wr = r.P(1.6 * s, wy, 0.08);
        double[] deg = {35, 10, -18, -48, -78};
        double[] len = {1.7, 1.9, 1.8, 1.5, 1.0};
        double fold = 0.88 + 0.12 * w * Math.sin(t - 0.8);
        double[][] tip = new double[5][];
        for (int k = 0; k < 5; k++) {
            double a = Math.toRadians(deg[k] + 7 * w * Math.sin(t * 1.1 + k * 0.8));
            double L = len[k] * s * fold;
            tip[k] = r.P(1.6 * s + Math.cos(a) * L, wy + Math.sin(a) * L,
                    0.08 - 0.12 * k + 0.15 * w * Math.sin(t - 0.4 - k * 0.3));
        }
        int memb = mix(acc(0.3), 0x000000, 0.5);
        double[] S2 = r.P(0.05, -0.85 * s, 0);
        r.tri(S, Wr, tip[4], memb, 0.78f);
        r.tri(S, tip[4], S2, memb, 0.78f);
        for (int k = 0; k < 4; k++) {
            double[] mid = lerp3(lerp3(tip[k], tip[k + 1], 0.5), Wr, 0.25);
            int col = (k % 2 == 0) ? memb : mix(memb, acc(0.6), 0.25);
            r.tri(Wr, tip[k], mid, col, 0.8f);
            r.tri(Wr, mid, tip[k + 1], col, 0.8f);
            r.edge(tip[k], mid, acc(k * 0.3), 0.9f, 0.025);
            r.edge(mid, tip[k + 1], acc(k * 0.3 + 0.15), 0.9f, 0.025);
        }
        r.edge(S, E, acc(0), 0.95f, 0.04);
        r.edge(E, Wr, acc(0.2), 0.95f, 0.04);
        for (int k = 0; k < 5; k++) r.edge(Wr, tip[k], acc(0.1 * k), 0.95f, 0.03);
        r.edge(tip[4], S2, acc(1), 0.7f, 0.02);
    }

    // ------------------------------------------------------------ long vu (dung chung)
    private static void feather(Rig r, double sx, double sy, double deg, double len, double w, double curve,
                                double z, int fill, float fa, int edge) {
        double a = Math.toRadians(deg), dx = Math.cos(a), dy = Math.sin(a), qx = -dy, qy = dx;
        double[] b1 = r.P(sx + qx * w / 2, sy + qy * w / 2, z), b2 = r.P(sx - qx * w / 2, sy - qy * w / 2, z);
        double mx = sx + dx * len * 0.5 + qx * curve * 0.35, my = sy + dy * len * 0.5 + qy * curve * 0.35;
        double[] m1 = r.P(mx + qx * w * 0.45, my + qy * w * 0.45, z);
        double[] m2 = r.P(mx - qx * w * 0.45, my - qy * w * 0.45, z);
        double[] tp = r.P(sx + dx * len + qx * curve, sy + dy * len + qy * curve, z);
        r.tri(b1, b2, m2, fill, fa);
        r.tri(b1, m2, m1, fill, fa);
        r.tri(m1, m2, tp, fill, fa);
        r.edge(b1, m1, edge, 0.8f, 0.02);
        r.edge(m1, tp, edge, 0.95f, 0.025);
        r.edge(b2, m2, edge, 0.55f, 0.015);
        r.edge(m2, tp, edge, 0.7f, 0.02);
    }

    // ------------------------------------------------------------ SHADOW: luoi dao den + boi khoi
    private static void shadow(Rig r, double t) {
        double w = r.wave;
        for (int i = 0; i < 6; i++) { // vet khoi phia duoi
            double u = i / 5.0;
            double deg = -95 + 70 * u + 6 * w * Math.sin(t * 1.1 + i);
            double len = 1.3 + 0.5 * Math.sin(u * 3) + 0.1 * w * Math.sin(t + i);
            feather(r, 0.05, -0.05, deg, len, 0.2, 0.3 * (0.7 + 0.3 * Math.sin(t * 0.9 + i)),
                    -0.1 - i * 0.01, mix(acc(0.5), 0x000000, 0.85), 0.5f, acc(0.4 + u * 0.4));
        }
        for (int i = 0; i < 9; i++) { // luoi dao chinh
            double u = i / 8.0;
            double deg = -45 + 135 * u + 5 * w * Math.sin(t * 1.2 + i * 0.8);
            double len = (1.2 + 1.5 * Math.sin(u * Math.PI)) * 0.95 + 0.06 * w * Math.sin(t + i);
            double wd = 0.18 + 0.06 * Math.sin(u * 3);
            feather(r, 0.05, 0.05, deg, len, wd, 0.45 * (1 - 0.4 * u) * (0.8 + 0.3 * Math.sin(t * 0.9 + i)),
                    i * 0.03, mix(acc(u), 0x000000, 0.8), 0.92f, acc(u));
        }
    }

    // ------------------------------------------------------------ ANGEL: 3 hang long vu
    private static void angel(Rig r, double t) {
        double w = r.wave;
        for (int row = 0; row < 3; row++) {
            int n = 7 - row;
            double len0 = 2.3 - row * 0.55;
            for (int i = 0; i < n; i++) {
                double u = i / (n - 1.0);
                double deg = -35 + 115 * u + 4 * w * Math.sin(t + row * 0.6 + i * 0.4);
                double len = len0 * (0.75 + 0.25 * Math.sin(u * 3.0 + 0.5));
                feather(r, 0.05, 0.05 - row * 0.05, deg, len, 0.34 - row * 0.05, 0.12,
                        row * 0.05 + i * 0.005, mix(0xFFFFFF, acc(u), 0.2 + 0.12 * row), 0.95f,
                        mix(acc(u), 0xFFFFFF, 0.4));
            }
        }
    }

    // ------------------------------------------------------------ BUTTERFLY: 4 thuy
    private static void butterfly(Rig r, double t) {
        double w = r.wave;
        double f = 1.0 - 0.18 * w * (0.5 + 0.5 * Math.sin(t * 1.6));
        double[][] U = {{0.35, 0.15}, {0.9, 0.85}, {1.7, 1.45}, {2.3, 1.3}, {2.4, 0.65}, {1.9, 0.15}};
        double[][] L = {{1.9, 0.0}, {1.95, -0.6}, {1.3, -1.3}, {0.7, -1.35}, {0.3, -0.7}};
        double[] hub = r.P(0.05, 0.05, 0);
        double[][] pu = new double[U.length][], pl = new double[L.length][];
        for (int i = 0; i < U.length; i++) pu[i] = r.P(U[i][0] * f, U[i][1], 0.05 * Math.sin(t + i));
        for (int i = 0; i < L.length; i++) pl[i] = r.P(L[i][0] * f, L[i][1], 0.05 * Math.sin(t + i + 1));
        for (int i = 0; i < U.length - 1; i++) r.tri(hub, pu[i], pu[i + 1], mix(acc(i * 0.25), 0x000000, 0.15), 0.85f);
        r.tri(hub, pu[U.length - 1], pl[0], mix(acc(1.2), 0x000000, 0.2), 0.85f);
        for (int i = 0; i < L.length - 1; i++) r.tri(hub, pl[i], pl[i + 1], mix(acc(1.0 + i * 0.2), 0xFFFFFF, 0.1), 0.85f);
        for (int i = 0; i < U.length; i++) {
            r.edge(pu[i], pu[(i + 1) % U.length], acc(i * 0.25), 0.95f, 0.028);
            r.edge(hub, pu[i], acc(i * 0.25), 0.4f, 0.014);
        }
        for (int i = 0; i < L.length - 1; i++) {
            r.edge(pl[i], pl[i + 1], acc(1.0 + i * 0.2), 0.95f, 0.028);
            r.edge(hub, pl[i], acc(1.0 + i * 0.2), 0.4f, 0.014);
        }
        double[][] spot = {{U[3][0] - 0.05, U[3][1] - 0.3}, {U[4][0] - 0.2, U[4][1] - 0.15}};
        for (double[] sp : spot) {
            r.tri(r.P(sp[0] * f - 0.1, sp[1], 0.02), r.P(sp[0] * f + 0.1, sp[1], 0.02), r.P(sp[0] * f, sp[1] + 0.14, 0.02),
                    0xFFFFFF, 0.8f);
        }
    }

    // ------------------------------------------------------------ CRYSTAL: manh tinh the troi noi
    private static void crystal(Rig r, double t) {
        double w = r.wave;
        for (int i = 0; i < 7; i++) {
            double u = i / 6.0;
            double bob = 0.06 * w * Math.sin(t * 0.9 + i * 1.3);
            double deg = -40 + 125 * u + 4 * w * Math.sin(t * 0.8 + i);
            double len = (1.1 + 1.3 * Math.sin(u * Math.PI * 0.9 + 0.2)) * (1 + 0.05 * w * Math.sin(t + i));
            double wd = 0.22;
            double a = Math.toRadians(deg), dx = Math.cos(a), dy = Math.sin(a), qx = -dy, qy = dx;
            double sx = 0.05, sy = 0.05 + bob;
            double[] base = r.P(sx, sy, 0);
            double[] left = r.P(sx + dx * len * 0.38 + qx * wd, sy + dy * len * 0.38 + qy * wd, 0.03);
            double[] right = r.P(sx + dx * len * 0.38 - qx * wd, sy + dy * len * 0.38 - qy * wd, 0.03);
            double[] tp = r.P(sx + dx * len, sy + dy * len, 0.06);
            r.tri(base, left, right, mix(acc(u), 0x000000, 0.35), 0.7f);
            r.tri(left, tp, right, mix(acc(u), 0xFFFFFF, 0.25), 0.8f);
            r.edge(base, left, acc(u), 0.9f, 0.022);
            r.edge(left, tp, acc(u + 0.1), 0.95f, 0.026);
            r.edge(tp, right, acc(u + 0.1), 0.95f, 0.026);
            r.edge(right, base, acc(u), 0.9f, 0.022);
            r.edge(left, right, acc(u), 0.5f, 0.015);
        }
    }

    // ------------------------------------------------------------ HALO: vong co be day / 2 vong / vuong mien
    private static double[] pt(double cx, double cz, double y, double a, double rad, double tx, double tz) {
        return new double[]{cx + Math.cos(a) * rad, y + tx * Math.cos(a) * rad + tz * Math.sin(a) * rad,
                cz + Math.sin(a) * rad};
    }

    private static void ring(DrawContext c, FxRender.Cam cam, double y, double rad, double th, double rot,
                             double tx, double tz, int n, float al, int step, boolean glow) {
        for (int i = 0; i < n; i++) {
            double a0 = rot + i * Math.PI * 2 / n, a1 = rot + (i + 1) * Math.PI * 2 / n;
            double[] o0 = pt(cam.feetX, cam.feetZ, y, a0, rad + th / 2, tx, tz);
            double[] o1 = pt(cam.feetX, cam.feetZ, y, a1, rad + th / 2, tx, tz);
            double[] i0 = pt(cam.feetX, cam.feetZ, y, a0, rad - th / 2, tx, tz);
            double[] i1 = pt(cam.feetX, cam.feetZ, y, a1, rad - th / 2, tx, tz);
            int rgb = Gfx.accent(i / (float) n * 2f) & 0xFFFFFF;
            FxRender.tri(c, cam, o0, o1, i1, rgb, al, step);
            FxRender.tri(c, cam, o0, i1, i0, rgb, al, step);
            if (glow) FxRender.line(c, cam, o0, o1, rgb, 0.2f * al, 0.09);
            FxRender.line(c, cam, o0, o1, mix(rgb, 0xFFFFFF, 0.5), 0.9f * al, 0.018);
        }
    }

    private static void halo(DrawContext c, FxRender.Cam cam, double frac, ClientPlayerEntity p) {
        Module m = ModuleManager.HALO;
        int type = (int) m.num("Halo Type");
        double r = m.num("Radius"), th = m.num("Thickness");
        double y = cam.feetY + p.getHeight() + m.num("Height");
        double t = (Fx.ticks + frac) * 0.05 * m.num("Spin Speed");
        float al = (float) (m.num("Opacity") / 100.0);
        int step = Perf.modelLow() ? 2 : 1;
        int n = Perf.modelLow() ? 24 : 36;
        boolean glow = Perf.glowLevel() > 0 && !Perf.modelLow();
        double tx = 0.10 * Math.sin(t * 0.9), tz = 0.10 * Math.cos(t * 0.7);

        ring(c, cam, y, r, th, t, tx, tz, n, al, step, glow);
        if (type == 1) { // 2 vong
            ring(c, cam, y + 0.12, r * 0.72, th * 0.6, -t * 1.4, tx * 0.6, tz * 0.6, n, al, step, glow);
        } else if (type == 2) { // vuong mien: gai nhon moc len tren vong
            int k = 12;
            for (int i = 0; i < k; i++) {
                double ac = t + i * Math.PI * 2 / k;
                double h = 0.22 + 0.04 * Math.sin(t * 3 + i);
                double[] b1 = pt(cam.feetX, cam.feetZ, y, ac - 0.13, r, tx, tz);
                double[] b2 = pt(cam.feetX, cam.feetZ, y, ac + 0.13, r, tx, tz);
                double[] tp = pt(cam.feetX, cam.feetZ, y + h, ac, r, tx, tz);
                int rgb = Gfx.accent(i / (float) k * 2f) & 0xFFFFFF;
                FxRender.tri(c, cam, b1, b2, tp, rgb, al, step);
                FxRender.line(c, cam, b1, tp, mix(rgb, 0xFFFFFF, 0.5), 0.9f * al, 0.016);
                FxRender.line(c, cam, b2, tp, mix(rgb, 0xFFFFFF, 0.5), 0.9f * al, 0.016);
            }
        }
    }
}
