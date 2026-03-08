@echo off
chcp 65001 >nul
echo 正在停止所有服务...
taskkill /fi "WINDOWTITLE eq 后端-SpringBoot" /f >nul 2>&1
taskkill /fi "WINDOWTITLE eq 前端-Vite" /f >nul 2>&1
taskkill /fi "WINDOWTITLE eq 管理端-Admin" /f >nul 2>&1
echo ✅ 所有服务已停止
pause
