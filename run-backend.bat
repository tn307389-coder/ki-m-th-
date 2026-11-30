@echo off
title PawCafe Backend - localhost:8080
cd /d "%~dp0Backend"
where mvn >nul 2>nul
if errorlevel 1 (
  echo [LOI] Chua tim thay Maven trong PATH.
  echo Cai Maven 3.6 tro len, dong cua so nay, mo terminal moi va chay lai.
  echo Sau do backend se chay tai http://localhost:8080
  pause
  exit /b 1
)
mvn spring-boot:run
if errorlevel 1 echo Backend gap loi. Hay chup lai noi dung loi phia tren de xu ly.
pause
