::[Bat To Exe Converter]
::
::YAwzoRdxOk+EWAjk
::fBw5plQjdCyDJGyX8VAjFBpVXguMAE+1EbsQ5+n//NbSoUwbUbpnIMKKjOTcbbRBuxepd5R7hzcPyZ5fXE0IfUr9alx6oG1N1g==
::YAwzuBVtJxjWCl3EqQJgSA==
::ZR4luwNxJguZRRnk
::Yhs/ulQjdF+5
::cxAkpRVqdFKZSzk=
::cBs/ulQjdF+5
::ZR41oxFsdFKZSDk=
::eBoioBt6dFKZSTk=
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
::Zh4grVQjdCyDJH231QIWARVVQBe+CWWzKroP/Kb+9+/n
::YB416Ek+ZG8=
::
::
::978f952a14a936cc963da21a135fa983
@echo off
title UniLost Desktop Application
cd /d "%~dp0"

echo Starting UniLost Application...
echo Current Directory: %CD%
echo.

:: Set direct path to VS Code Java JDK
set "JAVA_BIN=%USERPROFILE%\.vscode\extensions\redhat.java-1.58.0-win32-x64\jre\25.0.4.1-win32-x86_64\bin"
set "JAVAC=%JAVA_BIN%\javac.exe"
set "JAVA=%JAVA_BIN%\java.exe"

:: Make sure bin output folder exists
if not exist bin mkdir bin

echo Compiling Java source files...
"%JAVAC%" -d bin -cp "lib/*" src/*.java

if %errorlevel% neq 0 (
    echo.
    echo [ERROR] Compilation failed! Review the red error messages above.
    echo.
    pause
    exit /b
)

echo Compilation successful! Launching main application window...
echo.
"%JAVA%" -cp "bin;lib/*" App

echo.
pause