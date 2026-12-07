package dev.ic3dwtf.toobright.config

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.ic3dwtf.toobright.TooBright
import java.nio.file.Files
import java.nio.file.Path

object TooBrightSettings {
	private val gson = GsonBuilder().setPrettyPrinting().create()
	private var configFile: Path? = null

	var enabled = true
	var overallBrightness = 0.0
	var worldBrightness = 0.0
	var contrast = 1.0
	var saturation = 1.0
	var flashReduction = 0.0
	var suppressNightVisionFlicker = false

	fun load(configDirectory: Path) {
		val file = configDirectory.resolve("toobright.json")
		configFile = file
		if (!Files.exists(file)) {
			return
		}

		try {
			val json = JsonParser.parseString(Files.readString(file)).asJsonObject
			enabled = json.getBoolean("enabled", true)
			overallBrightness = clamp(json.getDouble("overallBrightness", 0.0), -10.0, 1.0, 0.0)
			worldBrightness = clamp(json.getDouble("worldBrightness", 0.0), -10.0, 1.0, 0.0)
			contrast = clamp(json.getDouble("contrast", 1.0), 0.5, 1.5, 1.0)
			saturation = clamp(json.getDouble("saturation", 1.0), 0.0, 2.0, 1.0)
			flashReduction = clamp(json.getDouble("flashReduction", 0.0), 0.0, 1.0, 0.0)
			suppressNightVisionFlicker = json.getBoolean("suppressNightVisionFlicker", false)
		} catch (exception: Exception) {
			TooBright.logger.warn("Could not read TooBright settings; using defaults", exception)
		}
	}

	fun save() {
		val file = configFile ?: return
		try {
			Files.createDirectories(file.parent)
			val json = JsonObject().apply {
				addProperty("enabled", enabled)
				addProperty("overallBrightness", overallBrightness)
				addProperty("worldBrightness", worldBrightness)
				addProperty("contrast", contrast)
				addProperty("saturation", saturation)
				addProperty("flashReduction", flashReduction)
				addProperty("suppressNightVisionFlicker", suppressNightVisionFlicker)
			}
			Files.writeString(file, gson.toJson(json))
		} catch (exception: Exception) {
			TooBright.logger.warn("Could not save TooBright settings", exception)
		}
	}

	private fun JsonObject.getBoolean(key: String, fallback: Boolean): Boolean =
		get(key)?.takeUnless { it.isJsonNull }?.asBoolean ?: fallback

	private fun JsonObject.getDouble(key: String, fallback: Double): Double =
		get(key)?.takeUnless { it.isJsonNull }?.asDouble ?: fallback

	private fun clamp(value: Double, min: Double, max: Double, fallback: Double): Double =
		if (value.isFinite()) value.coerceIn(min, max) else fallback
}
