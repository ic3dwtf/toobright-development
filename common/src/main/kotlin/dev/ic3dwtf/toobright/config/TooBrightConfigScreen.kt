package dev.ic3dwtf.toobright.config

import dev.isxander.yacl3.api.ButtonOption
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.YetAnotherConfigLib
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import java.util.Locale

object TooBrightConfigScreen {
	@JvmStatic
	fun create(parent: Screen?): Screen {
		val enabled = Option.createBuilder<Boolean>()
			.name(Component.translatable("toobright.option.enabled"))
			.description(OptionDescription.of(Component.translatable("toobright.tooltip.enabled")))
			.binding(true, { TooBrightSettings.enabled }, { TooBrightSettings.enabled = it })
			.controller(BooleanControllerBuilder::create)
			.build()

		val overallBrightness = slider(
			"overall_brightness", 0.0, -10.0, 1.0, 0.01, "toobright.value.stops",
			{ TooBrightSettings.overallBrightness }, { TooBrightSettings.overallBrightness = it }
		)
		val worldBrightness = slider(
			"world_brightness", 0.0, -10.0, 1.0, 0.01, "toobright.value.stops",
			{ TooBrightSettings.worldBrightness }, { TooBrightSettings.worldBrightness = it }
		)
		val contrast = slider(
			"contrast", 1.0, 0.5, 1.5, 0.01, "toobright.value.multiplier",
			{ TooBrightSettings.contrast }, { TooBrightSettings.contrast = it }
		)
		val saturation = slider(
			"saturation", 1.0, 0.0, 2.0, 0.01, "toobright.value.multiplier",
			{ TooBrightSettings.saturation }, { TooBrightSettings.saturation = it }
		)
		val flashReduction = slider(
			"flash_reduction", 0.0, 0.0, 1.0, 0.01, "toobright.value.percent",
			{ TooBrightSettings.flashReduction }, { TooBrightSettings.flashReduction = it }
		)
		val nightVision = Option.createBuilder<Boolean>()
			.name(Component.translatable("toobright.option.night_vision"))
			.description(OptionDescription.of(Component.translatable("toobright.tooltip.night_vision")))
			.binding(false, { TooBrightSettings.suppressNightVisionFlicker }, { TooBrightSettings.suppressNightVisionFlicker = it })
			.controller(BooleanControllerBuilder::create)
			.build()

		val reset = ButtonOption.createBuilder()
			.name(Component.translatable("toobright.reset"))
			.text(Component.translatable("toobright.reset.action"))
			.description(OptionDescription.of(Component.translatable("toobright.tooltip.reset")))
			.action { _, _ ->
				enabled.requestSetDefault()
				overallBrightness.requestSetDefault()
				worldBrightness.requestSetDefault()
				contrast.requestSetDefault()
				saturation.requestSetDefault()
				flashReduction.requestSetDefault()
				nightVision.requestSetDefault()
			}
			.build()

		val display = ConfigCategory.createBuilder()
			.name(Component.translatable("toobright.category.display"))
			.option(enabled)
			.option(overallBrightness)
			.option(worldBrightness)
			.option(contrast)
			.option(saturation)
			.option(reset)
			.build()
		val sensory = ConfigCategory.createBuilder()
			.name(Component.translatable("toobright.category.sensory"))
			.option(flashReduction)
			.option(nightVision)
			.build()

		return YetAnotherConfigLib.createBuilder()
			.title(Component.translatable("toobright.title"))
			.category(display)
			.category(sensory)
			.save { TooBrightSettings.save() }
			.build()
			.generateScreen(parent)
	}

	private fun slider(
		key: String,
		defaultValue: Double,
		min: Double,
		max: Double,
		step: Double,
		formatKey: String,
		getter: () -> Double,
		setter: (Double) -> Unit
	): Option<Double> = Option.createBuilder<Double>()
		.name(Component.translatable("toobright.option.$key"))
		.description(OptionDescription.of(Component.translatable("toobright.tooltip.$key")))
		.binding(defaultValue, getter, setter)
		.controller { option ->
			DoubleSliderControllerBuilder.create(option)
				.range(min, max)
				.step(step)
				.valueFormatter { value -> formatted(formatKey, value) }
		}
		.build()

	private fun formatted(key: String, value: Double): Component = when (key) {
		"toobright.value.stops" -> Component.translatable(key, String.format(Locale.ROOT, "%+.2f", value))
		"toobright.value.multiplier" -> Component.translatable(key, String.format(Locale.ROOT, "%.2f", value))
		else -> Component.translatable(key, String.format(Locale.ROOT, "%.0f", value * 100.0))
	}
}
