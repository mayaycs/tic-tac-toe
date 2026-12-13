# Tic Tac Toe

A two-player Tic Tac Toe game for Android, built with Kotlin, Jetpack Compose and Material 3.
Two players share one phone: **X** always moves first, **O** second.

## Authors

- Amit Caspi
- Maya Yosef

## Screen recording

▶️ **Recording (1–3 min):** [Watch the screen recording](https://drive.google.com/file/d/1GCrBXcTWDKr12nXj9uw80lQ48lSf3SGj/view?usp=drive_link)

## Features

- **Two players, one device:** players take turns tapping empty cells. The screen always shows whose turn it is.
- **Game result:** the game ends on its own with "X wins", "O wins" or "Draw", and a **Play again** button starts a new game with X first.
- **Rotation survival:** rotating the phone mid-game keeps the board, the turn and the result. The state is saved with `rememberSaveable` as a 9-character string, and a saved board that no real game could reach is rejected.
- **Hebrew and RTL:** every piece of text is translated to Hebrew, and the layout mirrors right to left. English works fully too.
- **Dark theme:** all colours come from the Material 3 theme, so text and marks are readable in light and dark.
- **200% font support:** the screen scrolls and the X/O marks resize to fit their cell, so nothing is cut off at large font sizes.
- **Accessibility:** every cell and button is at least 48 dp. TalkBack reads each cell's row, column and contents, and announces turn changes and the result.

## Requirements

- Android Studio (its bundled JDK is enough to start the build; the Gradle wrapper downloads Gradle and the JDK 25 it runs on by itself)
- An emulator or device running Android 7.0 (API 24) or newer

## Build and run

From the project root (on Windows, use `gradlew.bat` instead of `./gradlew`):

```bash
./gradlew assembleDebug   # build the debug APK
./gradlew test            # run the unit tests
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

To run the app, open the project in Android Studio and press **Run ▶** with an emulator or device selected. Or install it from the command line with a device connected:

```bash
./gradlew installDebug
```

## Project structure

```
app/src/main/java/com/example/tictactoe/
├── MainActivity.kt        # the single Activity; shows GameScreen
├── game/                  # pure Kotlin game logic, no Android imports
│   ├── GameState.kt       # immutable state: play(), encode(), decode()
│   ├── GameStatus.kt      # InProgress / Won / Draw
│   └── Player.kt          # X / O
└── ui/
    ├── GameScreen.kt      # stateless Compose components + previews
    ├── preview/
    │   └── ThemePreviews.kt  # @ThemePreviews: light, dark, Hebrew, 200% font, small phone, tablet, landscape
    └── theme/             # Material 3 colours, type and theme
        └── Spacing.kt     # spacing scale (MaterialTheme.spacing) and ContentMaxWidth
app/src/main/res/values/strings.xml      # English strings
app/src/main/res/values-iw/strings.xml   # Hebrew strings
app/src/test/.../game/GameStateTest.kt   # unit tests for the game logic
```

## Project documents

- [`SPEC.md`](SPEC.md): what the app does and how it is checked
- [`CLAUDE.md`](CLAUDE.md): the rules given to the coding agent
- [`REVIEW_LOG.md`](REVIEW_LOG.md): mistakes the agent made, how we found them and how we fixed them
