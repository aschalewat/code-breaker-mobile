package com.aschalew.codebreaker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import com.aschalew.codebreaker.R
import com.aschalew.codebreaker.audio.SoundEvent
import com.aschalew.codebreaker.audio.SoundPlayer
import com.aschalew.codebreaker.domain.Code
import com.aschalew.codebreaker.domain.Game
import com.aschalew.codebreaker.domain.GameStatus
import com.aschalew.codebreaker.domain.PegColour
import com.aschalew.codebreaker.domain.Turn
import com.aschalew.codebreaker.ui.theme.CbColors

/** Board dimensions, derived from the space available so the whole board fits on screen. */
private data class Dims(val row: Dp, val peg: Dp, val gap: Dp, val pin: Dp, val label: Dp) {
    companion object {
        fun forRow(row: Dp) = Dims(
            row = row,
            peg = (row * 0.75f).coerceAtLeast(22.dp),
            gap = row * 0.22f,
            pin = (row * 0.3f).coerceIn(9.dp, 14.dp),
            label = if (row < 40.dp) 28.dp else 40.dp,
        )
    }
}

private val LocalDims = staticCompositionLocalOf { Dims.forRow(48.dp) }

private val PegSize: Dp @Composable get() = LocalDims.current.peg
private val RowHeight: Dp @Composable get() = LocalDims.current.row
private val PegGap: Dp @Composable get() = LocalDims.current.gap
private val LabelWidth: Dp @Composable get() = LocalDims.current.label

private val MaxContentWidth = 520.dp
private const val ROWS = Game.MAX_ATTEMPTS + 1 // guesses + secret row

@Composable
private fun PegColour.localisedLabel(): String = stringResource(
    when (this) {
        PegColour.GREEN -> R.string.colour_green
        PegColour.YELLOW -> R.string.colour_yellow
        PegColour.RED -> R.string.colour_red
        PegColour.GRAY -> R.string.colour_gray
        PegColour.ORANGE -> R.string.colour_orange
        PegColour.BLUE -> R.string.colour_blue
    },
)

@Composable
fun GameScreen(viewModel: GameViewModel, soundPlayer: SoundPlayer) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, soundPlayer) {
        viewModel.soundEvents.collect { event ->
            soundPlayer.play(event)
            // Space out the submit chime and pin ticks so they are heard one by one.
            when (event) {
                SoundEvent.SUBMIT, SoundEvent.PIN_EXACT, SoundEvent.PIN_MISPLACED, SoundEvent.PIN_NONE -> delay(110)
                else -> Unit
            }
        }
    }
    GameContent(
        state = state,
        onPick = viewModel::pick,
        onRemoveSlot = viewModel::removeSlot,
        onUndo = viewModel::undo,
        onClear = viewModel::clear,
        onSubmit = viewModel::submit,
        onNewGame = viewModel::newGame,
        onToggleSymbols = viewModel::toggleSymbols,
        onToggleMute = viewModel::toggleMute,
    )
}

@Composable
fun GameContent(
    state: GameUiState,
    onPick: (PegColour) -> Unit,
    onRemoveSlot: (Int) -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    onNewGame: () -> Unit,
    onToggleSymbols: () -> Unit,
    onToggleMute: () -> Unit,
) {
    val session = state.session
    val game = session.game
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CbColors.BgTop, CbColors.BgBottom)))
            .safeDrawingPadding(),
    ) {
        val landscape = maxWidth > maxHeight
        val header: @Composable () -> Unit = { Header(session.wins, session.losses) }
        val board: @Composable () -> Unit = { Board(state, onRemoveSlot) }
        val status: @Composable () -> Unit = { StatusLine(game) }
        val palette: @Composable () -> Unit = {
            Palette(enabled = !game.isOver, showSymbols = state.showSymbols, onPick = onPick)
        }
        val controls: @Composable () -> Unit = {
            Controls(
                canSubmit = session.canSubmit,
                canEdit = !game.isOver && !session.draft.isEmpty,
                gameOver = game.isOver,
                showSymbols = state.showSymbols,
                onUndo = onUndo,
                onClear = onClear,
                onSubmit = onSubmit,
                onNewGame = onNewGame,
                onToggleSymbols = onToggleSymbols,
                muted = state.muted,
                onToggleMute = onToggleMute,
            )
        }
        if (landscape) {
            // Board on the left sized to the screen height; controls in a scrollable pane on the right.
            val dims = Dims.forRow(((maxHeight - 32.dp) / ROWS).coerceIn(24.dp, 48.dp))
            Row(
                Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                CompositionLocalProvider(LocalDims provides dims) {
                    Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())) { board() }
                }
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    header()
                    status()
                    palette()
                    controls()
                }
            }
        } else {
            // Rows shrink (down to a floor) so header + board + palette + controls fit; scroll is the last resort.
            val overhead = 300.dp
            val dims = Dims.forRow(((maxHeight - overhead) / ROWS).coerceIn(30.dp, 48.dp))
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    Modifier.widthIn(max = MaxContentWidth),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    header()
                    CompositionLocalProvider(LocalDims provides dims) { board() }
                    status()
                    palette()
                    controls()
                }
            }
        }
    }
}

@Composable
private fun Header(wins: Int, losses: Int) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.app_name),
            modifier = Modifier.weight(1f).semantics { heading() },
            color = CbColors.Text,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(stringResource(R.string.score, wins, losses), color = CbColors.TextMuted, fontSize = 14.sp)
    }
}

@Composable
private fun Board(state: GameUiState, onRemoveSlot: (Int) -> Unit) {
    val game = state.session.game
    val draft = state.session.draft
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CbColors.Tray)
            .border(1.dp, CbColors.TrayEdge, RoundedCornerShape(20.dp))
            .padding(vertical = 8.dp, horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        SecretRow(game.secret, state.showSymbols)
        for (i in 0 until game.maxAttempts) {
            val turn = game.turns.getOrNull(i)
            val isCurrent = !game.isOver && i == game.attemptsUsed
            when {
                turn != null -> PlayedRow(i + 1, turn, state.showSymbols)
                isCurrent -> CurrentRow(i + 1, state, draft.slots, onRemoveSlot)
                else -> FutureRow(i + 1)
            }
        }
    }
}

@Composable
private fun SecretRow(secret: Code?, showSymbols: Boolean) {
    val description = if (secret == null) {
        stringResource(R.string.hidden_peg)
    } else {
        secret.pegs.map { it.localisedLabel() }.joinToString()
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = RowHeight)
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.secret_code),
            color = CbColors.TextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(LabelWidth).padding(start = 4.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(PegGap)) {
            for (i in 0 until Code.LENGTH) {
                val colour = secret?.get(i)
                if (colour != null) Peg(colour, PegSize, showSymbols) else Hole(PegSize)
            }
        }
    }
}

@Composable
private fun PlayedRow(number: Int, turn: Turn, showSymbols: Boolean) {
    val names = turn.guess.pegs.map { it.localisedLabel() }.joinToString()
    val description = stringResource(R.string.row_description, number, names, turn.feedback.exact, turn.feedback.misplaced)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = RowHeight)
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowNumber(number)
        Row(horizontalArrangement = Arrangement.spacedBy(PegGap)) {
            turn.guess.pegs.forEach { Peg(it, PegSize, showSymbols) }
        }
        Spacer(Modifier.weight(1f))
        Pins(turn)
    }
}

@Composable
private fun CurrentRow(number: Int, state: GameUiState, slots: List<PegColour?>, onRemove: (Int) -> Unit) {
    val description = stringResource(R.string.row_current, number)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = RowHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(CbColors.TrayDim)
            .semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowNumber(number)
        Row(horizontalArrangement = Arrangement.spacedBy(PegGap)) {
            slots.forEachIndexed { index, colour ->
                SlotButton(index, colour, state.showSymbols, onRemove)
            }
        }
    }
}

@Composable
private fun SlotButton(index: Int, colour: PegColour?, showSymbols: Boolean, onRemove: (Int) -> Unit) {
    val label = if (colour == null) {
        stringResource(R.string.empty_slot, index + 1)
    } else {
        stringResource(R.string.slot_filled, index + 1, colour.localisedLabel())
    }
    Box(
        Modifier
            .size(RowHeight)
            .semantics { contentDescription = label }
            .then(if (colour != null) Modifier.clickable(role = Role.Button) { onRemove(index) } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (colour != null) Peg(colour, PegSize, showSymbols) else Hole(PegSize, highlighted = true)
    }
}

@Composable
private fun FutureRow(number: Int) {
    val description = stringResource(R.string.row_future, number)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = RowHeight)
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowNumber(number)
        Row(horizontalArrangement = Arrangement.spacedBy(PegGap)) { repeat(Code.LENGTH) { Hole(PegSize) } }
    }
}

@Composable
private fun RowNumber(number: Int) {
    Text(
        number.toString(),
        color = CbColors.TextMuted,
        fontSize = 12.sp,
        modifier = Modifier.width(LabelWidth).padding(start = 4.dp),
    )
}

@Composable
private fun Pins(turn: Turn) {
    val pins = List(turn.feedback.exact) { true } + List(turn.feedback.misplaced) { false }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (rowPins in pins.chunked(2)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { rowPins.forEach { Pin(it, LocalDims.current.pin) } }
        }
    }
}

@Composable
private fun StatusLine(game: Game) {
    val (text, colour) = when (game.status) {
        GameStatus.WON -> stringResource(R.string.status_won) to CbColors.Win
        GameStatus.LOST -> stringResource(R.string.status_lost) to CbColors.Lose
        GameStatus.IN_PROGRESS -> stringResource(R.string.attempts_left, game.attemptsRemaining) to CbColors.TextMuted
    }
    Text(text, color = colour, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
}

@Composable
private fun Palette(enabled: Boolean, showSymbols: Boolean, onPick: (PegColour) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        PegColour.entries.forEach { colour ->
            val label = stringResource(R.string.pick_colour, colour.localisedLabel())
            Box(
                Modifier
                    .sizeIn(minWidth = 40.dp, minHeight = 48.dp, maxWidth = 56.dp)
                    .weight(1f)
                    .semantics { contentDescription = label }
                    .then(if (enabled) Modifier.clickable(role = Role.Button) { onPick(colour) } else Modifier),
                contentAlignment = Alignment.Center,
            ) {
                Peg(colour, 40.dp, showSymbols)
            }
        }
    }
}

@Composable
private fun Controls(
    canSubmit: Boolean,
    canEdit: Boolean,
    gameOver: Boolean,
    showSymbols: Boolean,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    onNewGame: () -> Unit,
    onToggleSymbols: () -> Unit,
    muted: Boolean,
    onToggleMute: () -> Unit,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onUndo, enabled = canEdit, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.undo))
            }
            OutlinedButton(onClick = onClear, enabled = canEdit, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.clear))
            }
            Button(onClick = onSubmit, enabled = canSubmit, modifier = Modifier.weight(1.4f)) {
                Text(stringResource(R.string.submit))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (gameOver) {
                Button(
                    onClick = onNewGame,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CbColors.Win, contentColor = Color.Black),
                ) { Text(stringResource(R.string.new_game)) }
            } else {
                FilledTonalButton(onClick = onNewGame, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.new_game))
                }
            }
            FilterChip(
                selected = showSymbols,
                onClick = onToggleSymbols,
                label = { Text(stringResource(R.string.symbols)) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            )
            val soundState = stringResource(if (muted) R.string.sound_off else R.string.sound_on)
            FilterChip(
                selected = !muted,
                onClick = onToggleMute,
                label = { Text(stringResource(R.string.sound)) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .semantics { stateDescription = soundState },
            )
        }
    }
}
