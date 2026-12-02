// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (c) 2026 Xogue

package com.xogue.adaptivesneak.input;

/** Tap/hold recognition independent of Minecraft and the input device. */
public final class SneakGesture {
    private boolean pressed;
    private boolean latched;
    private boolean waitingForSecondTap;
    private boolean blockedUntilRelease;
    private long pressedAt;
    private long releasedAt;

    public boolean update(boolean down, long now, boolean doublePressRequired, long holdThresholdMs, long doubleTapWindowMs) {
        if (blockedUntilRelease) {
            if (!down) {
                blockedUntilRelease = false;
            }
            return false;
        }

        if (down && !pressed) {
            pressed = true;
            pressedAt = now;
        } else if (!down && pressed) {
            pressed = false;
            if (now - pressedAt >= holdThresholdMs) {
                latched = false;
                waitingForSecondTap = false;
            } else if (!doublePressRequired) {
                latched = !latched;
                waitingForSecondTap = false;
            } else if (waitingForSecondTap && pressedAt - releasedAt < doubleTapWindowMs) {
                latched = !latched;
                waitingForSecondTap = false;
            } else {
                waitingForSecondTap = true;
            }
            releasedAt = now;
        }

        return isDown();
    }

    public boolean isDown() {
        return pressed || latched;
    }

    public void reset() {
        suspend(false);
    }

    public void suspend(boolean down) {
        pressed = false;
        latched = false;
        waitingForSecondTap = false;
        blockedUntilRelease = down;
    }
}
