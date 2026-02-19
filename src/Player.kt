class Player {

    private var position : IntArray = IntArray(2)

    /**
     * Set x and y position of the player in the maze
     * @param x Integer x position of player in maze
     * @param y Integer y position of player in maze
     */
    fun setPosition(x : Int, y : Int) {
        position[0] = x
        position[1] = y
    }

    /**
     *
     */
    fun getPosition() : IntArray {
        return position
    }

}