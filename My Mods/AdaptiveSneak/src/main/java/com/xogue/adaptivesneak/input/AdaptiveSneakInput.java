// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (c) 2026 Xogue

package com.xogue.adaptivesneak.input;

import com.xogue.adaptivesneak.config.AdaptiveSneakConfig;
import com.xogue.adaptivesneak.mixin.KeyMappingAccessor;

import net.minecraft.client.Minecraft;

public final class AdaptiveSneakInput {
    private static final SneakGesture KEYBOARD = new SneakGesture();
    private static boolean managingKeyboard;

    private AdaptiveSneakInput() {
    }

    public static void keyboard(boolean pressed) {
        Minecraft client = Minecraft.getInstance();
        managingKeyboard = true;
        boolean down = KEYBOARD.update(
                pressed,
                milliseconds(),
                AdaptiveSneakConfig.doublePressRequired(),
                AdaptiveSneakConfig.holdThresholdMillis(),
                AdaptiveSneakConfig.doubleTapWindowMillis());
        ((KeyMappingAccessor) client.options.keyShift).adaptiveSneak$setDown(down);
    }

    public static void tick(Minecraft client) {
        if (client.player == null || client.gui.screen() != null || !client.isWindowActive()) {
            if (managingKeyboard) {
                ((KeyMappingAccessor) client.options.keyShift).adaptiveSneak$setDown(false);
            }
            managingKeyboard = false;
            KEYBOARD.reset();
        }
    }

    public static void repeat() {
        Minecraft client = Minecraft.getInstance();
        ((KeyMappingAccessor) client.options.keyShift).adaptiveSneak$setDown(
                managingKeyboard && KEYBOARD.isDown());
    }

    public static long milliseconds() {
        return System.nanoTime() / 1_000_000L;
    }
}
