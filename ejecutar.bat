@echo off
REM Copyright (C) 2026 Flores Saenz Sara Salome y Salazar Avila Javier Anthony
REM SPDX-License-Identifier: AGPL-3.0-only
REM Abre el programa. Tambien se puede hacer doble clic en Tranquera.exe
cd /d "%~dp0"
if exist Tranquera.exe (
    start "" Tranquera.exe
) else (
    start "" javaw -jar Tranquera.jar
)
