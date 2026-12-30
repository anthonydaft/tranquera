@echo off
REM Abre el programa. Tambien se puede hacer doble clic en Tranquera.exe
cd /d "%~dp0"
if exist Tranquera.exe (
    start "" Tranquera.exe
) else (
    start "" javaw -jar Tranquera.jar
)
