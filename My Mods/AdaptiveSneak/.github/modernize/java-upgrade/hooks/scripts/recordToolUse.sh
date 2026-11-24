#!/usr/bin/env bash
# Shared implementation: see SHARED-MODERNIZATION-HOOKS.md in the project root.

SEARCH_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
while true; do
    if [ -f "$SEARCH_DIR/.github/modernize/SHARED-HOOKS.md" ]; then
        IMPLEMENTATION="$SEARCH_DIR/.github/modernize/java-upgrade/hooks/scripts/recordToolUse.sh"
        if [ -f "$IMPLEMENTATION" ]; then
            export MODERNIZATION_HOOKS_DIR=".github/modernize/java-upgrade/hooks"
            exec bash "$IMPLEMENTATION"
        fi
    fi

    [ "$SEARCH_DIR" = / ] && break
    PARENT_DIR="$(dirname -- "$SEARCH_DIR")"
    [ "$PARENT_DIR" = "$SEARCH_DIR" ] && break
    SEARCH_DIR="$PARENT_DIR"
done

printf '%s\n' 'Shared modernization hook unavailable. See SHARED-MODERNIZATION-HOOKS.md; project builds are independent of this logging hook.' >&2
exit 0
