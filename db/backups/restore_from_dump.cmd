@echo off
chcp 65001 >nul
set /p "dump_path=Введите путь до файла: "
set "dump_path=%dump_path:"=%"
if not exist "%dump_path%" (
    echo Файл не найден: "%dump_path%"
    pause
    exit /b 1
)
echo Восстановление из: "%dump_path%"
pg_restore -U postgres -d car_rental -c --if-exists "%dump_path%"
pause