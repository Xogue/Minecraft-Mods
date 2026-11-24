# Shared modernization hooks: read before Java upgrade work

The local recordToolUse.ps1 and recordToolUse.sh files are ordinary forwarding scripts, not filesystem links. The only implementation is in the Games parent folder:

```text
Games/.github/modernize/java-upgrade/hooks/scripts/
```

The scripts locate that parent by searching upward for `.github/modernize/SHARED-HOOKS.md`. Keep invocation paths and the working directory unchanged: logs still go to this integration's original `.github/.../hooks` directory relative to the caller's working directory. The Hytale legacy `.github/java-upgrade` integration retains its separate output path.

These scripts only log tool events for the modernization extension. They do not configure Minecraft, Java, Gradle, Fabric, or any mod dependencies. The original event filters and platform-specific input parsing are preserved.

If this project is copied or cloned outside the Games tree, the shared implementation will be unavailable. The forwarding scripts warn and return success without recording events. Builds and gameplay do not depend on them, but modernization telemetry will be missing. Before modernization work in a standalone checkout, copy the canonical implementations into the existing hook locations and restore the appropriate default log directory, or configure the extension to an accessible shared installation. For Hytale's legacy hook, preserve `.github/java-upgrade/hooks`. Do not assume the external extension automatically discovers parent folders or reads this note.

Preserve the small local forwarding scripts and per-integration ignore files; their locations are compatibility entry points. Do not consolidate the output directories or the distinct legacy and modern integrations.
