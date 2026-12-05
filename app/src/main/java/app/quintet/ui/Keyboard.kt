package app.quintet.ui

import android.view.SoundEffectConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.quintet.game.LetterState
import app.quintet.ui.theme.LocalGameColors

private val ROWS = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")

/** Total keyboard height: 3 rows of 56dp, 2 gaps of 8dp, 8dp padding above and below. */
val KEYBOARD_HEIGHT = 200.dp

@Composable
fun Keyboard(
    states: Map<Char, LetterState>,
    onLetter: (Char) -> Unit,
    onEnter: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ROWS.forEachIndexed { index, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (index == 1) Spacer(Modifier.weight(0.4f))
                if (index == 2) {
                    Key(weight = 1.5f, state = null, onClick = onEnter) {
                        Text("ENTER", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                for (c in row) {
                    Key(weight = 1f, state = states[c], onClick = { onLetter(c) }) {
                        Text(c.uppercase(), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (index == 2) {
                    Key(weight = 1.5f, state = null, onClick = onDelete) {
                        Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = "Delete")
                    }
                }
                if (index == 1) Spacer(Modifier.weight(0.4f))
            }
        }
    }
}

@Composable
private fun RowScope.Key(
    weight: Float,
    state: LetterState?,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val gameColors = LocalGameColors.current
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (state == null) scheme.surfaceContainerHighest else gameColors.forState(state),
        label = "keyColor",
    )
    val content: Color = if (state == null) scheme.onSurface else gameColors.onFeedback

    Surface(
        onClick = {
            // Both follow the phone's settings: the click only sounds if "Touch sounds" is on,
            // the vibration only happens if "Touch feedback" is on. Neither takes audio focus.
            view.playSoundEffect(SoundEffectConstants.CLICK)
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = Modifier
            .weight(weight)
            .height(56.dp),
        shape = RoundedCornerShape(8.dp),
        color = container,
        contentColor = content,
    ) {
        Box(contentAlignment = Alignment.Center) { label() }
    }
}
