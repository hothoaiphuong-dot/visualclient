package dev.visual.client.fx;

import dev.visual.client.Perf;
import dev.visual.client.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Random;

/**
 * He thong hieu ung tu ve: vat the song trong the gioi 3D, duoc chieu len man hinh va ve bang DrawContext.
 * Khong phu thuoc particle / potion effect / cai dat Particles cua game.
 * Hat co 3 he toa do: 0 = the gioi, 1 = gan vao than nguoi choi, 2 = gan vao huong nhin (tay).
 * Hat gan vao nguoi duoc tinh lai moi frame nen luon dinh theo nguoi va muot.
 */
public final class FxRender {
    private static final class P {
        int frame;
        double x, y, z, vx, vy, vz; // frame 0
        double lx, ly, lz;          // frame 1,2 (toa do cuc bo)
        int age, life, rgb;
        float size;
    }

    /** May anh ao + cac he truc cua nguoi choi. */
    static final class Cam {
        double cx, cy, cz, fx, fy, fz, rx, rz, ux, uy, uz, th, aspect;
        double feetX, feetY, feetZ, eyeOff;
        double bfx, bfz, brx, brz;                   // than (da lam muot)
        double hfx, hfz, hrx, hrz;                   // dau (ngang)
        double lfx, lfy, lfz, lrx, lrz, lux, luy, luz; // huong nhin day du
        int sw, sh;

        double bodyYawRad() {
            return Math.atan2(-bfx, bfz);
        }

        boolean project(double x, double y, double z, double[] o) {
            double dx = x - cx, dy = y - cy, dz = z - cz;
            double zc = dx * fx + dy * fy + dz * fz;
            if (zc < 0.12 || zc > 64) return false;
            double xc = dx * rx + dz * rz;
            double yc = dx * ux + dy * uy + dz * uz;
            o[0] = sw / 2.0 + xc / (zc * th * aspect) * sw / 2.0;
            o[1] = sh / 2.0 - yc / (zc * th) * sh / 2.0;
            o[2] = zc;
            return true;
        }
    }

    private static final ArrayList<P> LIST = new ArrayList<>();
    private static final Random R = new Random();
    private static double smoothBody;
    private static boolean bodyInit;
    private static long lastFrame = System.nanoTime();

    public static long spawned;

    private FxRender() {}

    public static int alive() {
        return LIST.size();
    }

    private static P make(int style, int rgb, float scale, int life) {
        P p = new P();
        switch (style) {
            case 1 -> p.rgb = 0xFFFFFF;
            case 2 -> p.rgb = Gfx.lerp(0xFFFFD54A, 0xFFFF4A1A, R.nextFloat()) & 0xFFFFFF;
            case 3 -> p.rgb = Gfx.lerp(0xFF4FE3FF, 0xFF9AF5FF, R.nextFloat()) & 0xFFFFFF;
            case 4 -> p.rgb = 0xFF4D8D;
            default -> p.rgb = rgb & 0xFFFFFF;
        }
        p.size = 0.07f * scale;
        p.life = life > 0 ? life : 24 + R.nextInt(16);
        return p;
    }

    static void add(int style, double x, double y, double z, double vx, double vy, double vz,
                    int rgb, float scale, int life) {
        spawned++;
        if (LIST.size() >= Perf.maxEffects()) return;
        P p = make(style, rgb, scale, life);
        p.frame = 0;
        p.x = x; p.y = y; p.z = z;
        p.vx = vx; p.vy = vy + (style == 2 ? 0.02 : 0); p.vz = vz;
        LIST.add(p);
    }

    static void addLocal(int frame, double lx, double ly, double lz, int style, int rgb, float scale, int life) {
        spawned++;
        if (LIST.size() >= Perf.maxEffects()) return;
        P p = make(style, rgb, scale, life);
        p.frame = frame;
        p.lx = lx; p.ly = ly; p.lz = lz;
        LIST.add(p);
    }

    /** Goi 1 lan moi tick. */
    static void update() {
        for (P p : LIST) {
            p.age++;
            if (p.frame == 0) {
                p.x += p.vx;
                p.y += p.vy;
                p.z += p.vz;
                p.vx *= 0.94;
                p.vy *= 0.94;
                p.vz *= 0.94;
            }
        }
        LIST.removeIf(p -> p.age >= p.life);
    }

    private static Cam camera(DrawContext c, MinecraftClient mc, double tp) {
        ClientPlayerEntity pl = mc.player;
        Cam k = new Cam();
        k.sw = c.getScaledWindowWidth();
        k.sh = c.getScaledWindowHeight();
        Vec3d feet = pl.getLerpedPos((float) tp);
        k.feetX = feet.x; k.feetY = feet.y; k.feetZ = feet.z;
        k.eyeOff = pl.getEyeY() - pl.getY();
        double ex = feet.x, ey = feet.y + k.eyeOff, ez = feet.z;

        double yaw = Math.toRadians(pl.getYaw()), pitch = Math.toRadians(pl.getPitch());
        // he truc dau / huong nhin cua nguoi choi
        k.lfx = -Math.sin(yaw) * Math.cos(pitch);
        k.lfy = -Math.sin(pitch);
        k.lfz = Math.cos(yaw) * Math.cos(pitch);
        k.lrx = -Math.cos(yaw);
        k.lrz = -Math.sin(yaw);
        k.lux = -k.lrz * k.lfy;
        k.luy = k.lrz * k.lfx - k.lrx * k.lfz;
        k.luz = k.lrx * k.lfy;
        k.hfx = -Math.sin(yaw); k.hfz = Math.cos(yaw);
        k.hrx = -Math.cos(yaw); k.hrz = -Math.sin(yaw);

        // yaw than: lam muot theo thoi gian de khong bi giat theo tick
        double target = pl.getBodyYaw();
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - lastFrame) / 1e9);
        lastFrame = now;
        if (!bodyInit) {
            smoothBody = target;
            bodyInit = true;
        }
        double diff = ((target - smoothBody) % 360 + 540) % 360 - 180;
        smoothBody += diff * (1 - Math.exp(-dt * 30));
        double by = Math.toRadians(smoothBody);
        k.bfx = -Math.sin(by); k.bfz = Math.cos(by);
        k.brx = -Math.cos(by); k.brz = -Math.sin(by);

        // may anh
        k.cx = ex; k.cy = ey; k.cz = ez;
        double vyaw = yaw, vpitch = pitch;
        Perspective pe = mc.options.getPerspective();
        if (!pe.isFirstPerson()) {
            double d = 4.0;
            if (pe.isFrontView()) {
                k.cx = ex + k.lfx * d; k.cy = ey + k.lfy * d; k.cz = ez + k.lfz * d;
                vyaw += Math.PI;
                vpitch = -pitch;
            } else {
                k.cx = ex - k.lfx * d; k.cy = ey - k.lfy * d; k.cz = ez - k.lfz * d;
            }
        }
        k.fx = -Math.sin(vyaw) * Math.cos(vpitch);
        k.fy = -Math.sin(vpitch);
        k.fz = Math.cos(vyaw) * Math.cos(vpitch);
        k.rx = -Math.cos(vyaw);
        k.rz = -Math.sin(vyaw);
        k.ux = -k.rz * k.fy;
        k.uy = k.rz * k.fx - k.rx * k.fz;
        k.uz = k.rx * k.fy;
        k.th = Math.tan(Math.toRadians(mc.options.getFov().getValue() / 2.0));
        k.aspect = k.sw / (double) k.sh;
        return k;
    }

    /** Goi moi frame (trong HUD). tp = tien trinh tick that su cua game (0..1). */
    public static void render(DrawContext c, MinecraftClient mc, double tp) {
        if (mc.player == null) return;
        double frac = Math.max(0, Math.min(1, tp));
        Cam cam = camera(c, mc, frac);
        int sw = cam.sw, sh = cam.sh;

        Models.renderAll(c, mc, cam, frac);

        int glow = Perf.glowLevel();
        double[] o = new double[3];
        for (P p : LIST) {
            double wx, wy, wz;
            if (p.frame == 1) {
                wx = cam.feetX + cam.brx * p.lx + cam.bfx * p.lz;
                wy = cam.feetY + p.ly;
                wz = cam.feetZ + cam.brz * p.lx + cam.bfz * p.lz;
            } else if (p.frame == 2) {
                wx = cam.feetX + cam.lrx * p.lx + cam.lux * p.ly + cam.lfx * p.lz;
                wy = cam.feetY + cam.eyeOff + cam.luy * p.ly + cam.lfy * p.lz;
                wz = cam.feetZ + cam.lrz * p.lx + cam.luz * p.ly + cam.lfz * p.lz;
            } else {
                wx = p.x + p.vx * frac;
                wy = p.y + p.vy * frac;
                wz = p.z + p.vz * frac;
            }
            if (!cam.project(wx, wy, wz, o)) continue;
            double sx = o[0], sy = o[1], zc = o[2];
            if (sx < -30 || sx > sw + 30 || sy < -30 || sy > sh + 30) continue;

            double diam = p.size / (zc * cam.th) * sh / 2.0;
            int sz = (int) Math.max(2, Math.min(sh * 0.05, diam));
            float life = 1f - (float) ((p.age + frac) / p.life);
            float a = Math.min(1f, life * 2.2f);
            if (a <= 0.02f) continue;

            int col = 0xFF000000 | p.rgb;
            int x = (int) sx, y = (int) sy;
            if (glow >= 2) box(c, x, y, sz * 3, Gfx.withAlpha(col, (int) (255 * a * 0.10f)));
            if (glow >= 1) box(c, x, y, (int) (sz * 1.8f), Gfx.withAlpha(col, (int) (255 * a * 0.28f)));
            if (sz >= 6 && glow >= 1) {
                Gfx.rrect(c, x - sz / 2, y - sz / 2, sz, sz, sz / 2, Gfx.withAlpha(col, (int) (255 * a * 0.95f)));
            } else {
                box(c, x, y, sz, Gfx.withAlpha(col, (int) (255 * a * 0.95f)));
            }
            if (glow >= 1) box(c, x, y, Math.max(1, sz / 2), Gfx.withAlpha(0xFFFFFFFF, (int) (255 * a * 0.9f)));
        }
    }

    static void box(DrawContext c, int cx, int cy, int size, int color) {
        int h = size / 2;
        c.fill(cx - h, cy - h, cx - h + size, cy - h + size, color);
    }

    /** To day 1 tam giac 3D (3 diem trong the gioi) bang cac duong quet ngang. */
    static void tri(DrawContext c, Cam cam, double[] a, double[] b, double[] d, int rgb, float alpha, int step) {
        double[] pa = new double[3], pb = new double[3], pd = new double[3];
        if (!cam.project(a[0], a[1], a[2], pa) || !cam.project(b[0], b[1], b[2], pb)
                || !cam.project(d[0], d[1], d[2], pd)) return;
        double minX = Math.min(pa[0], Math.min(pb[0], pd[0])), maxX = Math.max(pa[0], Math.max(pb[0], pd[0]));
        double minY = Math.min(pa[1], Math.min(pb[1], pd[1])), maxY = Math.max(pa[1], Math.max(pb[1], pd[1]));
        if (maxX < -20 || minX > cam.sw + 20 || maxY < -20 || minY > cam.sh + 20) return;
        if (maxY - minY > cam.sh * 2 || maxX - minX > cam.sw * 2) return;
        int col = Gfx.withAlpha(0xFF000000 | (rgb & 0xFFFFFF), (int) (255 * alpha));
        int y0 = (int) Math.max(0, Math.floor(minY)), y1 = (int) Math.min(cam.sh, Math.ceil(maxY));
        double rows = maxY - minY;
        if (rows > 150) step *= 3;
        else if (rows > 70) step *= 2;
        double[][] v = {pa, pb, pd};
        for (int y = y0; y < y1; y += step) {
            double yy = y + 0.5 * step;
            double xmin = 1e9, xmax = -1e9;
            for (int e = 0; e < 3; e++) {
                double[] p = v[e], q = v[(e + 1) % 3];
                double lo = Math.min(p[1], q[1]), hi = Math.max(p[1], q[1]);
                if (yy >= lo && yy < hi) {
                    double x = p[0] + (q[0] - p[0]) * ((yy - p[1]) / (q[1] - p[1]));
                    if (x < xmin) xmin = x;
                    if (x > xmax) xmax = x;
                }
            }
            if (xmax >= xmin) {
                int xa = (int) Math.max(-5, Math.floor(xmin)), xb = (int) Math.min(cam.sw + 5, Math.ceil(xmax));
                if (xb > xa) c.fill(xa, y, xb, y + step, col);
            }
        }
    }

    /** Ve doan thang 3D, do day tinh theo khoang cach. */
    static void line(DrawContext c, Cam cam, double[] a, double[] b, int rgb, float alpha, double worldThick) {
        double[] pa = new double[3], pb = new double[3];
        if (!cam.project(a[0], a[1], a[2], pa) || !cam.project(b[0], b[1], b[2], pb)) return;
        double dx = pb[0] - pa[0], dy = pb[1] - pa[1];
        double len = Math.hypot(dx, dy);
        if (len > 3000) return;
        double z = (pa[2] + pb[2]) / 2;
        int th = (int) Math.max(1, Math.min(8, worldThick / (z * cam.th) * cam.sh / 2.0));
        double spacing = Math.max(2.0, th * 1.5);
        int steps = (int) Math.min(40, Math.max(1, Math.ceil(len / spacing)));
        int col = Gfx.withAlpha(0xFF000000 | (rgb & 0xFFFFFF), (int) (255 * alpha));
        int h = th / 2;
        for (int s = 0; s < steps; s++) {
            double t0 = s / (double) steps, t1 = (s + 1) / (double) steps;
            int x0 = (int) (pa[0] + dx * t0), y0 = (int) (pa[1] + dy * t0);
            int x1 = (int) (pa[0] + dx * t1), y1 = (int) (pa[1] + dy * t1);
            int xa = Math.min(x0, x1) - h, xb = Math.max(x0, x1) - h + th;
            int ya = Math.min(y0, y1) - h, yb = Math.max(y0, y1) - h + th;
            if (xb < -10 || yb < -10 || xa > cam.sw + 10 || ya > cam.sh + 10) continue;
            c.fill(xa, ya, xb, yb, col);
        }
    }
}
