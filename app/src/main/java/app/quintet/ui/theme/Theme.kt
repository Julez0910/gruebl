package app.quintet.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import app.quintet.game.LetterState

/** Feedback colours are fixed (not wallpaper-dependent) so they always stay distinguishable. */
@Immutable
data class GameColors(
    val correct: Color,
    val present: Color,
    val absent: Color,
    val onFeedback: Color,
) {
    fun forState(state: LetterState) = when (state) {
        LetterState.CORRECT -> correct
        LetterState.PRESENT -> present
        LetterState.ABSENT -> absent
    }
}

private val LightGameColors = GameColors(
    correct = Color(0xFF23867A),
    present = Color(0xFFE39B2F),
    absent = Color(0xFF7D8793),
    onFeedback = Color.White,
)

private val DarkGameColors = GameColors(
    correct = Color(0xFF23867A),
    present = Color(0xFFD9922A),
    absent = Color(0xFF3A424B),
    onFeedback = Color.White,
)

val LocalGameColors = staticCompositionLocalOf { LightGameColors }

@Composable
fun GrueblTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val context = LocalContext.current
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }
    CompositionLocalProvider(LocalGameColors provides if (darkTheme) DarkGameColors else LightGameColors) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
