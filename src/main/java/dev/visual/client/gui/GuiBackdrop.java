package dev.visual.client.gui;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.render.Gfx;
import net.minecraft.client.gui.DrawContext;

/** Cac nen dong cho ClickGUI: Galaxy, Aurora, Cyber, Sunset, Default. */
final class GuiBackdrop {
    private GuiBackdrop() {}

    private static int a(int color, float fade) {
        return Gfx.alpha(color, fade);
    }

    private static double frac(double v) {
        return v - Math.floor(v);
    }

    static void draw(DrawContext c, int w, int h, float fade) {
        Module g = ModuleManager.GUI;
        int style = (int) g.num("GUI Style");
        float dim = (float) g.num("Backdrop Dim") / 100f;
        double t = g.bool("Animations") ? System.currentTimeMillis() / 1000.0 : 0;
        int ba = (int) (120 + 135 * dim);
        switch (style) {
            case 0 -> galaxy(c, w, h, t, fade, ba, (int) g.num("Star Density"), g.bool("Shooting Stars"));
            case 1 -> aurora(c, w, h, t, fade, ba, dim);
            case 2 -> cyber(c, w, h, t, fade, ba);
            case 3 -> sunset(c, w, h, t, fade, ba);
            default -> {
                c.fillGradient(0, 0, w, h, a(0xC0060610, fade), a(0xD00C0818, fade));
                c.fillGradient(0, 0, w, h / 2, a(Gfx.withAlpha(Gfx.accent(0), 0x34), fade), 0x00000000);
            }
        }
    }

    // elip mem bang cac hang ngang
    private static void blob(DrawContext c, double cx, double cy, double rx, double ry, int color) {
        for (int j = (int) -ry; j < ry; j += 6) {
            double k = j / ry;
            double wd = rx * Math.sqrt(Math.max(0, 1 - k * k));
            c.fill((int) (cx - wd), (int) (cy + j), (int) (cx + wd), (int) (cy + j + 6), color);
        }
    }

    private static void stars(DrawContext c, int w, int h, double t, float fade, int n) {
        for (int i = 0; i < n; i++) {
            double sx = ((i * 7919) % 1000) / 1000.0 * w + t * (2 + (i % 3) * 2);
            sx = sx % w;
            double sy = ((i * 104729) % 1000) / 1000.0 * h;
            double tw = 0.35 + 0.65 * Math.sin(t * (1 + i % 4) + i);
            int sz = (i % 11 == 0) ? 2 : 1;
            int col = (i % 5 == 0) ? 0xFFBFD8FF : 0xFFFFFFFF;
            c.fill((int) sx, (int) sy, (int) sx + sz, (int) sy + sz, Gfx.withAlpha(col, (int) (255 * Math.max(0, tw) * fade)));
        }
    }

    private static void galaxy(DrawContext c, int w, int h, double t, float fade, int ba, int stars, boolean shoot) {
        c.fillGradient(0, 0, w, h, a(Gfx.withAlpha(0x03020C, ba), fade), a(Gfx.withAlpha(0x140A2B, ba), fade));
        int[] cols = {0x7B2CFF, 0x2C6BFF, 0xFF2CA8, 0x2CFFD0};
        for (int i = 0; i < 4; i++) {
            double cx = w * (0.2 + 0.6 * frac(i * 0.37)) + 20 * Math.sin(t * 0.15 + i);
            double cy = h * (0.25 + 0.5 * frac(i * 0.61)) + 14 * Math.cos(t * 0.12 + i * 2);
            for (int k = 4; k >= 1; k--) {
                blob(c, cx, cy, h * 0.12 * k + 10, h * 0.09 * k + 8, a(Gfx.withAlpha(cols[i], 9), fade));
            }
        }
        stars(c, w, h, t, fade, stars);
        if (shoot) {
            double cycle = 5.0, ph = (t % cycle) / cycle;
            if (ph < 0.2) {
                double p = ph / 0.2;
                long id = (long) (t / cycle);
                double sx0 = w * (0.1 + 0.6 * frac(id * 0.618)), sy0 = h * (0.05 + 0.3 * frac(id * 0.377));
                double hx = sx0 + p * w * 0.5, hy = sy0 + p * w * 0.5 * 0.45;
                for (int k = 0; k < 26; k++) {
                    int x = (int) (hx - k * 4), y = (int) (hy - k * 1.8);
                    int al = (int) (255 * (1 - k / 26.0) * (1 - p * 0.5) * fade);
                    c.fill(x, y, x + 2, y + 2, Gfx.withAlpha(0xFFDDEEFF, al));
                }
            }
        }
    }

    private static void aurora(DrawContext c, int w, int h, double t, float fade, int ba, float dim) {
        c.fillGradient(0, 0, w, h, a(Gfx.withAlpha(0x020812, ba), fade), a(Gfx.withAlpha(0x06101E, ba), fade));
        stars(c, w, h, t, fade, 45);
        for (int layer = 0; layer < 2; layer++) {
            int c1 = layer == 0 ? 0xFF2BFFB0 : 0xFF4DA8FF, c2 = layer == 0 ? 0xFF7B4DFF : 0xFFFF4DB8;
            double off = layer * 1.7;
            for (int x = 0; x < w; x += 3) {
                double ph = x * 0.012 + t * 0.4 + off;
                double amp = 0.5 + 0.5 * Math.sin(x * 0.007 + t * 0.25 + off);
                int top = (int) (h * (0.10 + 0.08 * Math.sin(ph) + layer * 0.08));
                int bottom = top + (int) (h * (0.30 + 0.2 * amp));
                int mid = (top + bottom) / 2;
                double hue = 0.5 + 0.5 * Math.sin(x * 0.004 + t * 0.3 + off);
                int col = Gfx.lerp(c1, c2, (float) hue);
                int al = (int) ((layer == 0 ? 110 : 70) * amp * (0.4 + 0.6 * dim) * fade);
                c.fillGradient(x, top, x + 3, mid, Gfx.withAlpha(col, 0), Gfx.withAlpha(col, al));
                c.fillGradient(x, mid, x + 3, bottom, Gfx.withAlpha(col, al), Gfx.withAlpha(col, 0));
            }
        }
    }

    private static void cyber(DrawContext c, int w, int h, double t, float fade, int ba) {
        c.fillGradient(0, 0, w, h, a(Gfx.withAlpha(0x05010F, ba), fade), a(Gfx.withAlpha(0x1A0530, ba), fade));
        int hor = (int) (h * 0.58);
        int R = (int) (h * 0.2);
        for (int j = 0; j < R; j += 2) {
            double k = (R - j) / (double) R;
            double wd = R * Math.sqrt(Math.max(0, 1 - k * k));
            if (j > R * 0.45 && (j / 4) % 3 == 0) continue; // soc ngang kieu retro
            int col = Gfx.lerp(0xFFFFE066, 0xFFFF2CA8, (float) (j / (double) R));
            c.fill((int) (w / 2.0 - wd), hor - R + j, (int) (w / 2.0 + wd), hor - R + j + 2, a(Gfx.withAlpha(col, 200), fade));
        }
        c.fill(0, hor, w, hor + 1, a(Gfx.withAlpha(Gfx.accent(0), 220), fade));
        double scroll = (t * 0.6) % 1.0;
        for (int k = 1; k <= 14; k++) {
            double u = (k + scroll) / 14.0;
            int y = hor + (int) ((h - hor) * u * u);
            c.fill(0, y, w, y + 1, a(Gfx.withAlpha(Gfx.accent((float) (k * 0.1)), (int) (150 * u)), fade));
        }
        for (int i = -8; i <= 8; i++) {
            for (int y = hor; y < h; y += 3) {
                double u = (y - hor) / (double) (h - hor);
                int x = (int) (w / 2.0 + i * (w * 0.11) * u);
                c.fill(x, y, x + 1, y + 3, a(Gfx.withAlpha(Gfx.accent((float) (i * 0.1)), (int) (110 * u)), fade));
            }
        }
    }

    private static void sunset(DrawContext c, int w, int h, double t, float fade, int ba) {
        c.fillGradient(0, 0, w, h / 2, a(Gfx.withAlpha(0x1B0B3A, ba), fade), a(Gfx.withAlpha(0xB0307A, ba), fade));
        c.fillGradient(0, h / 2, w, h, a(Gfx.withAlpha(0xB0307A, ba), fade), a(Gfx.withAlpha(0xFF8A3D, ba), fade));
        double sx = w * 0.5, sy = h * 0.62, sr = h * 0.14;
        for (int k = 4; k >= 1; k--) blob(c, sx, sy, sr * (1 + k * 0.45), sr * (1 + k * 0.45), a(Gfx.withAlpha(0xFFB060, 14), fade));
        blob(c, sx, sy, sr, sr, a(0xFFFFD27A, fade));
        int[] cols = {0xFF3A1250, 0xFF2A0C3C, 0xFF1A0828};
        for (int L = 0; L < 3; L++) {
            for (int x = 0; x < w; x += 4) {
                double ht = h * (0.16 + L * 0.07) + h * 0.05 * Math.sin(x * (0.012 + L * 0.006) + t * (0.15 + L * 0.1) + L * 2);
                c.fill(x, (int) (h - ht), x + 4, h, a(cols[L], fade));
            }
        }
    }
}
