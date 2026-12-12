package dev.dkarski.tcglivecounter.ui

import androidx.compose.runtime.saveable.SaverScope
import dev.dkarski.tcglivecounter.data.GameState
import dev.dkarski.tcglivecounter.data.TableLayout
import dev.dkarski.tcglivecounter.data.parseStartingLife
import org.junit.Assert.*
import org.junit.Test

class NewGameDraftTest {
    private val played = GameState.new(30).withLifeChange(0, -7)

    @Test fun `editing configuration leaves the active game untouched`() {
        val draft = NewGameDraft.from(played).select(25)
        assertEquals(30, played.startingLife)
        assertEquals(listOf(23, 30), played.lives)
        assertEquals(GameState.new(25), draft.newGame())
        assertEquals(NewGameDraft(30), NewGameDraft.from(played))
    }

    @Test fun `presets and valid custom text produce the chosen configuration`() {
        (GameState.PRESETS + listOf(1, 25, 9999)).forEach { life ->
            assertEquals(life, parseStartingLife(life.toString()))
            assertEquals(GameState.new(life), NewGameDraft.from(played).select(life).newGame())
        }
        assertEquals(GameState.new(30), played.restarted())
    }

    @Test fun `a chosen layout starts a table with a life total per player`() {
        val draft = NewGameDraft.from(played).select(TableLayout.FiveEmptyTopLeft).select(40)
        assertEquals(GameState.new(40, TableLayout.FiveEmptyTopLeft), draft.newGame())
        assertEquals(List(5) { 40 }, draft.newGame().lives)
        assertEquals(TableLayout.TwoOpposite, played.layout)
    }

    @Test fun `invalid and overflowing editor input is rejected without truncation`() {
        listOf("", "0", "10000", "12345", "999999999999999999999", "-1", "1a", "1.5").forEach {
            assertNull(parseStartingLife(it))
        }
    }

    @Test fun `saved configuration restores independently of editor state`() {
        val scope = SaverScope { true }
        listOf(20, 25, 9999).forEach { life ->
            val draft = NewGameDraft(life, TableLayout.FourCross)
            val saved = with(NewGameDraft.Saver) { scope.save(draft) }
            assertNotNull(saved)
            assertEquals(draft, NewGameDraft.Saver.restore(saved!!))
        }
    }
}
