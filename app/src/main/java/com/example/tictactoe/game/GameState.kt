package com.example.tictactoe.game

/**
 * Immutable Tic Tac Toe game state.
 *
 * [board] has 9 cells, indexed row * 3 + column; `null` is an empty cell.
 *
 * The constructor and `copy()` are private, so a state can only come from [new], [play]
 * or [decode], and can never hold a board of the wrong size or a status that disagrees
 * with its board.
 */
@ConsistentCopyVisibility
data class GameState private constructor(
    val board: List<Player?>,
    val currentPlayer: Player,
    val status: GameStatus,
) {

    /**
     * Returns the state after [currentPlayer] marks [index], or this same state if the
     * index is out of range, the cell is filled, or the game is already over.
     */
    fun play(index: Int): GameState {
        if (status != GameStatus.InProgress) return this
        if (index !in board.indices) return this
        if (board[index] != null) return this

        val newBoard = board.mapIndexed { i, cell -> if (i == index) currentPlayer else cell }
        return GameState(
            board = newBoard,
            currentPlayer = currentPlayer.next,
            status = statusOf(newBoard),
        )
    }

    /** Encodes the board as 9 characters of `X`, `O` or `-`, for saving across rotation. */
    fun encode(): String = board.joinToString(separator = "") { cell ->
        when (cell) {
            Player.X -> "X"
            Player.O -> "O"
            null -> "-"
        }
    }

    companion object {
        const val SIZE = 3
        const val CELL_COUNT = SIZE * SIZE

        private const val EMPTY_CHAR = '-'

        private val LINES: List<List<Int>> = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8), // rows
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8), // columns
            listOf(0, 4, 8), listOf(2, 4, 6),                  // diagonals
        )

        /** A fresh game: empty board, X moves first. */
        fun new(): GameState = GameState(
            board = List(CELL_COUNT) { null },
            currentPlayer = Player.X,
            status = GameStatus.InProgress,
        )

        /**
         * Rebuilds a state from [encode]'s output. Turn and status are derived from the
         * board, so they can never disagree with it. Invalid input, or a board no real
         * game can reach, yields [new].
         */
        fun decode(encoded: String): GameState {
            if (encoded.length != CELL_COUNT) return new()
            val board = encoded.map { char ->
                when (char) {
                    'X' -> Player.X
                    'O' -> Player.O
                    EMPTY_CHAR -> null
                    else -> return new()
                }
            }
            val xCount = board.count { it == Player.X }
            val oCount = board.count { it == Player.O }
            if (xCount != oCount && xCount != oCount + 1) return new()

            // Play stops at the first win, so only one player can have a line, and the
            // winner must have made the last move: X won → X has one more mark;
            // O won → equal counts.
            val winners = winnersOf(board)
            if (winners.size > 1) return new()
            if (Player.X in winners && xCount != oCount + 1) return new()
            if (Player.O in winners && xCount != oCount) return new()

            return GameState(
                board = board,
                currentPlayer = if (xCount == oCount) Player.X else Player.O,
                status = statusOf(board),
            )
        }

        private fun winnersOf(board: List<Player?>): Set<Player> =
            LINES.mapNotNull { (a, b, c) ->
                board[a]?.takeIf { it == board[b] && it == board[c] }
            }.toSet()

        private fun statusOf(board: List<Player?>): GameStatus {
            val winner = winnersOf(board).firstOrNull()
            return when {
                winner != null -> GameStatus.Won(winner)
                board.all { it != null } -> GameStatus.Draw
                else -> GameStatus.InProgress
            }
        }
    }
}
