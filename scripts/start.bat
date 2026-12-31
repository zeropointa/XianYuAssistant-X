@echo off
chcp 936 >nul
title 闲鱼助手 X (by zeroxv)
cd /d "%~dp0"
set "JAVA_EXE=C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot\bin\java.exe"
if not exist "%JAVA_EXE%" set "JAVA_EXE=java"
echo ================================================
echo   闲鱼助手 X (by zeroxv)  启动中，请不要关闭本窗口
echo ================================================
netstat -ano | findstr /c:":12400 " | findstr /c:"LISTENING" >nul
if %errorlevel%==0 (
  echo 端口 12400 已被占用，程序可能已在运行。
  start "" http://127.0.0.1:12400
  pause
  exit /b 0
)
start "" http://127.0.0.1:12400
"%JAVA_EXE%" --enable-native-access=ALL-UNNAMED -Dfile.encoding=UTF-8 -jar app.jar
echo.
echo 程序已退出，按任意键关闭...
pause >nul
