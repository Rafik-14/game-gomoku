# Gomoku Game

A Java implementation of the classic Gomoku (Five in a Row) game with GUI interface.

## Prerequisites

- Java 17 or higher
- Maven (will be downloaded during setup)

## Setup

1. Run `essential-executables/download-maven.bat` to download and install Maven
2. Run `essential-executables/run-game.bat` to start the game

## Running Tests

```bash
# Using Maven directly (after Maven is installed)
mvn test
```

## Building the Project

To build a standalone JAR file with all dependencies:
```bash
# Using Maven (after Maven is installed)
mvn package
```

This will create JAR files in the `target` directory:
- `gomoku-game-1.0-SNAPSHOT.jar` - The main JAR file
- `gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar` - A standalone JAR with all dependencies included

## Running the Game

### GUI Mode:
```bash
# Using the batch file
essential-executables/run-game.bat

# Or using Java directly (after building)
java -jar target/gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar gui
```

### CLI Mode:
```bash
# Using Java directly (after building)
java -jar target/gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## Quick Start Commands

Here are the exact steps to start playing from the command prompt:

1. Open Command Prompt
2. Navigate to your project directory:
   ```cmd
   cd c:\Users\ksant\IdeaProjects\gomoku-game
   ```

3. Download and Install Maven
   ```cmd
   essential-executables\download-maven.bat
   ```

4. Compile the Project
   ```cmd
   tools\apache-maven-3.9.6\bin\mvn compile
   ```

5. Create the Executable JAR
   ```cmd
   tools\apache-maven-3.9.6\bin\mvn package
   ```

6. Run the Game
   ```cmd
   essential-executables\run-game.bat
   ```

Or run directly with Java:
```cmd
java -jar target/gomoku-game-1.0-SNAPSHOT-jar-with-dependencies.jar gui
```

## Game Features

- Human vs AI gameplay
- Save/load board states to SQLite database
- GUI interface with visual board
- Win detection in all directions
- Board editing capabilities

## How to Play

1. Run the game using `essential-executables/run-game.bat`
2. In GUI mode, click on the board to place your stones
3. The first player to get five stones in a row (horizontally, vertically, or diagonally) wins!

## Project Structure

This repository contains only the source code and essential files. Large dependencies and compiled files are not included and will be downloaded/built when needed:
- Source code in `src/` directory
- Maven configuration in `pom.xml`
- Essential executables in `essential-executables/` directory