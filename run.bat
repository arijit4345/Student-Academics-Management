@echo off
setlocal
cd /d "%~dp0"

set "DRIVER=lib\mysql-connector-j-9.1.0.jar"
set "BUILD=target\classes"

if not exist "%DRIVER%" (
    echo MySQL Connector/J is missing: %DRIVER%
    pause
    exit /b 1
)

if exist "%BUILD%" rmdir /s /q "%BUILD%"
mkdir "%BUILD%"
if errorlevel 1 goto build_failed

(for /r "src\main\java" %%F in (*.java) do @echo "%%F") > "target\sources.txt"
javac --release 17 -cp "%DRIVER%" -d "%BUILD%" @target\sources.txt
if errorlevel 1 goto build_failed

copy /y "src\main\resources\database.properties" "%BUILD%\" >nul
java -cp "%BUILD%;%DRIVER%" com.studentrecords.Main
if errorlevel 1 goto run_failed
exit /b 0

:build_failed
echo Build failed. Check that JDK 17 or later is installed and on PATH.
pause
exit /b 1

:run_failed
echo Application stopped with an error.
pause
exit /b 1
