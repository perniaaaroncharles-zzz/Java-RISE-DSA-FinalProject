::[Bat To Exe Converter]
::
::YAwzoRdxOk+EWAjk
::fBw5plQjdCyDJGyX8VAjFBpVXguMAE+1EbsQ5+n//NbSoUwbUbpnIMKKjOTcbbRBuxepd5R7hzcPyZ5fXE0IfUr9alx6oG1N1g==
::YAwzuBVtJxjWCl3EqQJgSA==
::ZR4luwNxJguZRRnk
::Yhs/ulQjdF+5
::cxAkpRVqdFKZSTk=
::cBs/ulQjdF+5
::ZR41oxFsdFKZSDk=
::eBoioBt6dFKZSDk=
::cRo6pxp7LAbNWATEpCI=
::egkzugNsPRvcWATEpCI=
::dAsiuh18IRvcCxnZtBJQ
::cRYluBh/LU+EWAnk
::YxY4rhs+aU+JeA==
::cxY6rQJ7JhzQF1fEqQJQ
::ZQ05rAF9IBncCkqN+0xwdVs0
::ZQ05rAF9IAHYFVzEqQJQ
::eg0/rx1wNQPfEVWB+kM9LVsJDGQ=
::fBEirQZwNQPfEVWB+kM9LVsJDGQ=
::cRolqwZ3JBvQF1fEqQJQ
::dhA7uBVwLU+EWDk=
::YQ03rBFzNR3SWATElA==
::dhAmsQZ3MwfNWATElA==
::ZQ0/vhVqMQ3MEVWAtB9wSA==
::Zg8zqx1/OA3MEVWAtB9wSA==
::dhA7pRFwIByZRRnk
::Zh4grVQjdCyDJGyX8VAjFBpVXguMAE+1EbsQ5+n//NajkWxdcssxeYPI5oGAKcwc+VGqcI4otg==
::YB416Ek+ZG8=
::
::
::978f952a14a936cc963da21a135fa983
@echo off
title UniLost Diagnostic Launcher
cd /d "%~dp0"

echo ===================================================
echo             UniLost Diagnostic Mode                
echo ===================================================
echo Current Path: "%CD%"
echo.

set "JDK_BIN=C:\Program Files\Microsoft\jdk-25.0.5.103-hotspot\bin"

echo Checking for Java compiler...
if exist "%JDK_BIN%\javac.exe" (
    echo [OK] Found JDK at "%JDK_BIN%"
    set "JAVAC=%JDK_BIN%\javac.exe"
    set "JAVA=%JDK_BIN%\java.exe"
) else (
    echo [OK] Using system default Java
    set "JAVAC=javac"
    set "JAVA=java"
)

echo.
echo Creating bin folder...
if not exist bin mkdir bin

echo Compiling src/*.java files...
"%JAVAC%" -d bin -cp "lib/*" src/*.java

if %errorlevel% neq 0 (
    echo.
    echo ---------------------------------------------------
    echo [FAIL] Compilation Error! Scroll up to read the red error.
    echo ---------------------------------------------------
    echo.
    pause
    exit /b
)

echo [SUCCESS] Compilation complete. Starting App...
echo.
"%JAVA%" -cp "bin;lib/*" App

echo.
echo Application session finished.
pause