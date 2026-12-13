@echo off
setlocal
set "GRADLE_VERSION=9.2.1"
set "GRADLE_ROOT=%USERPROFILE%\.theabyss-gradle"
set "GRADLE_HOME=%GRADLE_ROOT%\gradle-%GRADLE_VERSION%"
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  echo Downloading Gradle %GRADLE_VERSION%...
  if not exist "%GRADLE_ROOT%" mkdir "%GRADLE_ROOT%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; $zip=Join-Path $env:TEMP 'theabyss-gradle.zip'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile $zip; Expand-Archive -Path $zip -DestinationPath '%GRADLE_ROOT%' -Force; Remove-Item $zip"
  if errorlevel 1 (
    echo Could not download Gradle. Check your internet connection and try again.
    pause
    exit /b 1
  )
)
echo Building The Abyss mod...
call "%GRADLE_HOME%\bin\gradle.bat" clean build
if errorlevel 1 (
  echo.
  echo Build failed. Copy the error text and send it to ChatGPT.
  pause
  exit /b 1
)
echo.
echo SUCCESS! Your mod is at: build\libs\theabyss-1.1.0.jar
pause
