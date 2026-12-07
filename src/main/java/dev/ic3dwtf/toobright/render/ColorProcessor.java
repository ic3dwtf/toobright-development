package dev.ic3dwtf.toobright.render;

import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.ic3dwtf.toobright.TooBrightClient;
import dev.ic3dwtf.toobright.config.TooBrightSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class ColorProcessor {
    private static final Identifier SETTINGS_TEXTURE = Identifier.fromNamespaceAndPath(
            TooBrightClient.MOD_ID, "textures/effect/settings.png");
    private static final Identifier COLOR_CHAIN = Identifier.fromNamespaceAndPath(TooBrightClient.MOD_ID, "color_adjust");
    private static final Identifier INTERFACE_CHAIN = Identifier.fromNamespaceAndPath(
            TooBrightClient.MOD_ID, "interface_adjust");
    private static final Identifier INTERFACE_BACKGROUND = Identifier.fromNamespaceAndPath(
            TooBrightClient.MOD_ID, "interface_background");
    private static DynamicTexture settingsTexture;
    private static TextureTarget interfaceBackground;
    private static boolean interfaceBackgroundReady;
    private static boolean unavailable;
    private static boolean interfaceUnavailable;
    private static boolean warned;
    private static boolean warnedInterface;
    private static boolean warnedMissingChain;
    private static boolean warnedMissingInterfaceChain;
    private static boolean stopping;

    private ColorProcessor() {
    }

    public static void initialize(Minecraft client) {
        stopping = false;
        interfaceUnavailable = false;
        interfaceBackgroundReady = false;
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
        double brightness = multiplier(settings.overallBrightness);
        boolean editingSettings = dev.ic3dwtf.toobright.config.TooBrightConfigScreen.isConfigScreen(client.screen);
        if (editingSettings) {
            // Keep the YACL controls visible even when the selected final value is very dim.
            brightness = Math.max(brightness, 0.125);
        }
        double contrast = settings.contrast;
        double saturation = settings.saturation;
        double sensitivity = settings.adaptiveSensitivity;
        if (brightness == 1.0 && contrast == 1.0 && saturation == 1.0 && sensitivity == 0.0) {
            return;
        }
        process(client, resourceAllocator, brightness, contrast, saturation, sensitivity);
    }

    public static void captureInterfaceBackground(Minecraft client) {
        TooBrightSettings settings = TooBrightSettings.get();
        boolean editingSettings = dev.ic3dwtf.toobright.config.TooBrightConfigScreen.isConfigScreen(client.screen);
        double interfaceBrightness = effectiveInterfaceBrightness(settings, editingSettings);
        interfaceBackgroundReady = false;
        if (!settings.enabled || stopping || interfaceUnavailable || client.getOverlay() != null
                || interfaceBrightness == 1.0) {
            return;
        }

        RenderTarget mainTarget = client.getMainRenderTarget();
        if (mainTarget.getColorTexture() == null || mainTarget.width <= 0 || mainTarget.height <= 0) {
            return;
        }

        try {
            if (interfaceBackground == null) {
                interfaceBackground = new TextureTarget(
                        "TooBright interface background", mainTarget.width, mainTarget.height, false);
            } else if (interfaceBackground.width != mainTarget.width || interfaceBackground.height != mainTarget.height) {
                interfaceBackground.resize(mainTarget.width, mainTarget.height);
            }

            if (interfaceBackground.getColorTexture() == null) {
                return;
            }
            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
                    mainTarget.getColorTexture(), interfaceBackground.getColorTexture(),
                    0, 0, 0, 0, 0, mainTarget.width, mainTarget.height);
            interfaceBackgroundReady = true;
        } catch (Exception exception) {
            markInterfaceUnavailable("TooBright could not capture the world before rendering the interface", exception);
        }
    }

    public static void applyInterface(Minecraft client, GraphicsResourceAllocator resourceAllocator) {
        TooBrightSettings settings = TooBrightSettings.get();
        boolean editingSettings = dev.ic3dwtf.toobright.config.TooBrightConfigScreen.isConfigScreen(client.screen);
        double brightness = effectiveInterfaceBrightness(settings, editingSettings);
        boolean hasBackground = interfaceBackgroundReady && interfaceBackground != null && !interfaceUnavailable;
        interfaceBackgroundReady = false;
        if (!settings.enabled || stopping || interfaceUnavailable || client.getOverlay() != null
                || brightness == 1.0 || !hasBackground) {
            return;
        }

        try {
            ensureTexture(client);
            writeInterfaceSettings(brightness, client.screen != null);
            PostChain chain = client.getShaderManager().getPostChain(
                    INTERFACE_CHAIN, Set.of(PostChain.MAIN_TARGET_ID, INTERFACE_BACKGROUND));
            if (chain == null) {
                if (!warnedMissingInterfaceChain) {
                    warnedMissingInterfaceChain = true;
                    TooBrightClient.LOGGER.warn("TooBright's interface color pass is not available");
                }
                return;
            }

            RenderTarget mainTarget = client.getMainRenderTarget();
            FrameGraphBuilder frameGraph = new FrameGraphBuilder();
            Map<Identifier, ResourceHandle<RenderTarget>> targets = new HashMap<>();
            targets.put(PostChain.MAIN_TARGET_ID, frameGraph.importExternal("main", mainTarget));
            targets.put(INTERFACE_BACKGROUND,
                    frameGraph.importExternal("toobright_interface_background", interfaceBackground));
            PostChain.TargetBundle targetBundle = new PostChain.TargetBundle() {
                @Override
                public void replace(Identifier identifier, ResourceHandle<RenderTarget> resourceHandle) {
                    if (!targets.containsKey(identifier)) {
                        throw new IllegalArgumentException("No interface color pass target with id " + identifier);
                    }
                    targets.put(identifier, resourceHandle);
                }

                @Override
                public ResourceHandle<RenderTarget> get(Identifier identifier) {
                    return targets.get(identifier);
                }
            };
            chain.addToFrame(frameGraph, mainTarget.width, mainTarget.height, targetBundle);
            frameGraph.execute(resourceAllocator);
        } catch (Exception exception) {
            markInterfaceUnavailable("TooBright could not apply its interface brightness pass", exception);
        }
    }

    private static void process(Minecraft client, GraphicsResourceAllocator resourceAllocator,
                                double brightness, double contrast, double saturation, double sensitivity) {
        if (unavailable || stopping || client.getOverlay() != null) {
            return;
        }
        try {
            ensureTexture(client);
            writeSettings(brightness, contrast, saturation, sensitivity);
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
        int red = encodeBrightness(brightness);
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

    private static void writeInterfaceSettings(double brightness, boolean fullScreen) {
        if (settingsTexture == null) {
            return;
        }
        int red = encodeBrightness(brightness);
        int green = fullScreen ? 255 : 0;
        int argb = red << 16 | green << 8;
        NativeImage pixels = settingsTexture.getPixels();
        if (pixels != null) {
            pixels.setPixel(0, 0, argb);
            settingsTexture.upload();
        }
    }

    private static double effectiveInterfaceBrightness(TooBrightSettings settings, boolean editingSettings) {
        double brightness = multiplier(settings.interfaceBrightness);
        if (editingSettings) {
            double overallBrightness = Math.max(multiplier(settings.overallBrightness), 0.125);
            // Keep the YACL controls reachable while retaining the combined preview floor.
            brightness = Math.max(brightness, 0.25 / overallBrightness);
        }
        return brightness;
    }

    private static int channel(double value) {
        return (int) Math.round(Math.max(0.0, Math.min(1.0, value)) * 255.0);
    }

    private static int encodeBrightness(double brightness) {
        double stops = Math.log(brightness) / Math.log(2.0);
        return channel((stops + 10.0) / 11.0);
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

    private static void markInterfaceUnavailable(String message, Exception exception) {
        interfaceUnavailable = true;
        interfaceBackgroundReady = false;
        if (!warnedInterface) {
            warnedInterface = true;
            TooBrightClient.LOGGER.warn(message, exception);
        }
    }

    public static void close(Minecraft client) {
        // Minecraft's texture manager owns registered textures and closes them
        // with the client. Keeping this texture alive until then avoids a final
        // render trying to use a post chain that still holds its reference.
        stopping = true;
        interfaceBackgroundReady = false;
        if (interfaceBackground != null) {
            interfaceBackground.destroyBuffers();
            interfaceBackground = null;
        }
    }
}
