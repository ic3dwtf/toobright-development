package dev.ic3dwtf.toobright.mixin

import com.mojang.blaze3d.resource.CrossFrameResourcePool
import dev.ic3dwtf.toobright.render.ColorProcessor
import net.minecraft.client.DeltaTracker
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.GameRenderer
import org.spongepowered.asm.mixin.Final
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.Shadow
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo

@Mixin(GameRenderer::class)
abstract class GameRendererMixin {
	@field:Shadow
	@field:Final
	private lateinit var resourcePool: CrossFrameResourcePool

	@Inject(method = ["renderLevel"], at = [At("RETURN")])
	private fun `toobright$adjustWorld`(deltaTracker: DeltaTracker, ci: CallbackInfo) {
		ColorProcessor.applyWorld(Minecraft.getInstance(), resourcePool)
	}
}
