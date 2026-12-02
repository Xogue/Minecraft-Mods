// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (c) 2026 Xogue

package com.xogue.adaptivesneak.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.xogue.adaptivesneak.client.AdaptiveSneakClient;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AdaptiveSneakConfig {

    // CONSTANTS
    private static final boolean DOUBLE_PRESS_REQUIRED = false;
    private static final long DEFAULT_HOLD_THRESHOLD_MS = 150;
    private static final long DEFAULT_DOUBLE_TAP_WINDOW_MS = 250;
    public static final long MAX_DOUBLE_TAP_WINDOW_MS = 10_000;
    public static final long MAX_HOLD_THRESHOLD_MS = 10_000;
    private static final boolean DEFAULT_SHOW_INDICATOR = true;
    private static final float DEFAULT_INDICATOR_X = 0.04F;
    private static final float DEFAULT_INDICATOR_Y = 0.72F;

    // GSON AND CONFIG PATH
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir()
            .resolve(AdaptiveSneakClient.MOD_ID + ".json");

    // CONFIG VALUES
    private static boolean doublePressRequired = DOUBLE_PRESS_REQUIRED;
    private static long holdThresholdMs = DEFAULT_HOLD_THRESHOLD_MS;
    private static long doubleTapWindowMs = DEFAULT_DOUBLE_TAP_WINDOW_MS;
    private static boolean showIndicator = DEFAULT_SHOW_INDICATOR;
    private static float indicatorX = DEFAULT_INDICATOR_X;
    private static float indicatorY = DEFAULT_INDICATOR_Y;

    private AdaptiveSneakConfig() {
    }

    public static void load() {
        if (Files.notExists(CONFIG_PATH)) {
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            Values values = GSON.fromJson(reader, Values.class);
            if (values == null) {
                AdaptiveSneakClient.LOGGER.warn(
                        "Invalid holdThresholdMs in {}; using the default of {} ms",
                        CONFIG_PATH, DEFAULT_HOLD_THRESHOLD_MS);
                holdThresholdMs = DEFAULT_HOLD_THRESHOLD_MS;
                return;
            }

            doubleTapWindowMs = values.doubleTapWindowMs >= 1 && values.doubleTapWindowMs <= MAX_DOUBLE_TAP_WINDOW_MS
                    ? values.doubleTapWindowMs : DEFAULT_DOUBLE_TAP_WINDOW_MS;
            doublePressRequired = values.doublePressRequired;
            holdThresholdMs = values.holdThresholdMs >= 0 && values.holdThresholdMs <= MAX_HOLD_THRESHOLD_MS
                    ? values.holdThresholdMs : DEFAULT_HOLD_THRESHOLD_MS;
            showIndicator = values.showIndicator;
            indicatorX = clampPosition(values.indicatorX, DEFAULT_INDICATOR_X);
            indicatorY = clampPosition(values.indicatorY, DEFAULT_INDICATOR_Y);
        } catch (IOException | JsonParseException exception) {
            AdaptiveSneakClient.LOGGER.warn(
                    "Could not read {}; using the default hold threshold of {} ms",
                    CONFIG_PATH, DEFAULT_HOLD_THRESHOLD_MS, exception);
            holdThresholdMs = DEFAULT_HOLD_THRESHOLD_MS;
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(new Values(
                        doublePressRequired,
                        holdThresholdMs,
                        doubleTapWindowMs,
                        showIndicator,
                        indicatorX,
                        indicatorY), writer);
            }
        } catch (IOException exception) {
            AdaptiveSneakClient.LOGGER.warn("Could not create default config at {}", CONFIG_PATH, exception);
        }
    }

    private static float clampPosition(float value, float fallback) {
        if (!Float.isFinite(value)) {
            return fallback;
        }
        return Math.max(0.0F, Math.min(1.0F, value));
    }

    // SETTERS
    public static void setDoublePressRequired(boolean required) {
        doublePressRequired = required;
    }

    public static void setHoldThresholdMillis(long milliseconds) {
        if (milliseconds < 0 || milliseconds > MAX_HOLD_THRESHOLD_MS) {
            throw new IllegalArgumentException("Hold threshold must be between 0 and 10000 ms");
        }
        holdThresholdMs = milliseconds;
    }

    public static void setDoubleTapWindowMillis(long milliseconds) {
        if (milliseconds < 1 || milliseconds > MAX_DOUBLE_TAP_WINDOW_MS) {
            throw new IllegalArgumentException("Double-tap window must be between 1 and 10000 ms");
        }
        doubleTapWindowMs = milliseconds;
    }

    public static long doubleTapWindowMillis() {
        return doubleTapWindowMs;
    }

    public static void setShowIndicator(boolean visible) {
        showIndicator = visible;
    }

    public static void resetIndicatorPosition() {
        setIndicatorPosition(DEFAULT_INDICATOR_X, DEFAULT_INDICATOR_Y);
    }

    public static void setIndicatorPosition(float x, float y) {
        indicatorX = clampPosition(x, DEFAULT_INDICATOR_X);
        indicatorY = clampPosition(y, DEFAULT_INDICATOR_Y);
    }

    // GETTERS
    public static long holdThresholdMillis() {
        return holdThresholdMs;
    }

    public static boolean doublePressRequired() {
        return doublePressRequired;
    }

    public static boolean showIndicator() {
        return showIndicator;
    }

    public static float indicatorX() {
        return indicatorX;
    }

    public static float indicatorY() {
        return indicatorY;
    }

    // VALUES CLASS
    private static final class Values {
        private boolean doublePressRequired = DOUBLE_PRESS_REQUIRED;
        private long holdThresholdMs = DEFAULT_HOLD_THRESHOLD_MS;
        private long doubleTapWindowMs = DEFAULT_DOUBLE_TAP_WINDOW_MS;
        private boolean showIndicator = DEFAULT_SHOW_INDICATOR;
        private float indicatorX = DEFAULT_INDICATOR_X;
        private float indicatorY = DEFAULT_INDICATOR_Y;

        private Values() {
        }

        private Values(
                boolean doublePressRequired,
                long holdThresholdMs,
                long doubleTapWindowMs,
                boolean showIndicator,
                float indicatorX,
                float indicatorY) {
            this.doublePressRequired = doublePressRequired;
            this.holdThresholdMs = holdThresholdMs;
            this.doubleTapWindowMs = doubleTapWindowMs;
            this.showIndicator = showIndicator;
            this.indicatorX = indicatorX;
            this.indicatorY = indicatorY;
        }
    }
}
