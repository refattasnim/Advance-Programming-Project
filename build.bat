@echo off
rem ============================================================
rem  BUILD : builds target\travelJ.jar with Maven (the optional way).
rem  Needs Maven + a JDK. The jar contains our code and the MySQL driver.
rem ============================================================
cd /d "%~dp0"
rem 'mvn clean package' compiles everything and builds the jar
call mvn clean package
if errorlevel 1 (echo BUILD FAILED & pause & exit /b 1)
echo.
echo Done: target\travelJ.jar
pause
