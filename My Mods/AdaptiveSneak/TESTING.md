# Adaptive Sneak 1.7 validation

## Automated checks

Run `gradlew.bat clean build` on Windows or `./gradlew clean build` elsewhere.
The build includes 50 gesture regression checks. The Controlify dependency is
compile-only: its code must not appear in the distributed JAR, and it must not
be listed as a required runtime dependency.

## In-game acceptance checks

These checks still need to be performed before publishing or closing the issues.

1. Start Minecraft 26.3 with Adaptive Sneak and Fabric API, without Controlify.
   Confirm startup and the absence of optional-mixin errors.
2. Press K. Change single/double-tap mode, the hold threshold, and double-tap speed, then use Done
   or Esc. Verify immediate behavior and persistence after restarting the game.
   Existing config values and indicator position should remain intact.
3. Try an empty, negative, nonnumeric, and out-of-range threshold. Invalid input
   should appear red and preserve the last valid setting. Verify that zero
   gives hold-only crouching and that 150 restores the default timing.
4. Move the indicator and toggle visibility with both its button and a middle
   click. Verify the preview, HUD, and button label stay consistent.
   Right-click to reset the position and inspect the multiline controls tooltip. Test
   different GUI scales and with the preview overlapping a native button.
5. Check that increasing double-tap speed allows a longer gap between taps without
   changing the hold threshold. Verify persistence after restarting, and try invalid
   double-tap values (empty, text, 0, negative, and above 10000).
   Test single taps, double taps, long holds, repeated OS key events, and holding
   while already toggled. Verify ordinary movement still works when sneak shares
   a key with another action. Minecraft's toggle-crouch preference must not be
   rewritten by Adaptive Sneak.
6. Install Controlify 3.5.3 for Minecraft 26.3 and its own required dependencies.
   Test the controller's bound sneak button in both modes using the same timing
   settings. Confirm keyboard controls still work. Check both values of
   Controlify's own toggle-sneak setting; grounded gestures should follow Adaptive
   Sneak's shared settings.
7. Verify jumping, sprinting, and analogue movement are unchanged. Test flying
   descent, swimming, vehicle dismounts, screen transitions while holding the
   button, focus loss, controller disconnect/reconnect, death, and world changes.
   Momentary controller movement actions should keep Controlify's normal behavior.
8. Compare against the existing Modrinth release. Keep the old GitHub repository
   and Modrinth connection until the user confirms the new build is ready.

Automated checks establish gesture behavior and compilation, not physical
controller compatibility, successful runtime mixin application, or visual quality.
