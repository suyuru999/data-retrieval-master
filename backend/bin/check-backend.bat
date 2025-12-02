@echo off
chcp 65001 >nul 2>&1
echo.
echo ========================================
echo   Backend Service Status Check
echo ========================================
echo.

echo [Step 1] Checking if port 8080 is in use...
netstat -ano | findstr :8080
if %errorlevel% equ 0 (
    echo [INFO] Port 8080 is in use - Backend service may be running
) else (
    echo [WARNING] Port 8080 is not in use - Backend service is NOT running
)

echo.
echo [Step 2] Checking if ruoyi-admin.jar exists...
if exist "%~dp0..\ruoyi-admin\target\ruoyi-admin.jar" (
    echo [SUCCESS] ruoyi-admin.jar found
    dir "%~dp0..\ruoyi-admin\target\ruoyi-admin.jar"
) else (
    echo [ERROR] ruoyi-admin.jar NOT found
    echo [HINT] Run: mvn clean package -DskipTests -pl ruoyi-admin
)

echo.
echo [Step 3] Testing backend connection...
curl -s http://localhost:8080 >nul 2>&1
if %errorlevel% equ 0 (
    echo [SUCCESS] Backend service is responding
) else (
    echo [ERROR] Backend service is NOT responding
    echo [HINT] Start backend service manually:
    echo        cd backend\ruoyi-admin\target
    echo        java -jar ruoyi-admin.jar
)

echo.
pause

