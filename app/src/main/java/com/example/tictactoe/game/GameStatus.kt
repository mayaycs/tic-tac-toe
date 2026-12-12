package com.example.tictactoe.game

sealed interface GameStatus {
    data object InProgress : GameStatus
    data class Won(val winner: Player) : GameStatus
    data object Draw : GameStatus
}
