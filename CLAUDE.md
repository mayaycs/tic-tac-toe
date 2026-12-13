# Tic Tac Toe
Two-player local Tic Tac Toe for Android. The spec is SPEC.md: read it before you write code.

## Stack
Kotlin 2.x, Jetpack Compose, Material 3 (`androidx.compose.material3` only).
One module `:app`, one `MainActivity`. Versions only in `gradle/libs.versions.toml`.

## Commands
./gradlew assembleDebug
./gradlew test

## Kotlin rules
- Game logic is pure Kotlin, separate from UI, with unit tests. No Android imports in it.
- Models are immutable `data class`es; player and game status are `enum class` or `sealed interface`.
- `val` over `var`. No `!!`, no needless `lateinit`.
- Game state is created only through its factory and transition functions (private constructor). No mutable collections in game logic, not even as temporary copies.
- Decoding saved state rejects every board a real game cannot reach, and has a unit test for each kind of bad input.

## State & lifecycle rules
- Board, current turn and game status survive rotation via `rememberSaveable`.
- `rememberSaveable` holds only saveable/primitive types, never an unparcelable custom class.
- Never keep an Activity, Context or View in an `object`.

## UI rules
- Colours, type and shapes from `MaterialTheme` only; no hex colours or `sp` in UI files.
- Every string in `res/values/strings.xml`, with Hebrew in `res/values-iw/strings.xml`.
- Start/End, never Left/Right. No fixed `Modifier.height(...)` on anything holding text.
- Touch targets >= 48.dp; `clickable` before `padding` in modifier chains.
- Padding and gaps from `MaterialTheme.spacing` (`ui/theme/Spacing.kt`); content max width is `ContentMaxWidth`. No other dp literals in UI files except the 48.dp touch-target minimum.
- Every component has `@ThemePreviews` (`ui/preview/ThemePreviews.kt`): light, dark, Hebrew, 200% font, small phone, tablet and landscape phone.
- The screen fits a landscape phone without scrolling at 100% font: size the board by the visible height as well as `ContentMaxWidth`. Larger fonts may scroll.
- A Hebrew string with a placeholder starts with Hebrew text, or its `Text` sets an explicit RTL text direction.
- An auto-sized text style (`autoSize = ...`) clears any fixed `lineHeight` with `TextUnit.Unspecified`.

## Never
- XML layouts, Fragments, AppCompat, ViewBinding, `findViewById`
- Material 2 (`androidx.compose.material.*`)
- Anything not in SPEC.md: features, libraries, permissions

## Done means
- `./gradlew test` and `./gradlew assembleDebug` pass after every edit.
- You list every file you changed.

## When unsure
Ask. Do not guess.
