package com.regentimer.client;

final class RegenClientState {
    static final int MODE_DISABLED = 0;
    static final int MODE_FULL = 1;
    static final int MODE_STARVING = 2;
    static final int MODE_BLOCKED = 3;
    static final int MODE_SLOW = 4;
    static final int MODE_FAST = 5;

    static volatile boolean active = false;
    static volatile int mode = MODE_DISABLED;
    static volatile int ticksRemaining = -1;

    private RegenClientState() {
    }

    static void set(int newMode, int newTicksRemaining) {
        active = true;
        mode = newMode;
        ticksRemaining = newTicksRemaining;
    }

    static void clear() {
        active = false;
    }
}
