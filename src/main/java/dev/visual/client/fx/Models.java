package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

/** Model 3D don gian (duong net phat sang) cho Wings va Halo, ve moi frame nen muot, khong phu thuoc particle. */
final class Models {
    private Models() {}

    static void render(DrawContext c, MinecraftClient mc, FxRender.Cam cam, double frac) {
        ClientPlayerEntity p = mc.player;
        if (p == null || p.isSpectator()) return;
        boolean fpView = mc.options.getPerspective().isFirstPerson();
        if (ModuleManager.WINGS.enabled && ModuleManager.WINGS.bool("Model"))
            wings(c, cam, frac, p, fpView && ModuleManager.WINGS.bool("First Person"));
        if (ModuleManager.HALO.enabled && ModuleManager.HALO.bool("Model"))
            halo(c, cam, frac, p, fpView && ModuleManager.HALO.bool("First Person"));
    }

    private static int col(double x) {
        return Gfx.accent((float) x * 0.8f) & 0xFFFFFF;
    }

    private static void wings(DrawContext c, FxRender.Cam cam, double frac, ClientPlayerEntity p, boolean fp) {
        Module m = ModuleManager.WINGS;
        double size = m.num("Size");
        double yaw = Math.toRadians(fp ? p.getYaw() : p.getBodyYaw());
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
        boolean sneak = p.isSneaking();
        double base = fp ? 0.15 : (sneak ? 0.15 : 0.55);
        double amp = p.isOnGround() ? 0.15 : 0.45;
        double ang = base + amp * Math.sin((Fx.ticks + frac) * 0.12 * m.num("Flap Speed"));
        double cy = fp ? cam.feetY + cam.eyeOff - 0.75 : cam.feetY + (sneak ? 1.1 : 1.3);

        double[][] w = Fx.WING;
        int n = w.length;
        for (int side = -1; side <= 1; side += 2) {
            double[][] pts = new double[n][3];
            for (int i = 0; i < n; i++) {
                double out = w[i][0] * size;
                double wx, back;
                if (fp) {
                    wx = side * (0.55 + out * Math.cos(ang));
                    back = -1.4 + out * Math.sin(ang);
                } else {
                    wx = side * (0.18 + out * Math.cos(ang));
                    back = 0.18 + out * Math.sin(ang);
                }
                pts[i][0] = cam.feetX + rx * wx - fx * back;
                pts[i][1] = cy + w[i][1] * size;
                pts[i][2] = cam.feetZ + rz * wx - fz * back;
            }
            // vien canh (2 lop: vang sang + loi)
            for (int i = 0; i < n; i++) {
                int rgb = col(w[i][0]);
                double[] a = pts[i], b = pts[(i + 1) % n];
                FxRender.line(c, cam, a, b, rgb, 0.16f, 0.09);
                FxRender.line(c, cam, a, b, rgb, 0.95f, 0.028);
            }
            // long vu (tu goc canh toa ra)
            for (int k = 2; k < n; k += 2) {
                int rgb = col(w[k][0]);
                FxRender.line(c, cam, pts[0], pts[k], rgb, 0.10f, 0.07);
                FxRender.line(c, cam, pts[0], pts[k], rgb, 0.55f, 0.018);
            }
        }
    }

    private static void halo(DrawContext c, FxRender.Cam cam, double frac, ClientPlayerEntity p, boolean fp) {
        Module m = ModuleManager.HALO;
        double r = fp ? Math.max(0.9, m.num("Radius") * 2.2) : m.num("Radius");
        double y = fp ? cam.feetY + cam.eyeOff + 0.45 : cam.feetY + p.getHeight() + m.num("Height");
        int n = 40;
        double rot = (Fx.ticks + frac) * 0.06;
        double[] prev = null;
        double[] first = null;
        for (int i = 0; i <= n; i++) {
            double a = rot + i * Math.PI * 2 / n;
            double[] cur = {cam.feetX + Math.cos(a) * r, y, cam.feetZ + Math.sin(a) * r};
            if (i == 0) first = cur;
            if (prev != null) {
                int rgb = Gfx.accent(i / (float) n * 2f) & 0xFFFFFF;
                FxRender.line(c, cam, prev, cur, rgb, 0.18f, 0.10);
                FxRender.line(c, cam, prev, cur, rgb, 0.95f, 0.03);
            }
            prev = cur;
        }
    }
}
