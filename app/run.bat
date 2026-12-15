@echo off
rem Starts the Semiramis text UI. Double-click this file.
rem It connects as the local "semiramis_app" login by default; set SEMIRAMIS_DB_USER / SEMIRAMIS_DB_PASSWORD to use another one.
setlocal
cd /d "%~dp0"

set "MVN=mvn"
where mvn >nul 2>nul || set "MVN=C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"

call "%MVN%" -q compile exec:java
echo.
pause
