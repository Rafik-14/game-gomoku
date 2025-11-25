@echo off
echo Starting Gomoku Game...
echo ====================
echo.
echo Starting the GUI version of the Gomoku game.
echo If this is your first time running the game, 
echo the window might appear behind this command prompt.
echo.
echo Close this window when you're done playing.
echo.

if exist target\gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar (
    java -jar target/gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar gui
) else (
    echo Game JAR not found. Please run "tools\apache-maven-3.9.6\bin\mvn package" first.
    pause
    exit /b 1
)

echo.
echo Game session ended.
pause