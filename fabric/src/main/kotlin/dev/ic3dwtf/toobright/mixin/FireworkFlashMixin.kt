package dev.ic3dwtf.toobright.mixin

import dev.ic3dwtf.toobright.accessibility.FlashReduction
import dev.ic3dwtf.toobright.config.TooBrightSettings
import net.minecraft.client.particle.FireworkParticles
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.ModifyArg

@Mixin(FireworkParticles.OverlayParticle::class)
abstract class FireworkFlashMixin {
	@ModifyArg(
		method = ["extract"],
		at = [At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/particle/FireworkParticles\$OverlayParticle;setAlpha(F)V"
		)],
		index = 0
	)
	private fun `toobright$reduceFlashAlpha`(alpha: Float): Float =
		FlashReduction.apply(alpha, TooBrightSettings.flashReduction, 0.1)
}
