@echo off
setlocal
cd /d "%~dp0"

tasklist /fi "imagename eq nginx.exe" 2>nul | find /i "nginx.exe" >nul
if errorlevel 1 (
    echo [INFO] nginx is not running.
    goto :done
)

echo Stopping nginx gracefully ...
nginx.exe -s stop >nul 2>&1
ping -n 3 127.0.0.1 >nul

tasklist /fi "imagename eq nginx.exe" 2>nul | find /i "nginx.exe" >nul
if errorlevel 1 (
    echo [OK] nginx stopped.
    goto :done
)

echo Graceful stop failed, killing process ...
taskkill /f /im nginx.exe >nul 2>&1
ping -n 2 127.0.0.1 >nul

tasklist /fi "imagename eq nginx.exe" 2>nul | find /i "nginx.exe" >nul
if errorlevel 1 (
    echo [OK] nginx force-stopped.
) else (
    echo [FAIL] nginx is still running. Run this script as Administrator.
)

:done
if /i not "%~1"=="/nopause" pause
