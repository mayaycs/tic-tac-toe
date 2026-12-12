package com.example.tictactoe.game

enum class Player {
    X,
    O;

    val next: Player
        get() = when (this) {
            X -> O
            O -> X
        }
}
