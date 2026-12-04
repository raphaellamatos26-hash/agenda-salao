@echo off
cd /d "%~dp0"
call mvnw.cmd clean package
echo.
echo Executavel gerado em target\agenda-salao-1.0.0.jar
pause
