@echo off
cd /d "%~dp0user-portal"
call npm install
if errorlevel 1 exit /b 1
call npm start
