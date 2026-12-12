package dev.dkarski.tcglivecounter.data

import org.junit.Assert.*
import org.junit.Test

class GamePersistenceTest {
    private fun two(startingLife: Int, vararg lives: Int) =
        GameState(startingLife, TableLayout.TwoOpposite, lives.toList())

    @Test fun `a game saved before layouts existed keeps its table`() {
        assertEquals(two(25, 17, 9), parseStoredGame(25, 2, "17,9", null))
        assertEquals(two(9999, -999, 9999), parseStoredGame(9999, 2, "-999,9999", null))
    }

    @Test fun `every layout is restored with its players`() {
        TableLayout.entries.forEach { layout ->
            val lives = List(layout.playerCount) { it + 1 }
            assertEquals(
                GameState(20, layout, lives),
                parseStoredGame(20, layout.playerCount, lives.joinToString(","), layout.name),
            )
        }
    }

    @Test fun `an unknown or mismatched layout falls back to the default of the player count`() {
        listOf("Nonsense", TableLayout.SixGrid.name, "").forEach {
            assertEquals(TableLayout.ThreeSidesBottom, parseStoredGame(20, 3, "1,2,3", it)?.layout)
        }
    }

    @Test fun `unsupported player counts and malformed life lists are rejected`() {
        listOf(0, 1, 7, 8).forEach { assertNull(parseStoredGame(20, it, List(it) { 20 }.joinToString(","), null)) }
        listOf(null, "", "20", "20,20,20", "20,bad", "20,,20", "20,20,", "-1000,20", "20,10000").forEach {
            assertNull(parseStoredGame(20, 2, it, null))
        }
    }

    @Test fun `invalid starting life is rejected`() {
        listOf(-1, 0, 10000, Int.MAX_VALUE).forEach { assertNull(parseStoredGame(it, 2, "20,20", null)) }
    }
}
