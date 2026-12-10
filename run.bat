@echo off
rem ============================================================
rem  RUN : starts the jar that build.bat made (java -jar ...).
rem ============================================================
cd /d "%~dp0"
rem the jar must exist first (build.bat makes it)
if not exist target\travelJ.jar (echo Run build.bat first & pause & exit /b 1)
rem start the program
java -jar target\travelJ.jar
pause
