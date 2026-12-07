package dev.ic3dwtf.toobright.mixin

import dev.ic3dwtf.toobright.accessibility.FlashReduction
import dev.ic3dwtf.toobright.config.TooBrightSettings
import net.minecraft.client.particle.HugeExplosionParticle
import net.minecraft.client.particle.SingleQuadParticle
import net.minecraft.util.ARGB
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.ModifyArg

@Mixin(SingleQuadParticle::class)
abstract class SingleQuadParticleFlashMixin {
	@ModifyArg(
		method = ["extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V"],
		at = [At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;add(Lnet/minecraft/client/particle/SingleQuadParticle\$Layer;FFFFFFFFFFFFII)V"
		)],
		index = 13
	)
	private fun `toobright$reduceExplosionFlash`(color: Int): Int {
		if ((this as Any) is HugeExplosionParticle) {
			val intensity = FlashReduction.apply(1.0f, TooBrightSettings.flashReduction, 0.3)
			return ARGB.scaleRGB(color, intensity)
		}
		return color
	}
}
