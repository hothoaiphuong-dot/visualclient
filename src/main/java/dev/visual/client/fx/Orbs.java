package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.render.Gfx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.ArrayList;
import java.util.Random;

/** Hat sang dang tinh the (octahedron) troi noi quanh nguoi choi. */
final class Orbs {
    private Orbs() {}

    private static final class O {
        double x, y, z, px, py, pz, vx, vy, vz, phase;
    }

    private static final ArrayList<O> LIST = new ArrayList<>();
    private static final Random R = new Random();

    static void update(ClientPlayerEntity p) {
        Module m = ModuleManager.FLIES;
        int count = (int) m.num("Count");
        double range = m.num("Range");
        while (LIST.size() < count) {
            O o = new O();
            o.phase = R.nextDouble() * 6.28;
            respawn(o, p, range);
            LIST.add(o);
        }
        while (LIST.size() > count) LIST.remove(LIST.size() - 1);
        for (O o : LIST) {
            o.px = o.x; o.py = o.y; o.pz = o.z;
            o.vx += (R.nextDouble() - 0.5) * 0.006;
            o.vy += (R.nextDouble() - 0.5) * 0.004;
            o.vz += (R.nextDouble() - 0.5) * 0.006;
            o.vx *= 0.95; o.vy *= 0.95; o.vz *= 0.95;
            o.x += o.vx; o.y += o.vy; o.z += o.vz;
            double dx = o.x - p.getX(), dz = o.z - p.getZ();
            if (dx * dx + dz * dz > range * range * 1.5 || Math.abs(o.y - p.getY()) > range) respawn(o, p, range);
        }
    }

    private static void respawn(O o, ClientPlayerEntity p, double range) {
        double a = R.nextDouble() * Math.PI * 2, r = 2 + R.nextDouble() * range * 0.8;
        o.x = o.px = p.getX() + Math.cos(a) * r;
        o.z = o.pz = p.getZ() + Math.sin(a) * r;
        o.y = o.py = p.getY() + 0.4 + R.nextDouble() * 3.2;
        o.vx = o.vy = o.vz = 0;
    }

    static void render(DrawContext c, FxRender.Cam cam, double frac) {
        if (LIST.isEmpty()) return;
        double size = ModuleManager.FLIES.num("Size");
        Mesh mesh = new Mesh(c, cam);
        double tt = Fx.ticks + frac;
        double[] o2 = new double[3];
        for (O o : LIST) {
            double x = o.px + (o.x - o.px) * frac, y = o.py + (o.y - o.py) * frac + Math.sin(tt * 0.1 + o.phase) * 0.12;
            double z = o.pz + (o.z - o.pz) * frac;
            int rgb = Models.acc(o.phase * 0.3);
            float tw = (float) (0.6 + 0.4 * Math.sin(tt * 0.2 + o.phase));
            mesh.octa(x, y, z, 0.05 * size, tt * 0.1 + o.phase, Models.mix(rgb, 0xFFFFFF, 0.3), tw);
            if (cam.project(x, y, z, o2)) {
                int r = (int) Math.max(2, Math.min(cam.sh * 0.05, 0.16 * size / (o2[2] * cam.th) * cam.sh / 2.0));
                if (dev.visual.client.Perf.glowLevel() > 0) {
                    Gfx.rrect(c, (int) o2[0] - r, (int) o2[1] - r, r * 2, r * 2, r, Gfx.withAlpha(0xFF000000 | rgb, (int) (40 * tw)));
                }
            }
        }
        mesh.flush();
    }
}
