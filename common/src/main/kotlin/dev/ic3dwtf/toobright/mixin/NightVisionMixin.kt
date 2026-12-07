package dev.ic3dwtf.toobright.mixin

import dev.ic3dwtf.toobright.accessibility.NightVisionFade
import dev.ic3dwtf.toobright.config.TooBrightSettings
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.LivingEntity
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

@Mixin(GameRenderer::class)
abstract class NightVisionMixin {
	private companion object {
		@JvmStatic
		@Inject(
			method = ["getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F"],
			at = [At("HEAD")],
			cancellable = true
		)
		private fun `toobright$suppressNightVisionFlicker`(
			entity: LivingEntity,
			tickDelta: Float,
			cir: CallbackInfoReturnable<Float>
		) {
			if (!TooBrightSettings.enabled || !TooBrightSettings.suppressNightVisionFlicker) {
				return
			}

			val effect = entity.getEffect(MobEffects.NIGHT_VISION) ?: return
			cir.setReturnValue(NightVisionFade.scale(effect.duration, tickDelta))
		}
	}
}
