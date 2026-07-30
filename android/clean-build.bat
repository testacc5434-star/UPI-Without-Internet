@echo off
title Payplus Android - Clean build folders

echo.
echo ============================================
echo   Clean Android build (fix locked files)
echo ============================================
echo.
echo IMPORTANT: Close Android Studio completely before continuing.
echo           (File -^> Exit, not just close the project window)
echo.
pause

cd /d "%~dp0"

echo Stopping Gradle daemons (if any)...
where gradle >nul 2>&1
if not errorlevel 1 (
    gradle --stop 2>nul
)

REM Stop stray Java processes only from this project's Gradle cache (safe-ish)
echo.
echo Removing build folders...

if exist "app\build" (
    rmdir /s /q "app\build" 2>nul
    if exist "app\build" (
        echo Could not delete app\build - OneDrive or another app may be locking it.
        echo.
        echo Try:
        echo   1. Pause OneDrive sync (system tray -^> OneDrive -^> Pause syncing)
        echo   2. Run this script again as Administrator
        echo   3. Or exclude this folder from OneDrive:
        echo      android\app\build
        pause
        exit /b 1
    ) else (
        echo Deleted app\build
    )
) else (
    echo app\build not found - nothing to clean
)

if exist "build" (
    rmdir /s /q "build" 2>nul
    echo Deleted root build folder
)

if exist ".gradle" (
    echo Note: .gradle left intact (Gradle cache). Delete manually if needed.
)

echo.
echo Done. Reopen Android Studio and use Build -^> Rebuild Project.
echo.
pause
