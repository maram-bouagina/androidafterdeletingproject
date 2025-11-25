# Build cleanup scripts

This folder contains helper PowerShell scripts to diagnose and fix "Unable to delete directory" problems on Windows with Android/Gradle projects.

Scripts:
- `cleanup-build.ps1` — stops common locking processes (java, gradle, adb, node, npm), then deletes `app/build` and optionally `.gradle` root cache. Run with `-ForceDelete` to actually delete files.
- `find-locks.ps1` — uses Sysinternals `handle.exe` to locate open handles and the PIDs holding them. This script requires `handle.exe` to be placed in `scripts/tools/handle.exe`.

Usage examples (open PowerShell as Admin):

1) Find locks on the build directory:

```powershell
# Download handle.exe and put it in ./scripts/tools/handle.exe
Set-ExecutionPolicy Bypass -Scope Process -Force
cd path\to\mini-projet-android\scripts
.\find-locks.ps1 -Path ..\app\build
```

2) Attempt a safe cleanup (no deletion unless -ForceDelete specified):

```powershell
Set-ExecutionPolicy Bypass -Scope Process -Force
cd path\to\mini-projet-android\scripts
.\cleanup-build.ps1
```

3) Force-stop Gradle/Java/adb and delete `app/build`:

```powershell
Set-ExecutionPolicy Bypass -Scope Process -Force
cd path\to\mini-projet-android\scripts
.\cleanup-build.ps1 -ForceDelete
```

Caveats:
- Killing `java`, `gradle`, or `adb` will stop Android Studio and in-progress builds, and may interrupt running emulators.
- Deleting `.gradle` cache will cause Gradle to re-download dependencies and increase build times until the cache is repopulated.
- If a process is owned by SYSTEM or another user, it may be necessary to reboot or use Task Manager with elevated permissions.

Alternatives if these fail:
- Reboot the machine and delete the folder before starting Android Studio.
- Boot in Safe Mode and delete the folder.
- Use Win32 API utilities like Process Explorer to close handles or find the top-level locking process.
