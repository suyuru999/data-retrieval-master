@echo off
chcp 65001 >nul 2>&1
setlocal enabledelayedexpansion

echo.
echo ========================================
echo   Data Preprocessing System Startup
echo ========================================
echo.

REM Set script directories
set "SCRIPT_DIR=%~dp0"
set "BACKEND_DIR=%SCRIPT_DIR%.."
set "FRONTEND_DIR=%SCRIPT_DIR%..\..\frontend"

REM Check if directories exist
if not exist "%BACKEND_DIR%" (
    echo [ERROR] Backend directory not found: %BACKEND_DIR%
    pause
    exit /b 1
)

if not exist "%FRONTEND_DIR%" (
    echo [ERROR] Frontend directory not found: %FRONTEND_DIR%
    pause
    exit /b 1
)

echo [Step 1] Checking and cleaning port 8080...
for /f "tokens=5" %%a in ('netstat -ano 2^>nul ^| findstr :8080') do (
    echo [CLEAN] Killing process %%a
    taskkill /F /PID %%a >nul 2>&1
)
timeout /t 2 /nobreak >nul 2>&1

echo [Step 2] Checking and building backend service...
cd /d "%BACKEND_DIR%"
if !errorlevel! neq 0 (
    echo [ERROR] Cannot switch to backend directory: %BACKEND_DIR%
    pause
    exit /b 1
)

if not exist "ruoyi-admin\target\ruoyi-admin.jar" (
    echo [INFO] ruoyi-admin.jar not found, building...
    echo [INFO] This may take a few minutes, please wait...
    call mvn clean package -DskipTests -pl ruoyi-admin
    if !errorlevel! neq 0 (
        echo [ERROR] Build failed, please check error messages
        echo [HINT] Make sure Maven is installed and JAVA_HOME is configured
        pause
        exit /b 1
    )
    echo [SUCCESS] Build completed
) else (
    echo [INFO] ruoyi-admin.jar exists, but checking if rebuild is needed...
    echo [INFO] Rebuilding to ensure manifest is correct...
    call mvn clean package -DskipTests -pl ruoyi-admin
    if !errorlevel! neq 0 (
        echo [WARNING] Rebuild failed, but existing jar will be used
    ) else (
        echo [SUCCESS] Rebuild completed
    )
)

if not exist "ruoyi-admin\target\ruoyi-admin.jar" (
    echo [ERROR] ruoyi-admin.jar file not found, cannot start backend service
    pause
    exit /b 1
)

echo [Step 3] Starting backend service...
cd /d "%BACKEND_DIR%\ruoyi-admin\target"
if !errorlevel! neq 0 (
    echo [ERROR] Cannot switch to backend target directory
    pause
    exit /b 1
)

set JAVA_OPTS=-Xms256m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=512m
echo [INFO] Starting backend service, please check the new window...
start "RuoYi Backend" cmd /k "java -jar %JAVA_OPTS% ruoyi-admin.jar"

echo [Step 4] Waiting for backend service to start...
timeout /t 20 /nobreak >nul 2>&1

echo [Step 5] Checking backend service status...
netstat -ano | findstr :8080 >nul 2>&1
if !errorlevel! equ 0 (
    echo [SUCCESS] Backend service started on port 8080
) else (
    echo [WARNING] Backend service may not have started, please check backend window logs
    echo [HINT] If backend startup failed, please check:
    echo        1. Java environment is correctly installed
    echo        2. Port 8080 is not occupied
    echo        3. Database connection configuration is correct
)

echo [Step 6] Starting frontend service...
cd /d "%FRONTEND_DIR%"
if !errorlevel! neq 0 (
    echo [ERROR] Cannot switch to frontend directory: %FRONTEND_DIR%
    pause
    exit /b 1
)

if not exist "package.json" (
    echo [ERROR] package.json not found in frontend directory
    echo [HINT] Please make sure frontend project is properly initialized
    pause
    exit /b 1
)

echo [INFO] Starting frontend service, please check the new window...
start "Vue Frontend" cmd /k "npm run dev"

echo [Step 7] Waiting for frontend service to start...
timeout /t 15 /nobreak >nul 2>&1

echo [Step 8] Checking frontend service status...
netstat -ano | findstr ":808" >nul 2>&1
if !errorlevel! equ 0 (
    echo [SUCCESS] Frontend service started
) else (
    echo [WARNING] Frontend service may not have started, please check frontend window logs
    echo [HINT] If frontend startup failed, please check:
    echo        1. Node.js and npm are correctly installed
    echo        2. Run npm install to install dependencies
    echo        3. Port is not occupied
)

echo.
echo ========================================
echo   System Startup Completed!
echo ========================================
echo [URL] Frontend: http://localhost:8081 or http://localhost:8083
echo [API] Backend:  http://localhost:8080
echo.
echo [HINT] If services did not start properly, please check the corresponding command windows
echo [HINT] Press any key to close this window (services will continue running)
echo.
pause >nul
