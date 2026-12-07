package dev.ic3dwtf.toobright.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.ic3dwtf.toobright.TooBrightClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TooBrightSettings {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("toobright.json");
    private static final TooBrightSettings INSTANCE = new TooBrightSettings();

    public boolean enabled = true;
    public double overallBrightness = 0.0;
    public double worldBrightness = 0.0;
    public double interfaceBrightness = 0.0;
    public double contrast = 1.0;
    public double saturation = 1.0;
    public double adaptiveSensitivity = 0.0;
    public double flashReduction = 0.0;
    public boolean suppressNightVisionFlicker = false;

    private TooBrightSettings() {
    }

    public static TooBrightSettings get() {
        return INSTANCE;
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            return;
        }
        try {
            JsonObject json = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            INSTANCE.enabled = getBoolean(json, "enabled", true);
            INSTANCE.overallBrightness = clamp(getDouble(json, "overallBrightness", 0.0), -10.0, 1.0, 0.0);
            INSTANCE.worldBrightness = clamp(getDouble(json, "worldBrightness", 0.0), -10.0, 1.0, 0.0);
            INSTANCE.interfaceBrightness = clamp(getDouble(json, "interfaceBrightness", 0.0), -10.0, 1.0, 0.0);
            INSTANCE.contrast = clamp(getDouble(json, "contrast", 1.0), 0.5, 1.5, 1.0);
            INSTANCE.saturation = clamp(getDouble(json, "saturation", 1.0), 0.0, 2.0, 1.0);
            INSTANCE.adaptiveSensitivity = clamp(getDouble(json, "adaptiveSensitivity",
                    getDouble(json, "adaptiveBrightness", 0.0)), 0.0, 1.0, 0.0);
            INSTANCE.flashReduction = clamp(getDouble(json, "flashReduction", 0.0), 0.0, 1.0, 0.0);
            INSTANCE.suppressNightVisionFlicker = getBoolean(json, "suppressNightVisionFlicker", false);
        } catch (IOException | RuntimeException exception) {
            TooBrightClient.LOGGER.warn("Could not read TooBright settings; using defaults", exception);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException exception) {
            TooBrightClient.LOGGER.warn("Could not save TooBright settings", exception);
        }
    }

    public void reset() {
        enabled = true;
        overallBrightness = 0.0;
        worldBrightness = 0.0;
        interfaceBrightness = 0.0;
        contrast = 1.0;
        saturation = 1.0;
        adaptiveSensitivity = 0.0;
        flashReduction = 0.0;
        suppressNightVisionFlicker = false;
    }

    private static boolean getBoolean(JsonObject json, String key, boolean fallback) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsBoolean() : fallback;
    }

    private static double getDouble(JsonObject json, String key, double fallback) {
        return json.has(key) && !json.get(key).isJsonNull() ? json.get(key).getAsDouble() : fallback;
    }

    private static double clamp(double value, double min, double max, double fallback) {
        return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : fallback;
    }
}
