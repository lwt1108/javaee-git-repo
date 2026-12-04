@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo ==========================================
echo   VCT CN 赛事数据管理系统 - 一键演示
echo ==========================================
echo.
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0start-demo.ps1"
echo.
echo 演示结束后可直接关闭此窗口。
pause
