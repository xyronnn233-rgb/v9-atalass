package atalass.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Хранит назначенные в клиенте клавиши (config/atalass-client.properties). */
final class Config {
    private static final Properties P = new Properties();
    private static Path file;

    static void load() {
        file = FabricLoader.getInstance().getConfigDir().resolve("atalass-client.properties");
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                P.load(r);
            } catch (IOException ignored) {
            }
            // Убранные из клиента моды: стираем их старые бинды из конфига.
            if (P.keySet().removeIf(k -> k.toString().startsWith("kitsort.") || k.toString().startsWith("ghast"))) {
                save();
            }
        }
    }

    private static void save() {
        try (Writer w = Files.newBufferedWriter(file)) {
            P.store(w, "Atalass Client");
        } catch (IOException ignored) {
        }
    }

    static int getInt(String key, int def) {
        try {
            return Integer.parseInt(P.getProperty(key, Integer.toString(def)));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    static int getInt(String key) {
        try {
            return Integer.parseInt(P.getProperty(key, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    static void setInt(String key, int value) {
        P.setProperty(key, Integer.toString(value));
        save();
    }

    private Config() {
    }
}
