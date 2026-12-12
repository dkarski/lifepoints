package dev.dkarski.tcglivecounter.data

import android.content.Context

/** Persists the one active game in SharedPreferences (framework API, no extra dependency). */
class GameStore(context: Context) {
    private val prefs = context.getSharedPreferences("game", Context.MODE_PRIVATE)

    fun load(): GameState? = try {
        parseStoredGame(
            startingLife = prefs.getInt(KEY_STARTING_LIFE, GameState.DEFAULT_STARTING_LIFE),
            playerCount = prefs.getInt(KEY_PLAYER_COUNT, 0),
            storedLives = prefs.getString(KEY_LIVES, null),
            layoutName = prefs.getString(KEY_LAYOUT, null),
        )
    } catch (_: ClassCastException) {
        // A preference with a wrong type is unreadable, just like missing or invalid values.
        null
    }

    /** Asynchronous write; Android flushes pending writes before the Activity stops. */
    fun save(state: GameState) {
        prefs.edit()
            .putInt(KEY_STARTING_LIFE, state.startingLife)
            .putInt(KEY_PLAYER_COUNT, state.playerCount)
            .putString(KEY_LIVES, state.lives.joinToString(","))
            .putString(KEY_LAYOUT, state.layout.name)
            .apply()
    }

    private companion object {
        const val KEY_STARTING_LIFE = "starting_life"
        const val KEY_PLAYER_COUNT = "player_count"
        const val KEY_LIVES = "lives"
        const val KEY_LAYOUT = "layout"
    }
}
