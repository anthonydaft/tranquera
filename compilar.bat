@echo off
REM Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
REM SPDX-License-Identifier: AGPL-3.0-only
REM Compila el proyecto SIN NetBeans y genera Tranquera.jar (requiere JDK 11 o superior).
REM En NetBeans basta con "Clean and Build" (Shift+F11): hace lo mismo.
cd /d "%~dp0"

set JAVAC=javac
where javac >nul 2>nul
if errorlevel 1 (
    for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-*") do set JAVAC="%%D\bin\javac.exe"& set JAR="%%D\bin\jar.exe"
) else (
    set JAR=jar
)
if not defined JAR (
    echo No se encontro el JDK. Instale "Eclipse Temurin JDK 21" desde adoptium.net
    pause
    exit /b 1
)

if exist build rmdir /s /q build
mkdir build\classes
dir /s /b src\*.java > build\fuentes.txt
%JAVAC% -encoding UTF-8 --release 11 -d build\classes @build\fuentes.txt
if errorlevel 1 goto error
%JAR% cfm Tranquera.jar manifest.txt -C build\classes .
if errorlevel 1 goto error

if not exist Tranquera.exe call herramientas\crear_exe.bat

echo.
echo Listo: Tranquera.jar  (abra el programa con Tranquera.exe)
pause
exit /b 0
:error
echo Error al compilar.
pause
exit /b 1
