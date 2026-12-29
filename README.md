# Code Breaker Mobile

Android port (Kotlin, Jetpack Compose, Material 3) of the Java/Swing **Code Breaker** board game.

The computer hides a code of **4 pegs** chosen from **6 colours** (colours may repeat). You have **10 guesses**.
After each guess you get pins: **black** = right colour and position, **white** = right colour, wrong position.
Four black pins wins. A won/lost score is kept for the app session.

## Features carried over from the Java version
- Identical rules and scoring (two-pass algorithm, correct with repeated colours), exactly 10 guesses.
- Tap a palette colour to fill the next slot; tap a filled slot to remove it; Undo, Clear, Submit, New game.
- Optional colour-blind symbols (numbers 1-6 on pegs, the "Symbols" chip).
- Same dark palette and secret "CODE" row revealed at game end.

Desktop keyboard shortcuts are not ported (touch UI). TalkBack descriptions, 48dp touch targets and no colour-only meaning were added.

## Sound and layout
- Sound effects (peg place/remove, submit, one tick per pin, win, lose, new game) are synthesised in code (`audio/`), so there are no audio asset files. The **Sound** chip mutes them; the choice is remembered.
- The board scales to the screen: portrait shrinks the rows to fit (scrolling only on very small screens), landscape shows the board beside the controls, wide screens cap the content width.

## Project layout
```
app/src/main/java/com/aschalew/codebreaker
├── MainActivity.kt
├── domain/    pure Kotlin, no Android imports: PegColour, Code, Feedback, FeedbackEvaluator,
│              Game, GuessDraft, GameSession (immutable; every operation returns a new value)
└── ui/        GameViewModel (StateFlow), GameScreen, Pegs, theme/
app/src/test   JUnit4 tests for the whole domain layer (34 tests)
docs/          porting notes and ADR
```

## Build, test, run
Requires JDK 17 and the Android SDK (platform 35). Put `sdk.dir=...` in `local.properties`.
```bash
./gradlew test            # unit tests
./gradlew assembleDebug   # app/build/outputs/apk/debug/app-debug.apk
./gradlew lint
```

See [docs/PORTING_NOTES.md](docs/PORTING_NOTES.md) for how the Java classes map to Kotlin and what was verified.
