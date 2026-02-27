@echo off
setlocal

cd /d "%~dp0"

where mvn >nul 2>nul
if errorlevel 1 (
  echo ERROR: Maven is not installed or not added to PATH.
  echo Install Maven, then run this file again.
  exit /b 1
)

echo Running with Maven...
mvn -q compile exec:java
if errorlevel 1 (
  echo Run failed.
  exit /b 1
)

endlocal
