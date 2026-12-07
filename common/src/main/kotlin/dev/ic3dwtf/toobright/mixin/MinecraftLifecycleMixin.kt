package dev.ic3dwtf.toobright.mixin

import dev.ic3dwtf.toobright.config.TooBrightSettings
import net.minecraft.client.Minecraft
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(Minecraft::class)
abstract class MinecraftLifecycleMixin {
	@Inject(method = ["close"], at = [At("HEAD")])
	private fun `toobright$saveSettings`(ci: CallbackInfo) {
		TooBrightSettings.save()
	}
}
