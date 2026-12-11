package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.ArrayList;

/** Vet di chuyen: dai bang (Sheet), duong sang (Streak), hai soi xoan (Helix). */
final class Trail {
    private Trail() {}

    private static final ArrayList<double[]> PTS = new ArrayList<>();

    static void clear() {
        PTS.clear();
    }

    static void update(ClientPlayerEntity p) {
        Module m = ModuleManager.TRAIL;
        int max = (int) m.num("Length");
        boolean moving = p.getVelocity().horizontalLength() > 0.03 || (!p.isOnGround() && p.getVelocity().lengthSquared() > 0.01);
        if (moving) PTS.add(new double[]{p.getX(), p.getY(), p.getZ()});
        else if (!PTS.isEmpty()) PTS.remove(0);
        while (PTS.size() > max) PTS.remove(0);
    }

    static void render(DrawContext c, FxRender.Cam cam, double frac, ClientPlayerEntity p) {
        if (PTS.size() < 2) return;
        Module m = ModuleManager.TRAIL;
        int type = (int) m.num("Trail Type");
        double width = m.num("Width"), height = m.num("Height");
        float al = (float) (m.num("Opacity") / 100.0);
        int n = PTS.size();
        double[][] pts = new double[n + 1][];
        for (int i = 0; i < n; i++) pts[i] = PTS.get(i);
        pts[n] = new double[]{cam.feetX, cam.feetY, cam.feetZ};
        int total = n + 1;
        Mesh mesh = new Mesh(c, cam);
        double time = (Fx.ticks + frac) * 0.25;
        for (int i = 0; i < total - 1; i++) {
            double u0 = i / (double) (total - 1), u1 = (i + 1) / (double) (total - 1);
            double[] a = pts[i], b = pts[i + 1];
            int rgb = Models.acc((1 - u1) * 2);
            float fa = (float) (u1 * u1) * al;
            if (type == 0) { // Sheet
                double h0 = 0.05, h1 = Math.max(0.1, height) * Math.pow(u0, 0.6), h2 = Math.max(0.1, height) * Math.pow(u1, 0.6);
                double[] a0 = {a[0], a[1] + h0, a[2]}, a1 = {a[0], a[1] + h1, a[2]};
                double[] b0 = {b[0], b[1] + h0, b[2]}, b1 = {b[0], b[1] + h2, b[2]};
                mesh.quad(a0, b0, b1, a1, Models.mix(rgb, 0xFFFFFF, 0.2), fa * 0.8f);
                mesh.line(a1, b1, Models.mix(rgb, 0xFFFFFF, 0.5), fa, 0.02);
            } else if (type == 1) { // Streak
                double hh = Math.max(0.1, height);
                double[] a1 = {a[0], a[1] + 0.3, a[2]}, b1 = {b[0], b[1] + 0.3, b[2]};
                double[] a2 = {a[0], a[1] + hh, a[2]}, b2 = {b[0], b[1] + hh, b[2]};
                mesh.line(a1, b1, rgb, fa, 0.035 * (0.4 + u1));
                mesh.line(a2, b2, Models.mix(rgb, 0xFFFFFF, 0.3), fa, 0.035 * (0.4 + u1));
            } else { // Helix
                double dx = b[0] - a[0], dz = b[2] - a[2], len = Math.hypot(dx, dz);
                double px = len > 1e-6 ? -dz / len : 1, pz = len > 1e-6 ? dx / len : 0;
                for (int s = 0; s < 2; s++) {
                    double ph0 = i * 0.7 + time + s * Math.PI, ph1 = (i + 1) * 0.7 + time + s * Math.PI;
                    double w0 = Math.sin(ph0) * width, w1 = Math.sin(ph1) * width;
                    double h0 = 0.9 + Math.cos(ph0) * 0.35, h1 = 0.9 + Math.cos(ph1) * 0.35;
                    double[] p0 = {a[0] + px * w0, a[1] + h0, a[2] + pz * w0};
                    double[] p1 = {b[0] + px * w1, b[1] + h1, b[2] + pz * w1};
                    mesh.line(p0, p1, Models.mix(rgb, 0xFFFFFF, 0.2 * s), fa, 0.04 * (0.4 + u1));
                }
            }
        }
        mesh.flush();
    }
}
