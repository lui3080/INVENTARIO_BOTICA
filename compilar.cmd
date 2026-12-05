@echo off
setlocal
if not defined JAVA_HOME set "JAVA_HOME=C:\Program Files\Java\latest\jdk-27"

netstat -ano | findstr /C:":8080 " | findstr /C:"LISTENING" >nul
if not errorlevel 1 (
    echo El backend esta en ejecucion. Ejecute detener.cmd antes de compilar.
    if /I not "%~1"=="/nopause" pause
    exit /b 1
)

cd /d "%~dp0backend"
echo Compilando backend...
call mvnw.cmd -B -DskipTests package

if errorlevel 1 (
    echo.
    echo ERROR: la compilacion fallo.
) else (
    echo.
    echo Compilacion correcta.
)

if /I not "%~1"=="/nopause" pause
