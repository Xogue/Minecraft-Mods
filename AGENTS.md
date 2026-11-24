# Project instructions

## Modernization hook integration

Before editing Java modernization hooks, read [SHARED-MODERNIZATION-HOOKS.md](./SHARED-MODERNIZATION-HOOKS.md). Local hook scripts forward to the Games parent implementation. Preserve their entry paths and caller-relative log directories; standalone clones need the documented setup.

## Minecraft collection baseline

Read [SHARED-MINECRAFT-TOOLCHAIN.md](./SHARED-MINECRAFT-TOOLCHAIN.md). Target the latest stable Minecraft Java Edition using Shared/minecraft-toolchain.properties; verify the current official release before upgrades. ConfigurableAutosave, SwimCameraFix, and WaterlogAdditions belong to the user; missing sources are an accepted state. Do not reconstruct or upgrade their artifacts without a new task.
