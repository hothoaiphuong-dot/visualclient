package dev.visual.client.module;

public class Setting {
    public enum Type { BOOL, SLIDER, MODE }

    public final String name;
    public final Type type;
    public boolean on;
    public double value, min, max, step;
    public String[] options;
    public float anim;

    private Setting(String name, Type type) {
        this.name = name;
        this.type = type;
    }

    public static Setting bool(String name, boolean def) {
        Setting s = new Setting(name, Type.BOOL);
        s.on = def;
        s.anim = def ? 1f : 0f;
        return s;
    }

    public static Setting slider(String name, double def, double min, double max, double step) {
        Setting s = new Setting(name, Type.SLIDER);
        s.min = min;
        s.max = max;
        s.step = step;
        s.set(def);
        return s;
    }

    /** def = chi so lua chon mac dinh. Click trai: tiep, click phai: lui. */
    public static Setting mode(String name, int def, String... options) {
        Setting s = new Setting(name, Type.MODE);
        s.options = options;
        s.min = 0;
        s.max = options.length - 1;
        s.step = 1;
        s.set(def);
        return s;
    }

    public String modeName() {
        return options[(int) value];
    }

    public void set(double v) {
        v = Math.max(min, Math.min(max, v));
        if (step > 0) v = Math.round((v - min) / step) * step + min;
        value = Math.max(min, Math.min(max, v));
    }
}
