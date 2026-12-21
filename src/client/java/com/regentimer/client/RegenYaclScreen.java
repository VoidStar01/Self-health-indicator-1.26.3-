package com.regentimer.client;

import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.ColorControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.FloatSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Color;
import java.util.function.Supplier;

public final class RegenYaclScreen {
    private RegenYaclScreen() {
    }

    public static Screen create(Screen parent) {
        RegenConfig config = RegenConfig.get();

        ConfigCategory regenCategory = ConfigCategory.createBuilder()
                .name(Component.literal("Regen Timer"))
                .option(showHudOption(config.regenHud))
                .option(Option.<RegenConfig.DisplayMode>createBuilder()
                        .name(Component.literal("Show"))
                        .binding(
                                RegenConfig.DisplayMode.BOTH,
                                () -> config.displayMode,
                                v -> config.displayMode = v
                        )
                        .controller(opt -> EnumControllerBuilder.create(opt)
                                .enumClass(RegenConfig.DisplayMode.class))
                        .build())
                .option(colorOption(config.regenHud))
                .option(textScaleOption(config.regenHud))
                .option(positionButton(
                        config.regenHud,
                        () -> RegenHudRenderer.currentText(config),
                        config.healthHud,
                        HealthHudRenderer::currentText
                ))
                .option(resetPositionButton(
                        config,
                        config.regenHud,
                        RegenConfig.REGEN_HUD_DEFAULT_X,
                        RegenConfig.REGEN_HUD_DEFAULT_Y
                ))
                .build();

        ConfigCategory healthCategory = ConfigCategory.createBuilder()
                .name(Component.literal("Health Display"))
                .option(showHudOption(config.healthHud))
                .option(Option.<RegenConfig.HealthDisplayMode>createBuilder()
                        .name(Component.literal("Show"))
                        .binding(
                                RegenConfig.HealthDisplayMode.FRACTION,
                                () -> config.healthDisplayMode,
                                v -> config.healthDisplayMode = v
                        )
                        .controller(opt -> EnumControllerBuilder.create(opt)
                                .enumClass(RegenConfig.HealthDisplayMode.class))
                        .build())
                .option(colorOption(config.healthHud))
                .option(textScaleOption(config.healthHud))
                .option(positionButton(
                        config.healthHud,
                        HealthHudRenderer::currentText,
                        config.regenHud,
                        () -> RegenHudRenderer.currentText(config)
                ))
                .option(resetPositionButton(
                        config,
                        config.healthHud,
                        RegenConfig.HEALTH_HUD_DEFAULT_X,
                        RegenConfig.HEALTH_HUD_DEFAULT_Y
                ))
                .build();

        return YetAnotherConfigLib.createBuilder()
                .title(Component.literal("Regen Timer"))
                .category(regenCategory)
                .category(healthCategory)
                .save(config::save)
                .build()
                .generateScreen(parent);
    }

    private static Option<Boolean> showHudOption(HudSettings settings) {
        return Option.<Boolean>createBuilder()
                .name(Component.literal("Show HUD"))
                .binding(true, () -> settings.enabled, v -> settings.enabled = v)
                .controller(TickBoxControllerBuilder::create)
                .build();
    }

    private static Option<Color> colorOption(HudSettings settings) {
        return Option.<Color>createBuilder()
                .name(Component.literal("Text Color"))
                .binding(
                        new Color(0xFFFFFFFF, true),
                        () -> new Color(settings.textColor, true),
                        v -> settings.textColor = v.getRGB()
                )
                .controller(opt -> ColorControllerBuilder.create(opt).allowAlpha(true))
                .build();
    }

    private static Option<Float> textScaleOption(HudSettings settings) {
        return Option.<Float>createBuilder()
                .name(Component.literal("Text Size"))
                .binding(1.0f, () -> settings.textScale, v -> settings.textScale = v)
                .controller(opt -> FloatSliderControllerBuilder.create(opt)
                        .range(0.5f, 3.0f)
                        .step(0.05f)
                        .valueFormatter(v -> Component.literal(String.format("%.2fx", v))))
                .build();
    }

    private static ButtonOption positionButton(
            HudSettings settings,
            Supplier<String> textSupplier,
            HudSettings other,
            Supplier<String> otherTextSupplier
    ) {
        return ButtonOption.createBuilder()
                .name(Component.literal("Position"))
                .text(Component.literal("Edit Position"))
                .action((yaclScreen, buttonOption) -> Minecraft.getInstance().gui.setScreen(
                        new RegenPositionScreen(yaclScreen, settings, textSupplier, other, otherTextSupplier)
                ))
                .build();
    }

    private static ButtonOption resetPositionButton(
            RegenConfig config,
            HudSettings settings,
            double defaultX,
            double defaultY
    ) {
        return ButtonOption.createBuilder()
                .name(Component.literal("Reset Position"))
                .text(Component.literal("Reset"))
                .action((yaclScreen, buttonOption) -> {
                    settings.resetPosition(defaultX, defaultY);
                    config.save();
                })
                .build();
    }
}
