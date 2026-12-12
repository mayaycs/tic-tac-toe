# SPEC: Tic Tac Toe

## Goal & users
Two players take turns on one shared Android phone to play a game of Tic Tac Toe.

## Must have
1. A 3×3 board. Player **X** always moves first and player **O** moves second.
2. The screen always shows whose turn it is.
3. Tapping an empty cell puts the current player's mark in it and passes the turn to the other player. Taps on a filled cell, or on any cell once the game is over, do nothing.
4. The game ends on its own when a player has three marks in a row (across, down, or diagonal), or in a draw when all 9 cells are filled and nobody has won.
5. When the game ends, the screen shows the result: "X wins", "O wins", or "Draw". It also shows a **Play again** button that clears the board and starts a new game with X moving first.
6. Rotating the phone in the middle of a game keeps the board, whose turn it is, and the result exactly as they were.

## Acceptance (look and feel)
1. Light and dark: all text and marks are easy to read in both themes.
2. Hebrew: every piece of app text is in Hebrew and the layout is mirrored right to left. English works fully as well.
3. Font at 200%: no text is cut off or overlapping.
4. Every tappable cell and button is at least 48 dp in both width and height.

## Out of scope
- Playing against the computer.
- Online or networked play.
- Saving games, scores, or history between app launches.

## Done when
- The app builds and all tests pass.
- Every Must have item and every Acceptance check above has been checked by hand on the emulator.
