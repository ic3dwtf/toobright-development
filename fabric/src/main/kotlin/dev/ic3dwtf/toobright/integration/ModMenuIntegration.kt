package dev.ic3dwtf.toobright.integration

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import dev.ic3dwtf.toobright.config.TooBrightConfigScreen

class ModMenuIntegration : ModMenuApi {
	override fun getModConfigScreenFactory(): ConfigScreenFactory<*> =
		ConfigScreenFactory { parent -> TooBrightConfigScreen.create(parent) }
}
