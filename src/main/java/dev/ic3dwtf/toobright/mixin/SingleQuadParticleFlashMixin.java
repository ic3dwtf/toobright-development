package dev.ic3dwtf.toobright.mixin;

import dev.ic3dwtf.toobright.accessibility.FlashReduction;
import dev.ic3dwtf.toobright.config.TooBrightSettings;
import net.minecraft.client.particle.HugeExplosionParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
import net.minecraft.util.ARGB;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SingleQuadParticle.class)
public abstract class SingleQuadParticleFlashMixin {
    @ModifyArg(
            method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/state/QuadParticleRenderState;add(Lnet/minecraft/client/particle/SingleQuadParticle$Layer;FFFFFFFFFFFFII)V"
            ),
            index = 13
    )
    private int toobright$reduceExplosionFlash(int color) {
        if ((Object) this instanceof HugeExplosionParticle) {
            float intensity = FlashReduction.apply(1.0F, TooBrightSettings.get().flashReduction, 0.3);
            return ARGB.scaleRGB(color, intensity);
        }
        return color;
    }
}
