@echo off
setlocal
cd /d "%~dp0"
title Laptop Invoice Management System

if not exist "config.properties" (
    echo ERROR: config.properties not found.
    echo Copy config.properties.example to config.properties and add your Supabase URL and key.
    pause
    exit /b 1
)

if exist "out" rmdir /s /q "out"
mkdir "out"

echo Compiling Java files...
echo.

powershell -NoProfile -ExecutionPolicy Bypass -Command "$files = @(Get-ChildItem -Path 'src/main/java' -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }); if ($files.Count -eq 0) { Write-Host 'ERROR: No Java source files found.'; exit 1 }; & javac -encoding UTF-8 -d 'out' $files; exit $LASTEXITCODE"

if errorlevel 1 (
    echo.
    echo Compilation failed. Check the Java errors above.
    pause
    exit /b 1
)

echo.
echo Compilation successful.
echo Starting application...
echo.
java -cp "out" app.Main
if errorlevel 1 echo Application exited with an error.
pause
endlocal
