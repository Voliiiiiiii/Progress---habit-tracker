@echo off
rem Starts everything the app needs: Docker, the backend, and the USB tunnel for a phone.
setlocal
cd /d "%~dp0"

set "DOCKER_DESKTOP=%ProgramFiles%\Docker\Docker\Docker Desktop.exe"
set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"

echo [1/3] Docker
docker info >nul 2>&1
if not errorlevel 1 goto docker_ready
echo       Starting Docker Desktop, this can take a minute...
start "" "%DOCKER_DESKTOP%"
set /a tries=0
:wait_docker
ping -n 4 127.0.0.1 >nul
docker info >nul 2>&1
if not errorlevel 1 goto docker_ready
set /a tries+=1
if %tries% lss 60 goto wait_docker
echo       Docker did not start. Open Docker Desktop and check for an error.
goto failed

:docker_ready
echo       Running.

echo [2/3] Backend
docker compose up -d
if errorlevel 1 goto failed
set /a tries=0
:wait_backend
curl.exe -s -f -o nul -m 3 http://localhost:8080/api
if not errorlevel 1 goto backend_ready
set /a tries+=1
if %tries% geq 40 goto backend_failed
ping -n 4 127.0.0.1 >nul
goto wait_backend

:backend_failed
echo       The backend is not answering. Last log lines:
docker compose logs --tail 20 backend
goto failed

:backend_ready
echo       Answering on port 8080.

echo [3/3] Devices
if not exist "%ADB%" (
    echo       adb not found, skipping.
    goto done
)
rem The emulator needs nothing. A physical phone gets its port 8080 forwarded to this PC.
set "found="
for /f "skip=1 tokens=1,2" %%a in ('call "%ADB%" devices') do if "%%b"=="device" call :connect %%a
if not defined found echo       No device yet. If you use a phone, plug it in and run this again.

:done
echo.
echo Ready. Press Run in Android Studio.
pause
exit /b 0

:connect
set "found=1"
set "serial=%1"
if "%serial:~0,9%"=="emulator-" (
    echo       %serial%: emulator, ready.
    exit /b 0
)
"%ADB%" -s %serial% reverse tcp:8080 tcp:8080 >nul
if errorlevel 1 (
    echo       %serial%: could not forward port 8080.
) else (
    echo       %serial%: phone, port 8080 forwarded.
)
exit /b 0

:failed
echo.
pause
exit /b 1
