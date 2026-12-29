@echo off
chcp 65001 >nul
cd /d "%~dp0"
title IRON GYM - Data Structures

rem Where is the website's config.php? (same database settings as the website)
set CONFIG=..\iron_gym\config.php
if not exist "%CONFIG%" if exist "C:\xampp\htdocs\iron_gym\config.php" set CONFIG=C:\xampp\htdocs\iron_gym\config.php

where javac >nul 2>nul
if %errorlevel%==0 (
    echo Compiling Java files...
    if not exist out mkdir out
    javac -encoding UTF-8 -d out -cp "lib/*" src/gym/*.java src/gym/ds/*.java src/gym/model/*.java src/gym/db/*.java src/gym/service/*.java src/gym/web/*.java
    if errorlevel 1 (
        echo [X] Compile error - see the messages above.
        pause
        exit /b
    )
) else (
    echo [i] javac not found - using the ready compiled files in "out".
)

where java >nul 2>nul
if not %errorlevel%==0 (
    echo [X] Java is not installed. Install JDK 17 or newer from https://adoptium.net then run again.
    pause
    exit /b
)

java -Dfile.encoding=UTF-8 -cp "out;lib/*" gym.Main --config "%CONFIG%"
pause
