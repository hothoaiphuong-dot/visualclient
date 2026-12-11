package dev.visual.client.fx;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Arm;

import java.util.Random;

/** Hand Aura: ban tay phat sang (glow nhieu lop + tia lap lanh), khong con vong xoay. */
final class HandGlow {
    private HandGlow() {}

    private static final Random R = new Random();

    private static int mainSide(ClientPlayerEntity p) {
        return p.getMainArm() == Arm.RIGHT ? 1 : -1;
    }

    static double[] handPos(FxRender.Cam cam, int side, boolean fp) {
        if (fp) {
            double lx = 0.42 * side, ly = -0.34, lz = 0.65;
            return new double[]{
                    cam.feetX + cam.lrx * lx + cam.lux * ly + cam.lfx * lz,
                    cam.feetY + cam.eyeOff + cam.luy * ly + cam.lfy * lz,
                    cam.feetZ + cam.lrz * lx + cam.luz * ly + cam.lfz * lz};
        }
        double lat = side * 0.37, fwd = 0.1;
        return new double[]{cam.feetX + cam.brx * lat + cam.bfx * fwd, cam.feetY + 0.8, cam.feetZ + cam.brz * lat + cam.bfz * fwd};
    }

    static void render(DrawContext c, FxRender.Cam cam, double frac, ClientPlayerEntity p, boolean fp) {
        Module m = ModuleManager.AURA;
        double size = m.num("Glow Size");
        double pulse = 1 + 0.2 * Math.sin((Fx.ticks + frac) * 0.1 * m.num("Pulse Speed"));
        int[] sides = m.bool("Both Hands") ? new int[]{-1, 1} : new int[]{mainSide(p)};
        double[] o = new double[3];
        for (int side : sides) {
            double[] w = handPos(cam, side, fp);
            if (!cam.project(w[0], w[1], w[2], o)) continue;
            double base = 0.11 * size * pulse / (o[2] * cam.th) * cam.sh / 2.0;
            base = Math.max(3, Math.min(cam.sh * 0.1, base));
            for (int i = 7; i >= 1; i--) {
                int rr = (int) (base * (0.4 + i * 0.5));
                int rgb = Models.acc(i * 0.12) & 0xFFFFFF;
                int a = (int) (22 + (8 - i) * 9);
                Gfx.rrect(c, (int) o[0] - rr, (int) o[1] - rr, rr * 2, rr * 2, rr, Gfx.withAlpha(0xFF000000 | rgb, a));
            }
            int core = (int) Math.max(2, base * 0.45);
            Gfx.rrect(c, (int) o[0] - core, (int) o[1] - core, core * 2, core * 2, core, Gfx.withAlpha(0xFFFFFFFF, 215));
        }
    }

    /** Vai tia lap lanh bay ra tu ban tay. */
    static void sparks(MinecraftClient mc, ClientPlayerEntity p) {
        Module m = ModuleManager.AURA;
        if (!m.bool("Sparks")) return;
        if (dev.visual.client.Perf.density() < 1f && R.nextFloat() > dev.visual.client.Perf.density()) return;
        boolean fp = mc.options.getPerspective().isFirstPerson();
        int side = mainSide(p);
        double jx = (R.nextDouble() - 0.5) * 0.18, jy = (R.nextDouble() - 0.5) * 0.18, jz = (R.nextDouble() - 0.5) * 0.18;
        if (fp) FxRender.addLocal(2, 0.42 * side + jx, -0.34 + jy, 0.65 + jz, 0, Gfx.accent(R.nextFloat() * 2f), 0.5f, 8);
        else FxRender.addLocal(1, side * 0.37 + jx, 0.8 + jy, 0.1 + jz, 0, Gfx.accent(R.nextFloat() * 2f), 0.5f, 8);
    }
}
