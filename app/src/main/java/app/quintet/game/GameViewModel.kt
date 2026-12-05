package app.quintet.game

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val FLIP_MS = 320
const val FLIP_STAGGER_MS = 240
const val REVEAL_MS = FLIP_STAGGER_MS * (WORD_LENGTH - 1) + FLIP_MS

data class Message(val text: String, val id: Int, val long: Boolean = false)

private val PRAISE = listOf("Unreal!", "Brilliant!", "Superb!", "Great!", "Nice one!", "Phew!")

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val words = WordRepository(app)
    private val store = GameStore(app)

    var game by mutableStateOf(restoreOrStart())
        private set
    var current by mutableStateOf("")
        private set

    /** Number of guesses whose colours have finished revealing (drives keyboard colours). */
    var revealedRows by mutableIntStateOf(game.guesses.size)
        private set

    /** Row currently playing its flip animation, or -1. */
    var animatedRow by mutableIntStateOf(-1)
        private set

    var stats by mutableStateOf(store.loadStats())
        private set
    var shakeCount by mutableIntStateOf(0)
        private set
    var message by mutableStateOf<Message?>(null)
        private set

    var showStats by mutableStateOf(false)
    var showSettings by mutableStateOf(false)
    var confirmNewGame by mutableStateOf(false)

    /** Setting: mark letters that occur more than once in the answer with their count. */
    var showLetterCounts by mutableStateOf(store.showLetterCounts)
        private set

    fun updateShowLetterCounts(enabled: Boolean) {
        showLetterCounts = enabled
        store.showLetterCounts = enabled
    }

    private var messageId = 0

    private val revealing get() = revealedRows < game.guesses.size

    val keyStates: Map<Char, LetterState>
        get() = keyboardStates(game.guesses.take(revealedRows), game.answer)

    fun type(letter: Char) {
        if (game.status != Status.PLAYING || revealing) return
        if (current.length < WORD_LENGTH) current += letter.lowercaseChar()
    }

    fun delete() {
        if (game.status != Status.PLAYING || revealing) return
        current = current.dropLast(1)
    }

    fun submit() {
        if (game.status != Status.PLAYING || revealing) return
        if (current.length < WORD_LENGTH) return reject("Not enough letters")
        if (!words.isValidGuess(current)) return reject("Not in word list")

        game = game.copy(guesses = game.guesses + current)
        current = ""
        animatedRow = game.guesses.lastIndex
        store.saveGame(game)

        when (game.status) {
            Status.WON -> updateStats(stats.withWin(game.guesses.size))
            Status.LOST -> updateStats(stats.withLoss())
            Status.PLAYING -> Unit
        }

        val finished = game
        viewModelScope.launch {
            delay(REVEAL_MS.toLong())
            revealedRows = finished.guesses.size
            when (finished.status) {
                Status.WON -> show(PRAISE[finished.guesses.size - 1])
                Status.LOST -> show(finished.answer.uppercase(), long = true)
                Status.PLAYING -> Unit
            }
        }
    }

    /** Starts a new round, asking first if that would abandon a game in progress. */
    fun requestNewGame() {
        if (revealing) return
        if (game.status == Status.PLAYING && game.guesses.isNotEmpty()) confirmNewGame = true
        else startNewGame()
    }

    fun startNewGame() {
        if (game.status == Status.PLAYING && game.guesses.isNotEmpty()) updateStats(stats.withLoss())
        game = pickNewGame()
        current = ""
        revealedRows = 0
        animatedRow = -1
        showStats = false
        confirmNewGame = false
        message = null
    }

    fun clearMessage(id: Int) {
        if (message?.id == id) message = null
    }

    private fun reject(text: String) {
        shakeCount++
        show(text)
    }

    private fun show(text: String, long: Boolean = false) {
        message = Message(text, ++messageId, long)
    }

    private fun updateStats(newStats: Stats) {
        stats = newStats
        store.saveStats(newStats)
    }

    private fun restoreOrStart(): Game =
        store.loadGame()?.takeIf { saved ->
            words.isAnswer(saved.answer) && saved.guesses.size <= MAX_GUESSES &&
                saved.guesses.all { it.length == WORD_LENGTH }
        } ?: pickNewGame()

    /** Picks an answer that has not come up since the whole list was last cycled through. */
    private fun pickNewGame(): Game {
        val used = store.usedAnswers()
        val fresh = words.answers.filterNot { it in used }
        val answer = if (fresh.isNotEmpty()) fresh.random() else words.answers.random()
        store.saveUsedAnswers(if (fresh.isNotEmpty()) used + answer else setOf(answer))
        return Game(answer).also(store::saveGame)
    }
}
