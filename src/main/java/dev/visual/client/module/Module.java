package dev.visual.client.module;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public final String name, desc;
    public final Category category;
    public final boolean toggleable;
    public boolean enabled, expanded;
    public float anim;
    public final List<Setting> settings = new ArrayList<>();

    public Module(String name, String desc, Category category, boolean toggleable, boolean enabled) {
        this.name = name;
        this.desc = desc;
        this.category = category;
        this.toggleable = toggleable;
        this.enabled = enabled;
        this.anim = enabled ? 1f : 0f;
    }

    public Module add(Setting s) {
        settings.add(s);
        return this;
    }

    public void toggle() {
        if (toggleable) enabled = !enabled;
    }

    public Setting get(String n) {
        for (Setting s : settings) if (s.name.equals(n)) return s;
        return null;
    }

    public boolean bool(String n) {
        Setting s = get(n);
        return s != null && s.on;
    }

    public double num(String n) {
        Setting s = get(n);
        return s == null ? 0 : s.value;
    }
}
