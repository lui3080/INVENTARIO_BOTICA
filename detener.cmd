@echo off
echo Deteniendo Botica...

for /f "tokens=5" %%p in ('netstat -ano ^| findstr /C:":8080 " ^| findstr /C:"LISTENING"') do taskkill /F /PID %%p >nul 2>&1
for /f "tokens=5" %%p in ('netstat -ano ^| findstr /C:":4200 " ^| findstr /C:"LISTENING"') do taskkill /F /PID %%p >nul 2>&1

"C:\Program Files\MySQL\MySQL Server 26.10\bin\mysqladmin.exe" -u root -h 127.0.0.1 -P 3307 --protocol=tcp shutdown >nul 2>&1

echo Listo. MySQL, backend y frontend detenidos.
pause
