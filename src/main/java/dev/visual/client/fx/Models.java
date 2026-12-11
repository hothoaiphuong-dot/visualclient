package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

/** Dieu phoi ve tat ca model + canh va halo. */
final class Models {
    private Models() {}

    static void renderAll(DrawContext c, MinecraftClient mc, FxRender.Cam cam, double frac) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        boolean fp = mc.options.getPerspective().isFirstPerson();
        if (ModuleManager.STEP.enabled) StepGlow.render(c, cam, frac);
        Effects3D.render(c, cam, frac);
        if (ModuleManager.TRAIL.enabled) Trail.render(c, cam, frac, p);
        if (ModuleManager.FLIES.enabled) Orbs.render(c, cam, frac);
        if (ModuleManager.PET.enabled) Pets.render(c, cam, frac, p);
        if (!fp && !p.isSpectator() && !p.isInvisible()) {
            if (ModuleManager.WINGS.enabled) wings(c, cam, frac, p);
            if (ModuleManager.HALO.enabled) halo(c, cam, frac, p);
        }
        if (ModuleManager.AURA.enabled) HandGlow.render(c, cam, frac, p, fp);
    }

    // ------------------------------------------------------------ mau
    static int acc(double x) {
        return Gfx.accent((float) x * 0.5f) & 0xFFFFFF;
    }

    static int mix(int a, int b, double t) {
        return Gfx.lerp(0xFF000000 | a, 0xFF000000 | b, (float) t) & 0xFFFFFF;
    }

    static double[] lerp3(double[] a, double[] b, double t) {
        return new double[]{a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    // {toi, sang, vien, xuong}
    private static final int[][] NAT = {
            {0x1B5E34, 0x3FBF6B, 0x9CFFC0, 0xC9B38A}, // Dragon
            {0x2B0606, 0x7A0F0F, 0xFF4422, 0x1A0A0A}, // Demon
            {0xE6EEF7, 0xFFFFFF, 0xFFE9A0, 0xE8C86A}, // Angel
            {0x0C0716, 0x2A1450, 0xA070FF, 0x2A1450}, // Shadow
            {0xFF5FB4, 0x5FC8FF, 0xFFFFFF, 0x3A2A4A}, // Butterfly
            {0x2A8FD8, 0xB6F0FF, 0xFFFFFF, 0x7FD6FF}  // Crystal
    };

    private static int[] themed() {
        return new int[]{mix(acc(0), 0x000000, 0.6), acc(0.6), mix(acc(1.0), 0xFFFFFF, 0.5), mix(acc(0.3), 0xFFFFFF, 0.3)};
    }

    // ------------------------------------------------------------ Rig 1 canh
    private static final class Rig {
        final Mesh m;
        final FxRender.Cam cam;
        final int side;
        final double size, ang, t, wave, fx, fz, rx, rz, cy;
        final float alpha;

        Rig(Mesh m, FxRender.Cam cam, int side, double size, double ang, double t, double wave, float alpha, double cy) {
            this.m = m; this.cam = cam; this.side = side; this.size = size; this.ang = ang; this.t = t;
            this.wave = wave; this.alpha = alpha; this.cy = cy;
            this.fx = cam.bfx; this.fz = cam.bfz; this.rx = cam.brx; this.rz = cam.brz;
        }

        /** px = ra ngoai, py = len, pz = ra sau. Co song lan truyen ve dau canh. */
        double[] P(double px, double py, double pz) {
            double a = ang + wave * 0.10 * px * Math.sin(t - px * 1.1);
            double ca = Math.cos(a), sa = Math.sin(a);
            double lat = side * (0.14 + px * size * ca - pz * size * sa);
            double back = 0.20 + px * size * sa + pz * size * ca;
            return new double[]{cam.feetX + rx * lat - fx * back, cy + py * size, cam.feetZ + rz * lat - fz * back};
        }

        void tri(double[] a, double[] b, double[] d, int rgb, float al) {
            m.tri(a, b, d, rgb, Math.min(1f, al * alpha));
        }

        void edge(double[] a, double[] b, int rgb, float al, double th) {
            m.line(a, b, rgb, Math.min(1f, al), th);
        }

        void edgeNoGlow(double[] a, double[] b, int rgb, float al, double th) {
            m.line(a, b, rgb, Math.min(1f, al), th, false);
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
        double cy = cam.feetY + (sneak ? 1.1 : 1.25);
        float alpha = (float) (m.num("Opacity") / 100.0);
        int[] pal = ((int) m.num("Colors") == 0) ? NAT[Math.min(type, NAT.length - 1)] : themed();

        Mesh mesh = new Mesh(c, cam);
        // "bo giap" gan canh vao lung: tam lung + 2 khop vai
        Mesh.Xf xf = new Mesh.Xf(cam.feetX, cam.feetY + (sneak ? -0.15 : 0), cam.feetZ, cam.bodyYawRad(), 1.0);
        mesh.part(xf, 0, 0, 0, 0, 1.18, -0.17, 0.36, 0.5, 0.07, 0, 0, pal[3], 1f);
        mesh.part(xf, 0, 0, 0, 0, 1.18, -0.2, 0.22, 0.34, 0.04, 0, 0, pal[2], 1f);
        mesh.part(xf, 0, 0, 0, 0.17, 1.33, -0.2, 0.12, 0.12, 0.1, 0, 0, pal[2], 1f);
        mesh.part(xf, 0, 0, 0, -0.17, 1.33, -0.2, 0.12, 0.12, 0.1, 0, 0, pal[2], 1f);

        for (int side = -1; side <= 1; side += 2) {
            Rig r = new Rig(mesh, cam, side, m.num("Size"), ang, t, wave, alpha, cy);
            switch (type) {
                case 0 -> dragon(r, t, pal);
                case 1 -> demon(r, t, pal);
                case 2 -> angel(r, t, pal);
                case 3 -> shadow(r, t, pal);
                case 4 -> butterfly(r, t, pal);
                default -> crystal(r, t, pal);
            }
        }
        mesh.flush();
    }

    // ------------------------------------------------------------ long vu dung chung
    private static void feather(Rig r, double sx, double sy, double deg, double len, double w, double curve,
                                double z, int fill, float fa, int edge) {
        feather(r, sx, sy, deg, len, w, curve, z, fill, fa, edge, 2);
    }

    private static void feather(Rig r, double sx, double sy, double deg, double len, double w, double curve,
                                double z, int fill, float fa, int edge, int edges) {
        double a = Math.toRadians(deg), dx = Math.cos(a), dy = Math.sin(a), qx = -dy, qy = dx;
        double[] b1 = r.P(sx + qx * w / 2, sy + qy * w / 2, z), b2 = r.P(sx - qx * w / 2, sy - qy * w / 2, z);
        double mx = sx + dx * len * 0.5 + qx * curve * 0.35, my = sy + dy * len * 0.5 + qy * curve * 0.35;
        double[] m1 = r.P(mx + qx * w * 0.5, my + qy * w * 0.5, z);
        double[] m2 = r.P(mx - qx * w * 0.5, my - qy * w * 0.5, z);
        double[] tp = r.P(sx + dx * len + qx * curve, sy + dy * len + qy * curve, z);
        r.tri(b1, b2, m2, fill, fa);
        r.tri(b1, m2, m1, fill, fa);
        r.tri(m1, m2, tp, mix(fill, edge, 0.25), fa);
        if (edges >= 1) r.edgeNoGlow(m1, tp, edge, 0.95f, 0.022);
        if (edges >= 2) r.edgeNoGlow(m2, tp, edge, 0.8f, 0.018);
    }

    // ------------------------------------------------------------ DRAGON
    private static void dragon(Rig r, double t, int[] pal) {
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
        double[] S2 = r.P(0.05, -0.85 * s, 0);
        int base = mix(pal[0], pal[1], 0.35);
        r.tri(S, Wr, tip[4], base, 0.9f);
        r.tri(S, tip[4], S2, mix(pal[0], pal[1], 0.15), 0.9f);
        for (int k = 0; k < 4; k++) {
            double[] mid = lerp3(lerp3(tip[k], tip[k + 1], 0.5), Wr, 0.25);
            int col = mix(pal[0], pal[1], 0.2 + 0.18 * k);
            r.tri(Wr, tip[k], mid, col, 0.92f);
            r.tri(Wr, mid, tip[k + 1], mix(col, pal[1], 0.25), 0.92f);
            r.edge(tip[k], mid, pal[2], 0.9f, 0.022);
            r.edge(mid, tip[k + 1], pal[2], 0.9f, 0.022);
        }
        r.edge(S, E, pal[3], 0.98f, 0.045);
        r.edge(E, Wr, pal[3], 0.98f, 0.04);
        for (int k = 0; k < 5; k++) {
            r.edge(Wr, tip[k], pal[3], 0.95f, 0.028);
            double[] claw = lerp3(tip[k], Wr, -0.06);
            r.edge(tip[k], claw, pal[2], 0.95f, 0.03);
        }
        r.edge(tip[4], S2, pal[2], 0.7f, 0.018);
    }

    // ------------------------------------------------------------ DEMON: lon hon, gai nhon, mach do rung
    private static void demon(Rig r, double t, int[] pal) {
        double s = 0.95, w = r.wave;
        double wy = 0.7 * s + 0.2 * w * Math.sin(t - 0.5);
        double[] S = r.P(0.05, 0.05, 0);
        double[] E = r.P(0.9 * s, 1.0 * s + 0.1 * w * Math.sin(t), 0.05);
        double[] Wr = r.P(2.0 * s, wy, 0.1);
        double[] horn = r.P(2.08 * s, wy + 0.55 * s, 0.1);
        double[] deg = {28, 2, -24, -52};
        double[] len = {1.9, 2.05, 1.85, 1.4};
        double fold = 0.9 + 0.1 * w * Math.sin(t - 0.8);
        double[][] tip = new double[4][];
        for (int k = 0; k < 4; k++) {
            double a = Math.toRadians(deg[k] + 6 * w * Math.sin(t * 1.1 + k * 0.9));
            double L = len[k] * s * fold;
            tip[k] = r.P(2.0 * s + Math.cos(a) * L, wy + Math.sin(a) * L,
                    0.1 - 0.1 * k + 0.12 * w * Math.sin(t - 0.4 - k * 0.3));
        }
        double[] S2 = r.P(0.05, -0.9 * s, 0);
        r.tri(S, Wr, tip[3], mix(pal[0], pal[1], 0.2), 0.95f);
        r.tri(S, tip[3], S2, mix(pal[0], pal[1], 0.1), 0.95f);
        for (int k = 0; k < 3; k++) {
            double[] mid = lerp3(lerp3(tip[k], tip[k + 1], 0.5), Wr, 0.5); // khia sau -> mep rang cua
            int col = mix(pal[0], pal[1], 0.15 + 0.2 * k);
            r.tri(Wr, tip[k], mid, col, 0.95f);
            r.tri(Wr, mid, tip[k + 1], mix(col, pal[1], 0.3), 0.95f);
            r.edge(tip[k], mid, pal[2], 0.95f, 0.026);
            r.edge(mid, tip[k + 1], pal[2], 0.95f, 0.026);
            float pulse = (float) (0.45 + 0.45 * Math.sin(t * 1.3 + k * 1.2)); // mach do rung
            r.edge(Wr, mid, pal[2], pulse, 0.02);
        }
        r.edge(S, E, pal[3], 1f, 0.06);
        r.edge(E, Wr, pal[3], 1f, 0.055);
        for (int k = 0; k < 4; k++) r.edge(Wr, tip[k], pal[3], 1f, 0.035);
        // sung o co tay
        double[] hb1 = r.P(1.95 * s, wy + 0.02, 0.1), hb2 = r.P(2.12 * s, wy + 0.02, 0.1);
        r.tri(hb1, hb2, horn, pal[3], 1f);
        r.edge(hb1, horn, pal[2], 0.95f, 0.02);
        r.edge(hb2, horn, pal[2], 0.95f, 0.02);
        // gai doc theo canh tay
        for (int i = 1; i <= 3; i++) {
            double u = i / 4.0;
            double[] a1 = lerp3(E, Wr, u - 0.06), a2 = lerp3(E, Wr, u + 0.06), sp = lerp3(E, Wr, u);
            sp = new double[]{sp[0], sp[1] + 0.22, sp[2]};
            r.tri(a1, a2, sp, pal[3], 1f);
        }
        for (int k = 0; k < 4; k++) { // mong
            double[] claw = lerp3(tip[k], Wr, -0.08);
            r.edge(tip[k], claw, pal[2], 0.95f, 0.035);
        }
    }

    // ------------------------------------------------------------ ANGEL: 3 hang long vu tren canh tay cong
    private static void angel(Rig r, double t, int[] pal) {
        double w = r.wave;
        double[] armU = {0.05, 0.7, 1.5}, armV = {0.05, 0.95, 1.1};
        for (int row = 0; row < 3; row++) {
            int n = row == 0 ? 9 : (row == 1 ? 8 : 7);
            if (dev.visual.client.Perf.modelLow()) n = Math.max(4, n - 3);
            for (int i = 0; i < n; i++) {
                double u = (i + 0.5) / n;
                double bx, by;
                if (u < 0.5) {
                    double k = u / 0.5;
                    bx = armU[0] + (armU[1] - armU[0]) * k;
                    by = armV[0] + (armV[1] - armV[0]) * k;
                } else {
                    double k = (u - 0.5) / 0.5;
                    bx = armU[1] + (armU[2] - armU[1]) * k;
                    by = armV[1] + (armV[2] - armV[1]) * k;
                }
                double deg = -80 + 95 * u + 4 * w * Math.sin(t + row * 0.5 + i * 0.45);
                double len = row == 0 ? (1.3 + 0.9 * Math.sin(Math.min(1, u * 1.25) * Math.PI * 0.9))
                        : (row == 1 ? 1.0 + 0.5 * Math.sin(u * Math.PI * 0.9) : 0.55 + 0.2 * Math.sin(u * Math.PI));
                double wd = row == 0 ? 0.3 : (row == 1 ? 0.26 : 0.22);
                int fill = mix(pal[0], pal[1], 0.3 + 0.2 * row + 0.3 * u);
                feather(r, bx, by - row * 0.03, deg, len, wd, 0.12 * (1 - u), row * 0.04 + i * 0.004, fill, 0.98f, pal[2], row == 0 ? 2 : 0);
            }
        }
        double[] S = r.P(0.05, 0.05, 0.12), E = r.P(0.7, 0.95, 0.12), Wr = r.P(1.5, 1.1, 0.12);
        r.edge(S, E, pal[3], 0.98f, 0.05);
        r.edge(E, Wr, pal[3], 0.98f, 0.05);
    }

    // ------------------------------------------------------------ SHADOW
    private static void shadow(Rig r, double t, int[] pal) {
        double w = r.wave;
        int nw = dev.visual.client.Perf.modelLow() ? 3 : 6, nb = dev.visual.client.Perf.modelLow() ? 6 : 9;
        for (int i = 0; i < nw; i++) {
            double u = i / (nw - 1.0);
            double deg = -95 + 70 * u + 6 * w * Math.sin(t * 1.1 + i);
            double len = 1.3 + 0.5 * Math.sin(u * 3) + 0.1 * w * Math.sin(t + i);
            feather(r, 0.05, -0.05, deg, len, 0.2, 0.3 * (0.7 + 0.3 * Math.sin(t * 0.9 + i)),
                    -0.1 - i * 0.01, mix(pal[0], 0x000000, 0.3), 0.55f, pal[2], 0);
        }
        for (int i = 0; i < nb; i++) {
            double u = i / (nb - 1.0);
            double deg = -45 + 135 * u + 5 * w * Math.sin(t * 1.2 + i * 0.8);
            double len = (1.2 + 1.5 * Math.sin(u * Math.PI)) * 0.95 + 0.06 * w * Math.sin(t + i);
            double wd = 0.18 + 0.06 * Math.sin(u * 3);
            feather(r, 0.05, 0.05, deg, len, wd, 0.45 * (1 - 0.4 * u) * (0.8 + 0.3 * Math.sin(t * 0.9 + i)),
                    i * 0.03, mix(pal[0], pal[1], 0.2 + 0.5 * u), 0.95f, pal[2]);
        }
    }

    // ------------------------------------------------------------ BUTTERFLY
    private static void butterfly(Rig r, double t, int[] pal) {
        double w = r.wave;
        double f = 1.0 - 0.18 * w * (0.5 + 0.5 * Math.sin(t * 1.6));
        double[][] U = {{0.35, 0.15}, {0.9, 0.85}, {1.7, 1.45}, {2.3, 1.3}, {2.4, 0.65}, {1.9, 0.15}};
        double[][] L = {{1.9, 0.0}, {1.95, -0.6}, {1.3, -1.3}, {0.7, -1.35}, {0.3, -0.7}};
        double[] hub = r.P(0.05, 0.05, 0);
        double[][] pu = new double[U.length][], pl = new double[L.length][];
        for (int i = 0; i < U.length; i++) pu[i] = r.P(U[i][0] * f, U[i][1], 0.05 * Math.sin(t + i));
        for (int i = 0; i < L.length; i++) pl[i] = r.P(L[i][0] * f, L[i][1], 0.05 * Math.sin(t + i + 1));
        for (int i = 0; i < U.length - 1; i++) r.tri(hub, pu[i], pu[i + 1], mix(pal[0], pal[1], i / 5.0), 0.92f);
        r.tri(hub, pu[U.length - 1], pl[0], mix(pal[0], pal[1], 0.6), 0.92f);
        for (int i = 0; i < L.length - 1; i++) r.tri(hub, pl[i], pl[i + 1], mix(pal[1], pal[0], i / 4.0), 0.92f);
        for (int i = 0; i < U.length; i++) {
            r.edge(pu[i], pu[(i + 1) % U.length], pal[2], 0.95f, 0.026);
            r.edge(hub, pu[i], pal[2], 0.35f, 0.014);
        }
        for (int i = 0; i < L.length - 1; i++) {
            r.edge(pl[i], pl[i + 1], pal[2], 0.95f, 0.026);
            r.edge(hub, pl[i], pal[2], 0.35f, 0.014);
        }
        double[][] spot = {{U[3][0] - 0.05, U[3][1] - 0.3}, {U[4][0] - 0.2, U[4][1] - 0.15}};
        for (double[] sp : spot) {
            r.tri(r.P(sp[0] * f - 0.1, sp[1], 0.02), r.P(sp[0] * f + 0.1, sp[1], 0.02),
                    r.P(sp[0] * f, sp[1] + 0.14, 0.02), 0xFFFFFF, 0.85f);
        }
    }

    // ------------------------------------------------------------ CRYSTAL
    private static void crystal(Rig r, double t, int[] pal) {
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
            r.tri(base, left, right, mix(pal[0], pal[1], 0.2 + 0.4 * u), 0.85f);
            r.tri(left, tp, right, mix(pal[1], pal[2], 0.25), 0.9f);
            r.edge(base, left, pal[2], 0.9f, 0.02);
            r.edge(left, tp, pal[2], 0.95f, 0.024);
            r.edge(tp, right, pal[2], 0.95f, 0.024);
            r.edge(right, base, pal[2], 0.9f, 0.02);
            r.edge(left, right, pal[2], 0.45f, 0.014);
        }
    }

    // ------------------------------------------------------------ HALO: ong torus co khoi + vuong mien
    private static void torus(Mesh m, double cx, double y, double cz, double R, double tube, double rot,
                              double tx, double tz, int n, int k, float al, double off) {
        double[][][] v = new double[n + 1][k][];
        for (int i = 0; i <= n; i++) {
            double a = rot + i * Math.PI * 2 / n;
            double ca = Math.cos(a), sa = Math.sin(a);
            double yy = y + tx * ca * R + tz * sa * R;
            for (int j = 0; j < k; j++) {
                double b = j * Math.PI * 2 / k;
                double rad = R + Math.cos(b) * tube;
                v[i][j] = new double[]{cx + ca * rad, yy + Math.sin(b) * tube, cz + sa * rad};
            }
        }
        for (int i = 0; i < n; i++) {
            int rgb = acc(i / (double) n * 2 + off);
            for (int j = 0; j < k; j++) {
                int j2 = (j + 1) % k;
                m.quad(v[i][j], v[i + 1][j], v[i + 1][j2], v[i][j2], mix(rgb, 0xFFFFFF, 0.15), al);
            }
        }
    }

    private static void halo(DrawContext c, FxRender.Cam cam, double frac, ClientPlayerEntity p) {
        Module m = ModuleManager.HALO;
        int type = (int) m.num("Halo Type");
        double r = m.num("Radius"), th = m.num("Thickness");
        double y = cam.feetY + p.getHeight() + m.num("Height");
        double t = (Fx.ticks + frac) * 0.05 * m.num("Spin Speed");
        float al = (float) (m.num("Opacity") / 100.0);
        boolean low = dev.visual.client.Perf.modelLow();
        int n = low ? 24 : 36, k = low ? 5 : 6;
        double tx = 0.10 * Math.sin(t * 0.9), tz = 0.10 * Math.cos(t * 0.7);
        Mesh mesh = new Mesh(c, cam);
        torus(mesh, cam.feetX, y, cam.feetZ, r, th / 2, t, tx, tz, n, k, al, 0);
        if (type == 1) {
            torus(mesh, cam.feetX, y + 0.13, cam.feetZ, r * 0.72, th * 0.3, -t * 1.4, tx * 0.6, tz * 0.6, n, k, al, 0.5);
        } else if (type == 2) {
            int sp = 12;
            for (int i = 0; i < sp; i++) {
                double ac = t + i * Math.PI * 2 / sp;
                double h = 0.2 + 0.04 * Math.sin(t * 3 + i);
                double ca = Math.cos(ac), sa = Math.sin(ac);
                double yy = y + tx * ca * r + tz * sa * r + th / 2;
                double w2 = 0.045;
                double[] tip = {cam.feetX + ca * r, yy + h, cam.feetZ + sa * r};
                double[] b1 = {cam.feetX + ca * (r + w2), yy, cam.feetZ + sa * (r + w2)};
                double[] b2 = {cam.feetX + ca * (r - w2), yy, cam.feetZ + sa * (r - w2)};
                double[] b3 = {cam.feetX + ca * r - sa * w2, yy, cam.feetZ + sa * r + ca * w2};
                double[] b4 = {cam.feetX + ca * r + sa * w2, yy, cam.feetZ + sa * r - ca * w2};
                int rgb = mix(acc(i / (double) sp * 2), 0xFFFFFF, 0.35);
                mesh.tri(b1, b3, tip, rgb, al);
                mesh.tri(b3, b2, tip, rgb, al);
                mesh.tri(b2, b4, tip, rgb, al);
                mesh.tri(b4, b1, tip, rgb, al);
            }
        }
        mesh.flush();
    }
}
