::[Bat To Exe Converter]
::
::YAwzoRdxOk+EWAjk
::fBw5plQjdCyDJGyX8VAjFBpVXguMAE+1EbsQ5+n//NbSoUwbUbpnIMKKjOTcbbRBuxepd5R7hzcPyZ5fXE0IfUr9alx6oG1N1g==
::YAwzuBVtJxjWCl3EqQJgSA==
::ZR4luwNxJguZRRnk
::Yhs/ulQjdF+5
::cxAkpRVqdFKZSDk=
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
::Zh4grVQjdCyDJH231QIWARVVQBe+CWWzKroP/Kb+9+/n
::YB416Ek+ZG8=
::
::
::978f952a14a936cc963da21a135fa983
@echo off
setlocal
title UniLost
cd /d "%~dp0"

set "JAVA=java"
set "JAVAC=javac"
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" set "JAVA=%JAVA_HOME%\bin\java.exe"
    if exist "%JAVA_HOME%\bin\javac.exe" set "JAVAC=%JAVA_HOME%\bin\javac.exe"
)

where "%JAVA%" >nul 2>nul
if errorlevel 1 (
    if not exist "%JAVA%" (
        echo [ERROR] Java was not found. Install a Java Development Kit and add it to PATH or set JAVA_HOME.
        pause
        exit /b 1
    )
)
where "%JAVAC%" >nul 2>nul
if errorlevel 1 (
    if not exist "%JAVAC%" (
        echo [ERROR] javac was not found. Install a Java Development Kit and add it to PATH or set JAVA_HOME.
        pause
        exit /b 1
    )
)

if not exist .unilost-build mkdir .unilost-build
echo Compiling UniLost...
> .unilost-build\sources.txt (
    for %%f in (src\*.java) do echo %%f
)
"%JAVAC%" -encoding UTF-8 -d .unilost-build @.unilost-build\sources.txt
if errorlevel 1 (
    echo [ERROR] Compilation failed. Check the messages above.
    pause
    exit /b 1
)

echo Starting UniLost...
"%JAVA%" -cp .unilost-build App
pause