# Porting notes: Java Swing -> Android Compose

## Class mapping
| Java (`model`/`ui`) | Kotlin |
| --- | --- |
| `PegColour`, `Code`, `Feedback`, `Turn`, `GameStatus` | `domain/PegColour.kt`, `Code.kt`, `Feedback.kt`, `Game.kt` |
| `FeedbackEvaluator` | `domain/FeedbackEvaluator.kt` (same algorithm) |
| `Game` (mutable) | `domain/Game.kt` immutable data class, `submit()` returns a new `Game` |
| `GuessDraft` (mutable array) | `domain/GuessDraft.kt` immutable |
| `GameSession` + listener list | `domain/GameSession.kt` immutable snapshot; `GameViewModel` exposes it as `StateFlow` |
| `GameFrame`, `BoardPanel`, `PegPainter`, `StyledButton`, `Theme` | `ui/GameScreen.kt`, `ui/Pegs.kt`, `ui/theme/Theme.kt` (Material 3 buttons/chip) |

## Decisions (ADR-style)
- **Context:** tiny single-screen game with no network, storage or injectable services.
- **Decision:** single `app` module, packages `domain` / `ui`; no Hilt, Room, Retrofit or Navigation. The ViewModel takes a `Random` constructor parameter so it can be seeded in tests.
- **Immutable state** replaces listener callbacks, which suits Compose and makes the domain trivially testable.
- **Alternatives:** multi-module + Hilt (rejected: no benefit at this size).
- **Consequences:** the game (including the secret) lives in the ViewModel, so it survives rotation but not process death; the score resets with the process. Persisting via SavedStateHandle/DataStore is a possible follow-up.
- Fixed Java bug carried forward: exactly 10 guesses (original Java v1 allowed 11).

## Verification evidence
See the PR/commit description for the commands actually run. NOT VERIFIED: on-device/emulator rendering, TalkBack behaviour, detekt/ktlint (not configured), Compose UI tests.
