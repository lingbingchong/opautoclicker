@echo off
cd /d "%~dp0"
echo Building the mod, the first time takes a few minutes...
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo BUILD FAILED. Copy the text above and send it back.
  pause
  exit /b 1
)
echo.
echo Done. Add autoclick-1.0.0.jar to your Modrinth instance.
explorer "build\libs"
pause
