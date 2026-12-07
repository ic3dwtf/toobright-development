package dev.ic3dwtf.toobright;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ic3dwtf.toobright.config.TooBrightConfigScreen;
import dev.ic3dwtf.toobright.config.TooBrightSettings;
import dev.ic3dwtf.toobright.render.ColorProcessor;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TooBrightClient implements ClientModInitializer {
    public static final String MOD_ID = "toobright";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        TooBrightSettings.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "general"));
        KeyMapping openConfig = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.toobright.open_config", InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(), category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfig.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(TooBrightConfigScreen.create(null));
                }
            }
        });
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> ColorProcessor.initialize(client));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            TooBrightSettings.save();
            ColorProcessor.close(client);
        });
    }
}
