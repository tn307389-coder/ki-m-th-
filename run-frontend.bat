@echo off
title PawCafe Frontend - localhost:5173
cd /d "%~dp0Fontend"
where node >nul 2>nul
if errorlevel 1 (
  echo [LOI] Chua cai Node.js. Cai Node.js 18 tro len roi chay lai.
  pause
  exit /b 1
)
if not exist node_modules (
  echo Dang cai thu vien giao dien lan dau...
  call npm install
  if errorlevel 1 (
    echo [LOI] Khong cai duoc thu vien. Kiem tra ket noi Internet va chay lai.
    pause
    exit /b 1
  )
)
call npm run dev
if errorlevel 1 echo Frontend gap loi. Hay chup lai noi dung loi phia tren de xu ly.
pause
