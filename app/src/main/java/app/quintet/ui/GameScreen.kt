package app.quintet.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quintet.game.Game
import app.quintet.game.GameViewModel
import app.quintet.game.MAX_GUESSES
import app.quintet.game.Message
import app.quintet.game.Status
import app.quintet.ui.theme.LocalGameColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(vm: GameViewModel) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("GRÜBL", fontWeight = FontWeight.Black, letterSpacing = 6.sp)
                },
                navigationIcon = {
                    IconButton(onClick = vm::requestNewGame) {
                        Icon(Icons.Filled.Refresh, contentDescription = "New game")
                    }
                },
                actions = {
                    IconButton(onClick = { vm.showSettings = true }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = { vm.showStats = true }) {
                        Icon(Icons.Filled.Leaderboard, contentDescription = "Statistics")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                Board(
                    game = vm.game,
                    current = vm.current,
                    animatedRow = vm.animatedRow,
                    revealedRows = vm.revealedRows,
                    shakeCount = vm.shakeCount,
                    showLetterCounts = vm.showLetterCounts,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 12.dp),
                )
                MessagePill(
                    message = vm.message,
                    onTimeout = vm::clearMessage,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 4.dp),
                )
            }
            val roundOver = vm.game.status != Status.PLAYING && vm.revealedRows == vm.game.guesses.size
            AnimatedContent(
                targetState = roundOver,
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(150)) },
                label = "bottomPanel",
            ) { over ->
                if (over) {
                    EndPanel(
                        game = vm.game,
                        onPlayAgain = vm::requestNewGame,
                        onShowStats = { vm.showStats = true },
                    )
                } else {
                    Keyboard(
                        states = vm.keyStates,
                        onLetter = vm::type,
                        onEnter = vm::submit,
                        onDelete = vm::delete,
                    )
                }
            }
        }
    }

    if (vm.showStats) {
        StatsSheet(
            stats = vm.stats,
            game = vm.game,
            onNewGame = {
                vm.showStats = false
                vm.requestNewGame()
            },
            onDismiss = { vm.showStats = false },
        )
    }

    if (vm.showSettings) {
        SettingsSheet(
            showLetterCounts = vm.showLetterCounts,
            onShowLetterCountsChange = vm::updateShowLetterCounts,
            onDismiss = { vm.showSettings = false },
        )
    }

    if (vm.confirmNewGame) {
        AlertDialog(
            onDismissRequest = { vm.confirmNewGame = false },
            icon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
            title = { Text("Start a new game?") },
            text = { Text("The current round will count as a loss.") },
            confirmButton = {
                Button(onClick = vm::startNewGame) { Text("New game") }
            },
            dismissButton = {
                OutlinedButton(onClick = { vm.confirmNewGame = false }) { Text("Keep playing") }
            },
        )
    }
}

/** Replaces the keyboard once a round is over; same height so the board doesn't jump. */
@Composable
private fun EndPanel(game: Game, onPlayAgain: () -> Unit, onShowStats: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .height(KEYBOARD_HEIGHT)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (game.status == Status.WON) {
            Text(
                "Solved in ${game.guesses.size}/$MAX_GUESSES",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("The word was ", style = MaterialTheme.typography.titleMedium)
                Text(
                    game.answer.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    color = LocalGameColors.current.correct,
                )
            }
        }
        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text("Play again", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onShowStats,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Icon(Icons.Filled.Leaderboard, contentDescription = null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Statistics")
        }
    }
}

@Composable
private fun MessagePill(message: Message?, onTimeout: (Int) -> Unit, modifier: Modifier = Modifier) {
    // Keep the last message around so it stays visible during the exit animation.
    var shown by remember { mutableStateOf(message) }
    if (message != null) shown = message

    LaunchedEffect(message) {
        if (message != null) {
            delay(if (message.long) 4000 else 1500)
            onTimeout(message.id)
        }
    }

    AnimatedVisibility(
        visible = message != null,
        modifier = modifier,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut(),
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shadowElevation = 6.dp,
        ) {
            Text(
                shown?.text.orEmpty(),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                fontWeight = FontWeight.Bold,
                letterSpacing = if (shown?.long == true) 4.sp else 0.sp,
            )
        }
    }
}
