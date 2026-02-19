/**
 * Maze Game
 *
 * A simple text-based maze game in Kotlin where the player (@) moves through a maze
 * to reach the end (*). Walls (#) block movement, and open spaces ($) can be traversed.
 * Tracks the number of moves taken by the player.
 *
 * The maze is loaded from a text file and represented as a 2D array of Tiles.
 * Player movement is controlled via W/A/S/D input. The game supports multiple mazes
 * and allows the player to restart after completing a maze.
 */

import java.io.File
import java.util.Scanner
import kotlin.random.Random

// Global variables
var player: Player = Player() // Player object representing the player
var maze: List<String>? = null // Holds the raw maze from file
var tiles: Array<Array<Tile>> = Array(4) { Array(10) { Tile(TileType.OPEN) } } // 2D array of Tile objects
var time: Int = 0 // Amount of moves player has taken
val scanner = Scanner(System.`in`) // Input scanner for user commands

// For managing game flow
var playing = false // True while a game session is ongoing
var running = true // True while the program is running

/**
 * Load a maze from a text file and populate the tiles array.
 *
 * @param fileNum The maze file number to load (e.g., "maze1.txt")
 */
fun loadMaze(fileNum: Int) {
    maze = File("resources/maze$fileNum.txt").readLines(Charsets.UTF_8)

    // Convert maze file to tile types and load them into an array
    for ((rowIndex, row) in maze!!.withIndex()) {
        for ((columnIndex, col) in row.withIndex()) {
            val tileType = when (col) {
                '0' -> TileType.OPEN
                '1' -> TileType.WALL
                '*' -> TileType.END
                else -> throw IllegalArgumentException("Invalid tile type at row $rowIndex, column $col, in maze$fileNum.text") // Thrown exception when maze file has illegal arguments
            }
            tiles[rowIndex][columnIndex] = Tile(tileType)
        }
    }

    // Set player start position at top-left open tile
    player.setPosition(0, 0)
}

/**
 * Update and display the current state of the maze and player.
 *
 * @param tiles 2D array of Tile objects representing the maze
 */
fun updateScreen(tiles: Array<Array<Tile>>) {
    println() // New line to separate from previous screen
    for (i in tiles.indices) {
        for (j in tiles[i].indices) {
            val pos = player.getPosition()
            // Display player if at current position
            if (pos[0] == i && pos[1] == j) {
                print('@') // Player icon
            } else { // Display tile type
                when (tiles[i][j].getType()) {
                    TileType.WALL -> print('#')
                    TileType.OPEN -> print('$')
                    TileType.END -> print('*')
                }
            }
        }
        println() // Move to next row
    }
    println("Time elapsed: $time moves") // Display move count
}

/**
 * Move the player in the specified direction if valid.
 * Player cannot move through walls or outside maze bounds.
 *
 * @param direction A string indicating direction ("w", "a", "s", "d")
 */
fun movePlayer(direction: String) {
    val pos = player.getPosition()
    var newX = pos[0]
    var newY = pos[1]

    // Determine new coordinates based on input
    when (direction.lowercase()) {
        "w" -> newX--
        "s" -> newX++
        "a" -> newY--
        "d" -> newY++
        else -> {
            println("Invalid input! Use W/A/S/D to move.")
            return
        }
    }

    // Check maze boundaries
    if (newX !in tiles.indices || newY !in tiles[0].indices) {
        println("Cannot move out of bounds!")
        return
    }

    // Check for walls
    if (tiles[newX][newY].getType() == TileType.WALL) {
        println("You hit a wall!")
        return
    }

    // Move player
    player.setPosition(newX, newY)
    time++

    // Check for end tile
    if (tiles[newX][newY].getType() == TileType.END) {
        updateScreen(tiles)
        playing = false
    }
}

/**
 * Display game introduction, instructions, and controls.
 */
fun intro() {
    println("Welcome to Maze Game!")
    println("Move the player (@) through the maze to reach the end (*)")
    println("Controls: W = Up, S = Down, A = Left, D = Right")
    println("# = Wall, $ = Open space, * = End")
    println("You can only move through open spaces, hitting a wall or going out of bounds will not move your character.")
    println("Press Enter to start...")
    scanner.nextLine()
}

/**
 * Main game loop that continually updates the screen, accepts input, and moves the player.
 */
fun gameLoop() {
    playing = true

    while (playing) {
        updateScreen(tiles)
        print("Enter move (W/A/S/D): ")
        val input = scanner.nextLine()
        movePlayer(input)
    }

    gameOver()
}

/**
 * Display end-of-game messages, show move count, and ask if the player wants to restart.
 */
fun gameOver() {
    println("Congratulations! You finished the maze in $time moves.")
    print("Do you want to play again? (y/n): ")

    val choice = scanner.nextLine()
    if (choice.lowercase() == "y") {
        time = 0
        val mazeNumber = Random.nextInt(1, 5) // Randomly select maze 1-4
        loadMaze(mazeNumber)
    } else {
        println("Thanks for playing!")
        running = false
    }
}

/**
 * Program entry point. Runs the intro, loads a random maze, and starts the game loop.
 */
fun main() {
    intro()
    val mazeNumber = Random.nextInt(1, 5) // Randomly select maze 1-4
    loadMaze(mazeNumber)
    while (running) {
        gameLoop()
    }
}
