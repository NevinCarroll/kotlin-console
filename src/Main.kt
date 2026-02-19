/**
 *
 */

import java.io.File
import java.util.Scanner
import kotlin.random.Random
import kotlin.system.exitProcess

var player: Player = Player()
var maze: List<String>? = null
var tiles: Array<Array<Tile>> = Array(4) { Array(10) { Tile(TileType.OPEN) } }
var time: Int = 0 // Amount of turns player has taken
val scanner = Scanner(System.`in`) // Take in user input, constant because of repeated use

/**
 * Load the maze file and put it into an array to display.
 */
fun loadMaze(fileNum: Int) {
    maze = File("src/maze$fileNum.txt").readLines(Charsets.UTF_8)

    for ((rowIndex, row) in maze!!.withIndex()) {
        for ((columnIndex, col) in row.withIndex()) {
            val tileType = when (col) {
                '0' -> TileType.OPEN
                '1' -> TileType.WALL
                else -> TileType.END
            }
            tiles[rowIndex][columnIndex] = Tile(tileType)
        }
    }

    // Set player start position at top-left open tile
    player.setPosition(0, 0)
}

/**
 * Update screen and display player
 */
fun updateScreen(tiles: Array<Array<Tile>>) {
    println() // New line to separate from previous screen
    for (i in tiles.indices) {
        for (j in tiles[i].indices) {
            val pos = player.getPosition()
            // If player positon, display player rather than open space or wall.
            if (pos[0] == i && pos[1] == j) {
                print('@') // Player icon
            } else { // Display which type of tile it is
                when (tiles[i][j].getType()) {
                    TileType.WALL -> print('#')
                    TileType.OPEN -> print('$')
                    TileType.END -> print('*')
                }
            }
        }
        println() // Another new line so next row is on another line
    }
    println("Time elapsed: $time moves") // Display amount of moves player has made
}

/**
 * Move player either up, down, left, or right if given valid input. Ensure player can't move through walls or
 */
fun movePlayer(direction: String) {
    val pos = player.getPosition()
    var newX = pos[0]
    var newY = pos[1]

    // Check user input, and move their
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

    // Check bounds
    if (newX !in tiles.indices || newY !in tiles[0].indices) {
        println("Cannot move out of bounds!")
        return
    }

    // Check wall
    if (tiles[newX][newY].getType() == TileType.WALL) {
        println("You hit a wall!")
        return
    }

    // Move player
    player.setPosition(newX, newY)
    time++

    // Check end tile
    if (tiles[newX][newY].getType() == TileType.END) {
        updateScreen(tiles)
        gameOver()
    }
}

/**
 * Introduce player to game, showing instructions and what the goal of the game is.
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
 * Continually updates screen as player moves and checks for input.
 */
fun gameLoop() {
    var playing = true

    // Process
    while (playing) {
        updateScreen(tiles)
        print("Enter move (W/A/S/D): ")
        val input = scanner.nextLine()
        movePlayer(input)
    }
}

/**
 * Display game over text and how many steps it took for player to complete maze. Ask user if they wish to quit or
 * continue playing.
 */
fun gameOver() {
    println("Congratulations! You finished the maze in $time moves.")
    print("Do you want to play again? (y/n): ")

    // Ask user if they wish to quit game
    val choice = scanner.nextLine()
    if (choice.lowercase() == "y") {
        time = 0
        loadMaze(1)
        gameLoop()
    } else {
        println("Thanks for playing!")
        exitProcess(0)
    }
}

/**
 * Start of game, play intro, load maze and start game loop
 */
fun main() {
    intro()
    // Grab random maze file and parse it
    val mazeNumber = Random.nextInt(1,5)
    loadMaze(mazeNumber)
    gameLoop() // Start game
}
