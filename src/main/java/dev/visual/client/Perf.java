package dev.visual.client;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;

/** Cac thong so giam hieu ung de tang FPS (doc tu module Settings). */
public final class Perf {
    private Perf() {}

    private static Module s() {
        return ModuleManager.SETTINGS;
    }

    public static boolean boost() {
        return s() != null && s().bool("FPS Boost");
    }

    /** Ti le sinh hieu ung 0.1 - 1.0 */
    public static float density() {
        if (s() == null) return 1f;
        float d = (float) s().num("Effect Density") / 100f;
        return boost() ? Math.min(d, 0.4f) : d;
    }

    public static int maxEffects() {
        if (s() == null) return 1000;
        int m = (int) s().num("Max Effects");
        return boost() ? Math.min(m, 350) : m;
    }

    /** 2 = glow day du, 1 = glow vua, 0 = khong glow */
    public static int glowLevel() {
        if (s() == null || boost()) return boost() ? 0 : 2;
        return switch ((int) s().num("Glow Quality")) {
            case 0 -> 2;
            case 1 -> 1;
            default -> 0;
        };
    }

    public static boolean modelLow() {
        return boost() || (s() != null && (int) s().num("Model Detail") == 1);
    }

    public static double range() {
        return s() == null ? 32 : s().num("Effect Range");
    }
}
