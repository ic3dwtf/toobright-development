package dev.ic3dwtf.toobright.config;

import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.lang.ref.WeakReference;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

public final class TooBrightConfigScreen {
    private static WeakReference<Screen> lastConfigScreen = new WeakReference<>(null);

    private TooBrightConfigScreen() {
    }

    public static Screen create(Screen parent) {
        TooBrightSettings settings = TooBrightSettings.get();

        Option<Boolean> enabled = Option.<Boolean>createBuilder()
                .name(text("toobright.option.enabled"))
                .description(description("toobright.tooltip.enabled"))
                .binding(true, () -> settings.enabled, value -> settings.enabled = value)
                .controller(BooleanControllerBuilder::create)
                .build();

        Option<Double> overallBrightness = slider("overall_brightness",
                0.0, -10.0, 1.0, 0.01, "toobright.value.stops",
                () -> settings.overallBrightness, value -> settings.overallBrightness = value);
        Option<Double> worldBrightness = slider("world_brightness",
                0.0, -10.0, 1.0, 0.01, "toobright.value.stops",
                () -> settings.worldBrightness, value -> settings.worldBrightness = value);
        Option<Double> interfaceBrightness = slider("interface_brightness",
                0.0, -10.0, 1.0, 0.01, "toobright.value.stops",
                () -> settings.interfaceBrightness, value -> settings.interfaceBrightness = value);
        Option<Double> contrast = slider("contrast",
                1.0, 0.5, 1.5, 0.01, "toobright.value.multiplier",
                () -> settings.contrast, value -> settings.contrast = value);
        Option<Double> saturation = slider("saturation",
                1.0, 0.0, 2.0, 0.01, "toobright.value.multiplier",
                () -> settings.saturation, value -> settings.saturation = value);
        Option<Double> adaptiveSensitivity = slider("adaptive_sensitivity",
                0.0, 0.0, 1.0, 0.01, "toobright.value.percent",
                () -> settings.adaptiveSensitivity, value -> settings.adaptiveSensitivity = value);
        Option<Double> flashReduction = slider("flash_reduction",
                0.0, 0.0, 1.0, 0.01, "toobright.value.percent",
                () -> settings.flashReduction, value -> settings.flashReduction = value);
        Option<Boolean> nightVision = Option.<Boolean>createBuilder()
                .name(text("toobright.option.night_vision"))
                .description(description("toobright.tooltip.night_vision"))
                .binding(false, () -> settings.suppressNightVisionFlicker,
                        value -> settings.suppressNightVisionFlicker = value)
                .controller(BooleanControllerBuilder::create)
                .build();

        ButtonOption reset = ButtonOption.createBuilder()
                .name(text("toobright.reset"))
                .text(text("toobright.reset.action"))
                .description(description("toobright.tooltip.reset"))
                .action((screen, button) -> {
                    enabled.requestSetDefault();
                    overallBrightness.requestSetDefault();
                    worldBrightness.requestSetDefault();
                    interfaceBrightness.requestSetDefault();
                    contrast.requestSetDefault();
                    saturation.requestSetDefault();
                    adaptiveSensitivity.requestSetDefault();
                    flashReduction.requestSetDefault();
                    nightVision.requestSetDefault();
                })
                .build();

        ConfigCategory display = ConfigCategory.createBuilder()
                .name(text("toobright.category.display"))
                .option(enabled)
                .option(overallBrightness)
                .option(worldBrightness)
                .option(interfaceBrightness)
                .option(contrast)
                .option(saturation)
                .option(reset)
                .build();

        ConfigCategory adaptiveCategory = ConfigCategory.createBuilder()
                .name(text("toobright.category.adaptive"))
                .tooltip(text("toobright.category.adaptive.tooltip"))
                .option(adaptiveSensitivity)
                .build();

        ConfigCategory sensory = ConfigCategory.createBuilder()
                .name(text("toobright.category.sensory"))
                .option(flashReduction)
                .option(nightVision)
                .build();

        Screen screen = YetAnotherConfigLib.createBuilder()
                .title(text("toobright.title"))
                .category(display)
                .category(adaptiveCategory)
                .category(sensory)
                .save(TooBrightSettings::save)
                .build()
                .generateScreen(parent);
        lastConfigScreen = new WeakReference<>(screen);
        return screen;
    }

    public static boolean isConfigScreen(Screen screen) {
        return screen != null && screen == lastConfigScreen.get();
    }

    private static Option<Double> slider(String key, double defaultValue,
                                         double min, double max, double step, String formatKey,
                                         DoubleSupplier getter, DoubleConsumer setter) {
        return Option.<Double>createBuilder()
                .name(text("toobright.option." + key))
                .description(description("toobright.tooltip." + key))
                .binding(defaultValue, getter::getAsDouble, setter::accept)
                .controller(option -> DoubleSliderControllerBuilder.create(option)
                        .range(min, max)
                        .step(step)
                        .valueFormatter(value -> formatted(formatKey, value)))
                .build();
    }

    private static Component formatted(String key, double value) {
        return switch (key) {
            case "toobright.value.stops" -> Component.translatable(key, String.format(Locale.ROOT, "%+.2f", value));
            case "toobright.value.multiplier" -> Component.translatable(key, String.format(Locale.ROOT, "%.2f", value));
            default -> Component.translatable(key, String.format(Locale.ROOT, "%.0f", value * 100.0));
        };
    }

    private static Component text(String key) {
        return Component.translatable(key);
    }

    private static OptionDescription description(String key) {
        return OptionDescription.of(text(key));
    }
}
