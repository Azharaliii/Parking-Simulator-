@echo off
echo =============================================
echo   Parking Simulator - Run Script
echo =============================================

if not exist "ParkingSimulator.class" (
    echo [ERROR] ParkingSimulator.class not found!
    echo Please run compile.bat first.
    pause
    exit /b 1
)

echo Starting Parking Simulator...
echo.
java -cp "lib\*;." ParkingSimulator

pause
