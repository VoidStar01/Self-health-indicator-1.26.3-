package com.regentimer.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class RegenConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("regentimer.json");
    private static RegenConfig instance;

    public static final double REGEN_HUD_DEFAULT_X = 0.01;
    public static final double REGEN_HUD_DEFAULT_Y = 0.01;
    public static final double HEALTH_HUD_DEFAULT_X = 0.01;
    public static final double HEALTH_HUD_DEFAULT_Y = 0.08;

    public DisplayMode displayMode = DisplayMode.BOTH;
    public HudSettings regenHud = new HudSettings(REGEN_HUD_DEFAULT_X, REGEN_HUD_DEFAULT_Y);
    public HudSettings healthHud = new HudSettings(HEALTH_HUD_DEFAULT_X, HEALTH_HUD_DEFAULT_Y);
    public HealthDisplayMode healthDisplayMode = HealthDisplayMode.FRACTION;

    public enum DisplayMode {
        TICKS,
        SECONDS,
        BOTH
    }

    public enum HealthDisplayMode {
        CURRENT,
        FRACTION
    }

    public static RegenConfig get() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static RegenConfig load() {
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                RegenConfig loaded = GSON.fromJson(reader, RegenConfig.class);
                if (loaded != null) {
                    return loaded;
                }
            } catch (IOException ignored) {
            }
        }
        return new RegenConfig();
    }

    public void save() {
        try (Writer writer = Files.newBufferedWriter(PATH, StandardCharsets.UTF_8)) {
            GSON.toJson(this, writer);
        } catch (IOException ignored) {
        }
    }
}
