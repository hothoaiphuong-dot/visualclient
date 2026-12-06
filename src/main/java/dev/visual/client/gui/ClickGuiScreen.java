package dev.visual.client.gui;

import dev.visual.client.Config;
import dev.visual.client.module.Category;
import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.module.Setting;
import dev.visual.client.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * ClickGUI dang immediate-mode: input doc truc tiep bang GLFW trong render()
 * de khong phu thuoc vao signature cua cac ham mouse event (hay doi giua cac ban MC).
 */
public class ClickGuiScreen extends Screen {
    private static final int W = 480, H = 310, SIDE = 112;
    private static final int GRAY = 0xFF8C8CA0;

    private float fade, scroll, scrollTarget, maxScroll;
    private Category cat = Category.HUD;
    private boolean prevL, prevR, clickL, clickR;
    private Setting dragging;

    public ClickGuiScreen() {
        super(Text.literal("Visual Client"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hx, double vy) {
        scrollTarget = Math.max(0, Math.min(maxScroll, scrollTarget - (float) vy * 26f));
        return true;
    }

    private int a(int color) {
        return Gfx.alpha(color, fade);
    }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my < y + h;
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        long win = mc.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(win, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        clickL = l && !prevL;
        clickR = r && !prevR;
        prevL = l;
        prevR = r;
        if (!l) dragging = null;

        fade += (1f - fade) * 0.2f;
        if (fade > 0.99f) fade = 1f;
        scrollTarget = Math.max(0, Math.min(maxScroll, scrollTarget));
        scroll += (scrollTarget - scroll) * 0.3f;

        TextRenderer tr = this.textRenderer;

        // nen toi + glow accent o tren
        c.fillGradient(0, 0, width, height, a(0xC0060610), a(0xD00C0818));
        c.fillGradient(0, 0, width, height / 2, a(Gfx.withAlpha(Gfx.accent(0), 0x34)), 0x00000000);

        int x = (width - W) / 2;
        int y = (height - H) / 2 + (int) ((1f - fade) * 14);

        // bong do
        for (int i = 1; i <= 6; i++) Gfx.rrect(c, x - i, y - i, W + i * 2, H + i * 2, 10 + i, a(0x12000000));
        Gfx.rrect(c, x - 1, y - 1, W + 2, H + 2, 11, a(Gfx.withAlpha(Gfx.accent(0), 0x70)));
        Gfx.rrect(c, x, y, W, H, 10, a(0xF2101016));

        // header
        int ex = Gfx.gradientText(c, tr, "VISUAL", x + 16, y + 15, 0, 0.14f, true, fade);
        c.drawText(tr, Text.literal(" CLIENT").formatted(net.minecraft.util.Formatting.BOLD), ex, y + 15,
                a(0xFFFFFFFF), true);
        String hint = "LMB: toggle  |  RMB: settings  |  Menu key: close";
        c.drawText(tr, hint, x + W - 16 - tr.getWidth(hint), y + 16, a(GRAY), false);
        for (int i = 0; i < W - 24; i++) {
            c.fill(x + 12 + i, y + 36, x + 13 + i, y + 37, a(Gfx.accent(i / (float) W * 2.5f)));
        }

        // sidebar
        Gfx.rrect(c, x + 8, y + 46, SIDE - 8, H - 54, 8, a(0xFF16161E));
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            int bx = x + 14, by = y + 54 + i * 28, bw = SIDE - 20, bh = 24;
            boolean hov = in(mx, my, bx, by, bw, bh);
            boolean sel = cat == cats[i];
            if (hov && clickL) {
                cat = cats[i];
                scrollTarget = 0;
                scroll = 0;
            }
            if (sel) {
                Gfx.rrect(c, bx, by, bw, bh, 6, a(Gfx.withAlpha(Gfx.accent(0), 0x3C)));
                Gfx.rrect(c, bx, by + 5, 3, bh - 10, 1, a(Gfx.accent(0)));
            } else if (hov) {
                Gfx.rrect(c, bx, by, bw, bh, 6, a(0x18FFFFFF));
            }
            c.drawText(tr, cats[i].label, bx + 14, by + 8, a(sel ? 0xFFFFFFFF : 0xFFB0B0C4), false);
        }
        c.drawText(tr, "v1.5.0", x + 18, y + H - 22, a(0xFF5E5E72), false);

        // content
        int cx = x + SIDE + 12, cy = y + 46, cw = W - SIDE - 24, ch = H - 58;
        boolean inC = in(mx, my, cx, cy, cw, ch);
        c.enableScissor(cx - 2, cy, cx + cw + 2, cy + ch);
        float yy = cy - scroll;
        for (Module m : ModuleManager.all()) {
            if (m.category != cat) continue;
            yy = drawModule(c, tr, m, cx, yy, cw, mx, my, inC);
        }
        c.disableScissor();
        maxScroll = Math.max(0, yy + scroll - cy - ch + 4);

        if (maxScroll > 0) {
            int th = Math.max(16, (int) (ch * ch / (ch + maxScroll)));
            int ty = cy + (int) (scroll / maxScroll * (ch - th));
            Gfx.rrect(c, cx + cw + 4, ty, 2, th, 1, a(Gfx.withAlpha(Gfx.accent(0), 0xA0)));
        }
    }

    private float drawModule(DrawContext c, TextRenderer tr, Module m, int cx, float fy, int cw,
                             int mx, int my, boolean inC) {
        int y = (int) fy, h = 30, w = cw - 8;
        boolean hov = inC && in(mx, my, cx, y, w, h);
        m.anim += ((m.enabled ? 1f : 0f) - m.anim) * 0.25f;

        Gfx.rrect(c, cx, y, w, h, 7, a(hov ? 0xFF23232E : 0xFF1B1B24));
        if (m.anim > 0.03f) {
            Gfx.rrect(c, cx, y + 7, 3, h - 14, 1, a(Gfx.withAlpha(Gfx.accent(0), (int) (255 * m.anim))));
        }
        c.drawText(tr, m.name, cx + 12, y + 6, a(0xFFFFFFFF), false);
        c.drawText(tr, m.desc, cx + 12, y + 17, a(GRAY), false);

        if (m.toggleable) {
            drawSwitch(c, cx + w - 36, y + 9, m.anim);
            if (!m.settings.isEmpty()) {
                c.drawText(tr, m.expanded ? "-" : "+", cx + w - 50, y + 11, a(GRAY), false);
            }
            if (hov && clickL) m.toggle();
            if (hov && clickR && !m.settings.isEmpty()) m.expanded = !m.expanded;
        }

        float next = fy + h + 4;
        boolean open = !m.toggleable || m.expanded;
        if (open && !m.settings.isEmpty()) {
            int groupH = 6;
            for (Setting s : m.settings) groupH += s.type == Setting.Type.SLIDER ? 30 : 22;
            Gfx.rrect(c, cx + 6, (int) next, w - 12, groupH, 6, a(0xFF15151C));
            float sy = next + 3;
            for (Setting s : m.settings) {
                sy = drawSetting(c, tr, s, cx + 16, sy, w - 32, mx, my, inC);
            }
            next += groupH + 4;
        }
        return next;
    }

    private float drawSetting(DrawContext c, TextRenderer tr, Setting s, int x, float fy, int iw,
                              int mx, int my, boolean inC) {
        int y = (int) fy;
        if (s.type == Setting.Type.BOOL) {
            boolean hov = inC && in(mx, my, x - 6, y, iw + 12, 22);
            if (hov && clickL) s.on = !s.on;
            s.anim += ((s.on ? 1f : 0f) - s.anim) * 0.3f;
            c.drawText(tr, s.name, x, y + 7, a(hov ? 0xFFFFFFFF : 0xFFD0D0E0), false);
            drawSwitch(c, x + iw - 26, y + 5, s.anim);
            return fy + 22;
        }
        if (s.type == Setting.Type.MODE) {
            boolean hov = inC && in(mx, my, x - 6, y, iw + 12, 22);
            int n = s.options.length;
            if (hov && clickL) s.set((s.value + 1) % n);
            if (hov && clickR) s.set((s.value - 1 + n) % n);
            c.drawText(tr, s.name, x, y + 7, a(hov ? 0xFFFFFFFF : 0xFFD0D0E0), false);
            String txt = "< " + s.modeName() + " >";
            Gfx.rrect(c, x + iw - tr.getWidth(txt) - 8, y + 3, tr.getWidth(txt) + 8, 16, 5,
                    a(Gfx.withAlpha(Gfx.accent(0), hov ? 0x40 : 0x22)));
            c.drawText(tr, txt, x + iw - tr.getWidth(txt) - 4, y + 7, a(Gfx.accent(0)), false);
            return fy + 22;
        }
        // slider
        int ty = y + 19;
        boolean hovTrack = inC && in(mx, my, x - 2, ty - 6, iw + 4, 16);
        if (hovTrack && clickL) dragging = s;
        if (dragging == s) {
            double t = Math.max(0, Math.min(1, (mx - x) / (double) iw));
            s.set(s.min + t * (s.max - s.min));
        }
        double frac = (s.value - s.min) / (s.max - s.min);
        String val = s.step >= 1 ? String.valueOf((int) s.value) : String.format("%.1f", s.value);
        c.drawText(tr, s.name, x, y + 4, a(0xFFD0D0E0), false);
        c.drawText(tr, val, x + iw - tr.getWidth(val), y + 4, a(Gfx.accent(0)), false);
        int fillW = Math.max(4, (int) (iw * frac));
        Gfx.rrect(c, x, ty, iw, 4, 2, a(0xFF2A2A36));
        Gfx.rrect(c, x, ty, fillW, 4, 2, a(Gfx.accent((float) frac)));
        Gfx.rrect(c, x + (int) (iw * frac) - 4, ty - 2, 8, 8, 4, a(0xFFFFFFFF));
        return fy + 30;
    }

    private void drawSwitch(DrawContext c, int x, int y, float t) {
        Gfx.rrect(c, x, y, 26, 12, 6, a(Gfx.lerp(0xFF30303C, Gfx.accent(0), t)));
        Gfx.rrect(c, x + 2 + (int) (t * 14), y + 2, 8, 8, 4, a(0xFFFFFFFF));
    }
}
