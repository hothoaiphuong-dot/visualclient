package dev.visual.client.module;

public enum Category {
    HUD("HUD"), VISUAL("Visuals"), THEME("Theme"), SETTINGS("Settings");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
