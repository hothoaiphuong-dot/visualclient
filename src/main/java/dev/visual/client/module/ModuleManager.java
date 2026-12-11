package dev.visual.client.module;

import dev.visual.client.Config;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> ALL = new ArrayList<>();

    public static Module GUI, MENU, SETTINGS, WATERMARK, INFO, COORDS, KEYS, ARMOR, LIST, THEME, LAYOUT;
    public static Module TRAIL, AURA, HALO, WINGS, PET, DEATH, HIT, JUMP, STEP, FLIES, SKY, SWING;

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

        TRAIL = reg(new Module("Player Trail", "Vet sang phia sau khi di chuyen (dai bang / duong / xoan)", Category.VISUAL, true, false)
                .add(Setting.mode("Trail Type", 0, "Sheet", "Streak", "Helix"))
                .add(Setting.slider("Length", 28, 10, 50, 1))
                .add(Setting.slider("Width", 0.3, 0.1, 0.6, 0.05))
                .add(Setting.slider("Height", 0.9, 0.3, 1.8, 0.1))
                .add(Setting.slider("Opacity", 85, 20, 100, 5)));
        AURA = reg(new Module("Hand Aura", "Ban tay phat sang (glow)", Category.VISUAL, true, false)
                .add(Setting.slider("Glow Size", 1, 0.5, 2.5, 0.1))
                .add(Setting.slider("Pulse Speed", 4, 1, 10, 1))
                .add(Setting.bool("Sparks", true))
                .add(Setting.bool("Both Hands", false)));
        HALO = reg(new Module("Halo", "Vong sang model 3D tren dau (goc nhin thu ba)", Category.VISUAL, true, false)
                .add(Setting.mode("Halo Type", 0, "Ring", "Double Ring", "Crown"))
                .add(Setting.slider("Radius", 0.35, 0.2, 0.7, 0.05))
                .add(Setting.slider("Height", 0.3, 0.1, 0.8, 0.05))
                .add(Setting.slider("Thickness", 0.08, 0.03, 0.2, 0.01))
                .add(Setting.slider("Spin Speed", 3, 1, 10, 1))
                .add(Setting.slider("Opacity", 85, 30, 100, 5)));
        WINGS = reg(new Module("Wings", "Canh model 3D co animation (goc nhin thu ba)", Category.VISUAL, true, false)
                .add(Setting.mode("Wing Type", 0, "Dragon", "Demon", "Angel", "Shadow", "Butterfly", "Crystal"))
                .add(Setting.mode("Colors", 0, "Natural", "Theme"))
                .add(Setting.slider("Size", 1, 0.6, 1.8, 0.1))
                .add(Setting.slider("Flap Speed", 4, 1, 10, 1))
                .add(Setting.slider("Animation", 1, 0, 2, 0.1))
                .add(Setting.slider("Opacity", 95, 30, 100, 5)));
        PET = reg(new Module("Pet", "Thu cung di theo ban (chi la hinh anh)", Category.VISUAL, true, false)
                .add(Setting.mode("Pet Type", 0, "Cat", "Slime", "Ghost", "Baby Dragon", "Wisp"))
                .add(Setting.mode("Colors", 0, "Natural", "Theme"))
                .add(Setting.slider("Size", 1, 0.5, 2.5, 0.1))
                .add(Setting.slider("Follow Distance", 2, 1, 5, 0.5))
                .add(Setting.mode("Side", 1, "Left", "Right", "Behind"))
                .add(Setting.bool("Shadow", true)));
        DEATH = reg(new Module("Death Animation", "Hieu ung khi nguoi/quai chet", Category.VISUAL, true, false)
                .add(Setting.mode("Effect", 0, "Soul Rise", "Shatter", "Shockwave"))
                .add(Setting.slider("Range", 32, 8, 48, 4))
                .add(Setting.bool("Players Only", false)));
        HIT = reg(new Module("Hit Effect", "Vet chem / manh vo khi danh trung", Category.VISUAL, true, false)
                .add(Setting.mode("Hit Effect", 0, "Slash", "Burst", "Both"))
                .add(Setting.slider("Amount", 12, 4, 30, 1)));
        JUMP = reg(new Module("Jump Circle", "Vong tron phep thuat duoi chan khi nhay", Category.VISUAL, true, false)
                .add(Setting.mode("Circle Type", 1, "Ring", "Rune", "Pulse"))
                .add(Setting.slider("Radius", 1.6, 0.8, 3.5, 0.1))
                .add(Setting.slider("Duration", 22, 10, 40, 1))
                .add(Setting.bool("On Landing", false)));
        STEP = reg(new Module("Step Glow", "Block ban di qua se phat sang roi mo dan", Category.VISUAL, true, false)
                .add(Setting.slider("Duration", 3, 1, 10, 0.5))
                .add(Setting.slider("Radius", 0, 0, 2, 1))
                .add(Setting.slider("Opacity", 70, 20, 100, 5))
                .add(Setting.bool("Fill", true))
                .add(Setting.bool("Outline", true)));
        FLIES = reg(new Module("Fireflies", "Hat sang dang tinh the troi noi quanh ban", Category.VISUAL, true, false)
                .add(Setting.slider("Count", 12, 3, 30, 1))
                .add(Setting.slider("Size", 1, 0.5, 2, 0.1))
                .add(Setting.slider("Range", 10, 5, 20, 1)));
        SWING = reg(new Module("Swing Animation", "Lam cham animation vung tay (chi hinh anh)", Category.VISUAL, true, false)
                .add(Setting.slider("Slowdown", 1.8, 1.0, 4.0, 0.1)));
        SKY = reg(new Module("Sky Tint", "Phu mau bau troi + vien sang man hinh", Category.VISUAL, true, false)
                .add(Setting.mode("Mode", 0, "Theme", "Sunset", "Night", "Aurora"))
                .add(Setting.slider("Strength", 20, 5, 60, 1))
                .add(Setting.bool("Sky Only", true))
                .add(Setting.bool("Stars", true))
                .add(Setting.bool("Vignette", true)));

        MENU = reg(new Module("Menu", "Doi phim mo ClickGUI", Category.SETTINGS, false, true)
                .add(Setting.mode("Menu Key", 0, "RShift + Insert", "Right Shift", "Right Ctrl", "Right Alt", "Insert", "Home")));
        MENU.expanded = true;

        GUI = reg(new Module("Interface", "Kieu giao dien ClickGUI (Galaxy, Aurora...)", Category.SETTINGS, false, true)
                .add(Setting.mode("GUI Style", 0, "Galaxy", "Aurora", "Cyber", "Sunset", "Default"))
                .add(Setting.slider("Window Opacity", 92, 50, 100, 1))
                .add(Setting.slider("Backdrop Dim", 60, 0, 100, 5))
                .add(Setting.bool("Animations", true))
                .add(Setting.slider("Star Density", 120, 30, 260, 10))
                .add(Setting.bool("Shooting Stars", true)));
        GUI.expanded = true;

        SETTINGS = reg(new Module("Performance", "Giam hieu ung de tang FPS", Category.SETTINGS, false, true)
                .add(Setting.bool("FPS Boost", false))
                .add(Setting.slider("Effect Density", 100, 10, 100, 5))
                .add(Setting.slider("Max Effects", 1000, 100, 1400, 100))
                .add(Setting.mode("Glow Quality", 0, "High", "Medium", "Low", "Off"))
                .add(Setting.mode("Model Detail", 0, "High", "Low"))
                .add(Setting.slider("Effect Range", 32, 8, 48, 4)));
        SETTINGS.expanded = true;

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
