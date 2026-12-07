package dev.ic3dwtf.toobright.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.ic3dwtf.toobright.accessibility.FlashReduction;
import dev.ic3dwtf.toobright.config.TooBrightSettings;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ScreenEffectRenderer.class)
public abstract class ScreenEffectRendererMixin {
    @ModifyArg(
            method = "renderFire",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            index = 3
    )
    private static float toobright$reduceFireOverlay(float alpha) {
        return FlashReduction.apply(alpha, TooBrightSettings.get().flashReduction, 0.25);
    }
}
