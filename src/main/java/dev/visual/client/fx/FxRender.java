package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Random;

/**
 * He thong hieu ung tu ve: vat the song trong the gioi 3D, duoc chieu len man hinh va ve bang DrawContext
 * (cung cach ve voi HUD), nen KHONG phu thuoc vao he thong particle / potion effect cua game va khong bi
 * anh huong boi cai dat Particles. Luu y: khong co kiem tra bi che boi block.
 */
public final class FxRender {
    private static final class P {
        double x, y, z, vx, vy, vz;
        int age, life, rgb;
        float size;
    }

    /** May anh ao: chieu diem 3D len toa do man hinh. */
    static final class Cam {
        double cx, cy, cz, fx, fy, fz, rx, rz, ux, uy, uz, th, aspect;
        double feetX, feetY, feetZ, eyeOff;
        int sw, sh;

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

    public static long spawned;
    public static long lastTick = System.nanoTime();

    private FxRender() {}

    public static int alive() {
        return LIST.size();
    }

    static void add(int style, double x, double y, double z, double vx, double vy, double vz,
                    int rgb, float scale, int life) {
        spawned++;
        if (LIST.size() >= 1400) return;
        P p = new P();
        p.x = x; p.y = y; p.z = z;
        p.vx = vx; p.vy = vy; p.vz = vz;
        switch (style) {
            case 1 -> p.rgb = 0xFFFFFF;
            case 2 -> {
                p.rgb = Gfx.lerp(0xFFFFD54A, 0xFFFF4A1A, R.nextFloat()) & 0xFFFFFF;
                p.vy += 0.02;
            }
            case 3 -> p.rgb = Gfx.lerp(0xFF4FE3FF, 0xFF9AF5FF, R.nextFloat()) & 0xFFFFFF;
            case 4 -> p.rgb = 0xFF4D8D;
            default -> p.rgb = rgb & 0xFFFFFF;
        }
        p.size = 0.07f * scale;
        p.life = life > 0 ? life : 24 + R.nextInt(16);
        LIST.add(p);
    }

    /** Goi 1 lan moi tick. */
    static void update() {
        for (P p : LIST) {
            p.age++;
            p.x += p.vx;
            p.y += p.vy;
            p.z += p.vz;
            p.vx *= 0.94;
            p.vy *= 0.94;
            p.vz *= 0.94;
        }
        LIST.removeIf(p -> p.age >= p.life);
    }

    private static Cam camera(DrawContext c, MinecraftClient mc, double frac) {
        ClientPlayerEntity pl = mc.player;
        Cam k = new Cam();
        k.sw = c.getScaledWindowWidth();
        k.sh = c.getScaledWindowHeight();
        Vec3d feet = pl.getLerpedPos((float) frac);
        k.feetX = feet.x; k.feetY = feet.y; k.feetZ = feet.z;
        k.eyeOff = pl.getEyeY() - pl.getY();
        double ex = feet.x, ey = feet.y + k.eyeOff, ez = feet.z;
        double yaw = Math.toRadians(pl.getYaw()), pitch = Math.toRadians(pl.getPitch());
        double lx = -Math.sin(yaw) * Math.cos(pitch), ly = -Math.sin(pitch), lz = Math.cos(yaw) * Math.cos(pitch);

        k.cx = ex; k.cy = ey; k.cz = ez;
        Perspective pe = mc.options.getPerspective();
        if (!pe.isFirstPerson()) {
            double d = 4.0;
            if (pe.isFrontView()) {
                k.cx = ex + lx * d; k.cy = ey + ly * d; k.cz = ez + lz * d;
                yaw += Math.PI;
                pitch = -pitch;
            } else {
                k.cx = ex - lx * d; k.cy = ey - ly * d; k.cz = ez - lz * d;
            }
        }
        k.fx = -Math.sin(yaw) * Math.cos(pitch);
        k.fy = -Math.sin(pitch);
        k.fz = Math.cos(yaw) * Math.cos(pitch);
        k.rx = -Math.cos(yaw);
        k.rz = -Math.sin(yaw);
        k.ux = -k.rz * k.fy;
        k.uy = k.rz * k.fx - k.rx * k.fz;
        k.uz = k.rx * k.fy;
        k.th = Math.tan(Math.toRadians(mc.options.getFov().getValue() / 2.0));
        k.aspect = k.sw / (double) k.sh;
        return k;
    }

    /** Goi moi frame (trong HUD). */
    public static void render(DrawContext c, MinecraftClient mc) {
        if (mc.player == null) return;
        boolean models = (ModuleManager.WINGS.enabled && ModuleManager.WINGS.bool("Model"))
                || (ModuleManager.HALO.enabled && ModuleManager.HALO.bool("Model"));
        if (LIST.isEmpty() && !models) return;
        double frac = Math.max(0, Math.min(1, (System.nanoTime() - lastTick) / 50_000_000.0));
        Cam cam = camera(c, mc, frac);
        int sw = cam.sw, sh = cam.sh;

        if (models) Models.render(c, mc, cam, frac);

        double[] o = new double[3];
        for (P p : LIST) {
            if (!cam.project(p.x + p.vx * frac, p.y + p.vy * frac, p.z + p.vz * frac, o)) continue;
            double sx = o[0], sy = o[1], zc = o[2];
            if (sx < -30 || sx > sw + 30 || sy < -30 || sy > sh + 30) continue;

            double diam = p.size / (zc * cam.th) * sh / 2.0;
            int sz = (int) Math.max(2, Math.min(sh * 0.05, diam));
            float life = 1f - (float) ((p.age + frac) / p.life);
            float a = Math.min(1f, life * 2.2f);
            if (a <= 0.02f) continue;

            int col = 0xFF000000 | p.rgb;
            int x = (int) sx, y = (int) sy;
            box(c, x, y, sz * 3, Gfx.withAlpha(col, (int) (255 * a * 0.10f)));
            box(c, x, y, (int) (sz * 1.8f), Gfx.withAlpha(col, (int) (255 * a * 0.28f)));
            if (sz >= 6) {
                Gfx.rrect(c, x - sz / 2, y - sz / 2, sz, sz, sz / 2, Gfx.withAlpha(col, (int) (255 * a * 0.95f)));
            } else {
                box(c, x, y, sz, Gfx.withAlpha(col, (int) (255 * a * 0.95f)));
            }
            box(c, x, y, Math.max(1, sz / 2), Gfx.withAlpha(0xFFFFFFFF, (int) (255 * a * 0.9f)));
        }
    }

    static void box(DrawContext c, int cx, int cy, int size, int color) {
        int h = size / 2;
        c.fill(cx - h, cy - h, cx - h + size, cy - h + size, color);
    }

    /** Ve doan thang 3D (noi 2 diem trong the gioi), do day tinh theo khoang cach. */
    static void line(DrawContext c, Cam cam, double[] a, double[] b, int rgb, float alpha, double worldThick) {
        double[] pa = new double[3], pb = new double[3];
        if (!cam.project(a[0], a[1], a[2], pa) || !cam.project(b[0], b[1], b[2], pb)) return;
        double dx = pb[0] - pa[0], dy = pb[1] - pa[1];
        double len = Math.hypot(dx, dy);
        if (len > 3000) return;
        double z = (pa[2] + pb[2]) / 2;
        int th = (int) Math.max(1, Math.min(8, worldThick / (z * cam.th) * cam.sh / 2.0));
        int steps = (int) Math.min(180, Math.max(1, len / Math.max(1.0, th * 0.8)));
        int col = Gfx.withAlpha(0xFF000000 | (rgb & 0xFFFFFF), (int) (255 * alpha));
        int h = th / 2;
        for (int s = 0; s <= steps; s++) {
            double t = s / (double) steps;
            int x = (int) (pa[0] + dx * t), y = (int) (pa[1] + dy * t);
            if (x < -10 || y < -10 || x > cam.sw + 10 || y > cam.sh + 10) continue;
            c.fill(x - h, y - h, x - h + th, y - h + th, col);
        }
    }
}
