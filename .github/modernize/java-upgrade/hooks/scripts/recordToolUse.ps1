# Shared implementation: see SHARED-MODERNIZATION-HOOKS.md in the project root.
$search = Get-Item -LiteralPath $PSScriptRoot
while ($null -ne $search) {
    $marker = Join-Path $search.FullName '.github/modernize/SHARED-HOOKS.md'
    if (Test-Path -LiteralPath $marker) {
        $implementation = Join-Path $search.FullName '.github/modernize/java-upgrade/hooks/scripts/recordToolUse.ps1'
        if (Test-Path -LiteralPath $implementation) {
            & $implementation -HooksDirectory '.github/modernize/java-upgrade/hooks'
            exit 0
        }
    }
    $search = $search.Parent
}

Write-Warning 'Shared modernization hook unavailable. See SHARED-MODERNIZATION-HOOKS.md; project builds are independent of this logging hook.'
exit 0
