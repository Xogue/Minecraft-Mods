// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (c) 2026 Xogue

package com.xogue.adaptivesneak.mixin;

import com.xogue.adaptivesneak.input.AdaptiveSneakInput;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "keyPress", at = @At("RETURN"))
    private void adaptiveSneak$keyPress(long window, int action, @NonNull KeyEvent event, CallbackInfo callback) {
        if (!minecraft.options.keyShift.matches(event)) {
            return;
        }
        if (minecraft.player == null || minecraft.gui.screen() != null || !minecraft.isWindowActive()) {
            AdaptiveSneakInput.tick(minecraft);
            return;
        }

        if (action == 1 || action == 0) {
            AdaptiveSneakInput.keyboard(action == 1);
        } else if (action == 2) {
            AdaptiveSneakInput.repeat();
        }
        // Restore only sneak after vanilla handles all keys, preserving shared bindings.
    }
}
