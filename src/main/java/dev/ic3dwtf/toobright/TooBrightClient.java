package dev.ic3dwtf.toobright;

import dev.ic3dwtf.toobright.config.TooBrightSettings;
import dev.ic3dwtf.toobright.render.ColorProcessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TooBrightClient implements ClientModInitializer {
    public static final String MOD_ID = "toobright";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        TooBrightSettings.load();
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> ColorProcessor.initialize(client));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            TooBrightSettings.save();
            ColorProcessor.close(client);
        });
    }
}
