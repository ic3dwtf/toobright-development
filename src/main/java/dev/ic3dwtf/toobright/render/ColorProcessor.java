package dev.ic3dwtf.toobright.render;

import com.mojang.blaze3d.platform.NativeImage;
import dev.ic3dwtf.toobright.TooBrightClient;
import dev.ic3dwtf.toobright.config.TooBrightSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.texture.DynamicTexture;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import net.minecraft.resources.Identifier;

public final class ColorProcessor {
    private static final Identifier SETTINGS_TEXTURE = Identifier.fromNamespaceAndPath(
            TooBrightClient.MOD_ID, "textures/effect/settings.png");
    private static final Identifier COLOR_CHAIN = Identifier.fromNamespaceAndPath(TooBrightClient.MOD_ID, "color_adjust");
    private static DynamicTexture settingsTexture;
    private static boolean unavailable;
    private static boolean warned;
    private static boolean warnedMissingChain;
    private static boolean stopping;

    private ColorProcessor() {
    }

    public static void initialize(Minecraft client) {
        stopping = false;
        ensureTexture(client);
    }

    public static void applyWorld(Minecraft client, GraphicsResourceAllocator resourceAllocator) {
        TooBrightSettings settings = TooBrightSettings.get();
        if (!settings.enabled || multiplier(settings.worldBrightness) == 1.0) {
            return;
        }
        process(client, resourceAllocator, multiplier(settings.worldBrightness), 1.0, 1.0, 0.0);
    }

    public static void applyOverall(Minecraft client, GraphicsResourceAllocator resourceAllocator) {
        TooBrightSettings settings = TooBrightSettings.get();
        if (!settings.enabled) {
            return;
        }
        boolean editingSettings = dev.ic3dwtf.toobright.config.TooBrightConfigScreen.isConfigScreen(client.screen);
        double brightness = multiplier(settings.overallBrightness);
        if (client.screen != null) {
            brightness *= multiplier(settings.interfaceBrightness);
        }
        // Keep the YACL preview readable even when both brightness controls are
        // set to their darkest values. The saved values still apply exactly once
        // the user leaves the config screen.
        if (editingSettings) {
            brightness = Math.max(brightness, 0.25);
        }
        double contrast = settings.contrast;
        double saturation = settings.saturation;
        double adaptive = settings.adaptiveBrightness;
        if (brightness == 1.0 && contrast == 1.0 && saturation == 1.0 && adaptive == 0.0) {
            return;
        }
        process(client, resourceAllocator, brightness, contrast, saturation, adaptive);
    }

    private static void process(Minecraft client, GraphicsResourceAllocator resourceAllocator,
                                double brightness, double contrast, double saturation, double adaptive) {
        if (unavailable || stopping || client.getOverlay() != null) {
            return;
        }
        try {
            ensureTexture(client);
            writeSettings(brightness, contrast, saturation, adaptive);
            PostChain chain = client.getShaderManager().getPostChain(COLOR_CHAIN, LevelTargetBundle.MAIN_TARGETS);
            if (chain == null) {
                if (!warnedMissingChain) {
                    warnedMissingChain = true;
                    var postEffects = client.getResourceManager()
                            .listResources("post_effect", identifier -> identifier.getPath().endsWith(".json"))
                            .keySet();
                    TooBrightClient.LOGGER.warn(
                            "TooBright's color post chain is not available yet; current post effects: {}", postEffects);
                }
                return;
            }
            chain.process(client.getMainRenderTarget(), resourceAllocator);
        } catch (Exception exception) {
            markUnavailable("TooBright could not apply its color post-processing pass", exception);
        }
    }

    private static void ensureTexture(Minecraft client) {
        if (settingsTexture == null) {
            settingsTexture = new DynamicTexture(() -> "TooBright settings", 1, 1, false);
            client.getTextureManager().register(SETTINGS_TEXTURE, settingsTexture);
            writeSettings(1.0, 1.0, 1.0, 0.0);
        }
    }

    private static void writeSettings(double brightness, double contrast, double saturation, double adaptive) {
        if (settingsTexture == null) {
            return;
        }
        int red = channel(brightness / 2.0);
        int green = channel(contrast / 1.5);
        int blue = channel(saturation / 2.0);
        int alpha = channel(adaptive);
        int argb = alpha << 24 | red << 16 | green << 8 | blue;
        NativeImage pixels = settingsTexture.getPixels();
        if (pixels != null) {
            pixels.setPixel(0, 0, argb);
            settingsTexture.upload();
        }
    }

    private static int channel(double value) {
        return (int) Math.round(Math.max(0.0, Math.min(1.0, value)) * 255.0);
    }

    private static double multiplier(double slider) {
        return Math.pow(2.0, slider);
    }

    private static void markUnavailable(String message, Exception exception) {
        unavailable = true;
        if (!warned) {
            warned = true;
            TooBrightClient.LOGGER.warn(message, exception);
        }
    }

    public static void close(Minecraft client) {
        // Minecraft's texture manager owns registered textures and closes them
        // with the client. Keeping this texture alive until then avoids a final
        // render trying to use a post chain that still holds its reference.
        stopping = true;
    }
}
