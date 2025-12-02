@echo off
chcp 65001
echo.
echo [信息] 正在执行province表创建脚本...
echo.

REM 设置数据库连接参数
set DB_HOST=localhost
set DB_PORT=5432
set DB_NAME=ruoyi
set DB_USER=postgres
set DB_PASSWORD=123456

REM 检查psql是否可用
where psql >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到psql命令，请确保PostgreSQL已安装并添加到PATH环境变量
    echo [提示] 或者使用pgAdmin手动执行 backend/sql/province_table.sql
    pause
    exit /b 1
)

echo [步骤1] 连接到PostgreSQL数据库...
echo [连接信息] 主机: %DB_HOST%, 端口: %DB_PORT%, 数据库: %DB_NAME%, 用户: %DB_USER%
echo.

REM 设置PGPASSWORD环境变量（避免交互式输入密码）
set PGPASSWORD=%DB_PASSWORD%

REM 执行SQL脚本
echo [步骤2] 执行SQL脚本: backend\sql\province_table.sql
psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -d %DB_NAME% -f "%~dp0province_table.sql"

if %errorlevel% equ 0 (
    echo.
    echo [成功] province表创建完成！
    echo.
    echo [验证] 查询province表数据...
    psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -d %DB_NAME% -c "SELECT COUNT(*) as total FROM province;"
    echo.
    echo [验证] 查询前5条记录...
    psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -d %DB_NAME% -c "SELECT \"regionId\", \"regionName\" FROM province LIMIT 5;"
) else (
    echo.
    echo [错误] SQL脚本执行失败，请检查错误信息
    echo [提示] 请确保：
    echo   1. PostgreSQL服务正在运行
    echo   2. 数据库连接信息正确（host=%DB_HOST%, port=%DB_PORT%, database=%DB_NAME%, user=%DB_USER%）
    echo   3. 用户有足够的权限创建表和插入数据
)

REM 清除密码环境变量
set PGPASSWORD=

echo.
pause



