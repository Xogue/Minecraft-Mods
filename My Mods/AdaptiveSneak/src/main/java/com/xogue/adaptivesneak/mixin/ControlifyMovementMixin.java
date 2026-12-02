// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (c) 2026 Xogue

package com.xogue.adaptivesneak.mixin;

import com.xogue.adaptivesneak.config.AdaptiveSneakConfig;
import com.xogue.adaptivesneak.input.AdaptiveSneakInput;
import com.xogue.adaptivesneak.input.SneakGesture;

import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "dev.isxander.controlify.ingame.ControllerPlayerMovement", remap = false)
public abstract class ControlifyMovementMixin extends ClientInput {
    @Shadow
    @Final
    private ControllerEntity controller;

    @Unique
    private final SneakGesture adaptiveSneak$gesture = new SneakGesture();

    @Inject(method = "tick", at = @At("RETURN"), remap = false)
    private void adaptiveSneak$controllerSneak(CallbackInfo callback) {
        Minecraft client = Minecraft.getInstance();
        boolean pressed = ControlifyBindings.SNEAK.on(controller).digitalNow();
        if (client.player == null || client.gui.screen() != null || !client.isWindowActive()) {
            adaptiveSneak$gesture.suspend(pressed);
            adaptiveSneak$applyCrouch(false);
            return;
        }

        // Retain Controlify's momentary controls for descent, swimming and dismounting.
        if (client.player.getAbilities().flying
                || (client.player.isInWater() && !client.player.onGround())
                || client.player.isPassenger()) {
            adaptiveSneak$gesture.suspend(pressed);
            return;
        }

        boolean crouching = adaptiveSneak$gesture.update(
                pressed,
                AdaptiveSneakInput.milliseconds(),
                AdaptiveSneakConfig.doublePressRequired(),
                AdaptiveSneakConfig.holdThresholdMillis(),
                AdaptiveSneakConfig.doubleTapWindowMillis());
        adaptiveSneak$applyCrouch(crouching);
    }

    @Unique
    private void adaptiveSneak$applyCrouch(boolean crouching) {
        Input previous = keyPresses;
        keyPresses = new Input(
                previous.forward(), previous.backward(), previous.left(), previous.right(),
                previous.jump(), crouching, previous.sprint());
    }
}
