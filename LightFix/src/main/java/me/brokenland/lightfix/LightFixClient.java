package me.brokenland.lightfix;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class LightFixClient implements ClientModInitializer {

    public static volatile float floor = 0.18F;
    public static volatile float gamma = 1.25F;

    @Override
    public void onInitializeClient() {
        Path path = FabricLoader.getInstance()
                .getConfigDir()
                .resolve("lightfix.properties");

        Properties properties = new Properties();

        try {
            if (Files.exists(path)) {
                try (InputStream in = Files.newInputStream(path)) {
                    properties.load(in);
                }
            } else {
                properties.setProperty("floor", "0.18");
                properties.setProperty("gamma", "1.25");

                try (OutputStream out = Files.newOutputStream(path)) {
                    properties.store(out,
                            "floor: minimum brightness (0-1), gamma: 1.0 = vanilla, >1 brightens dark/mid tones");
                }
            }
        } catch (IOException ignored) {
        }

        try {
            floor = Float.parseFloat(properties.getProperty("floor", "0.18"));
        } catch (NumberFormatException ignored) {
        }

        try {
            gamma = Float.parseFloat(properties.getProperty("gamma", "1.25"));
        } catch (NumberFormatException ignored) {
        }

        floor = clamp(floor, 0.0F, 0.95F);
        gamma = clamp(gamma, 0.5F, 4.0F);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
