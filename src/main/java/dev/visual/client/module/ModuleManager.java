package dev.visual.client.module;

import dev.visual.client.Config;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> ALL = new ArrayList<>();

    public static Module WATERMARK, INFO, COORDS, KEYS, ARMOR, LIST, THEME, LAYOUT;
    public static Module TRAIL, AURA, HALO, WINGS, DEATH, HIT, RINGS, FLIES, SKY, SWING;

    private ModuleManager() {}

    public static List<Module> all() {
        return ALL;
    }

    public static void init() {
        WATERMARK = reg(new Module("Watermark", "Logo client goc tren trai", Category.HUD, true, true));

        INFO = reg(new Module("Info", "FPS, Ping, CPS", Category.HUD, true, true)
                .add(Setting.bool("Show FPS", true))
                .add(Setting.bool("Show Ping", true))
                .add(Setting.bool("Show CPS", true)));

        COORDS = reg(new Module("Coordinates", "Toa do va huong nhin", Category.HUD, true, true)
                .add(Setting.bool("Show Direction", true)));

        KEYS = reg(new Module("Keystrokes", "Hien thi phim WASD, chuot, space", Category.HUD, true, true)
                .add(Setting.bool("Show Mouse", true))
                .add(Setting.bool("Show Space", true)));

        ARMOR = reg(new Module("Armor HUD", "Giap va vat pham dang cam", Category.HUD, true, true)
                .add(Setting.bool("Show Durability", true)));

        LIST = reg(new Module("Module List", "Danh sach module dang bat", Category.HUD, true, true)
                .add(Setting.bool("Background", true)));

        String[] st = dev.visual.client.fx.Fx.STYLES;
        TRAIL = reg(new Module("Player Trail", "Vet hieu ung phia sau khi di chuyen", Category.VISUAL, true, false)
                .add(Setting.mode("Style", 0, st))
                .add(Setting.slider("Density", 3, 1, 10, 1))
                .add(Setting.slider("Size", 1, 0.5, 2, 0.1))
                .add(Setting.bool("First Person", true)));
        AURA = reg(new Module("Hand Aura", "Vong sang xoay quanh tay cam", Category.VISUAL, true, false)
                .add(Setting.mode("Style", 0, st))
                .add(Setting.slider("Density", 4, 1, 12, 1))
                .add(Setting.slider("Size", 1, 0.5, 2, 0.1)));
        HALO = reg(new Module("Halo", "Vong sang tren dau", Category.VISUAL, true, false)
                .add(Setting.mode("Style", 0, st))
                .add(Setting.slider("Points", 14, 6, 32, 1))
                .add(Setting.slider("Radius", 0.35, 0.2, 0.7, 0.05))
                .add(Setting.slider("Height", 0.3, 0.1, 0.8, 0.05))
                .add(Setting.slider("Size", 0.8, 0.5, 2, 0.1))
                .add(Setting.bool("First Person", true))
                .add(Setting.bool("Model", true)));
        WINGS = reg(new Module("Wings", "Canh anh sang phia sau lung", Category.VISUAL, true, false)
                .add(Setting.mode("Style", 0, st))
                .add(Setting.slider("Density", 14, 4, 40, 1))
                .add(Setting.slider("Size", 1, 0.6, 1.8, 0.1))
                .add(Setting.slider("Flap Speed", 4, 1, 10, 1))
                .add(Setting.bool("First Person", true))
                .add(Setting.bool("Model", true)));
        DEATH = reg(new Module("Death Animation", "Hieu ung khi nguoi/quai chet", Category.VISUAL, true, false)
                .add(Setting.mode("Effect", 0, "Soul Rise", "Burst", "Ring Wave"))
                .add(Setting.mode("Style", 0, st))
                .add(Setting.slider("Range", 32, 8, 48, 4))
                .add(Setting.bool("Players Only", false)));
        HIT = reg(new Module("Hit Sparks", "Tia sang khi danh trung", Category.VISUAL, true, false)
                .add(Setting.mode("Style", 0, st))
                .add(Setting.slider("Amount", 14, 4, 40, 1)));
        RINGS = reg(new Module("Step Rings", "Vong song duoi chan khi chay", Category.VISUAL, true, false)
                .add(Setting.mode("Style", 0, st))
                .add(Setting.slider("Size", 1, 0.5, 2, 0.1))
                .add(Setting.bool("Only Sprinting", false)));
        FLIES = reg(new Module("Fireflies", "Dom dom / hat sang bay quanh ban", Category.VISUAL, true, false)
                .add(Setting.mode("Style", 0, st))
                .add(Setting.slider("Density", 2, 1, 8, 1)));
        SWING = reg(new Module("Swing Animation", "Lam cham animation vung tay (chi hinh anh)", Category.VISUAL, true, false)
                .add(Setting.slider("Slowdown", 1.8, 1.0, 4.0, 0.1)));
        SKY = reg(new Module("Sky Tint", "Phu mau bau troi + vien sang man hinh", Category.VISUAL, true, false)
                .add(Setting.mode("Mode", 0, "Theme", "Sunset", "Night", "Aurora"))
                .add(Setting.slider("Strength", 20, 5, 60, 1))
                .add(Setting.bool("Sky Only", true))
                .add(Setting.bool("Stars", true))
                .add(Setting.bool("Vignette", true)));

        THEME = reg(new Module("Appearance", "Theme, gradient, kieu panel", Category.THEME, false, true)
                .add(Setting.mode("Preset", 1, dev.visual.client.render.Gfx.PRESETS))
                .add(Setting.slider("Hue", 275, 0, 360, 1))
                .add(Setting.slider("Hue 2", 325, 0, 360, 1))
                .add(Setting.slider("Saturation", 62, 20, 100, 1))
                .add(Setting.bool("Animated", true))
                .add(Setting.slider("Anim Speed", 3, 1, 10, 1))
                .add(Setting.mode("Panel Style", 0, "Glass", "Solid", "Outline"))
                .add(Setting.slider("Opacity", 70, 20, 100, 1))
                .add(Setting.slider("Radius", 4, 0, 8, 1))
                .add(Setting.bool("Glow", true))
                .add(Setting.bool("Text Shadow", true))
                .add(Setting.mode("Menu Key", 0, "RShift + Insert", "Right Shift", "Right Ctrl", "Right Alt", "Insert", "Home"))
                .add(Setting.mode("Effect Engine", 0, "Overlay", "World"))
                .add(Setting.bool("Debug Info", true)));
        THEME.expanded = true;

        LAYOUT = reg(new Module("Layout", "Dich vi tri cac thanh HUD (pixel)", Category.THEME, false, true)
                .add(Setting.slider("Left X", 0, -150, 150, 1))
                .add(Setting.slider("Left Y", 0, -150, 150, 1))
                .add(Setting.slider("Armor X", 0, -150, 150, 1))
                .add(Setting.slider("Armor Y", 0, -150, 150, 1))
                .add(Setting.slider("Keys X", 0, -150, 150, 1))
                .add(Setting.slider("Keys Y", 0, -150, 150, 1))
                .add(Setting.slider("List X", 0, -150, 150, 1))
                .add(Setting.slider("List Y", 0, -150, 150, 1)));
        LAYOUT.expanded = true;

        Config.load();
    }

    private static Module reg(Module m) {
        ALL.add(m);
        return m;
    }
}
