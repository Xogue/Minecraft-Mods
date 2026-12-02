# Adaptive Sneak

A client-side Fabric mod that lets you tap to toggle crouching and hold for
momentary crouching. Choose single-tap or double-tap activation, adjust both
timings, and position the optional HUD indicator wherever you like.

This project is maintained in [Xogue/Minecraft-Mods](https://github.com/Xogue/Minecraft-Mods)
under `My Mods/AdaptiveSneak`.

## Requirements

- Minecraft 26.3
- Fabric Loader 0.19.5 or newer
- Fabric API
- Java 25
- Optional: Controlify 3.5.3 for Minecraft 26.3, for controller support

## Installation

Place the built Adaptive Sneak JAR and Fabric API in your instance's `mods`
folder. Install only one version of Adaptive Sneak. Use the regular mod JAR,
not the `-sources.jar`.

## Settings

Press **K** in game to open Adaptive Sneak Settings. You can change this binding
in Minecraft's Controls menu. No extra configuration library is needed.

The settings screen has four rows, with labels beside their controls:

| Setting | What it does | Default |
| --- | --- | --- |
| Hold threshold (ms) | A press lasting this long or longer counts as a hold. Shorter presses count as taps. Accepts 0-10000; 0 makes sneaking hold-only. | 150 ms |
| HUD indicator | Shows or hides the in-game indicator. The settings preview remains available when hidden. | Shown |
| Toggle sneak | Chooses single-tap or double-tap toggling. | Single tap |
| Double-tap speed (ms) | Time allowed between releasing the first tap and pressing again. Higher values give you more time. Accepts 1-10000; only affects double-tap mode. | 250 ms |

Sneaking starts as soon as you press the key or button. The hold threshold
changes what happens **when you release**, rather than delaying crouching:

- A short tap toggles crouching in single-tap mode.
- Two short taps toggle crouching in double-tap mode. The gap must be shorter
  than the configured double-tap time, and each press must be shorter than the
  hold threshold.
- A hold clears toggled crouching on release, including when already toggled on.

For example, with a 150 ms hold threshold, a 500 ms press acts as a hold. With
a 1000 ms threshold, that same press counts as a tap. Increase double-tap speed
if you want more time between the two taps.

Changes apply immediately and save to `config/adaptive_sneak.json`; no restart
is needed. Invalid or unfinished numeric entries appear red and preserve the
last valid value. Existing configs without a double-tap timing value use 250 ms.

## Indicator controls

Hover over the indicator icon in the settings screen to see its controls:

- **Click & Drag:** Move the indicator.
- **Middle Click:** Show or hide it on the HUD.
- **Right Click:** Reset its position to the default.

Use **Done** or **Esc** to close the screen. Indicator position and visibility
are saved with the other settings.

## Controller support

With Controlify installed, its bound sneak button uses the same mode, hold
threshold, and double-tap timing as the keyboard. Controlify is optional and is
not bundled. The integration targets Controlify 3.5.3 for Minecraft 26.3.

Adaptive Sneak handles grounded tap/hold behavior independently of Controlify's
toggle-sneak preference. Flight descent, swimming, and dismounting retain
Controlify's normal momentary behavior. Opening a screen or losing focus clears
gesture state; a controller button held through a screen must be released before
starting another gesture.

## Build from source

Build from within this mod's folder in the Minecraft collection checkout:

```powershell
.\gradlew.bat build
```

On macOS/Linux:

```sh
./gradlew build
```

The mod JAR is written to `build/libs/`. The build reads version pins from
[`../../Shared/minecraft-toolchain.properties`](../../Shared/minecraft-toolchain.properties),
so keep the collection structure when checking out the source. See the
[shared toolchain documentation](../../SHARED-MINECRAFT-TOOLCHAIN.md) for standalone setup.

## Validation status

The build runs 50 gesture regression checks covering tap/hold behavior,
configurable double-tap boundaries, live timing changes, reset/suspension, and
keyboard-versus-controller sampling. Compilation and these checks pass.

Automated checks do not establish in-game GUI behavior or physical controller
compatibility. See [TESTING.md](TESTING.md) for the remaining runtime checks
before publishing a release. Building or pushing this collection does not
publish a Modrinth release or update the former standalone repository.

## License

Copyright (c) 2026 Xogue. Licensed under the GNU Lesser General Public License,
version 3 or (at your option) any later version. See [LICENSE](LICENSE) and
[COPYING](COPYING).
