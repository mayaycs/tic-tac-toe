# REVIEW_LOG

One entry per real finding.

## 1 · Public GameState constructor and a mutable list copy
Generated:  `data class GameState(val board: List<Player?>, ...)` with a public
            constructor and `copy()`, and in `play()`:
            `board.toMutableList().apply { set(index, currentPlayer) }.toList()`
            (GameState.kt:8-11, :23)
Why wrong:  anyone can build a state that cannot happen: a board that is not 9 cells
            (`statusOf` then throws IndexOutOfBounds), or a status that disagrees with
            the board. `List` is only read-only, so a caller can pass a MutableList and
            change it later. toMutableList() bends "models are immutable"
Found by:   review against CLAUDE.md Kotlin rules ("Models are immutable data
            classes"), plus slide 35: "make bad states unrepresentable"
Fix:        made the constructor private (with @ConsistentCopyVisibility, so copy() is
            private too), so states come only from new(), play() and decode(). Build the
            next board with
            `board.mapIndexed { i, cell -> if (i == index) currentPlayer else cell }`.
            Added tests play_returnsNewState_andLeavesOriginalUnchanged and
            boardAlwaysHasNineCells
Rule:       CLAUDE.md, Kotlin rules: game state is created only through its factory and
            transition functions (private constructor). No mutable collections in game
            logic, not even as temporary copies

## 2 · decode() accepts boards where both players have a line
Generated:  `GameState.decode()` checks only the length, the characters and the mark
            counts (`xCount == oCount` or `xCount == oCount + 1`) (GameState.kt:63-82)
Why wrong:  "XXXOOO---" has valid counts (3 and 3) but both X and O have three in a row,
            which no real game can reach. decode() accepts it and reports "X wins",
            because X's line is found first. The same gap lets through boards where the
            loser kept playing after the game was won
Found by:   edge-case review with bad input: every invalid decode string was traced to
            the line that rejects it, and this one is not rejected
Fix:        reject a board with more than one winning player, or whose winner does not
            match the counts (X won → xCount == oCount + 1; O won → xCount == oCount).
            Fall back to new(). Added a test for each rejected case, plus tests that a
            valid O win and a legal two-line X win are still accepted
Rule:       CLAUDE.md, Kotlin rules: decoding saved state rejects every board a real game
            cannot reach, and has a unit test for each kind of bad input
