package app.quintet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quintet.game.Game
import app.quintet.game.MAX_GUESSES
import app.quintet.game.Stats
import app.quintet.game.Status
import app.quintet.ui.theme.LocalGameColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsSheet(stats: Stats, game: Game, onNewGame: () -> Unit, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val gameColors = LocalGameColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (game.status) {
                Status.WON -> Text(
                    "Solved in ${game.guesses.size}/$MAX_GUESSES",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Status.LOST -> {
                    Text("The word was", style = MaterialTheme.typography.titleMedium)
                    Text(
                        game.answer.uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 6.sp,
                        color = gameColors.correct,
                    )
                }
                Status.PLAYING -> Text(
                    "Statistics",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatItem(stats.played, "Played")
                StatItem(stats.winPercent, "Win %")
                StatItem(stats.currentStreak, "Streak")
                StatItem(stats.maxStreak, "Best\nstreak")
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "Guess distribution",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.align(Alignment.Start),
            )
            Spacer(Modifier.height(8.dp))
            val max = (stats.distribution.maxOrNull() ?: 0).coerceAtLeast(1)
            stats.distribution.forEachIndexed { i, count ->
                val highlight = game.status == Status.WON && game.guesses.size == i + 1
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("${i + 1}", Modifier.width(20.dp), fontWeight = FontWeight.Bold)
                    Box(Modifier.weight(1f)) {
                        Box(
                            Modifier
                                .fillMaxWidth((count / max.toFloat()).coerceAtLeast(0.08f))
                                .height(26.dp)
                                .background(
                                    if (highlight) gameColors.correct else scheme.surfaceContainerHighest,
                                    RoundedCornerShape(6.dp),
                                )
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            Text(
                                "$count",
                                fontWeight = FontWeight.Bold,
                                color = if (highlight) gameColors.onFeedback else scheme.onSurface,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onNewGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null, Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (game.status == Status.PLAYING) "New game" else "Play again")
            }
        }
    }
}

@Composable
private fun StatItem(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$value", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
