@echo off
cd /d "%~dp0"

where npm >nul 2>nul
if errorlevel 1 (
  echo [GameInsight] Node.js/npm was not found. Install Node.js 22 before starting the project.
  pause
  exit /b 1
)

pushd frontend
if not exist node_modules (
  echo [GameInsight] Installing frontend dependencies into A drive project folder...
  call npm install
  if errorlevel 1 exit /b 1
)
echo [GameInsight] Building dark Vue interface...
call npm run build
if errorlevel 1 exit /b 1
popd

echo [GameInsight] Starting Spring Boot...
mvn spring-boot:run
pause
