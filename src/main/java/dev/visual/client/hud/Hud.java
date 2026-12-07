package dev.visual.client.hud;

import dev.visual.client.module.Category;
import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Hud {
    private static final int GRAY = 0xFF9A9AAE, WHITE = 0xFFFFFFFF;
    private static final Map<String, Float> ANIMS = new HashMap<>();
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean prevL, prevR;

    private Hud() {}

    private static boolean loggedHud, loggedSky;

    public static void render(DrawContext c, RenderTickCounter tick) {
        if (!loggedHud) {
            loggedHud = true;
            dev.visual.client.VisualClient.LOGGER.info("[VisualClient] HUD element is rendering");
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        pollCps(mc);
        if (mc.player == null || mc.options.hudHidden) return;

        TextRenderer tr = mc.textRenderer;
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight();

        int lx = 6 + off("Left X"), y = 6 + off("Left Y");
        if (ModuleManager.WATERMARK.enabled) y = watermark(c, tr, lx, y) + 4;
        if (ModuleManager.INFO.enabled) y = info(c, tr, mc, lx, y) + 4;
        if (ModuleManager.COORDS.enabled) coords(c, tr, mc, lx, y);
        if (ModuleManager.ARMOR.enabled) armor(c, tr, mc, 6 + off("Armor X"), sh / 2 - 6 + off("Armor Y"));
        if (ModuleManager.KEYS.enabled) keys(c, tr, sw + off("Keys X"), sh + off("Keys Y"));
        if (ModuleManager.LIST.enabled) list(c, tr, sw + off("List X"), off("List Y"));
    }

    /** Phu mau bau troi (chi phan tren duong chan troi) + sao + vien sang. Ve duoi cac phan HUD khac. */
    public static void renderSky(DrawContext c, RenderTickCounter tick) {
        if (!loggedSky) {
            loggedSky = true;
            dev.visual.client.VisualClient.LOGGER.info("[VisualClient] Sky/FX element is rendering");
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        Module sky = ModuleManager.SKY;
        if (sky != null && sky.enabled) drawSky(c, sky, mc);
        dev.visual.client.fx.FxRender.render(c, mc, tick.getTickProgress(false));
        if (ModuleManager.THEME.bool("Debug Info")) {
            String t = "FX " + (ModuleManager.THEME.num("Effect Engine") == 0 ? "Overlay" : "World")
                    + " | ticks " + dev.visual.client.fx.Fx.ticks
                    + " | spawned " + dev.visual.client.fx.FxRender.spawned
                    + " | alive " + dev.visual.client.fx.FxRender.alive();
            c.drawText(mc.textRenderer, t, c.getScaledWindowWidth() / 2 - mc.textRenderer.getWidth(t) / 2,
                    c.getScaledWindowHeight() / 2 + 14,
                    0xFFFFFFFF, true);
        }
    }

    private static void drawSky(DrawContext c, Module m, MinecraftClient mc) {
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight();
        float s = (float) m.num("Strength") / 100f;
        double time = System.currentTimeMillis() / 1000.0;
        int top, bot;
        switch ((int) m.num("Mode")) {
            case 1 -> { top = 0xFFFF8A3D; bot = 0xFFC13CFF; }
            case 2 -> { top = 0xFF1B2CB0; bot = 0xFF05030F; }
            case 3 -> {
                float k = (float) (0.5 + 0.5 * Math.sin(time * 0.5));
                top = Gfx.lerp(0xFF2BFFB0, 0xFF7B4DFF, k);
                bot = Gfx.lerp(0xFF7B4DFF, 0xFF2BD0FF, k);
            }
            default -> { top = Gfx.accent(0); bot = Gfx.accent(2f); }
        }

        double fov = mc.options.getFov().getValue();
        boolean skyOnly = m.bool("Sky Only");
        int hy = sh; // y cua duong chan troi tren man hinh
        if (skyOnly) {
            double t = Math.tan(Math.toRadians(mc.player.getPitch())) / Math.tan(Math.toRadians(fov / 2));
            hy = (int) (sh / 2.0 - t * sh / 2.0);
            hy = Math.max(0, Math.min(sh, hy));
        }
        if (hy > 0) {
            c.fillGradient(0, 0, sw, hy, Gfx.withAlpha(top, (int) (255 * s)), Gfx.withAlpha(bot, (int) (255 * s * 0.7f)));
            if (skyOnly) { // vang sang sat duong chan troi
                c.fillGradient(0, Math.max(0, hy - sh / 5), sw, hy, 0x00000000, Gfx.withAlpha(bot, (int) (255 * s * 0.9f)));
            }
        }
        if (skyOnly && hy < sh) {
            c.fill(0, hy, sw, sh, Gfx.withAlpha(bot, (int) (255 * s * 0.12f)));
        }

        if (m.bool("Stars") && hy > 8) {
            double yawP = mc.player.getYaw(), pitchP = mc.player.getPitch();
            double hfov = fov * sw / (double) sh;
            for (int i = 0; i < (dev.visual.client.Perf.boost() ? 40 : 110); i++) {
                double sy = (i * 137.508) % 360;
                double se = 4 + ((i * 7919) % 1000) / 1000.0 * 80;
                double dy = ((sy - yawP + 540) % 360 + 360) % 360 - 180;
                if (Math.abs(dy) > hfov / 2 + 4) continue;
                int x = (int) (sw / 2.0 + dy / hfov * sw);
                int y = (int) (sh / 2.0 + ((-se) - pitchP) / fov * sh);
                if (y < 0 || y >= hy) continue;
                float tw = (float) (0.5 + 0.5 * Math.sin(time * 2 + i));
                int a = (int) (255 * (0.35 + 0.65 * tw) * Math.min(1f, 0.4f + s * 2f));
                int sz = (i % 5 == 0) ? 2 : 1;
                c.fill(x, y, x + sz, y + sz, Gfx.withAlpha(0xFFFFFFFF, a));
            }
        }

        if (m.bool("Vignette")) {
            int acc = Gfx.accent(1f), th = dev.visual.client.Perf.boost() ? 20 : 48;
            for (int i = 0; i < th; i++) {
                float k = 1f - i / (float) th;
                int col = Gfx.withAlpha(acc, (int) (170 * s * 1.6f * k * k));
                c.fill(0, i, sw, i + 1, col);
                c.fill(0, sh - i - 1, sw, sh - i, col);
                c.fill(i, 0, i + 1, sh, col);
                c.fill(sw - i - 1, 0, sw - i, sh, col);
            }
        }
    }

    private static int off(String n) {
        return (int) ModuleManager.LAYOUT.num(n);
    }

    // ---------- watermark ----------
    private static int watermark(DrawContext c, TextRenderer tr, int x, int y) {
        int w = tr.getWidth("Visual Client") + 16, h = 19;
        Gfx.panel(c, x, y, w, h);
        int ex = Gfx.gradientText(c, tr, "Visual", x + 8, y + 5, 0, 0.12f, false, 1f);
        c.drawText(tr, " Client", ex, y + 5, WHITE, Gfx.shadow());
        return y + h;
    }

    // ---------- info ----------
    private static int info(DrawContext c, TextRenderer tr, MinecraftClient mc, int x, int y) {
        Module m = ModuleManager.INFO;
        int rows = 0, w = 0;
        String[][] lines = new String[3][];
        if (m.bool("Show FPS")) lines[rows++] = new String[]{"FPS ", String.valueOf(mc.getCurrentFps())};
        if (m.bool("Show Ping")) {
            int ping = 0;
            var nh = mc.getNetworkHandler();
            if (nh != null) {
                var e = nh.getPlayerListEntry(mc.player.getUuid());
                if (e != null) ping = e.getLatency();
            }
            lines[rows++] = new String[]{"Ping ", ping + " ms"};
        }
        if (m.bool("Show CPS")) lines[rows++] = new String[]{"CPS ", LEFT.size() + " | " + RIGHT.size()};
        if (rows == 0) return y;
        for (int i = 0; i < rows; i++) w = Math.max(w, tr.getWidth(lines[i][0]) + tr.getWidth(lines[i][1]));
        w += 16;
        int h = rows * 11 + 7;
        Gfx.panel(c, x, y, w, h);
        for (int i = 0; i < rows; i++) {
            int ty = y + 5 + i * 11;
            c.drawText(tr, lines[i][0], x + 8, ty, GRAY, Gfx.shadow());
            c.drawText(tr, lines[i][1], x + 8 + tr.getWidth(lines[i][0]), ty, Gfx.accent(i * 0.3f), Gfx.shadow());
        }
        return y + h;
    }

    // ---------- coordinates ----------
    private static void coords(DrawContext c, TextRenderer tr, MinecraftClient mc, int x, int y) {
        String[][] kv = {
                {"X ", String.valueOf((int) Math.floor(mc.player.getX()))},
                {"Y ", String.valueOf((int) Math.floor(mc.player.getY()))},
                {"Z ", String.valueOf((int) Math.floor(mc.player.getZ()))}
        };
        int rowW = 0;
        for (String[] p : kv) rowW += tr.getWidth(p[0]) + tr.getWidth(p[1]);
        rowW += 8 * 2;
        boolean dir = ModuleManager.COORDS.bool("Show Direction");
        String facing = "";
        if (dir) {
            String f = mc.player.getHorizontalFacing().asString();
            facing = "Facing " + Character.toUpperCase(f.charAt(0)) + f.substring(1);
        }
        int w = Math.max(rowW, tr.getWidth(facing)) + 16;
        int h = dir ? 29 : 18;
        Gfx.panel(c, x, y, w, h);
        int cx = x + 8;
        for (int i = 0; i < 3; i++) {
            c.drawText(tr, kv[i][0], cx, y + 5, GRAY, Gfx.shadow());
            cx += tr.getWidth(kv[i][0]);
            c.drawText(tr, kv[i][1], cx, y + 5, WHITE, Gfx.shadow());
            cx += tr.getWidth(kv[i][1]) + 8;
        }
        if (dir) c.drawText(tr, facing, x + 8, y + 17, Gfx.accent(0.5f), Gfx.shadow());
    }

    // ---------- armor ----------
    private static void armor(DrawContext c, TextRenderer tr, MinecraftClient mc, int x, int y) {
        EquipmentSlot[] slots = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET};
        boolean dur = ModuleManager.ARMOR.bool("Show Durability");
        int h = slots.length * 20 + 4;
        Gfx.panel(c, x, y, 26, h);
        for (int i = 0; i < slots.length; i++) {
            ItemStack st = mc.player.getEquippedStack(slots[i]);
            if (st.isEmpty()) continue;
            int iy = y + 4 + i * 20;
            c.drawItem(st, x + 5, iy);
            if (dur) c.drawStackOverlay(tr, st, x + 5, iy);
        }
    }

    // ---------- keystrokes ----------
    private static void keys(DrawContext c, TextRenderer tr, int sw, int sh) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Module m = ModuleManager.KEYS;
        boolean mouse = m.bool("Show Mouse"), space = m.bool("Show Space");
        int s = 22, g = 3, total = s * 3 + g * 2;
        int rows = 2 + (mouse ? 1 : 0);
        int height = rows * s + (rows - 1) * g + (space ? g + 14 : 0);
        int x0 = sw - total - 8, y = sh - height - 8;

        box(c, tr, "w", "W", x0 + s + g, y, s, s, mc.options.forwardKey.isPressed(), 0.0f, null);
        y += s + g;
        box(c, tr, "a", "A", x0, y, s, s, mc.options.leftKey.isPressed(), 0.2f, null);
        box(c, tr, "s", "S", x0 + s + g, y, s, s, mc.options.backKey.isPressed(), 0.4f, null);
        box(c, tr, "d", "D", x0 + (s + g) * 2, y, s, s, mc.options.rightKey.isPressed(), 0.6f, null);
        y += s + g;
        if (mouse) {
            int bw = (total - g) / 2;
            box(c, tr, "lmb", "LMB", x0, y, bw, s, prevL, 0.8f, String.valueOf(LEFT.size()));
            box(c, tr, "rmb", "RMB", x0 + bw + g, y, bw, s, prevR, 1.0f, String.valueOf(RIGHT.size()));
            y += s + g;
        }
        if (space) {
            boolean down = mc.options.jumpKey.isPressed();
            box(c, tr, "space", "", x0, y, total, 14, down, 0.5f, null);
            int lw = 20;
            c.fill(x0 + total / 2 - lw / 2, y + 6, x0 + total / 2 + lw / 2, y + 8,
                    Gfx.lerp(0xFFB8B8C8, 0xFF101018, ANIMS.getOrDefault("space", 0f)));
        }
    }

    private static void box(DrawContext c, TextRenderer tr, String id, String label, int x, int y,
                            int w, int h, boolean pressed, float off, String sub) {
        float a = ANIMS.getOrDefault(id, 0f);
        a += ((pressed ? 1f : 0f) - a) * 0.3f;
        ANIMS.put(id, a);
        int op = (int) (ModuleManager.THEME.num("Opacity") / 100.0 * 255);
        int fill = Gfx.lerp((op << 24) | 0x0E0E14, Gfx.withAlpha(Gfx.accent(off), 0xE0), a);
        int r = Math.min((int) ModuleManager.THEME.num("Radius"), h / 2);
        Gfx.rrect(c, x - 1, y - 1, w + 2, h + 2, r + 1, Gfx.withAlpha(Gfx.accent(off), 0x40 + (int) (a * 60)));
        Gfx.rrect(c, x, y, w, h, r, fill);
        int tc = Gfx.lerp(0xFFD0D0E0, 0xFF101018, a);
        if (sub == null) {
            c.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + (h - 8) / 2, tc, false);
        } else {
            c.drawText(tr, label, x + (w - tr.getWidth(label)) / 2, y + 3, tc, false);
            c.drawText(tr, sub, x + (w - tr.getWidth(sub)) / 2, y + 12, Gfx.lerp(GRAY, 0xFF30303C, a), false);
        }
    }

    // ---------- module list ----------
    private static void list(DrawContext c, TextRenderer tr, int sw, int yOff) {
        boolean bg = ModuleManager.LIST.bool("Background");
        List<Module> en = ModuleManager.all().stream()
                .filter(m -> m.enabled && (m.category == Category.HUD || m.category == Category.VISUAL) && m != ModuleManager.LIST)
                .sorted(Comparator.comparingInt((Module m) -> -tr.getWidth(m.name)))
                .toList();
        int y = 6 + yOff, i = 0;
        for (Module m : en) {
            int w = tr.getWidth(m.name) + 10, x = sw - w - 3;
            int col = Gfx.accent(i * 0.25f);
            if (bg) c.fill(x, y, sw - 3, y + 13, 0x960E0E14);
            c.fill(sw - 3, y, sw - 1, y + 13, col);
            c.drawText(tr, m.name, x + 5, y + 3, col, Gfx.shadow());
            y += 13;
            i++;
        }
    }

    // ---------- cps ----------
    private static void pollCps(MinecraftClient mc) {
        long win = mc.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (l && !prevL) LEFT.addLast(now);
        if (r && !prevR) RIGHT.addLast(now);
        prevL = l;
        prevR = r;
        while (!LEFT.isEmpty() && now - LEFT.peekFirst() > 1000) LEFT.pollFirst();
        while (!RIGHT.isEmpty() && now - RIGHT.peekFirst() > 1000) RIGHT.pollFirst();
    }
}
