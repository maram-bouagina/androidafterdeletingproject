<#
PowerShell helper script to forcibly stop Gradle and Java processes, then delete build artifacts.
Usage: Open PowerShell as Administrator and run:
    Set-ExecutionPolicy Bypass -Scope Process -Force; .\cleanup-build.ps1 -ForceDelete

Options:
    -ForceDelete : deletes build directory even if locked. (Stops Gradle, Java, adb)
    -BuildDir    : the path to the build directory to delete. Default: ./app/build
    -KeepGradleCache : if present, won't delete the root .gradle cache folder
#>
param(
    [switch]$ForceDelete,
    [string]$BuildDir = "$PSScriptRoot\..\app\build",
    [switch]$KeepGradleCache
)

function Stop-Processes {
    [CmdletBinding()]
    param(
        [string[]]$Names
    )
    foreach ($n in $Names) {
        $procs = Get-Process -Name $n -ErrorAction SilentlyContinue
        if ($procs) {
            Write-Host "Stopping process(es): $n ($($procs.Count))" -ForegroundColor Yellow
            $procs | ForEach-Object { $_.Kill() }
            Start-Sleep -Seconds 1
        }
    }
}

function Remove-LongPath {
    param(
        [string]$Path
    )
    # Use \?\ prefix for long paths on Windows
    $prefixed = "\\?\$Path"
    if (Test-Path $prefixed) {
        Write-Host "Removing: $prefixed" -ForegroundColor Yellow
        cmd /c "rmdir /s /q \"$prefixed\"" | Out-Null
    } elseif (Test-Path $Path) {
        Write-Host "Removing: $Path" -ForegroundColor Yellow
        Remove-Item -Path $Path -Recurse -Force -ErrorAction SilentlyContinue
    } else {
        Write-Host "Path not found: $Path" -ForegroundColor Green
    }
}

# Ensure running from repo root when using default paths
Set-Location -Path (Split-Path -Path $PSScriptRoot -Parent)

if ($ForceDelete) {
    # Stop key processes that might hold locks: java, gradle, adb
    Stop-Processes -Names @('java','gradle','adb','node','npm')

    # Also stop gradlew instances
    $gradleProcs = Get-CimInstance Win32_Process | Where-Object { $_.CommandLine -match 'gradle' -or $_.CommandLine -match 'gradlew' }
    if ($gradleProcs) {
        Write-Host "Found gradle processes, killing them" -ForegroundColor Yellow
        foreach ($p in $gradleProcs) {
            Stop-Process -Id $p.ProcessId -Force -ErrorAction SilentlyContinue
        }
    }

    # Disable Windows File System Redirector for long paths if needed
    try {
        Remove-LongPath -Path $BuildDir
    } catch {
        Write-Host "Failed to delete via PowerShell: $_" -ForegroundColor Red
    }

    # Optionally remove .gradle cache at root if not needed
    if (-not $KeepGradleCache) {
        $gradleCache = "$PSScriptRoot\..\.gradle"
        if (Test-Path $gradleCache) {
            Remove-LongPath -Path $gradleCache
        }
    }

    Write-Host "Cleanup finished." -ForegroundColor Green
    exit 0
} else {
    Write-Host "No -ForceDelete specified. This script will only suggest actions." -ForegroundColor Cyan
    Write-Host "Suggest: 1) Close Android Studio, 2) Run: Stop-Process -Name java,gradle,adb; 3) Use Sysinternals handle tool to find locks" -ForegroundColor Cyan
    Write-Host "To delete: Run with -ForceDelete" -ForegroundColor Cyan
}
