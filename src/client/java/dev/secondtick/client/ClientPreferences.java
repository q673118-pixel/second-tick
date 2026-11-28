package dev.secondtick.client;

import dev.secondtick.SecondTick;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ClientPreferences {
    private static final Path FILE = FabricLoader.getInstance()
            .getConfigDir().resolve("second-tick-client.properties");

    public static boolean ambienceEnabled = true;

    private ClientPreferences() {
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }

        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            properties.load(reader);
            ambienceEnabled = Boolean.parseBoolean(
                    properties.getProperty("ambience", "true")
            );
        } catch (IOException exception) {
            SecondTick.LOGGER.warn("Could not read SECOND TICK client settings", exception);
        }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("ambience", Boolean.toString(ambienceEnabled));
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                properties.store(writer, "SECOND TICK client settings");
            }
        } catch (IOException exception) {
            SecondTick.LOGGER.warn("Could not save SECOND TICK client settings", exception);
        }
    }
}
