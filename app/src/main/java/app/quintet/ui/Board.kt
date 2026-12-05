package app.quintet.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.quintet.game.FLIP_MS
import app.quintet.game.FLIP_STAGGER_MS
import app.quintet.game.Game
import app.quintet.game.LetterState
import app.quintet.game.MAX_GUESSES
import app.quintet.game.Status
import app.quintet.game.WORD_LENGTH
import app.quintet.game.score
import app.quintet.ui.theme.LocalGameColors
import kotlinx.coroutines.delay

@Composable
fun Board(
    game: Game,
    current: String,
    animatedRow: Int,
    revealedRows: Int,
    shakeCount: Int,
    showLetterCounts: Boolean,
    modifier: Modifier = Modifier,
) {
    val shake = remember { Animatable(0f) }
    LaunchedEffect(shakeCount) {
        if (shakeCount == 0) return@LaunchedEffect
        shake.snapTo(0f)
        shake.animateTo(0f, keyframes {
            durationMillis = 420
            -14f at 50
            14f at 110
            -10f at 170
            10f at 230
            -5f at 300
            5f at 360
        })
    }

    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val gap = 6.dp
        val tileSize = minOf(
            (maxWidth - gap * (WORD_LENGTH - 1)) / WORD_LENGTH,
            (maxHeight - gap * (MAX_GUESSES - 1)) / MAX_GUESSES,
            72.dp,
        )
        val won = game.status == Status.WON && revealedRows == game.guesses.size

        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            for (row in 0 until MAX_GUESSES) {
                val guess = game.guesses.getOrNull(row)
                val isCurrent = row == game.guesses.size
                val letters = guess ?: if (isCurrent) current else ""
                val states = guess?.let { score(it, game.answer) }
                val rowModifier = if (isCurrent) {
                    Modifier.offset { IntOffset(shake.value.dp.roundToPx(), 0) }
                } else Modifier

                Row(rowModifier, horizontalArrangement = Arrangement.spacedBy(gap)) {
                    for (col in 0 until WORD_LENGTH) {
                        val letter = letters.getOrNull(col)
                        val state = states?.get(col)
                        val count = if (showLetterCounts && letter != null && state != null &&
                            state != LetterState.ABSENT
                        ) game.answer.count { it == letter } else 0
                        Tile(
                            letter = letter,
                            state = state,
                            count = count,
                            size = tileSize,
                            animate = row == animatedRow,
                            flipDelay = col * FLIP_STAGGER_MS,
                            bounce = won && row == game.guesses.lastIndex && row == animatedRow,
                            bounceDelay = col * 90,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Tile(
    letter: Char?,
    state: LetterState?,
    count: Int,
    size: Dp,
    animate: Boolean,
    flipDelay: Int,
    bounce: Boolean,
    bounceDelay: Int,
) {
    val colors = LocalGameColors.current
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(percent = 16)

    // Flip from front (0°) to back (180°) when the row is scored.
    val rotation = remember(state, animate) {
        Animatable(if (state != null && !animate) 180f else 0f)
    }
    LaunchedEffect(state, animate) {
        if (state != null && animate) {
            delay(flipDelay.toLong())
            rotation.animateTo(180f, tween(FLIP_MS, easing = LinearEasing))
        }
    }

    // Small pop when a letter is typed.
    val pop = remember { Animatable(1f) }
    LaunchedEffect(letter) {
        if (letter != null && state == null) {
            pop.snapTo(1.12f)
            pop.animateTo(1f, tween(120))
        }
    }

    // Celebration hop on the winning row.
    val hop = remember { Animatable(0f) }
    LaunchedEffect(bounce) {
        if (bounce) {
            delay(bounceDelay.toLong())
            hop.animateTo(-0.35f, tween(140))
            hop.animateTo(0f, spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium))
        }
    }

    val flipped = rotation.value >= 90f
    val background: Color
    val border: Color
    val textColor: Color
    when {
        flipped && state != null -> {
            background = colors.forState(state); border = Color.Transparent; textColor = colors.onFeedback
        }
        letter != null -> {
            background = Color.Transparent; border = scheme.onSurfaceVariant; textColor = scheme.onSurface
        }
        else -> {
            background = Color.Transparent; border = scheme.outlineVariant; textColor = scheme.onSurface
        }
    }
    val localDensity = LocalDensity.current
    val fontSize = with(localDensity) { (size * 0.5f).toSp() }
    val badgeFontSize = with(localDensity) { (size * 0.2f).toSp() }

    Box(
        Modifier
            .size(size)
            .graphicsLayer {
                rotationX = if (flipped) rotation.value - 180f else rotation.value
                cameraDistance = 12f * density
                scaleX = pop.value
                scaleY = pop.value
                translationY = hop.value * size.toPx()
            }
            .background(background, shape)
            .border(2.dp, border, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (letter != null) {
            Text(
                text = letter.uppercase(),
                color = textColor,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        if (flipped && count > 1) {
            Text(
                text = "$count",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = size * 0.05f, end = size * 0.1f),
                color = textColor.copy(alpha = 0.9f),
                fontSize = badgeFontSize,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
