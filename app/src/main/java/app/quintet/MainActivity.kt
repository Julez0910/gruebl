package app.quintet

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import app.quintet.game.GameViewModel
import app.quintet.ui.GameScreen
import app.quintet.ui.theme.GrueblTheme

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GrueblTheme {
                GameScreen(vm)
            }
        }
    }

    /** Hardware keyboard support (also handy in the emulator). */
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> vm.submit()
            KeyEvent.KEYCODE_DEL -> vm.delete()
            in KeyEvent.KEYCODE_A..KeyEvent.KEYCODE_Z -> vm.type('a' + (keyCode - KeyEvent.KEYCODE_A))
            else -> return super.onKeyDown(keyCode, event)
        }
        return true
    }
}
