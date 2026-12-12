package dev.dkarski.tcglivecounter.data

/** The single active game. [lives] are in the seat order of [layout]. */
data class GameState(
    val startingLife: Int,
    val layout: TableLayout,
    val lives: List<Int>,
) {
    val playerCount: Int get() = layout.playerCount

    fun withLifeChange(player: Int, delta: Int): GameState =
        copy(lives = lives.mapIndexed { i, life -> if (i == player) (life + delta).coerceIn(MIN_LIFE, MAX_LIFE) else life })

    /** The change of [player]'s life that [withLifeChange] would apply: less than [delta] at a life limit. */
    fun appliedChange(player: Int, delta: Int): Int =
        (lives[player] + delta).coerceIn(MIN_LIFE, MAX_LIFE) - lives[player]

    /** True when a life total differs from the starting life, so restarting would lose something. */
    val hasProgress: Boolean get() = lives.any { it != startingLife }

    /** The same table (starting life, players) with every life back at the start. */
    fun restarted(): GameState = new(startingLife, layout)

    companion object {
        /** Life may go below zero; the bounds only keep the number at four characters on screen. */
        const val MIN_LIFE = -999
        const val MAX_LIFE = 9999
        const val MIN_STARTING_LIFE = 1
        const val MAX_STARTING_LIFE = 9999
        val PRESETS = listOf(20, 30, 40)
        const val DEFAULT_STARTING_LIFE = 20

        fun new(startingLife: Int, layout: TableLayout = TableLayout.TwoOpposite) =
            GameState(startingLife, layout, List(layout.playerCount) { startingLife })
    }
}

/**
 * Read the preference format, accepting only a table the counter can render. A game saved before layouts existed, or
 * with a layout that does not fit its players, gets the default layout of its player count.
 */
internal fun parseStoredGame(startingLife: Int, playerCount: Int, storedLives: String?, layoutName: String?): GameState? {
    if (playerCount !in TableLayout.PLAYER_COUNTS ||
        startingLife !in GameState.MIN_STARTING_LIFE..GameState.MAX_STARTING_LIFE) return null
    val lives = storedLives?.split(',')?.map { it.toIntOrNull() ?: return null } ?: return null
    if (lives.size != playerCount || lives.any { it !in GameState.MIN_LIFE..GameState.MAX_LIFE }) return null
    val layout = TableLayout.variants(playerCount).find { it.name == layoutName } ?: TableLayout.default(playerCount)
    return GameState(startingLife, layout, lives)
}

/** Validate the full editor text without truncating or silently rewriting an invalid entry. */
internal fun parseStartingLife(text: String): Int? = text.toIntOrNull()
    ?.takeIf { it in GameState.MIN_STARTING_LIFE..GameState.MAX_STARTING_LIFE }
