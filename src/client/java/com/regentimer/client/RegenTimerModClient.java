package com.regentimer.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

public class RegenTimerModClient implements ClientModInitializer {
    public static final String MOD_ID = "regentimer";

    @Override
    public void onInitializeClient() {
        RegenTickSimulator.init();
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "regen_hud"),
                RegenHudRenderer::render
        );
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "health_hud"),
                HealthHudRenderer::render
        );
    }
}
