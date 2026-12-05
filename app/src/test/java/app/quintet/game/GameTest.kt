package app.quintet.game

import app.quintet.game.LetterState.ABSENT
import app.quintet.game.LetterState.CORRECT
import app.quintet.game.LetterState.PRESENT
import org.junit.Assert.assertEquals
import org.junit.Test

class GameTest {
    @Test
    fun exactMatchIsAllCorrect() {
        assertEquals(List(5) { CORRECT }, score("crane", "crane"))
    }

    @Test
    fun presentLettersAreMarked() {
        assertEquals(listOf(PRESENT, PRESENT, CORRECT, CORRECT, ABSENT), score("babes", "abbey"))
    }

    @Test
    fun duplicateGuessLettersAreNotOverCounted() {
        // "those" has a single E, which is already matched in place.
        assertEquals(listOf(ABSENT, ABSENT, ABSENT, CORRECT, CORRECT), score("geese", "those"))
        // Only one of the two extra Es can be PRESENT.
        assertEquals(listOf(PRESENT, CORRECT, PRESENT, ABSENT, ABSENT), score("eerie", "lever"))
    }

    @Test
    fun keyboardKeepsBestState() {
        val states = keyboardStates(listOf("stare", "crane"), "crane")
        assertEquals(CORRECT, states['r'])
        assertEquals(CORRECT, states['a'])
        assertEquals(ABSENT, states['s'])
    }

    @Test
    fun statusAndStats() {
        assertEquals(Status.WON, Game("crane", listOf("stare", "crane")).status)
        assertEquals(Status.LOST, Game("crane", List(6) { "stare" }).status)
        val stats = Stats().withWin(2).withWin(3).withLoss().withWin(2)
        assertEquals(4, stats.played)
        assertEquals(75, stats.winPercent)
        assertEquals(1, stats.currentStreak)
        assertEquals(2, stats.maxStreak)
        assertEquals(listOf(0, 2, 1, 0, 0, 0), stats.distribution)
    }
}
