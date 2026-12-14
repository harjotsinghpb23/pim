@echo off
echo ========================================================
echo   SeatSync - Smart Movie & Event Booking System
echo ========================================================
if not exist "bin" mkdir bin
echo Compiling Java source files...
javac -d bin src\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)
echo Compilation successful. Starting SeatSync...
java -cp bin Main
pause
