package com.aschalew.codebreaker.ui

import androidx.lifecycle.ViewModel
import com.aschalew.codebreaker.audio.SettingsStore
import com.aschalew.codebreaker.audio.SoundEvent
import com.aschalew.codebreaker.domain.GameSession
import com.aschalew.codebreaker.domain.GameStatus
import com.aschalew.codebreaker.domain.PegColour
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

/** Screen state: the immutable game session plus view-only toggles. */
data class GameUiState(
    val session: GameSession,
    val showSymbols: Boolean = false,
    val muted: Boolean = false,
)

class GameViewModel(
    private val random: Random = Random.Default,
    private val settings: SettingsStore? = null,
) : ViewModel() {

    private val _state = MutableStateFlow(
        GameUiState(GameSession.start(random), muted = settings?.muted ?: false),
    )
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val sounds = Channel<SoundEvent>(Channel.UNLIMITED)

    /** Sound effects to play; nothing is emitted while muted. */
    val soundEvents: Flow<SoundEvent> = sounds.receiveAsFlow()

    fun pick(colour: PegColour) = edit({ it.pick(colour) }) { old, new ->
        if (new.draft != old.draft) listOf(SoundEvent.PEG_PLACE) else emptyList()
    }

    fun removeSlot(index: Int) = edit({ it.removeSlot(index) }, ::removalSound)
    fun undo() = edit({ it.undo() }, ::removalSound)
    fun clear() = edit({ it.clear() }, ::removalSound)

    fun submit() = edit({ it.submit() }) { old, new ->
        val turn = new.game.turns.lastOrNull()
        if (new.game.turns.size == old.game.turns.size || turn == null) {
            emptyList()
        } else {
            buildList {
                add(SoundEvent.SUBMIT)
                repeat(turn.feedback.exact) { add(SoundEvent.PIN_EXACT) }
                repeat(turn.feedback.misplaced) { add(SoundEvent.PIN_MISPLACED) }
                if (turn.feedback.exact + turn.feedback.misplaced == 0) add(SoundEvent.PIN_NONE)
                when (new.game.status) {
                    GameStatus.WON -> add(SoundEvent.WIN)
                    GameStatus.LOST -> add(SoundEvent.LOSE)
                    GameStatus.IN_PROGRESS -> Unit
                }
            }
        }
    }

    fun newGame() = edit({ it.newGame(random) }) { _, _ -> listOf(SoundEvent.NEW_GAME) }

    fun toggleSymbols() = _state.update { it.copy(showSymbols = !it.showSymbols) }

    fun toggleMute() {
        val muted = !_state.value.muted
        settings?.muted = muted
        _state.update { it.copy(muted = muted) }
    }

    private fun removalSound(old: GameSession, new: GameSession) =
        if (new.draft != old.draft) listOf(SoundEvent.PEG_REMOVE) else emptyList()

    private fun edit(
        transform: (GameSession) -> GameSession,
        soundsFor: (GameSession, GameSession) -> List<SoundEvent>,
    ) {
        val old = _state.value.session
        val new = transform(old)
        _state.update { it.copy(session = new) }
        if (!_state.value.muted) soundsFor(old, new).forEach { sounds.trySend(it) }
    }

    override fun onCleared() {
        sounds.close()
    }
}
