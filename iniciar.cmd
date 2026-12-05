@echo off
setlocal
set "ROOT=%~dp0"
set "MYSQL_BIN=C:\Program Files\MySQL\MySQL Server 26.10\bin"
set "MYSQL_CFG=%~dp0..\.mysql\my.ini"
set "JAR=%ROOT%backend\target\botica-backend-0.0.1-SNAPSHOT.jar"
set "NG_CLI_ANALYTICS=false"

echo ============================================
echo   Botica UPN - Inicio del sistema (MySQL)
echo ============================================

netstat -ano | findstr /C:":3307 " | findstr /C:"LISTENING" >nul
if errorlevel 1 (
    echo [1/3] Iniciando MySQL en el puerto 3307...
    start "MySQL Botica" "%MYSQL_BIN%\mysqld.exe" --defaults-file="%MYSQL_CFG%" --console
    ping -n 7 127.0.0.1 >nul
) else (
    echo [1/3] MySQL ya esta activo en el puerto 3307.
)

netstat -ano | findstr /C:":8080 " | findstr /C:"LISTENING" >nul
if errorlevel 1 (
    if not exist "%JAR%" (
        echo No existe el JAR del backend. Compilando...
        call "%ROOT%compilar.cmd" /nopause
        if errorlevel 1 exit /b 1
    )
    echo [2/3] Iniciando backend en http://localhost:8080 ...
    start "Backend Botica" /D "%ROOT%backend" cmd /k java -jar "%JAR%"
    ping -n 9 127.0.0.1 >nul
) else (
    echo [2/3] Backend ya esta activo en el puerto 8080.
)

netstat -ano | findstr /C:":4200 " | findstr /C:"LISTENING" >nul
if errorlevel 1 (
    echo [3/3] Iniciando frontend en http://localhost:4200 ...
    start "Frontend Botica" /D "%ROOT%frontend" cmd /k npm start
) else (
    echo [3/3] Frontend ya esta activo en el puerto 4200.
)

echo.
echo Sistema iniciado:
echo   Aplicacion: http://localhost:4200
echo   API:        http://localhost:8080/api/medicamentos
echo   Swagger:    http://localhost:8080/swagger-ui.html
echo.
echo Para detener todo ejecute detener.cmd
pause
