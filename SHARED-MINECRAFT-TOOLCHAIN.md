# Shared Minecraft toolchain

The collection uses `Minecraft/Shared/minecraft-toolchain.properties` for Minecraft, Fabric Loader, Fabric API, Loom, and Java version pins. AdaptiveSneak loads it from settings.gradle before resolving its plugin and dependencies. Mod identity, version, and JVM preferences remain local.

Verified on 2026-11-23 against the official Mojang launcher manifest: the latest stable Java Edition is 26.3; 26.4-snapshot-10 is a preview and is not the target. AdaptiveSneak already targeted 26.3 and Java 25. Existing Loader 0.19.5, API 0.160.5+26.3, and Loom 1.17.17 pins were centralized unchanged to avoid an unrelated dependency migration. Newer Fabric component releases exist; assess them when needed instead of silently changing compatibility. The Gradle wrapper remains project-local at 9.5.1.

Official resources:

- https://launchermeta.mojang.com/mc/game/version_manifest_v2.json
- https://www.minecraft.net/en-us/article/minecraft-java-edition-26-3
- https://fabricmc.net/develop/
- https://docs.fabricmc.net/develop/getting-started/setting-up
- https://meta.fabricmc.net/v2/versions/loader/26.3
- https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/maven-metadata.xml

ConfigurableAutosave, SwimCameraFix, and WaterlogAdditions are the user's own projects, intentionally preserved without source while awaiting possible future restarts. Do not recover, decompile, recreate, or retarget their old build/runtime artifacts as part of organization. When their build files are recreated, wire them to this shared baseline for the latest stable Minecraft release, then verify API compatibility. A note alone does not change compiled JAR compatibility.

An individual project copied outside this collection must carry a copy of the shared properties and adjust its settings path, or deliberately restore the same pins locally. See the sibling Shared directory and keep this file with standalone exports. Do not make every game use Minecraft's toolchain, and do not apply this policy to Reference Mods without an explicit request.

## Compatibility note from validation

The Gradle 9.5.1 offline build passed. Gradle reports deprecated features that will be incompatible with Gradle 10. Keep the current wrapper pin until the affected build scripts/plugins have been checked with `--warning-mode all` and migrated; do not upgrade the wrapper solely because a newer version exists.
