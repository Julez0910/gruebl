package app.quintet.game

import android.content.Context
import androidx.core.content.edit

/** Loads the bundled word lists from assets. */
class WordRepository(context: Context) {
    val answers: List<String> = read(context, "answers.txt")
    private val valid: Set<String> = read(context, "guesses.txt").toHashSet().apply { addAll(answers) }
    private val answerSet: Set<String> = answers.toHashSet()

    fun isValidGuess(word: String) = word in valid
    fun isAnswer(word: String) = word in answerSet

    private fun read(context: Context, name: String): List<String> =
        context.assets.open(name).bufferedReader().useLines { lines ->
            lines.map { it.trim().lowercase() }.filter { it.length == WORD_LENGTH }.toList()
        }
}

/** Persists the game in progress, statistics and recently used answers. */
class GameStore(context: Context) {
    private val prefs = context.getSharedPreferences("quintet", Context.MODE_PRIVATE)

    fun loadGame(): Game? {
        val answer = prefs.getString(KEY_ANSWER, null) ?: return null
        val guesses = prefs.getString(KEY_GUESSES, "").orEmpty().split(',').filter { it.isNotEmpty() }
        return Game(answer, guesses)
    }

    fun saveGame(game: Game) = prefs.edit {
        putString(KEY_ANSWER, game.answer)
        putString(KEY_GUESSES, game.guesses.joinToString(","))
    }

    fun loadStats(): Stats {
        val dist = prefs.getString(KEY_DIST, null)
            ?.split(',')?.mapNotNull { it.toIntOrNull() }
            ?.takeIf { it.size == MAX_GUESSES }
            ?: List(MAX_GUESSES) { 0 }
        return Stats(
            played = prefs.getInt(KEY_PLAYED, 0),
            wins = prefs.getInt(KEY_WINS, 0),
            currentStreak = prefs.getInt(KEY_STREAK, 0),
            maxStreak = prefs.getInt(KEY_MAX_STREAK, 0),
            distribution = dist,
        )
    }

    fun saveStats(stats: Stats) = prefs.edit {
        putInt(KEY_PLAYED, stats.played)
        putInt(KEY_WINS, stats.wins)
        putInt(KEY_STREAK, stats.currentStreak)
        putInt(KEY_MAX_STREAK, stats.maxStreak)
        putString(KEY_DIST, stats.distribution.joinToString(","))
    }

    var showLetterCounts: Boolean
        get() = prefs.getBoolean(KEY_LETTER_COUNTS, false)
        set(value) = prefs.edit { putBoolean(KEY_LETTER_COUNTS, value) }

    fun usedAnswers(): Set<String> =
        prefs.getString(KEY_USED, "").orEmpty().split(',').filter { it.isNotEmpty() }.toSet()

    fun saveUsedAnswers(used: Set<String>) = prefs.edit { putString(KEY_USED, used.joinToString(",")) }

    private companion object {
        const val KEY_ANSWER = "answer"
        const val KEY_GUESSES = "guesses"
        const val KEY_PLAYED = "played"
        const val KEY_WINS = "wins"
        const val KEY_STREAK = "streak"
        const val KEY_MAX_STREAK = "max_streak"
        const val KEY_DIST = "distribution"
        const val KEY_USED = "used_answers"
        const val KEY_LETTER_COUNTS = "show_letter_counts"
    }
}
