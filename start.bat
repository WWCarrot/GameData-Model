@echo off
title GameHub - Game Data Module
where py >nul 2>nul
if %errorlevel% equ 0 (
    py main.py
    goto :end
)

where python >nul 2>nul
if %errorlevel% equ 0 (
    python main.py
    goto :end
)

echo Python 3.10+ was not found. Please install Python and try again.
echo Python 3.10+ is required to run this project.

:end
pause
