# Adaptive Sneak

A client-side Fabric mod that makes the sneak key adaptive: tap it to toggle
crouching, or hold it for momentary crouching.

## Requirements

- Minecraft 26.3
- Fabric Loader 0.19.5 or newer
- Fabric API
- Java 25

## Build

Run `./gradlew build` on macOS/Linux or `gradlew.bat build` on Windows. The
built mod JAR is written to `build/libs/`.

## Configuration

The hold threshold defaults to 150 milliseconds. After the first launch, edit
`config/adaptive_sneak.json` and change `holdThresholdMs` to customize it.

The HUD indicator shows a standing figure when sneak is inactive and a green
crouched figure while sneaking. Press `K` in game to open the Show / Hide / Move
indicator editor. Left-drag the indicator to move it, or middle-click it to hide
or show it. Changes are saved automatically; press Esc when finished. The key
can be rebound from the standard Controls menu.

To hide the HUD indicator, add or set `"showIndicator": false` in
`config/adaptive_sneak.json`, then restart Minecraft. It defaults to `true`,
including for existing configs without this setting. The editor still shows a
gray preview when the HUD indicator is hidden, so you can middle-click it again
to show it.

## License

Copyright (c) 2026 Xogue. Adaptive Sneak is free software licensed under the
GNU Lesser General Public License, version 3 or (at your option) any later
version. See [LICENSE](LICENSE) and [COPYING](COPYING).
