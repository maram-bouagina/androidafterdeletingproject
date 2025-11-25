<#
Helper to find which process is holding locks on a path using Sysinternals handle.exe.
Requires downloading handle.exe from https://learn.microsoft.com/en-us/sysinternals/downloads/handle
Usage: Open PowerShell as Administrator and run: .\find-locks.ps1 -Path ..\app\build
#>
param(
    [Parameter(Mandatory=$true)]
    [string]$Path,
    [string]$HandleExe = "$PSScriptRoot\\tools\\handle.exe"
)

if (-not (Test-Path $HandleExe)) {
    Write-Host "Sysinternals handle.exe not found at: $HandleExe" -ForegroundColor Red
    Write-Host "Download from: https://learn.microsoft.com/en-us/sysinternals/downloads/handle" -ForegroundColor Yellow
    exit 1
}

$pathToCheck = (Resolve-Path -Path $Path).ProviderPath
Write-Host "Searching for locks on: $pathToCheck" -ForegroundColor Cyan
$escapedPath = $pathToCheck -replace '([\\"\s])','\\$1'
$cmd = "`"$HandleExe`" -accepteula $escapedPath"
Write-Host "Running: $cmd" -ForegroundColor Gray
$results = & $HandleExe -accepteula $pathToCheck 2>&1
$results | ForEach-Object { Write-Host $_ }

# Optionally parse results for pids
$locks = $results | Where-Object { $_ -match 'pid: ' }
if ($locks) {
    Write-Host "\nParsing pids from results..." -ForegroundColor Yellow
    $pids = $locks | ForEach-Object { ($_ -split '\s+')[1] -replace 'pid:','' } | Sort-Object -Unique
    Write-Host "Found pids: $($pids -join ', ')" -ForegroundColor Green
    foreach ($pid in $pids) {
        try {
            $proc = Get-Process -Id $pid -ErrorAction Stop
            Write-Host "PID $pid => $($proc.ProcessName) (path: $($proc.Path))" -ForegroundColor Cyan
        } catch {
            Write-Host "PID $pid => Could not find process, might be SYSTEM or gone" -ForegroundColor Red
        }
    }
}
