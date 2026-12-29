package com.aschalew.codebreaker.ui

import androidx.lifecycle.ViewModel
import com.aschalew.codebreaker.domain.GameSession
import com.aschalew.codebreaker.domain.PegColour
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

/** Screen state: the immutable game session plus a view-only toggle. */
data class GameUiState(
    val session: GameSession,
    val showSymbols: Boolean = false,
)

class GameViewModel(private val random: Random = Random.Default) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState(GameSession.start(random)))
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    fun pick(colour: PegColour) = edit { it.pick(colour) }
    fun removeSlot(index: Int) = edit { it.removeSlot(index) }
    fun undo() = edit { it.undo() }
    fun clear() = edit { it.clear() }
    fun submit() = edit { it.submit() }
    fun newGame() = edit { it.newGame(random) }

    fun toggleSymbols() = _state.update { it.copy(showSymbols = !it.showSymbols) }

    private inline fun edit(crossinline transform: (GameSession) -> GameSession) =
        _state.update { it.copy(session = transform(it.session)) }
}
