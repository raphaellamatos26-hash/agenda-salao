@echo off
rem Gera a pasta "Agenda do Salao" com o Java embutido (a cliente nao precisa instalar o Java).
cd /d "%~dp0"
call mvnw.cmd clean package || goto fim
if exist pacote rmdir /s /q pacote
mkdir pacote\entrada
copy target\agenda-salao-1.0.0.jar pacote\entrada\ >nul
rem Nomes das profissionais do salao (arquivo fora do Git, so vai no pacote).
if exist profissionais.txt copy profissionais.txt pacote\entrada\ >nul
jpackage --type app-image --input pacote\entrada --main-jar agenda-salao-1.0.0.jar --main-class br.com.salao.Launcher --name "Agenda do Salao" --app-version 1.0.0 --java-options "-Dfile.encoding=UTF-8" --dest pacote
echo.
echo Pronto: copie a pasta pacote\Agenda do Salao para o computador do salao.
:fim
pause
