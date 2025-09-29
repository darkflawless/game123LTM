@echo off
echo ================================
echo    GAME BAN SUNG - SERVER
echo ================================
echo.
echo Building project...
call gradlew build

if %ERRORLEVEL% NEQ 0 (
    echo Build failed!
    pause
    exit /b 1
)

echo.
echo Starting server on port 12345...
echo Press Ctrl+C to stop server
echo.

java -cp core/build/classes/java/main;core/build/libs/* com.example.myGame.server.GameServer

pause
