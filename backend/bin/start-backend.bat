@echo off
echo.
echo [信息] 启动后端Web服务 - 自动端口管理版本
echo.

cd %~dp0
cd ../ruoyi-admin/target

REM 强制清理端口8080
echo [检查] 强制清理端口8080...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080') do (
    echo [清理] 终止进程 %%a
    taskkill /F /PID %%a >nul 2>&1
)
timeout /t 3 /nobreak >nul
echo [完成] 端口清理完成

REM 设置JVM参数
set JAVA_OPTS=-Xms256m -Xmx1024m -XX:MetaspaceSize=128m -XX:MaxMetaspaceSize=512m

echo [启动] 启动后端服务...
java -jar %JAVA_OPTS% ruoyi-admin.jar

cd bin
pause
