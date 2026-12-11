package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Khi di qua block, block phat sang trong mot khoang thoi gian roi mo dan. */
final class StepGlow {
    private StepGlow() {}

    private static final class Cell {
        int x, z;
        double y;
        long tick;
        float weight;
    }

    private static final HashMap<Long, Cell> CELLS = new HashMap<>();

    static void update(ClientPlayerEntity p) {
        Module m = ModuleManager.STEP;
        long dur = (long) (m.num("Duration") * 20);
        int rad = (int) m.num("Radius");
        if (p.isOnGround()) {
            int bx = (int) Math.floor(p.getX()), bz = (int) Math.floor(p.getZ());
            for (int dx = -rad; dx <= rad; dx++) {
                for (int dz = -rad; dz <= rad; dz++) {
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    float wt = (float) Math.max(0.15, 1 - dist * 0.35);
                    long key = (((long) (bx + dx)) << 32) ^ ((bz + dz) & 0xFFFFFFFFL);
                    Cell c = CELLS.get(key);
                    if (c == null) {
                        if (CELLS.size() > 120) continue;
                        c = new Cell();
                        c.x = bx + dx;
                        c.z = bz + dz;
                        CELLS.put(key, c);
                    }
                    c.y = p.getY();
                    c.tick = Fx.ticks;
                    c.weight = wt;
                }
            }
        }
        Iterator<Map.Entry<Long, Cell>> it = CELLS.entrySet().iterator();
        while (it.hasNext()) {
            if (Fx.ticks - it.next().getValue().tick > dur) it.remove();
        }
    }

    static void render(DrawContext c, FxRender.Cam cam, double frac) {
        if (CELLS.isEmpty()) return;
        Module m = ModuleManager.STEP;
        double dur = m.num("Duration") * 20;
        boolean fill = m.bool("Fill"), outline = m.bool("Outline");
        float op = (float) (m.num("Opacity") / 100.0);
        Mesh mesh = new Mesh(c, cam);
        double time = (Fx.ticks + frac) * 0.1;
        for (Cell cell : CELLS.values()) {
            double dx = cell.x + 0.5 - cam.cx, dz = cell.z + 0.5 - cam.cz;
            if (dx * dx + dz * dz > 26 * 26) continue;
            double u = Math.max(0, Math.min(1, (Fx.ticks + frac - cell.tick) / dur));
            float al = (float) Math.pow(1 - u, 1.3) * cell.weight * op;
            if (al <= 0.01f) continue;
            double y = cell.y + 0.02;
            double x0 = cell.x, x1 = cell.x + 1, z0 = cell.z, z1 = cell.z + 1;
            int rgb = Models.acc((cell.x + cell.z) * 0.15 + time);
            double[] a = {x0, y, z0}, b = {x1, y, z0}, d = {x1, y, z1}, e = {x0, y, z1};
            if (fill) {
                mesh.quad(a, b, d, e, rgb, al * 0.55f);
                double in = 0.14;
                double[] ia = {x0 + in, y + 0.005, z0 + in}, ib = {x1 - in, y + 0.005, z0 + in};
                double[] id = {x1 - in, y + 0.005, z1 - in}, ie = {x0 + in, y + 0.005, z1 - in};
                mesh.quad(ia, ib, id, ie, Models.mix(rgb, 0xFFFFFF, 0.45), al * 0.5f);
            }
            if (outline) {
                int ol = Models.mix(rgb, 0xFFFFFF, 0.6);
                mesh.line(a, b, ol, al, 0.03);
                mesh.line(b, d, ol, al, 0.03);
                mesh.line(d, e, ol, al, 0.03);
                mesh.line(e, a, ol, al, 0.03);
            }
        }
        mesh.flush();
    }
}
