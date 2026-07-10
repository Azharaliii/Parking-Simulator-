@echo off
echo =============================================
echo   Parking Simulator - Compile Script
echo =============================================

REM Check if lib folder exists
if not exist "lib" (
    echo.
    echo [ERROR] lib\ folder not found!
    echo.
    echo Please download MySQL Connector/J from:
    echo   https://dev.mysql.com/downloads/connector/j/
    echo.
    echo Then place the .jar file inside a "lib" folder here:
    echo   %~dp0lib\mysql-connector-j-x.x.x.jar
    echo.
    pause
    exit /b 1
)

REM Check if JAR exists
set JAR_FOUND=0
for %%f in (lib\*.jar) do set JAR_FOUND=1
if %JAR_FOUND%==0 (
    echo [ERROR] No .jar file found in lib\ folder!
    echo Please add mysql-connector-j-*.jar to the lib\ folder.
    pause
    exit /b 1
)

echo [OK] MySQL connector JAR found.
echo.
echo Compiling ParkingSimulator.java...
javac -cp "lib\*" ParkingSimulator.java

if %ERRORLEVEL%==0 (
    echo.
    echo [SUCCESS] Compilation complete!
    echo Run "run.bat" to start the application.
) else (
    echo.
    echo [FAILED] Compilation errors above. Fix them and try again.
)

pause
