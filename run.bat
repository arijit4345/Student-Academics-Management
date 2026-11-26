@echo off
cd /d "%~dp0"
echo Building Student Academic Record Management System...
mvn clean package
if errorlevel 1 (
  echo Build failed. Check Maven installation and error messages above.
  pause
  exit /b 1
)
echo Starting application...
java -jar target\student-academic-records-mvc-1.0.0.jar
if errorlevel 1 pause
