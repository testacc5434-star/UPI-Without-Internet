@echo off
title Payplus Backend (Spring Boot)

REM Run from this script's folder so paths work when double-clicked
cd /d "%~dp0dashboard\backend"
if errorlevel 1 (
    echo ERROR: Could not find dashboard\backend folder.
    pause
    exit /b 1
)

echo.
echo ============================================
echo   Payplus Backend - Starting on port 8080
echo ============================================
echo.
echo Folder: %CD%
echo URL:    http://localhost:8080
echo.
echo Press Ctrl+C to stop the server.
echo.

call mvnw.cmd spring-boot:run

if errorlevel 1 (
    echo.
    echo Backend exited with an error.
    pause
)
