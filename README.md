# Gomoku Game

A Java implementation of the classic Gomoku (Five in a Row) game with both GUI and CLI interfaces.

## Prerequisites

- Java 17 or higher
- Maven (install via Maven wrapper or system installation)

## Maven Commands

### Setup and Build
```bash
# Compile the source code
mvn compile

# Run all unit tests
mvn test

# Build executable JAR files
mvn package
```

This will create JAR files in the `target` directory:
- `gomoku-game-1.0-SNAPSHOT.jar` - The main JAR file
- `gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar` - A standalone JAR with all dependencies included

## Running the Game

### GUI Mode:
```bash
# Using Java directly (after building with mvn package)
java -jar target/gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar gui
```

### CLI Mode:
```bash
# Using Java directly (after building with mvn package)
java -jar target/gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## Quick Start

1. Open Command Prompt
2. Navigate to your project directory:
   ```cmd
   cd c:\Users\ksant\IdeaProjects\gomoku-game
   ```

3. Build the Project
   ```cmd
   mvn package
   ```

4. Run the Game
   ```cmd
   # For GUI mode
   java -jar target/gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar gui
   
   # For CLI mode
   java -jar target/gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar
   ```

## Game Features

- Human vs AI gameplay
- Save/load board states to SQLite database
- GUI interface with visual board
- CLI interface for command-line interaction
- Win detection in all directions
- Board editing capabilities

## How to Play

### GUI Mode
1. Run the game using the GUI command above
2. Click on the board to place your stones
3. The first player to get five stones in a row (horizontally, vertically, or diagonally) wins!

### CLI Mode
1. Run the game using the CLI command above
2. Follow the on-screen instructions to play
3. Use commands like "play", "continuous", "help", "save", "load", etc.

## Project Structure

This repository contains only the source code and essential files. Large dependencies and compiled files are not included and will be downloaded/built when needed:
- Source code in `src/` directory
- Maven configuration in `pom.xml`