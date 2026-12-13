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

## 3 · Hebrew status_win starts with the placeholder, so the line lays out LTR
Generated:  `<string name="status_win">%1$s ניצח</string>` (values-iw/strings.xml:10)
Why wrong:  Compose picks a line's text direction from its first strong character.
            Formatted, the string starts with the Latin "X", so in the Hebrew locale the
            result line is laid out left to right: X sits on the left and a Hebrew reader
            sees "ניצח" before "X". This breaks SPEC Acceptance 2 (Hebrew, mirrored RTL)
Found by:   UI review of every string in the diff against the Hebrew locale, checking
            what each one's first strong character is once formatted
Fix:        reworded to start with a Hebrew word: `ניצחון ל־%1$s`. The other Hebrew
            format strings already start with Hebrew. Added a Hebrew (`locale = "iw"`)
            preview to GameContent
Rule:       CLAUDE.md, UI rules: a Hebrew string with a placeholder starts with Hebrew
            text, or its Text sets an explicit RTL text direction

## 4 · Auto-sized cell mark keeps displayLarge's fixed 64.sp lineHeight
Generated:  `MaterialTheme.typography.displayLarge.copy(color = color,
            textAlign = TextAlign.Center)` with `autoSize = TextAutoSize.StepBased()`
            (GameScreen.kt:197-204 before the fix)
Why wrong:  auto-size changes only fontSize (Compose foundation 1.10.4,
            MultiParagraphLayoutCache: `style.copy(fontSize = optimalFontSize)`). The
            line height stays 64.sp while the mark grows up to 112.sp, so the glyph is
            taller than its own line box: it can sit off-centre in the cell, or overflow
            and clip, worst at 200% font
Found by:   UI review of the Cell modifier chain and text style, then reading the
            auto-size code in the Compose foundation sources
Fix:        added `lineHeight = TextUnit.Unspecified` to the mark's style, so the line
            height follows the chosen font size. Added a 200% font preview to GameContent
Rule:       CLAUDE.md, UI rules: an auto-sized text style clears any fixed lineHeight
            with `TextUnit.Unspecified`

## 5 · Inline spacing literals instead of spacing tokens
Generated:  `.padding(24.dp)`, `Arrangement.spacedBy(24.dp)`, `Arrangement.spacedBy(8.dp)`,
            `.padding(8.dp)` and `private val MaxContentWidth = 480.dp`, typed straight
            into the screen (GameScreen.kt:58, :85, :93, :144, :147, :188)
Why wrong:  every screen invents its own gaps, so sizes drift and there is no single
            place to change them. Lecture 4 gives spacing a home in the theme, like
            colours and type, and lists an inline max width as a typical agent mistake.
            Our earlier literal check marked these as allowed, because CLAUDE.md did not
            yet say otherwise
Found by:   checking the repo against llms.txt and the Lecture 4 notes in docs/ before
            merging: the lecture's literal check expects no padding or gap literals,
            only `spacing.*`
Fix:        added ui/theme/Spacing.kt: an @Immutable Spacing scale (xs 4 … xxl 32)
            provided through `LocalSpacing` in TicTacToeTheme and read as
            `MaterialTheme.spacing`, plus `ContentMaxWidth = 480.dp`. GameScreen.kt now
            uses `spacing.xl`, `spacing.s` and `ContentMaxWidth`; only the two `48.dp`
            touch-target minimums stay as literals
Rule:       CLAUDE.md, UI rules: padding and gaps come from `MaterialTheme.spacing`, and
            the content max width is `ContentMaxWidth`; no other dp literals in UI files
            except the 48.dp touch-target minimum

## 6 · Sub-components had only Light and Dark previews
Generated:  `@LightDarkPreviews` (Light and Dark only) on StatusText, Board, Cell and
            PlayAgainButton, with the six-configuration `@ThemePreviews` declared
            privately in GameScreen.kt and used only on GameContent
Why wrong:  a component can break in Hebrew, at 200% font or on a 320 dp phone while
            the full screen preview hides it, for example a single cell's mark. Lecture 4
            puts one shared @ThemePreviews in ui/preview/ThemePreviews.kt and says a
            component without it is not done
Found by:   the same pre-merge check of the repo against llms.txt and the Lecture 4
            notes
Fix:        moved @ThemePreviews (Light, Dark, Hebrew `locale = "iw"`, `fontScale = 2f`,
            `widthDp = 320`, `widthDp = 1280`) to ui/preview/ThemePreviews.kt and put it
            on every component preview in GameScreen.kt; removed @LightDarkPreviews
Rule:       CLAUDE.md, UI rules: every component has `@ThemePreviews` (from
            ui/preview/ThemePreviews.kt), covering light, dark, Hebrew, 200% font, small
            phone and tablet

## 7 · The board is sized by width only, so landscape hides the bottom row
Generated:  the board fills the content column (`fillMaxWidth` inside
            `widthIn(max = ContentMaxWidth)`) and every cell is square
            (`aspectRatio(1f)`), with nothing limiting its height
            (GameScreen.kt:87-90, :142, :182 before the fix)
Why wrong:  on a landscape phone the visible height is about 390 dp, but a 480 dp wide
            board is also 480 dp tall. After rotating mid-game the bottom row and the
            Play again button are off-screen until you scroll, which works against
            SPEC Must have 6 (rotation keeps the game as it was)
Found by:   pre-submission audit: working out each element's height on a landscape
            phone. None of our six previews was landscape, so no preview showed it
Fix:        measure the visible height with BoxWithConstraints outside the scroll and
            cap the board at that height minus the padding, the gaps, one status line
            and the button (`boardMaxSize()`), never below three 48 dp cells. Room for
            the button is kept mid-game so the board does not jump when it appears;
            verticalScroll stays for 200% font. Added a `Landscape phone` preview
            (`widthDp = 800, heightDp = 360`) to @ThemePreviews
            (GameScreen.kt:89, :113, :131)
Rule:       CLAUDE.md, UI rules: the screen fits a landscape phone without scrolling at
            100% font (board sized by the visible height as well as `ContentMaxWidth`),
            and @ThemePreviews includes a landscape phone
