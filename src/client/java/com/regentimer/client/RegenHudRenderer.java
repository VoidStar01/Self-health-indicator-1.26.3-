package com.regentimer.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

final class RegenHudRenderer {
    private RegenHudRenderer() {
    }

    static void render(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        RegenConfig config = RegenConfig.get();
        HudTextRenderer.render(context, config.regenHud, () -> currentText(config));
    }

    static String currentText(RegenConfig config) {
        if (!RegenClientState.active) {
            return switch (config.displayMode) {
                case TICKS, SECONDS -> "--";
                case BOTH -> "-- | --";
            };
        }

        int ticksRemaining = RegenClientState.ticksRemaining;
        double secondsRemaining = ticksRemaining / 20.0;
        return switch (config.displayMode) {
            case TICKS -> String.valueOf(ticksRemaining);
            case SECONDS -> String.format("%.2f", secondsRemaining);
            case BOTH -> String.format("%d | %.2f", ticksRemaining, secondsRemaining);
        };
    }
}
