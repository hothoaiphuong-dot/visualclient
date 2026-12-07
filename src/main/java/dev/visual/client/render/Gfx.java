package dev.visual.client.render;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

public final class Gfx {
    private Gfx() {}

    public static final String[] PRESETS = {"Custom", "Purple", "Ocean", "Sunset", "Mint", "Rose", "Lava", "Rainbow"};
    private static final float[][] PAIRS = {
            {0, 0}, {275, 325}, {190, 235}, {350, 42}, {150, 195}, {325, 8}, {8, 48}};

    public static boolean shadow() {
        return ModuleManager.THEME.bool("Text Shadow");
    }

    private static int hsv(float hueDeg, float sat) {
        float h = ((hueDeg % 360f) + 360f) % 360f / 360f;
        return 0xFF000000 | (MathHelper.hsvToRgb(h, sat, 1f) & 0xFFFFFF);
    }

    /** Mau accent (ARGB, opaque). offset dich vi tri tren gradient; Animated cho gradient chay. */
    public static int accent(float offset) {
        Module t = ModuleManager.THEME;
        int preset = (int) t.num("Preset");
        float sat = (float) t.num("Saturation") / 100f;
        double time = t.bool("Animated") ? System.currentTimeMillis() / 1000.0 * t.num("Anim Speed") * 0.15 : 0;

        if (preset == PRESETS.length - 1) { // Rainbow
            double h = (offset * 0.12 + time * 0.5) % 1.0;
            if (h < 0) h += 1.0;
            return 0xFF000000 | (MathHelper.hsvToRgb((float) h, sat, 1f) & 0xFFFFFF);
        }
        float h1, h2;
        if (preset == 0) {
            h1 = (float) t.num("Hue");
            h2 = (float) t.num("Hue 2");
        } else {
            h1 = PAIRS[preset][0];
            h2 = PAIRS[preset][1];
        }
        double x = offset * 0.4 + time * 2;
        float k = (float) Math.abs(((x % 2) + 2) % 2 - 1);
        k = k * k * (3 - 2 * k);
        return lerp(hsv(h1, sat), hsv(h2, sat), k);
    }

    public static int withAlpha(int c, int a) {
        return (Math.max(0, Math.min(255, a)) << 24) | (c & 0xFFFFFF);
    }

    public static int alpha(int c, float mul) {
        int a = (int) (((c >>> 24) & 0xFF) * mul);
        return withAlpha(c, a);
    }

    public static int lerp(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = 0;
        for (int sh = 0; sh <= 24; sh += 8) {
            int ca = (a >>> sh) & 0xFF, cb = (b >>> sh) & 0xFF;
            r |= ((int) (ca + (cb - ca) * t) & 0xFF) << sh;
        }
        return r;
    }

    public static void rrect(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            c.fill(x, y, x + w, y + h, color);
            return;
        }
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(Math.max(0, r * r - dy * dy)));
            c.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    /** Panel HUD theo kieu Glass / Solid / Outline, co the co glow. */
    public static void panel(DrawContext c, int x, int y, int w, int h) {
        Module t = ModuleManager.THEME;
        int r = (int) t.num("Radius");
        int style = (int) t.num("Panel Style");
        int op = (int) (t.num("Opacity") / 100.0 * 255);
        int acc = accent(0);

        if (t.bool("Glow") && !dev.visual.client.Perf.boost()) {
            for (int i = 3; i >= 1; i--) rrect(c, x - i * 2, y - i * 2, w + i * 4, h + i * 4, r + i * 2, withAlpha(acc, 9));
        }
        if (style == 1) { // Solid
            rrect(c, x, y, w, h, r, 0xF20E0E14);
            for (int i = r; i < w - r; i++) c.fill(x + i, y, x + i + 1, y + 2, accent(i / 60f));
        } else if (style == 2) { // Outline
            rrect(c, x - 1, y - 1, w + 2, h + 2, r + 1, withAlpha(acc, 0xD0));
            rrect(c, x, y, w, h, r, ((op / 2) << 24) | 0x0E0E14);
        } else { // Glass
            rrect(c, x - 1, y - 1, w + 2, h + 2, r + 1, withAlpha(acc, 0x50));
            rrect(c, x, y, w, h, r, (op << 24) | 0x0E0E14);
        }
    }

    /** Ve chu gradient theo tung ky tu. Tra ve x ket thuc. */
    public static int gradientText(DrawContext c, TextRenderer tr, String s, int x, int y,
                                   float off, float step, boolean bold, float fade) {
        for (int i = 0; i < s.length(); i++) {
            Text t = Text.literal(String.valueOf(s.charAt(i)));
            if (bold) t = ((net.minecraft.text.MutableText) t).formatted(Formatting.BOLD);
            c.drawText(tr, t, x, y, alpha(accent(off + i * step), fade), shadow());
            x += tr.getWidth(t);
        }
        return x;
    }
}
