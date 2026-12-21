package com.regentimer.client;

public class HudSettings {
    public boolean enabled = true;
    public boolean anchorRight = false;
    public boolean anchorBottom = false;
    public double offsetXFraction;
    public double offsetYFraction;
    public int textColor = 0xFFFFFFFF;
    public float textScale = 1.0f;

    public HudSettings() {
    }

    public HudSettings(double offsetXFraction, double offsetYFraction) {
        this.offsetXFraction = offsetXFraction;
        this.offsetYFraction = offsetYFraction;
    }

    public void resetPosition(double defaultOffsetXFraction, double defaultOffsetYFraction) {
        this.anchorRight = false;
        this.anchorBottom = false;
        this.offsetXFraction = defaultOffsetXFraction;
        this.offsetYFraction = defaultOffsetYFraction;
    }
}
