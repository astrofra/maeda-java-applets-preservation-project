@echo off
setlocal

for %%I in ("%~dp0.") do set "SCRIPT_DIR=%%~fI"
set "BUILD_DIR=%SCRIPT_DIR%\build-win64"
set "OUTPUT_DIR=%SCRIPT_DIR%\..\bin\win64"

cmake -S "%SCRIPT_DIR%" -B "%BUILD_DIR%" -G "Visual Studio 17 2022" -A x64
if errorlevel 1 exit /b %errorlevel%

cmake --build "%BUILD_DIR%" --config Release --target package_win64
if errorlevel 1 exit /b %errorlevel%

echo Created "%OUTPUT_DIR%"
