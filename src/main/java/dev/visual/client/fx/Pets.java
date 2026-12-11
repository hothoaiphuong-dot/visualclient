package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.render.Gfx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;

/** Pet di theo nguoi choi. 5 loai, dung bang cac khoi co bong. Chi la hinh anh phia ban. */
final class Pets {
    private Pets() {}

    private static boolean init;
    private static double cx, cy, cz, cyaw, px0, py0, pz0, yaw0, walk, swing;

    static void reset() {
        init = false;
    }

    static void update(ClientPlayerEntity p) {
        Module m = ModuleManager.PET;
        double dist = m.num("Follow Distance");
        int side = (int) m.num("Side");
        double by = Math.toRadians(p.getBodyYaw());
        double fx = -Math.sin(by), fz = Math.cos(by), rx = -Math.cos(by), rz = -Math.sin(by);
        double lat = side == 0 ? -1 : (side == 1 ? 1 : 0);
        double tx = p.getX() - fx * dist * 0.8 + rx * lat * dist * 0.7;
        double tz = p.getZ() - fz * dist * 0.8 + rz * lat * dist * 0.7;
        double ty = p.getY();
        if (!init || Math.hypot(tx - cx, tz - cz) > 16 || Math.abs(ty - cy) > 12) {
            cx = tx; cy = ty; cz = tz;
            cyaw = by;
            init = true;
        }
        px0 = cx; py0 = cy; pz0 = cz; yaw0 = cyaw;
        double dx = tx - cx, dz = tz - cz, d = Math.hypot(dx, dz);
        double sp = d > 0.25 ? Math.min(0.35, d * 0.18) : 0;
        if (d > 0.01) {
            cx += dx / d * sp;
            cz += dz / d * sp;
        }
        cy += (ty - cy) * 0.3;
        double moved = Math.hypot(cx - px0, cz - pz0);
        walk += moved * 6;
        swing = Math.min(1.0, moved * 8);
        double target = moved > 0.02 ? Math.atan2(-(cx - px0), cz - pz0) : Math.atan2(-(p.getX() - cx), p.getZ() - cz);
        cyaw = lerpAngle(cyaw, target, 0.25);
    }

    static double lerpAngle(double a, double b, double t) {
        double d = ((b - a + Math.PI) % (Math.PI * 2) + Math.PI * 2) % (Math.PI * 2) - Math.PI;
        return a + d * t;
    }

    private static int col(boolean nat, int natural, double off) {
        return nat ? natural : Models.mix(Models.acc(off), 0xFFFFFF, 0.1);
    }

    static void render(DrawContext c, FxRender.Cam cam, double frac, ClientPlayerEntity p) {
        if (!init) return;
        Module m = ModuleManager.PET;
        int type = (int) m.num("Pet Type");
        boolean nat = (int) m.num("Colors") == 0;
        double size = m.num("Size");
        double x = px0 + (cx - px0) * frac, y = py0 + (cy - py0) * frac, z = pz0 + (cz - pz0) * frac;
        double yaw = lerpAngle(yaw0, cyaw, frac);
        double tt = Fx.ticks + frac;
        boolean fly = type == 2 || type == 3 || type == 4;
        double hover = type == 4 ? 1.25 : (type == 2 ? 0.7 : (type == 3 ? 0.8 : 0));
        double bob = fly ? 0.08 * Math.sin(tt * 0.12) * size : 0;
        Mesh mesh = new Mesh(c, cam);
        Mesh.Xf xf = new Mesh.Xf(x, y + (hover * size) + bob, z, yaw, size);

        if (m.bool("Shadow")) { // bong duoi dat
            double gy = y + 0.02;
            double r = 0.28 * size;
            double[] ctr = {x, gy, z};
            for (int i = 0; i < 8; i++) {
                double a0 = i * Math.PI / 4, a1 = (i + 1) * Math.PI / 4;
                mesh.tri(ctr, new double[]{x + Math.cos(a0) * r, gy, z + Math.sin(a0) * r},
                        new double[]{x + Math.cos(a1) * r, gy, z + Math.sin(a1) * r}, 0x000000, 0.28f);
            }
        }
        switch (type) {
            case 0 -> cat(mesh, xf, tt, nat);
            case 1 -> slime(mesh, xf, tt, nat);
            case 2 -> ghost(mesh, xf, tt, nat, 0.88f);
            case 3 -> dragon(mesh, xf, tt, nat);
            default -> wisp(mesh, xf, tt, nat, size);
        }
        mesh.flush();
        if (type == 4) {
            double[] w = xf.w(0, 0.0, 0);
            double[] o = new double[3];
            if (cam.project(w[0], w[1], w[2], o)) {
                double base = 0.26 * size / (o[2] * cam.th) * cam.sh / 2.0;
                int rad = (int) Math.max(3, Math.min(cam.sh * 0.12, base));
                int rgb = col(nat, 0x7FE8FF, 0) & 0xFFFFFF;
                for (int i = 5; i >= 1; i--) {
                    int rr = rad * i / 3 + 2;
                    Gfx.rrect(c, (int) o[0] - rr, (int) o[1] - rr, rr * 2, rr * 2, rr, Gfx.withAlpha(0xFF000000 | rgb, 14 + (5 - i) * 6));
                }
            }
        }
    }

    // ------------------------------------------------------------ CAT
    private static void cat(Mesh m, Mesh.Xf xf, double tt, boolean nat) {
        int fur = col(nat, 0xE08A2E, 0), belly = col(nat, 0xF4D9A8, 0.3), dark = col(nat, 0xB8641A, 0.1);
        double sw = Math.sin(walk) * 0.7 * swing;
        m.part(xf, 0, 0, 0, 0, 0.3, 0, 0.24, 0.22, 0.5, 0, 0, fur, 1f);
        m.part(xf, 0, 0, 0, 0, 0.26, 0.18, 0.2, 0.14, 0.16, 0, 0, belly, 1f);
        m.part(xf, 0, 0, 0, 0, 0.46, 0.34, 0.22, 0.2, 0.2, 0, 0, fur, 1f);
        m.part(xf, 0, 0, 0, 0.07, 0.6, 0.34, 0.07, 0.1, 0.05, 0, 0, dark, 1f);
        m.part(xf, 0, 0, 0, -0.07, 0.6, 0.34, 0.07, 0.1, 0.05, 0, 0, dark, 1f);
        m.part(xf, 0, 0, 0, 0.05, 0.48, 0.445, 0.045, 0.05, 0.012, 0, 0, 0x7CFF7C, 1f);
        m.part(xf, 0, 0, 0, -0.05, 0.48, 0.445, 0.045, 0.05, 0.012, 0, 0, 0x7CFF7C, 1f);
        m.part(xf, 0, 0, 0, 0, 0.43, 0.45, 0.04, 0.03, 0.012, 0, 0, 0xF29AA5, 1f);
        double[][] legs = {{0.075, 0.17, 1}, {-0.075, 0.17, -1}, {0.075, -0.17, -1}, {-0.075, -0.17, 1}};
        for (double[] l : legs) {
            m.part(xf, l[0], 0.2, l[1], 0, -0.1, 0, 0.08, 0.2, 0.08, sw * l[2], 0, dark, 1f);
        }
        double tailRot = 0.7 + 0.25 * Math.sin(tt * 0.18);
        m.part(xf, 0, 0.34, -0.25, 0, 0, -0.14, 0.06, 0.06, 0.3, tailRot, 0, fur, 1f);
    }

    // ------------------------------------------------------------ SLIME
    private static void slime(Mesh m, Mesh.Xf xf, double tt, boolean nat) {
        int body = col(nat, 0x59D96B, 0), core = col(nat, 0x2E9A45, 0.4);
        double hop = Math.abs(Math.sin(tt * 0.25)) * (swing > 0.1 ? 0.12 : 0.03);
        double sq = Math.sin(tt * 0.25);
        double sy = 0.4 * (1 + 0.12 * sq), sxz = 0.42 * (1 - 0.06 * sq);
        m.part(xf, 0, 0, 0, 0, 0.2 + hop + sy / 2 - 0.2, 0, sxz * 0.5, sy * 0.5, sxz * 0.5, 0, 0, core, 0.95f);
        m.part(xf, 0, 0, 0, 0, 0.2 + hop + sy / 2 - 0.2, 0, sxz, sy, sxz, 0, 0, body, 0.62f);
        double ey = 0.22 + hop + sy / 2 - 0.2;
        m.part(xf, 0, 0, 0, 0.1, ey, sxz / 2 + 0.005, 0.06, 0.08, 0.02, 0, 0, 0x102010, 1f);
        m.part(xf, 0, 0, 0, -0.1, ey, sxz / 2 + 0.005, 0.06, 0.08, 0.02, 0, 0, 0x102010, 1f);
        m.part(xf, 0, 0, 0, 0, ey - 0.1, sxz / 2 + 0.005, 0.1, 0.03, 0.02, 0, 0, 0x102010, 1f);
    }

    // ------------------------------------------------------------ GHOST (dung chung cho hieu ung chet)
    static void ghost(Mesh m, Mesh.Xf xf, double tt, boolean nat, float al) {
        int body = nat ? 0xEAF2FF : Models.mix(Models.acc(0), 0xFFFFFF, 0.65);
        int shade = nat ? 0xBFD2F0 : Models.mix(Models.acc(0.5), 0xFFFFFF, 0.45);
        m.part(xf, 0, 0, 0, 0, 0.55, 0, 0.34, 0.5, 0.28, 0, 0, body, al);
        m.part(xf, 0, 0, 0, 0, 0.85, 0, 0.26, 0.14, 0.22, 0, 0, body, al);
        for (int i = 0; i < 4; i++) {
            double ox = -0.12 + i * 0.08;
            double h = 0.16 + 0.05 * Math.sin(tt * 0.3 + i * 1.7);
            m.part(xf, 0, 0, 0, ox, 0.3 - h / 2, 0, 0.08, h, 0.2, 0, 0, shade, al);
        }
        double arm = 0.5 + 0.25 * Math.sin(tt * 0.2);
        m.part(xf, 0.17, 0.7, 0, 0.0, -0.11, 0, 0.08, 0.22, 0.08, 0, -arm, body, al);
        m.part(xf, -0.17, 0.7, 0, 0.0, -0.11, 0, 0.08, 0.22, 0.08, 0, arm, body, al);
        m.part(xf, 0, 0, 0, 0.08, 0.65, 0.145, 0.07, 0.1, 0.02, 0, 0, 0x101018, 1f);
        m.part(xf, 0, 0, 0, -0.08, 0.65, 0.145, 0.07, 0.1, 0.02, 0, 0, 0x101018, 1f);
        m.part(xf, 0, 0, 0, 0, 0.5, 0.145, 0.08, 0.12, 0.02, 0, 0, 0x101018, 1f);
    }

    // ------------------------------------------------------------ BABY DRAGON
    private static void dragon(Mesh m, Mesh.Xf xf, double tt, boolean nat) {
        int body = col(nat, 0x3FBF6B, 0), belly = col(nat, 0xC8F0A0, 0.3), dark = col(nat, 0x1F7A42, 0.2);
        int bone = col(nat, 0xF0E6C8, 0.6);
        double sw = Math.sin(walk) * 0.6 * swing;
        m.part(xf, 0, 0, 0, 0, 0.3, 0, 0.26, 0.24, 0.5, 0, 0, body, 1f);
        m.part(xf, 0, 0, 0, 0, 0.22, 0.02, 0.2, 0.08, 0.36, 0, 0, belly, 1f);
        m.part(xf, 0, 0, 0, 0, 0.45, 0.35, 0.22, 0.2, 0.22, 0, 0, body, 1f);
        m.part(xf, 0, 0, 0, 0, 0.42, 0.5, 0.14, 0.1, 0.12, 0, 0, dark, 1f);
        m.part(xf, 0, 0, 0, 0.07, 0.6, 0.32, 0.04, 0.1, 0.04, -0.4, 0, bone, 1f);
        m.part(xf, 0, 0, 0, -0.07, 0.6, 0.32, 0.04, 0.1, 0.04, -0.4, 0, bone, 1f);
        m.part(xf, 0, 0, 0, 0.06, 0.5, 0.455, 0.04, 0.05, 0.012, 0, 0, 0xFFE040, 1f);
        m.part(xf, 0, 0, 0, -0.06, 0.5, 0.455, 0.04, 0.05, 0.012, 0, 0, 0xFFE040, 1f);
        double[][] legs = {{0.1, 0.17, 1}, {-0.1, 0.17, -1}, {0.1, -0.17, -1}, {-0.1, -0.17, 1}};
        for (double[] l : legs) {
            m.part(xf, l[0], 0.2, l[1], 0, -0.1, 0, 0.07, 0.2, 0.07, sw * l[2], 0, dark, 1f);
        }
        for (int i = 0; i < 3; i++) {
            double sz = 0.22 - i * 0.02, w = 0.12 - i * 0.03;
            double sway = Math.sin(tt * 0.2 - i * 0.8) * 0.05 * (i + 1);
            m.part(xf, 0, 0, 0, sway, 0.28 + i * 0.02, -0.38 - i * 0.2, w, w, sz, 0, 0, i == 2 ? bone : dark, 1f);
        }
        double flap = 0.3 + 0.6 * Math.sin(tt * 0.5);
        m.part(xf, 0.1, 0.42, -0.02, 0.2, 0.0, -0.04, 0.4, 0.02, 0.3, 0, flap, belly, 0.92f);
        m.part(xf, -0.1, 0.42, -0.02, -0.2, 0.0, -0.04, 0.4, 0.02, 0.3, 0, -flap, belly, 0.92f);
    }

    // ------------------------------------------------------------ WISP
    private static void wisp(Mesh m, Mesh.Xf xf, double tt, boolean nat, double size) {
        int core = col(nat, 0x7FE8FF, 0), inner = 0xFFFFFF;
        double[] c0 = xf.w(0, 0, 0);
        m.octa(c0[0], c0[1], c0[2], 0.14 * size, tt * 0.08, core, 0.95f);
        m.octa(c0[0], c0[1], c0[2], 0.075 * size, -tt * 0.12, inner, 1f);
        for (int i = 0; i < 3; i++) {
            double a = tt * 0.1 + i * Math.PI * 2 / 3;
            double r = 0.3 * size;
            m.octa(c0[0] + Math.cos(a) * r, c0[1] + Math.sin(tt * 0.07 + i) * 0.08 * size, c0[2] + Math.sin(a) * r,
                    0.05 * size, tt * 0.15, Models.mix(core, 0xFFFFFF, 0.4), 0.95f);
        }
    }
}
