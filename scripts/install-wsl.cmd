@echo off
chcp 65001 >nul
net session >nul 2>&1
if %errorlevel% neq 0 (
  powershell.exe -NoProfile -Command "Start-Process -FilePath '%~f0' -Verb RunAs"
  exit /b
)

echo 正在安装 Docker Desktop 所需的 WSL 运行时...
wsl.exe --install --no-distribution --web-download
if %errorlevel% neq 0 (
  echo.
  echo WSL 自动安装失败。请打开 Microsoft Store，搜索并安装 Windows Subsystem for Linux。
  pause
  exit /b 1
)

echo.
echo WSL 安装完成。若系统提示重启，请重启后再继续。
pause

