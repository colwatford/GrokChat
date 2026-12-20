<#
.SYNOPSIS
    Safely switches git branches across all six Bulls & Bears repositories.

.DESCRIPTION
    Checks every repository for uncommitted or untracked changes first.
    If any repository has uncommitted work, lists the affected repo(s) and local
    branch(es) and exits with an error without switching any repository.

.EXAMPLE
    # Switch all 5 Java repos to campaignStart and GrokChat to main
    .\switch-branches.ps1

.EXAMPLE
    # Switch BoardGame3d to PR #1 while keeping the other repos on campaignStart / main
    .\switch-branches.ps1 -Overrides @{ BoardGame3d = "cursor/playscene-appstates-2495" }

.EXAMPLE
    # Switch all 5 Java repos to a custom branch without fetching
    .\switch-branches.ps1 -Branch "3d" -SkipFetch
#>

[CmdletBinding()]
param(
    [string]$Branch = "campaignStart",
    [string]$GrokChatBranch = "main",
    [hashtable]$Overrides = @{},
    [switch]$SkipFetch
)

$ErrorActionPreference = "Stop"

$Repos = @(
    @{ Name = "BoardGame";       Path = "C:\dev\workspaces\boardgame\BoardGame" }
    @{ Name = "BoardGame3d";     Path = "C:\dev\workspaces\boardgame\BoardGame3d" }
    @{ Name = "BoardGameCommon"; Path = "C:\dev\workspaces\boardgame\BoardGameCommon" }
    @{ Name = "Game";            Path = "C:\dev\workspaces\boardgame\Game" }
    @{ Name = "Game3D";          Path = "C:\dev\workspaces\boardgame\Game3D" }
    @{ Name = "GrokChat";        Path = "C:\dev\GrokChat" }
)

# --- 1. Validate paths and check ALL repos for uncommitted changes first ---
Write-Host "Checking all 6 repositories for uncommitted changes..." -ForegroundColor Cyan

$missing = @()
$dirty   = @()

foreach ($repo in $Repos) {
    $name = $repo.Name
    $path = $repo.Path

    if (-not (Test-Path -LiteralPath $path)) {
        $missing += "$name ($path)"
        continue
    }

    git -C $path rev-parse --is-inside-work-tree 2>$null | Out-Null
    if ($LASTEXITCODE -ne 0) {
        $missing += "$name ($path is not a git repository)"
        continue
    }

    $currentBranch = (git -C $path rev-parse --abbrev-ref HEAD 2>$null).Trim()
    $status = git -C $path status --porcelain

    if ($status) {
        $fileCount = ($status | Measure-Object).Count
        $dirty += [PSCustomObject]@{
            Repo   = $name
            Branch = $currentBranch
            Files  = $fileCount
            Path   = $path
        }
    }
}

if ($missing.Count -gt 0) {
    Write-Host "`nERROR: One or more repository paths are missing or not git repos:" -ForegroundColor Red
    foreach ($m in $missing) {
        Write-Host "  - $m" -ForegroundColor Red
    }
    exit 1
}

if ($dirty.Count -gt 0) {
    Write-Host "`nERROR: Uncommitted changes detected. Aborting before switching any branches." -ForegroundColor Red
    foreach ($d in $dirty) {
        Write-Host ("  - {0} on branch '{1}' ({2} uncommitted/untracked item(s)) [{3}]" -f $d.Repo, $d.Branch, $d.Files, $d.Path) -ForegroundColor Yellow
    }
    Write-Host "`nCommit, stash, or discard these changes first, then re-run." -ForegroundColor Red
    exit 1
}

Write-Host "All 6 repositories are clean.`n" -ForegroundColor Green

# --- 2. Fetch and switch each repository ---
$results = @()

foreach ($repo in $Repos) {
    $name = $repo.Name
    $path = $repo.Path

    if ($Overrides.ContainsKey($name)) {
        $target = $Overrides[$name]
    } elseif ($name -eq "GrokChat") {
        $target = $GrokChatBranch
    } else {
        $target = $Branch
    }

    Write-Host "[$name] Switching to '$target'..." -ForegroundColor Cyan

    if (-not $SkipFetch) {
        git -C $path fetch --prune origin
        if ($LASTEXITCODE -ne 0) {
            Write-Host "ERROR: git fetch failed for $name." -ForegroundColor Red
            exit 1
        }
    }

    git -C $path show-ref --verify --quiet "refs/heads/$target"
    $hasLocal = ($LASTEXITCODE -eq 0)

    git -C $path show-ref --verify --quiet "refs/remotes/origin/$target"
    $hasRemote = ($LASTEXITCODE -eq 0)

    if ($hasLocal) {
        git -C $path checkout $target
        if ($LASTEXITCODE -ne 0) {
            Write-Host "ERROR: git checkout '$target' failed for $name." -ForegroundColor Red
            exit 1
        }
        if ($hasRemote -and -not $SkipFetch) {
            git -C $path pull --ff-only origin $target
            if ($LASTEXITCODE -ne 0) {
                Write-Host "ERROR: Fast-forward pull failed for $name on '$target' (local branch may have diverged)." -ForegroundColor Red
                exit 1
            }
        }
    } elseif ($hasRemote) {
        git -C $path checkout -b $target --track "origin/$target"
        if ($LASTEXITCODE -ne 0) {
            Write-Host "ERROR: Failed to track remote branch 'origin/$target' for $name." -ForegroundColor Red
            exit 1
        }
    } else {
        Write-Host "ERROR: Branch '$target' not found locally or on origin for $name." -ForegroundColor Red
        exit 1
    }

    $active = (git -C $path rev-parse --abbrev-ref HEAD).Trim()
    $results += [PSCustomObject]@{
        Repo   = $name
        Branch = $active
        Path   = $path
    }
}

Write-Host "`nAll 6 repositories switched successfully:" -ForegroundColor Green
$results | Format-Table -AutoSize
