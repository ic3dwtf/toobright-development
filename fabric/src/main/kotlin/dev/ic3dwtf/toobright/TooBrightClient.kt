package dev.ic3dwtf.toobright

import dev.ic3dwtf.toobright.config.TooBrightSettings
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.loader.api.FabricLoader

class TooBrightClient : ClientModInitializer {
	override fun onInitializeClient() {
		TooBrightSettings.load(FabricLoader.getInstance().configDir)
	}
}
