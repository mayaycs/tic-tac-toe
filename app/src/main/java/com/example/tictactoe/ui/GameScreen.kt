package com.example.tictactoe.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.example.tictactoe.R
import com.example.tictactoe.game.GameState
import com.example.tictactoe.game.GameStatus
import com.example.tictactoe.game.Player
import com.example.tictactoe.ui.preview.ThemePreviews
import com.example.tictactoe.ui.theme.ContentMaxWidth
import com.example.tictactoe.ui.theme.TicTacToeTheme
import com.example.tictactoe.ui.theme.spacing

/** The smallest a cell or button may be, in both width and height. */
private val MinTouchTarget = 48.dp

/** Saves a [GameState] as its 9-character [GameState.encode] string. */
private val GameStateSaver: Saver<GameState, String> = Saver(
    save = { it.encode() },
    restore = { GameState.decode(it) },
)

/** The game screen: owns the state and survives rotation. */
@Composable
fun GameScreen(modifier: Modifier = Modifier) {
    var state by rememberSaveable(stateSaver = GameStateSaver) {
        mutableStateOf(GameState.new())
    }
    GameContent(
        state = state,
        onCellClick = { index -> state = state.play(index) },
        onPlayAgain = { state = GameState.new() },
        modifier = modifier,
    )
}

@Composable
fun GameContent(
    state: GameState,
    onCellClick: (Int) -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Measured outside the scroll, so maxHeight is the visible height, not infinity.
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val boardMaxSize = boardMaxSize(viewportHeight = maxHeight)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = ContentMaxWidth)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.xl),
            ) {
                StatusText(
                    status = state.status,
                    currentPlayer = state.currentPlayer,
                )
                Board(
                    board = state.board,
                    enabled = state.status == GameStatus.InProgress,
                    onCellClick = onCellClick,
                    modifier = Modifier.widthIn(max = boardMaxSize),
                )
                if (state.status != GameStatus.InProgress) {
                    PlayAgainButton(onClick = onPlayAgain)
                }
            }
        }
    }
}

/**
 * The largest board that still leaves room in [viewportHeight] for the outer padding, the
 * status line, the Play again button and the two gaps between them, so a landscape phone
 * shows the whole game without scrolling. The button's room is kept even mid-game, so the
 * board does not shrink when the game ends. At large font sizes the board stops at its
 * smallest touchable size and the screen scrolls instead.
 */
@Composable
private fun boardMaxSize(viewportHeight: Dp): Dp {
    val spacing = MaterialTheme.spacing
    val typography = MaterialTheme.typography
    val density = LocalDensity.current
    val statusHeight = with(density) { typography.headlineMedium.lineHeight.toDp() }
    val buttonPadding = ButtonDefaults.ContentPadding
    val buttonHeight = max(
        MinTouchTarget,
        with(density) { typography.labelLarge.lineHeight.toDp() } +
            buttonPadding.calculateTopPadding() + buttonPadding.calculateBottomPadding(),
    )
    // Top and bottom padding, plus the gaps above and below the board.
    val reserved = spacing.xl * 4 + statusHeight + buttonHeight
    val smallest = MinTouchTarget * GameState.SIZE + spacing.s * (GameState.SIZE - 1)
    return (viewportHeight - reserved).coerceIn(smallest, ContentMaxWidth)
}

/** Whose turn it is while playing, or the result once the game is over. */
@Composable
fun StatusText(
    status: GameStatus,
    currentPlayer: Player,
    modifier: Modifier = Modifier,
) {
    val text = when (status) {
        GameStatus.InProgress -> stringResource(R.string.status_turn, markText(currentPlayer))
        is GameStatus.Won -> stringResource(R.string.status_win, markText(status.winner))
        GameStatus.Draw -> stringResource(R.string.status_draw)
    }
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** The 3×3 grid. Cell `row * 3 + column` is at [board] index; rows mirror in RTL. */
@Composable
fun Board(
    board: List<Player?>,
    enabled: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s),
    ) {
        repeat(GameState.SIZE) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)) {
                repeat(GameState.SIZE) { column ->
                    val index = row * GameState.SIZE + column
                    val mark = board.getOrNull(index)
                    Cell(
                        mark = mark,
                        row = row,
                        column = column,
                        enabled = enabled && mark == null,
                        onClick = { onCellClick(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** One square of the board. [row] and [column] are 0-based; TalkBack hears them from 1. */
@Composable
fun Cell(
    mark: Player?,
    row: Int,
    column: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = if (mark == null) {
        stringResource(R.string.cell_empty, row + 1, column + 1)
    } else {
        stringResource(R.string.cell_marked, row + 1, column + 1, markText(mark))
    }
    Box(
        modifier = modifier
            .sizeIn(minWidth = MinTouchTarget, minHeight = MinTouchTarget)
            .aspectRatio(1f)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .padding(MaterialTheme.spacing.s),
        contentAlignment = Alignment.Center,
    ) {
        if (mark != null) {
            val color = when (mark) {
                Player.X -> MaterialTheme.colorScheme.primary
                Player.O -> MaterialTheme.colorScheme.tertiary
            }
            // Auto-sized to the cell, so the mark never clips at any font scale.
            BasicText(
                text = markText(mark),
                style = MaterialTheme.typography.displayLarge.copy(
                    color = color,
                    textAlign = TextAlign.Center,
                    // Auto-size changes only fontSize; a fixed lineHeight would stay 64.sp.
                    lineHeight = TextUnit.Unspecified,
                ),
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(),
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
    }
}

@Composable
fun PlayAgainButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = MinTouchTarget),
    ) {
        Text(
            text = stringResource(R.string.play_again),
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@StringRes
private fun markRes(player: Player): Int = when (player) {
    Player.X -> R.string.mark_x
    Player.O -> R.string.mark_o
}

@Composable
private fun markText(player: Player): String = stringResource(markRes(player))

// ---- Previews ----

@Composable
private fun PreviewSurface(content: @Composable () -> Unit) {
    TicTacToeTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}

/** X: 0, 1, 2 across the top row, O: 3, 4 → X wins. */
private fun previewWonState(): GameState =
    GameState.new().play(0).play(3).play(1).play(4).play(2)

private fun previewInProgressState(): GameState =
    GameState.new().play(4).play(0).play(8)

@ThemePreviews
@Composable
private fun GameContentInProgressPreview() {
    PreviewSurface {
        GameContent(state = previewInProgressState(), onCellClick = {}, onPlayAgain = {})
    }
}

@ThemePreviews
@Composable
private fun GameContentWonPreview() {
    PreviewSurface {
        GameContent(state = previewWonState(), onCellClick = {}, onPlayAgain = {})
    }
}

@ThemePreviews
@Composable
private fun StatusTextPreview() {
    PreviewSurface {
        StatusText(status = GameStatus.InProgress, currentPlayer = Player.O)
    }
}

@ThemePreviews
@Composable
private fun BoardPreview() {
    PreviewSurface {
        Board(board = previewInProgressState().board, enabled = true, onCellClick = {})
    }
}

@ThemePreviews
@Composable
private fun CellPreview() {
    PreviewSurface {
        Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.s)) {
            Cell(mark = Player.X, row = 0, column = 0, enabled = false, onClick = {}, modifier = Modifier.weight(1f))
            Cell(mark = Player.O, row = 0, column = 1, enabled = false, onClick = {}, modifier = Modifier.weight(1f))
            Cell(mark = null, row = 0, column = 2, enabled = true, onClick = {}, modifier = Modifier.weight(1f))
        }
    }
}

@ThemePreviews
@Composable
private fun PlayAgainButtonPreview() {
    PreviewSurface {
        PlayAgainButton(onClick = {})
    }
}
