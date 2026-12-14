@echo off
echo ========================================================
echo   Running SeatSync Comprehensive Automated Test Suite
echo ========================================================
if not exist "bin" mkdir bin
javac -d bin src\*.java
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b %ERRORLEVEL%
)
java -cp bin TestRunner
pause
