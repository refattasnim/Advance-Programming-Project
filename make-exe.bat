@echo off
rem ============================================================
rem  MAKE-EXE : builds TravelAgency.exe  (no Maven needed)
rem  Needs only JDK 17 or newer (the JDK, not just the JRE) + internet.
rem  Result:  dist\TravelAgency\TravelAgency.exe   (Java is inside the folder)
rem  Zip the folder dist\TravelAgency and give it to anyone.
rem ============================================================
setlocal
cd /d "%~dp0"

rem Check that the JDK compiler (javac) is installed
where javac >nul 2>nul
if errorlevel 1 (
  echo javac not found. Install a JDK 17+ ^(for example from adoptium.net^) and try again.
  pause & exit /b 1
)

rem STEP 1: get the MySQL driver (JDBC) the first time
echo === 1/4  Downloading the MySQL driver ^(only the first time^) ===
if not exist lib mkdir lib
if not exist lib\mysql-connector-j-8.4.0.jar (
  powershell -NoProfile -Command "Invoke-WebRequest https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar -OutFile lib\mysql-connector-j-8.4.0.jar"
  if errorlevel 1 (echo Download failed. Check your internet. & pause & exit /b 1)
)

rem STEP 2: compile all .java files in src\travelagency into build\classes
echo === 2/4  Compiling the code ===
if exist build rmdir /s /q build
mkdir build\classes
pushd src
javac -encoding UTF-8 -d ..\build\classes travelagency\*.java
if errorlevel 1 (popd & echo COMPILE FAILED & pause & exit /b 1)
popd
rem the default database settings must be inside the program too
copy /y src\db.properties build\classes\ >nul

rem STEP 3: put our classes + the MySQL driver into ONE runnable jar
echo === 3/4  Making travelJ.jar ^(code + MySQL driver in one file^) ===
cd build\classes
jar xf ..\..\lib\mysql-connector-j-8.4.0.jar
if exist META-INF\*.SF del /q META-INF\*.SF
if exist META-INF\*.RSA del /q META-INF\*.RSA
if exist META-INF\*.DSA del /q META-INF\*.DSA
cd ..\..
jar --create --file build\travelJ.jar --main-class travelagency.Application -C build\classes .
if errorlevel 1 (echo JAR FAILED & pause & exit /b 1)

rem STEP 4: jpackage wraps the jar and a Java runtime into dist\TravelAgency\TravelAgency.exe
echo === 4/4  Making TravelAgency.exe with jpackage ===
if exist dist rmdir /s /q dist
mkdir build\input
copy /y build\travelJ.jar build\input\ >nul
jpackage --type app-image --name TravelAgency --app-version 1.0 --input build\input --main-jar travelJ.jar --main-class travelagency.Application --dest dist
if errorlevel 1 (echo JPACKAGE FAILED & pause & exit /b 1)

echo.
echo DONE.
echo   Program : dist\TravelAgency\TravelAgency.exe
echo   Jar     : build\travelJ.jar   ^(run with: java -jar build\travelJ.jar^)
pause
