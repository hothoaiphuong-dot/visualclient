package dev.visual.client;

import dev.visual.client.module.Module;
import dev.visual.client.module.ModuleManager;
import dev.visual.client.module.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    private Config() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("visualclient.properties");
    }

    public static void load() {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file())) {
            p.load(in);
        } catch (IOException e) {
            return;
        }
        for (Module m : ModuleManager.all()) {
            String en = p.getProperty(m.name + ".enabled");
            if (en != null && m.toggleable) {
                m.enabled = Boolean.parseBoolean(en);
                m.anim = m.enabled ? 1f : 0f;
            }
            for (Setting s : m.settings) {
                String v = p.getProperty(m.name + "." + s.name);
                if (v == null) continue;
                try {
                    if (s.type == Setting.Type.BOOL) {
                        s.on = Boolean.parseBoolean(v);
                        s.anim = s.on ? 1f : 0f;
                    } else {
                        s.set(Double.parseDouble(v));
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : ModuleManager.all()) {
            p.setProperty(m.name + ".enabled", String.valueOf(m.enabled));
            for (Setting s : m.settings) {
                p.setProperty(m.name + "." + s.name,
                        s.type == Setting.Type.BOOL ? String.valueOf(s.on) : String.valueOf(s.value));
            }
        }
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "Visual Client");
        } catch (IOException ignored) {
        }
    }
}
