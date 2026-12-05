package dev.visual.client.module;

import dev.visual.client.Config;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> ALL = new ArrayList<>();

    public static Module WATERMARK, INFO, COORDS, KEYS, ARMOR, LIST, THEME, LAYOUT;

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
                .add(Setting.bool("Text Shadow", true)));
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
