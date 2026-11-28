
@echo off
setlocal
cd /d "%~dp0"

set "DRIVER=lib\mysql-connector-j-9.1.0.jar"
set "BUILD=target\classes"

echo Checking MySQL Connector...

if not exist "%DRIVER%" (
    echo MySQL Connector not found!
    pause
    exit /b 1
)

echo Cleaning old files...

if exist "%BUILD%" rmdir /s /q "%BUILD%"
mkdir "%BUILD%"

echo Compiling Java files...

javac --release 17 -cp "%DRIVER%" -sourcepath "src\main\java" -d "%BUILD%" "src\main\java\com\studentrecords\Main.java"

if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)

echo Copying database configuration...

copy /y "src\main\resources\database.properties" "%BUILD%\" >nul

echo Starting Student Academic Management System...

java -cp "%BUILD%;%DRIVER%" com.studentrecords.Main

pause
