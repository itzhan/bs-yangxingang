@echo off
chcp 65001 >nul
title 闲置物品循环交易平台 — 一键启动
echo ============================================
echo   闲置物品循环交易平台 — 一键启动
echo ============================================

REM 创建日志目录
if not exist "logs" mkdir logs

REM 检查环境
echo [1/5] 检查环境...
java -version >nul 2>&1 || (echo ✗ 未找到 Java，请先安装 JDK 17+ && pause && exit /b 1)
node -v >nul 2>&1 || (echo ✗ 未找到 Node.js，请先安装 Node.js 18+ && pause && exit /b 1)
pnpm -v >nul 2>&1 || (echo 安装 pnpm... && npm install -g pnpm)
echo √ 环境就绪

REM 检查依赖
echo [2/5] 检查依赖...
if not exist "frontend\node_modules" (
  echo 安装前端依赖...
  cd frontend && call npm install && cd ..
)
if not exist "admin\node_modules" (
  echo 安装管理端依赖...
  cd admin && call pnpm install && cd ..
)
echo √ 依赖就绪

REM 启动后端
echo [3/5] 启动后端 (端口 8086)...
start "后端-SpringBoot" cmd /c "cd backend && mvnw.cmd spring-boot:run 2>&1 | tee ..\logs\backend.log"

REM 启动前端
echo [4/5] 启动用户端前端 (端口 5173)...
start "前端-Vite" cmd /c "cd frontend && npm run dev 2>&1 | tee ..\logs\frontend.log"

REM 启动管理端
echo [5/5] 启动管理端 (端口 8848)...
start "管理端-Admin" cmd /c "cd admin && pnpm run dev 2>&1 | tee ..\logs\admin.log"

REM 等待就绪
timeout /t 10 /nobreak >nul

echo.
echo ============================================
echo   ✅ 所有服务已启动！
echo ============================================
echo.
echo   后端 API:    http://localhost:8086
echo   用户端前端:  http://localhost:5173
echo   管理端后台:  http://localhost:8848
echo.
echo   测试账号:
echo     管理员: admin / 123456
echo     用户:   student1 ~ student20 / 123456
echo.
echo   停止服务: 关闭对应窗口 或 运行 stop.bat
echo ============================================
pause
