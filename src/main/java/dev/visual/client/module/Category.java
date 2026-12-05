package dev.visual.client.module;

public enum Category {
    HUD("HUD"), VISUAL("Visuals"), THEME("Theme");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
