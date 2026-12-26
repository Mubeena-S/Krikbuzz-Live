@echo off
cd /d "%~dp0backend"
if "%DB_USERNAME%"=="" set DB_USERNAME=root
if "%JWT_SECRET%"=="" set JWT_SECRET=local-dev-only-change-this-secret-key-32-chars-minimum
call mvn spring-boot:run
pause
