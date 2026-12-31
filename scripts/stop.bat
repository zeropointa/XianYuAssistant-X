@echo off
chcp 936 >nul
set "PID="
for /f "tokens=5" %%a in ('netstat -ano ^| findstr /c:":12400 " ^| findstr /c:"LISTENING"') do set "PID=%%a"
if "%PID%"=="" (
  echo 端口 12400 未被占用。
  exit /b 0
)
echo 正在优雅停止 闲鱼助手 X (PID %PID%) ...
taskkill /pid %PID% >nul 2>&1
for /l %%i in (1,1,5) do (
  tasklist /fi "PID eq %PID%" 2>nul | findstr /i /b /c:"java" >nul || goto :stopped
  timeout /t 1 >nul
)
echo 未在 5 秒内退出，强制结束 PID %PID% ...
taskkill /f /pid %PID% >nul 2>&1
:stopped
echo 已关闭 闲鱼助手 X（PID %PID%）。
timeout /t 1 >nul
