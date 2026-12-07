package dev.ic3dwtf.toobright.mixin;

import dev.ic3dwtf.toobright.render.ColorProcessor;
import dev.ic3dwtf.toobright.accessibility.NightVisionFade;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow @Final private CrossFrameResourcePool resourcePool;

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void toobright$adjustWorld(DeltaTracker deltaTracker, CallbackInfo ci) {
        ColorProcessor.applyWorld(Minecraft.getInstance(), resourcePool);
    }

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V",
                    shift = At.Shift.BEFORE
            )
    )
    private void toobright$captureInterfaceBackground(DeltaTracker deltaTracker, boolean tick, CallbackInfo ci) {
        ColorProcessor.captureInterfaceBackground(Minecraft.getInstance());
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void toobright$adjustOverall(DeltaTracker deltaTracker, boolean tick, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        ColorProcessor.applyInterface(client, resourcePool);
        ColorProcessor.applyOverall(client, resourcePool);
    }

    @Inject(method = "getNightVisionScale(Lnet/minecraft/world/entity/LivingEntity;F)F", at = @At("HEAD"), cancellable = true)
    private static void toobright$suppressNightVisionFlicker(LivingEntity entity, float tickDelta,
                                                              org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float> cir) {
        var settings = dev.ic3dwtf.toobright.config.TooBrightSettings.get();
        if (settings.enabled && settings.suppressNightVisionFlicker) {
            MobEffectInstance effect = entity.getEffect(MobEffects.NIGHT_VISION);
            if (effect != null) {
                cir.setReturnValue(NightVisionFade.scale(effect.getDuration(), tickDelta));
            }
        }
    }
}
