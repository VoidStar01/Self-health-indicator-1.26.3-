package com.regentimer.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

final class RegenTickSimulator {
    private static final int FAST_HEALING_INTERVAL = 10;
    private static final int SLOW_HEALING_STARVING_INTERVAL = 80;
    private static final int SLOW_HEALING_FOOD_LEVEL = 18;
    private static final int FULL_FOOD_LEVEL = 20;
    private static final int STARVING_FOOD_LEVEL = 0;

    private static int simulatedTimer = 0;

    private RegenTickSimulator() {
    }

    static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(RegenTickSimulator::tick);
    }

    private static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null) {
            simulatedTimer = 0;
            RegenClientState.clear();
            return;
        }

        int foodLevel = player.getFoodData().getFoodLevel();
        float saturationLevel = player.getFoodData().getSaturationLevel();

        int mode;
        int ticksRemaining;
        if (player.getHealth() >= player.getMaxHealth()) {
            mode = RegenClientState.MODE_FULL;
            ticksRemaining = 0;
            simulatedTimer = 0;
        } else if (foodLevel <= STARVING_FOOD_LEVEL) {
            mode = RegenClientState.MODE_STARVING;
            ticksRemaining = -1;
            simulatedTimer = 0;
        } else if (foodLevel < SLOW_HEALING_FOOD_LEVEL) {
            mode = RegenClientState.MODE_BLOCKED;
            ticksRemaining = -1;
            simulatedTimer = 0;
        } else {
            boolean fast = foodLevel >= FULL_FOOD_LEVEL && saturationLevel > 0.0f;
            int interval = fast ? FAST_HEALING_INTERVAL : SLOW_HEALING_STARVING_INTERVAL;
            simulatedTimer++;
            if (simulatedTimer >= interval) {
                simulatedTimer = 0;
            }
            mode = fast ? RegenClientState.MODE_FAST : RegenClientState.MODE_SLOW;
            ticksRemaining = interval - simulatedTimer;
        }

        RegenClientState.set(mode, ticksRemaining);
    }
}
