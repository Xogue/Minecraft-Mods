// SPDX-License-Identifier: LGPL-3.0-or-later
// Copyright (c) 2026 Xogue

package com.xogue.adaptivesneak.input;

public final class SneakGestureRegression {
    private static int checks;

    private SneakGestureRegression() {
    }

    public static void main(String[] args) {
        SneakGesture input = new SneakGesture();
        expect(input.update(true, 0, false, 150, 250), "press crouches immediately");
        expect(input.update(false, 100, false, 150, 250), "single tap latches");
        expect(input.update(false, 1000, false, 150, 250), "idle preserves latch");
        expect(input.update(true, 1100, false, 150, 250), "second tap presses");
        expect(!input.update(false, 1150, false, 150, 250), "second single tap unlatches");

        input.reset();
        input.update(true, 0, false, 150, 250);
        expect(input.update(true, 500, false, 150, 250), "hold remains crouched");
        expect(input.update(true, 700, false, 150, 250), "repeated held samples do not retoggle");
        expect(!input.update(false, 800, false, 150, 250), "held release clears crouch");

        input.reset();
        input.update(true, 0, false, 150, 250);
        input.update(false, 50, false, 150, 250);
        input.update(true, 100, false, 150, 250);
        expect(!input.update(false, 250, false, 150, 250), "hold overrides existing latch at exact threshold");

        input.reset();
        input.update(true, 0, true, 150, 250);
        expect(!input.update(false, 50, true, 150, 250), "first double-mode tap does not latch");
        input.update(true, 200, true, 150, 250);
        expect(input.update(false, 250, true, 150, 250), "second quick tap latches");
        input.update(true, 300, true, 150, 250);
        expect(input.update(false, 350, true, 150, 250), "third tap starts a new pair");
        input.update(true, 400, true, 150, 250);
        expect(!input.update(false, 450, true, 150, 250), "fourth tap unlatches");

        input.reset();
        input.update(true, 0, true, 150, 250);
        input.update(false, 50, true, 150, 250);
        input.update(true, 300, true, 150, 250);
        expect(!input.update(false, 350, true, 150, 250), "double-tap window excludes exact 250 ms gap");
        input.update(true, 400, true, 150, 250);
        expect(input.update(false, 450, true, 150, 250), "expired tap becomes start of a fresh pair");

        input.reset();
        input.update(true, 0, true, 150, 250);
        input.update(false, 50, true, 150, 250);
        input.update(true, 100, true, 150, 250);
        expect(!input.update(false, 300, true, 150, 250), "holding second press cancels double tap");
        input.update(true, 350, true, 150, 250);
        expect(!input.update(false, 400, true, 150, 250), "hold also clears the pending pair");

        input.reset();
        input.update(true, 0, false, 0, 250);
        expect(!input.update(false, 0, false, 0, 250), "zero threshold is hold-only even at zero elapsed time");
        expect(!input.update(false, 100, false, 150, 250), "unmatched release cannot toggle");
        input.update(true, 200, false, 150, 250);
        input.reset();
        expect(!input.isDown(), "focus/world reset clears held state");
        expect(!input.update(false, 250, false, 150, 250), "release after reset cannot latch");

        input.update(true, 300, false, 150, 250);
        input.update(false, 350, false, 150, 250);
        input.suspend(true);
        expect(!input.update(true, 400, false, 150, 250), "button held through a menu remains blocked");
        expect(!input.update(false, 450, false, 150, 250), "first release after menu does not toggle");
        input.update(true, 500, false, 150, 250);
        expect(input.update(false, 550, false, 150, 250), "fresh post-menu tap works");

        input.reset();
        input.update(true, -1000, false, 150, 250);
        expect(input.update(false, -950, false, 150, 250), "monotonic clock may have negative origin");

        for (boolean doubleMode : new boolean[] {false, true}) {
            SneakGesture keyboard = new SneakGesture();
            SneakGesture controller = new SneakGesture();
            long[] times = {0, 50, 100, 150, 200, 500, 800, 850};
            boolean[] states = {true, false, true, false, true, true, false, false};
            for (int i = 0; i < times.length; i++) {
                boolean expected = keyboard.update(states[i], times[i], doubleMode, 150, 250);
                boolean actual = controller.update(states[i], times[i], doubleMode, 150, 250);
                expect(expected == actual, "edge-only keyboard and sampled controller agree");
                if (states[i]) {
                    controller.update(true, times[i] + 1, doubleMode, 150, 250);
                    controller.update(true, times[i] + 2, doubleMode, 150, 250);
                }
            }
        }
        for (long window : new long[] {100, 250, 1000, 10000}) {
            input.reset();
            input.update(true, 0, true, 150, window);
            input.update(false, 50, true, 150, window);
            input.update(true, 50 + window - 1, true, 150, window);
            expect(input.update(false, 60 + window - 1, true, 150, window),
                    "tap just inside configured window latches");

            input.reset();
            input.update(true, 0, true, 150, window);
            input.update(false, 50, true, 150, window);
            input.update(true, 50 + window, true, 150, window);
            expect(!input.update(false, 60 + window, true, 150, window),
                    "tap at configured window boundary does not latch");
        }
        input.reset();
        input.update(true, 0, true, 150, 250);
        input.update(false, 50, true, 150, 250);
        input.update(true, 500, true, 150, 1000);
        expect(input.update(false, 550, true, 150, 1000), "changed window takes effect immediately");

        System.out.println("Adaptive Sneak: " + checks + " gesture regression checks passed.");
    }

    private static void expect(boolean condition, String name) {
        checks++;
        if (!condition) {
            throw new AssertionError(name);
        }
    }
}
