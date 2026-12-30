@echo off
REM Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
REM SPDX-License-Identifier: AGPL-3.0-only
REM Crea Tranquera.exe (el lanzador con icono) en la carpeta principal.
REM Usa el compilador de C# que trae Windows (.NET Framework 4), no hay que instalar nada.
REM Solo hace falta volver a ejecutarlo si se modifica herramientas\Lanzador.cs o el icono.
cd /d "%~dp0"
set CSC=%WINDIR%\Microsoft.NET\Framework64\v4.0.30319\csc.exe
if not exist "%CSC%" set CSC=%WINDIR%\Microsoft.NET\Framework\v4.0.30319\csc.exe
if not exist "%CSC%" (
    echo No se encontro el compilador de .NET Framework 4 ^(csc.exe^).
    pause
    exit /b 1
)
if not exist playa.ico powershell -NoProfile -ExecutionPolicy Bypass -File crear_icono.ps1
"%CSC%" /nologo /target:winexe /optimize+ /win32icon:playa.ico /out:..\Tranquera.exe /r:System.Windows.Forms.dll Lanzador.cs
if errorlevel 1 (
    echo Error al crear el .exe
    pause
    exit /b 1
)
echo Listo: Tranquera.exe
