package dev.ic3dwtf.toobright.render

import com.mojang.blaze3d.platform.NativeImage
import com.mojang.blaze3d.resource.GraphicsResourceAllocator
import dev.ic3dwtf.toobright.TooBright
import dev.ic3dwtf.toobright.config.TooBrightSettings
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LevelTargetBundle
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.Identifier
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

object ColorProcessor {
	private val settingsTextureId = Identifier.fromNamespaceAndPath(TooBright.modId, "textures/effect/settings.png")
	private val colorChain = Identifier.fromNamespaceAndPath(TooBright.modId, "color_adjust")
	private var settingsTexture: DynamicTexture? = null
	private var unavailable = false
	private var warnedMissingChain = false

	@JvmStatic
	fun applyWorld(client: Minecraft, resourceAllocator: GraphicsResourceAllocator) {
		if (!TooBrightSettings.enabled) {
			return
		}

		val brightness = 2.0.pow(TooBrightSettings.overallBrightness + TooBrightSettings.worldBrightness)
		val contrast = TooBrightSettings.contrast
		val saturation = TooBrightSettings.saturation
		if (brightness == 1.0 && contrast == 1.0 && saturation == 1.0) {
			return
		}
		runWorldColorPass(client, resourceAllocator, brightness, contrast, saturation)
	}

	private fun runWorldColorPass(
		client: Minecraft,
		resourceAllocator: GraphicsResourceAllocator,
		brightness: Double,
		contrast: Double,
		saturation: Double
	) {
		if (unavailable || client.getOverlay() != null) {
			return
		}

		try {
			ensureTexture(client)
			writeSettings(brightness, contrast, saturation)
			val chain = client.shaderManager.getPostChain(colorChain, LevelTargetBundle.MAIN_TARGETS)
			if (chain == null) {
				if (!warnedMissingChain) {
					warnedMissingChain = true
					val postEffects = client.resourceManager
						.listResources("post_effect") { identifier -> identifier.path.endsWith(".json") }
						.keys
					TooBright.logger.warn(
						"TooBright's world color post chain is not available yet; current post effects: {}",
						postEffects
					)
				}
				return
			}
			chain.process(client.gameRenderer.mainRenderTarget(), resourceAllocator)
		} catch (exception: Exception) {
			unavailable = true
			TooBright.logger.warn("TooBright could not apply its world color pass", exception)
		}
	}

	private fun ensureTexture(client: Minecraft) {
		if (settingsTexture == null) {
			val texture = DynamicTexture({ "TooBright world settings" }, 1, 1, false)
			settingsTexture = texture
			client.textureManager.register(settingsTextureId, texture)
			writeSettings(1.0, 1.0, 1.0)
		}
	}

	private fun writeSettings(brightness: Double, contrast: Double, saturation: Double) {
		val texture = settingsTexture ?: return
		val red = encodeBrightness(brightness)
		val green = encodeChannel(contrast / 1.5)
		val blue = encodeChannel(saturation / 2.0)
		val argb = red shl 16 or (green shl 8) or blue
		val pixels: NativeImage? = texture.pixels
		if (pixels != null) {
			pixels.setPixel(0, 0, argb)
			texture.upload()
		}
	}

	private fun encodeChannel(value: Double): Int = (value.coerceIn(0.0, 1.0) * 255.0).roundToInt()

	private fun encodeBrightness(brightness: Double): Int {
		val stops = ln(brightness) / ln(2.0)
		return encodeChannel((stops + 20.0) / 22.0)
	}

}
