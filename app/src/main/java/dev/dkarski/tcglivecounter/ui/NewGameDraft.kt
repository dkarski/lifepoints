package dev.dkarski.tcglivecounter.ui

import androidx.compose.runtime.saveable.listSaver
import dev.dkarski.tcglivecounter.data.GameState
import dev.dkarski.tcglivecounter.data.TableLayout

/** Unsaved configuration only. The custom editor owns its text, selection and validation. */
internal data class NewGameDraft(val startingLife: Int, val layout: TableLayout = TableLayout.TwoOpposite) {
    fun select(life: Int) = copy(startingLife = life)
    fun select(layout: TableLayout) = copy(layout = layout)
    fun newGame(): GameState = GameState.new(startingLife, layout)

    companion object {
        fun from(game: GameState) = NewGameDraft(game.startingLife, game.layout)
        val Saver = listSaver<NewGameDraft, Any>(
            save = { listOf(it.startingLife, it.layout.name) },
            restore = { NewGameDraft(it[0] as Int, TableLayout.valueOf(it[1] as String)) },
        )
    }
}
