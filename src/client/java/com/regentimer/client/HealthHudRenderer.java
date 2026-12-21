package com.regentimer.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

final class HealthHudRenderer {
    private HealthHudRenderer() {
    }

    static void render(GuiGraphicsExtractor context, DeltaTracker tickCounter) {
        RegenConfig config = RegenConfig.get();
        HudTextRenderer.render(context, config.healthHud, HealthHudRenderer::currentText);
    }

    static String currentText() {
        Minecraft client = Minecraft.getInstance();
        RegenConfig config = RegenConfig.get();
        if (client.player == null) {
            return config.healthDisplayMode == RegenConfig.HealthDisplayMode.CURRENT ? "0.00" : "0.00 / 20.00";
        }

        float health = client.player.getHealth() + client.player.getAbsorptionAmount();
        float maxHealth = client.player.getMaxHealth();
        if (config.healthDisplayMode == RegenConfig.HealthDisplayMode.CURRENT) {
            return String.format("%.2f", health);
        }
        return String.format("%.2f / %.2f", health, maxHealth);
    }
}
