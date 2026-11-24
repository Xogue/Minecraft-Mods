# Minecraft collection repository

This folder is connected to the private Xogue/Minecraft-Mods repository. AdaptiveSneak's source and project files are ordinary collection files under My Mods/AdaptiveSneak and are eligible for normal collection commits. Build outputs, caches, and runtime files remain ignored.

AdaptiveSneak's former nested .git directory was moved intact to the local Games-level audit archive at _internal/Repository Setup/AdaptiveSneak Inclusion/Original Git Metadata. Its original origin, HEAD, branches, history, and uncommitted-change baseline remain preserved there. The active project now uses this Minecraft collection repository. The old GitHub repository Xogue/AdaptiveSneak and its Modrinth connection were not changed.

New collection commits and pushes target Xogue/Minecraft-Mods. They cannot update Xogue/AdaptiveSneak through this collection's configured origin. Do not reconnect the old origin, delete the old hosted repository, or change Modrinth until the user confirms the functionality comparison and requests that migration.

For read-only inspection of the archived history, use git with explicit --git-dir pointing to the audit archive and --work-tree pointing to this mod. Do not commit or push using that archived metadata unless the user explicitly asks to work on the old repository. To restore the original local nested repository later, move the archived metadata back to My Mods/AdaptiveSneak/.git; collection tracking would then need to be reviewed first.

No source, gameplay, or dependency versions changed during this inclusion step. No commit or push was made. Matching gameplay with the old published mod still requires the user's verification. Shared version pins remain under Shared, and shared modernization-hook setup is documented separately.
