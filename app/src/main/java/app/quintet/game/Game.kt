package app.quintet.game

import kotlin.math.roundToInt

const val WORD_LENGTH = 5
const val MAX_GUESSES = 6

enum class LetterState { CORRECT, PRESENT, ABSENT }

enum class Status { PLAYING, WON, LOST }

/**
 * Scores [guess] against [answer]. Exact matches are assigned first, then remaining letters are
 * marked PRESENT only as often as they still occur unmatched in the answer, so duplicate letters
 * are handled correctly.
 */
fun score(guess: String, answer: String): List<LetterState> {
    require(guess.length == answer.length)
    val result = Array(guess.length) { LetterState.ABSENT }
    val unmatched = IntArray(26)
    for (i in guess.indices) {
        if (guess[i] == answer[i]) result[i] = LetterState.CORRECT
        else unmatched[answer[i] - 'a']++
    }
    for (i in guess.indices) {
        if (result[i] == LetterState.CORRECT) continue
        val c = guess[i] - 'a'
        if (unmatched[c] > 0) {
            result[i] = LetterState.PRESENT
            unmatched[c]--
        }
    }
    return result.toList()
}

/** Best known state for every letter that has been guessed (CORRECT beats PRESENT beats ABSENT). */
fun keyboardStates(guesses: List<String>, answer: String): Map<Char, LetterState> {
    val states = mutableMapOf<Char, LetterState>()
    for (guess in guesses) {
        score(guess, answer).forEachIndexed { i, state ->
            val c = guess[i]
            val prev = states[c]
            if (prev == null || state.ordinal < prev.ordinal) states[c] = state
        }
    }
    return states
}

data class Game(val answer: String, val guesses: List<String> = emptyList()) {
    val status: Status
        get() = when {
            guesses.lastOrNull() == answer -> Status.WON
            guesses.size >= MAX_GUESSES -> Status.LOST
            else -> Status.PLAYING
        }
}

data class Stats(
    val played: Int = 0,
    val wins: Int = 0,
    val currentStreak: Int = 0,
    val maxStreak: Int = 0,
    val distribution: List<Int> = List(MAX_GUESSES) { 0 },
) {
    val winPercent: Int
        get() = if (played == 0) 0 else (wins * 100f / played).roundToInt()

    fun withWin(guessCount: Int): Stats {
        val streak = currentStreak + 1
        return copy(
            played = played + 1,
            wins = wins + 1,
            currentStreak = streak,
            maxStreak = maxOf(maxStreak, streak),
            distribution = distribution.mapIndexed { i, n -> if (i == guessCount - 1) n + 1 else n },
        )
    }

    fun withLoss(): Stats = copy(played = played + 1, currentStreak = 0)
}
