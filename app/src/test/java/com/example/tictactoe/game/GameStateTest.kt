package com.example.tictactoe.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GameStateTest {

    private fun GameState.playAll(vararg indices: Int): GameState =
        indices.fold(this) { state, index -> state.play(index) }

    @Test
    fun newGame_isEmpty_xFirst_inProgress() {
        val state = GameState.new()
        assertEquals(9, state.board.size)
        assertTrue(state.board.all { it == null })
        assertEquals(Player.X, state.currentPlayer)
        assertEquals(GameStatus.InProgress, state.status)
    }

    @Test
    fun play_placesMark_andSwitchesTurn() {
        val afterX = GameState.new().play(4)
        assertEquals(Player.X, afterX.board[4])
        assertEquals(Player.O, afterX.currentPlayer)

        val afterO = afterX.play(0)
        assertEquals(Player.O, afterO.board[0])
        assertEquals(Player.X, afterO.currentPlayer)
        assertEquals(GameStatus.InProgress, afterO.status)
    }

    @Test
    fun play_onFilledCell_doesNothing() {
        val state = GameState.new().play(4)
        assertSame(state, state.play(4))
    }

    @Test
    fun play_outOfRange_doesNothing() {
        val state = GameState.new()
        assertSame(state, state.play(-1))
        assertSame(state, state.play(9))
    }

    @Test
    fun xWins_onEveryLine() {
        val lines = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6),
        )
        for (line in lines) {
            val oMoves = (0..8).filterNot { it in line }.take(2)
            val state = GameState.new().playAll(
                line[0], oMoves[0], line[1], oMoves[1], line[2],
            )
            assertEquals("line $line", GameStatus.Won(Player.X), state.status)
        }
    }

    @Test
    fun oWins() {
        // X: 0, 1, 8   O: 3, 4, 5 (middle row)
        val state = GameState.new().playAll(0, 3, 1, 4, 8, 5)
        assertEquals(GameStatus.Won(Player.O), state.status)
    }

    @Test
    fun fullBoardWithoutLine_isDraw() {
        // X O X
        // X O O
        // O X X
        val state = GameState.new().playAll(0, 1, 2, 4, 3, 5, 7, 6, 8)
        assertEquals(GameStatus.Draw, state.status)
    }

    @Test
    fun winOnNinthMove_isWin_notDraw() {
        // X O X
        // X O O
        // X X O   X's 9th move (cell 6) completes column 0 and fills the board.
        val state = GameState.new().playAll(0, 1, 2, 4, 3, 5, 7, 8, 6)
        assertTrue(state.board.all { it != null })
        assertEquals(GameStatus.Won(Player.X), state.status)
    }

    @Test
    fun play_afterGameOver_doesNothing() {
        val won = GameState.new().playAll(0, 3, 1, 4, 2)
        assertEquals(GameStatus.Won(Player.X), won.status)
        assertSame(won, won.play(8))
    }

    @Test
    fun encodeDecode_roundTrips() {
        val states = listOf(
            GameState.new(),
            GameState.new().playAll(4, 0, 8),                    // in progress, O to move
            GameState.new().playAll(4, 0),                       // in progress, X to move
            GameState.new().playAll(0, 3, 1, 4, 2),              // X won
            GameState.new().playAll(0, 3, 1, 4, 8, 5),           // O won
            GameState.new().playAll(0, 1, 2, 4, 3, 5, 7, 6, 8),  // draw
        )
        for (state in states) {
            assertEquals(state, GameState.decode(state.encode()))
        }
    }

    @Test
    fun encode_format() {
        assertEquals("X---O----", GameState.new().playAll(0, 4).encode())
    }

    @Test
    fun decode_emptyString_returnsNewGame() {
        assertEquals(GameState.new(), GameState.decode(""))
    }

    @Test
    fun decode_tooShort_returnsNewGame() {
        // Legal marks and counts, so only the length can reject it.
        assertEquals(GameState.new(), GameState.decode("XO-"))
    }

    @Test
    fun decode_tooLong_returnsNewGame() {
        // The first 9 characters are a valid board; the 10th must still reject it.
        assertEquals(GameState.new(), GameState.decode("XO-------X"))
    }

    @Test
    fun decode_unknownCharacter_returnsNewGame() {
        assertEquals(GameState.new(), GameState.decode("XO-?-----"))
    }

    @Test
    fun decode_xMoreThanOneAhead_returnsNewGame() {
        assertEquals(GameState.new(), GameState.decode("XX-------"))
    }

    @Test
    fun decode_oAheadOfX_returnsNewGame() {
        // O can never have more marks than X, because X moves first.
        assertEquals(GameState.new(), GameState.decode("O--------"))
    }

    // REVIEW_LOG #1: states are only built by new()/play()/decode(), and play() never
    // changes the state it was called on.
    @Test
    fun play_returnsNewState_andLeavesOriginalUnchanged() {
        val before = GameState.new().play(4)
        val beforeBoard = before.board.toList()

        val after = before.play(0)

        assertEquals(beforeBoard, before.board)
        assertEquals(Player.O, before.currentPlayer)
        assertEquals(Player.X, after.board[4])
        assertEquals(Player.O, after.board[0])
    }

    @Test
    fun boardAlwaysHasNineCells() {
        val states = listOf(
            GameState.new(),
            GameState.new().playAll(0, 4, 8),
            GameState.decode("XO-XO-X--"),
            GameState.decode("not a board"),
        )
        for (state in states) {
            assertEquals(GameState.CELL_COUNT, state.board.size)
        }
    }

    // REVIEW_LOG #2: decode() rejects boards a real game cannot reach.
    @Test
    fun decode_bothPlayersHaveALine_returnsNewGame() {
        assertEquals(GameState.new(), GameState.decode("XXXOOO---"))
    }

    @Test
    fun decode_xWonButCountsSayOMovedAfter_returnsNewGame() {
        // X has row 0, but O kept playing (3 X, 3 O).
        assertEquals(GameState.new(), GameState.decode("XXX-OO-O-"))
    }

    @Test
    fun decode_oWonButCountsSayXMovedAfter_returnsNewGame() {
        // O has row 0, but X kept playing (4 X, 3 O).
        assertEquals(GameState.new(), GameState.decode("OOOXX-XX-"))
    }

    @Test
    fun decode_validOWin_isAccepted() {
        val state = GameState.decode("OOOXX-X--")
        assertEquals(GameStatus.Won(Player.O), state.status)
        assertEquals("OOOXX-X--", state.encode())
    }

    @Test
    fun decode_xWinWithTwoLinesOnLastMove_isAccepted() {
        // X's last move at cell 0 completes row 0 and column 0 at once.
        val played = GameState.new().playAll(1, 4, 2, 5, 3, 7, 6, 8, 0)
        assertEquals(GameStatus.Won(Player.X), played.status)
        assertEquals("XXXXOOXOO", played.encode())
        assertEquals(played, GameState.decode(played.encode()))
    }
}
