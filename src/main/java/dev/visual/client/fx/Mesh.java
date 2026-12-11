package dev.visual.client.fx;

import dev.visual.client.Perf;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;

/**
 * Bo dung hinh 3D don gian: gom tam giac + duong net, do bong theo huong sang, sap xep xa -> gan roi ve.
 * Dung de dung model (canh, halo, pet, hieu ung) roi chieu len man hinh.
 */
final class Mesh {
    private static final double LX = 0.35, LY = 0.85, LZ = 0.40;
    private static final double LL = Math.sqrt(LX * LX + LY * LY + LZ * LZ);

    private static final class T {
        double[] a, b, c;
        int rgb;
        float al;
        double depth;
    }

    private static final class Ln {
        double[] a, b;
        int rgb;
        float al;
        double th;
        boolean glow;
    }

    /** He toa do cuc bo: x = phai, y = len, z = truoc. yaw theo quy uoc Minecraft. */
    static final class Xf {
        final double ox, oy, oz, fx, fz, rx, rz, s;

        Xf(double ox, double oy, double oz, double yaw, double s) {
            this.ox = ox; this.oy = oy; this.oz = oz; this.s = s;
            fx = -Math.sin(yaw);
            fz = Math.cos(yaw);
            rx = -Math.cos(yaw);
            rz = -Math.sin(yaw);
        }

        double[] w(double lx, double ly, double lz) {
            lx *= s; ly *= s; lz *= s;
            return new double[]{ox + rx * lx + fx * lz, oy + ly, oz + rz * lx + fz * lz};
        }
    }

    final DrawContext c;
    final FxRender.Cam cam;
    final int step;
    final boolean glow;
    private final ArrayList<T> tris = new ArrayList<>();
    private final ArrayList<Ln> lines = new ArrayList<>();

    Mesh(DrawContext c, FxRender.Cam cam) {
        this.c = c;
        this.cam = cam;
        this.step = Perf.modelLow() ? 2 : 1;
        this.glow = Perf.glowLevel() > 0 && !Perf.modelLow();
    }

    static int shade(int rgb, double f) {
        int r = (int) Math.min(255, ((rgb >> 16) & 255) * f);
        int g = (int) Math.min(255, ((rgb >> 8) & 255) * f);
        int b = (int) Math.min(255, (rgb & 255) * f);
        return (r << 16) | (g << 8) | b;
    }

    void tri(double[] a, double[] b, double[] d, int rgb, float al) {
        double ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2];
        double vx = d[0] - a[0], vy = d[1] - a[1], vz = d[2] - a[2];
        double nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        double nl = Math.sqrt(nx * nx + ny * ny + nz * nz);
        double f = 1.0;
        if (nl > 1e-9) {
            double dot = Math.abs((nx * LX + ny * LY + nz * LZ) / (nl * LL));
            f = 0.58 + 0.55 * dot;
        }
        T t = new T();
        t.a = a; t.b = b; t.c = d;
        t.rgb = shade(rgb, f);
        t.al = al;
        double mx = (a[0] + b[0] + d[0]) / 3 - cam.cx;
        double my = (a[1] + b[1] + d[1]) / 3 - cam.cy;
        double mz = (a[2] + b[2] + d[2]) / 3 - cam.cz;
        t.depth = mx * mx + my * my + mz * mz;
        tris.add(t);
    }

    void quad(double[] a, double[] b, double[] c2, double[] d, int rgb, float al) {
        tri(a, b, c2, rgb, al);
        tri(a, c2, d, rgb, al);
    }

    void line(double[] a, double[] b, int rgb, float al, double th) {
        line(a, b, rgb, al, th, true);
    }

    void line(double[] a, double[] b, int rgb, float al, double th, boolean glowLine) {
        Ln l = new Ln();
        l.a = a; l.b = b; l.rgb = rgb; l.al = al; l.th = th; l.glow = glowLine;
        lines.add(l);
    }

    /** Hop chu nhat co the xoay quanh diem tru. Chi ve cac mat huong ve camera. */
    void part(Xf xf, double px, double py, double pz, double cx, double cy, double cz,
              double sx, double sy, double sz, double rotX, double rotZ, int rgb, float al) {
        double[][] k = new double[8][];
        double cxr = Math.cos(rotX), sxr = Math.sin(rotX), czr = Math.cos(rotZ), szr = Math.sin(rotZ);
        double[] ctr = {0, 0, 0};
        for (int i = 0; i < 8; i++) {
            double x = cx + (((i & 1) == 0) ? -sx : sx) / 2;
            double y = cy + (((i & 2) == 0) ? -sy : sy) / 2;
            double z = cz + (((i & 4) == 0) ? -sz : sz) / 2;
            double y1 = y * cxr - z * sxr, z1 = y * sxr + z * cxr;
            double x2 = x * czr - y1 * szr, y2 = x * szr + y1 * czr;
            k[i] = xf.w(px + x2, py + y2, pz + z1);
            ctr[0] += k[i][0] / 8;
            ctr[1] += k[i][1] / 8;
            ctr[2] += k[i][2] / 8;
        }
        int[][] faces = {{0, 2, 6, 4}, {1, 5, 7, 3}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 1, 3, 2}, {4, 6, 7, 5}};
        for (int[] f : faces) {
            double[] a = k[f[0]], b = k[f[1]], c2 = k[f[2]], d = k[f[3]];
            double fcx = (a[0] + b[0] + c2[0] + d[0]) / 4;
            double fcy = (a[1] + b[1] + c2[1] + d[1]) / 4;
            double fcz = (a[2] + b[2] + c2[2] + d[2]) / 4;
            double ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2];
            double vx = d[0] - a[0], vy = d[1] - a[1], vz = d[2] - a[2];
            double nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
            double out = nx * (fcx - ctr[0]) + ny * (fcy - ctr[1]) + nz * (fcz - ctr[2]);
            if (out < 0) { nx = -nx; ny = -ny; nz = -nz; }
            double toCam = nx * (cam.cx - fcx) + ny * (cam.cy - fcy) + nz * (cam.cz - fcz);
            if (toCam <= 0) continue;
            quad(a, b, c2, d, rgb, al);
        }
    }

    void octa(double cx, double cy, double cz, double r, double yaw, int rgb, float al) {
        double cs = Math.cos(yaw), sn = Math.sin(yaw);
        double[] e1 = {cx + r * cs, cy, cz + r * sn}, e2 = {cx - r * sn, cy, cz + r * cs};
        double[] e3 = {cx - r * cs, cy, cz - r * sn}, e4 = {cx + r * sn, cy, cz - r * cs};
        double[] top = {cx, cy + r * 1.3, cz}, bot = {cx, cy - r * 1.3, cz};
        double[][] ring = {e1, e2, e3, e4};
        for (int i = 0; i < 4; i++) {
            double[] a = ring[i], b = ring[(i + 1) % 4];
            tri(top, a, b, rgb, al);
            tri(bot, b, a, rgb, al);
        }
    }

    void flush() {
        tris.sort((p, q) -> Double.compare(q.depth, p.depth));
        for (T t : tris) FxRender.tri(c, cam, t.a, t.b, t.c, t.rgb, t.al, step);
        for (Ln l : lines) {
            if (glow && l.glow) FxRender.line(c, cam, l.a, l.b, l.rgb, 0.18f * l.al, l.th * 3.2);
            FxRender.line(c, cam, l.a, l.b, l.rgb, l.al, l.th);
        }
        tris.clear();
        lines.clear();
    }
}
