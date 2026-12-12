package dev.dkarski.tcglivecounter.data

/**
 * One player's field. [x], [y], [width] and [height] are fractions of the table; [rotation] turns the field towards
 * the edge its player sits at: 0 bottom, 90 left, 180 top, 270 right.
 */
data class Seat(val x: Float, val y: Float, val width: Float, val height: Float, val rotation: Int)

private const val THIRD = 1f / 3f

private fun bottom(y: Float, height: Float) = Seat(0f, y, 1f, height, 0)
private fun top(height: Float) = Seat(0f, 0f, 1f, height, 180)
private fun left(row: Int, rows: Float, height: Float = rows) = Seat(0f, row * rows, 0.5f, height, 90)
private fun right(row: Int, rows: Float, height: Float = rows) = Seat(0.5f, row * rows, 0.5f, height, 270)

/** The places of a 2×2 and a 3×2 table, in player order: up the left side, then down the right side. */
private val quarters = listOf(left(1, 0.5f), left(0, 0.5f), right(0, 0.5f), right(1, 0.5f))
private val sixths = listOf(left(2, THIRD), left(1, THIRD), left(0, THIRD), right(0, THIRD), right(1, THIRD), right(2, THIRD))

/** A grid with one place left empty. */
private fun gap(places: List<Seat>, corner: Corner): Pair<List<Seat>, Seat> {
    val x = if (corner.left) 0f else 0.5f
    val atCorner = places.filter { it.x == x }.let { side -> if (corner.top) side.minBy { it.y } else side.maxBy { it.y } }
    return (places - atCorner) to atCorner
}

/** A corner of the table. */
enum class Corner(val top: Boolean, val left: Boolean) {
    BottomLeft(false, true), BottomRight(false, false), TopLeft(true, true), TopRight(true, false)
}

/**
 * Every table the app can show, in the order they are offered: by number of players, the first of a number being its
 * default. The single source for the counter and for the miniatures. Seats are listed in player order: clockwise
 * around the table, from the bottom edge (or the bottom of the left side). The layouts follow the owner's references,
 * including mirrored ones and grids with an empty place.
 */
enum class TableLayout(
    val seats: List<Seat>,
    /**
     * Height of the menu button's centre, as a fraction of the table: where the lines between the fields meet, so the
     * button adapts to the fields. With two players it is the middle.
     */
    val menuY: Float = 0.5f,
    /** The corner left without a player, and its place on the table. */
    val emptyCorner: Corner? = null,
    val emptyPlace: Seat? = null,
) {
    TwoOpposite(listOf(bottom(0.5f, 0.5f), top(0.5f))),
    TwoSides(listOf(Seat(0f, 0f, 0.5f, 1f, 90), Seat(0.5f, 0f, 0.5f, 1f, 270))),

    ThreeSidesBottom(
        listOf(bottom(2 * THIRD, THIRD), left(0, 2 * THIRD), right(0, 2 * THIRD)),
        menuY = 2 * THIRD,
    ),
    ThreeSidesTop(
        listOf(Seat(0f, THIRD, 0.5f, 2 * THIRD, 90), top(THIRD), Seat(0.5f, THIRD, 0.5f, 2 * THIRD, 270)),
        menuY = THIRD,
    ),
    ThreeEmptyBottomLeft(gap(quarters, Corner.BottomLeft), corner = Corner.BottomLeft),
    ThreeEmptyBottomRight(gap(quarters, Corner.BottomRight), corner = Corner.BottomRight),
    ThreeEmptyTopLeft(gap(quarters, Corner.TopLeft), corner = Corner.TopLeft),
    ThreeEmptyTopRight(gap(quarters, Corner.TopRight), corner = Corner.TopRight),

    FourGrid(quarters),
    FourCross(
        listOf(bottom(0.75f, 0.25f), Seat(0f, 0.25f, 0.5f, 0.5f, 90), top(0.25f), Seat(0.5f, 0.25f, 0.5f, 0.5f, 270)),
        menuY = 0.75f,
    ),

    FiveSidesBottom(
        listOf(bottom(2 * THIRD, THIRD), left(1, THIRD), left(0, THIRD), right(0, THIRD), right(1, THIRD)),
        menuY = 2 * THIRD,
    ),
    FiveSidesTop(
        listOf(left(2, THIRD), left(1, THIRD), top(THIRD), right(1, THIRD), right(2, THIRD)),
        menuY = THIRD,
    ),
    FiveEmptyBottomLeft(gap(sixths, Corner.BottomLeft), menuY = 2 * THIRD, corner = Corner.BottomLeft),
    FiveEmptyBottomRight(gap(sixths, Corner.BottomRight), menuY = 2 * THIRD, corner = Corner.BottomRight),
    FiveEmptyTopLeft(gap(sixths, Corner.TopLeft), menuY = THIRD, corner = Corner.TopLeft),
    FiveEmptyTopRight(gap(sixths, Corner.TopRight), menuY = THIRD, corner = Corner.TopRight),

    SixGrid(sixths, menuY = 2 * THIRD),
    SixSidesEnds(
        listOf(
            bottom(0.75f, 0.25f), left(2, 0.25f), left(1, 0.25f),
            top(0.25f), right(1, 0.25f), right(2, 0.25f),
        ),
    );

    constructor(grid: Pair<List<Seat>, Seat>, menuY: Float = 0.5f, corner: Corner) :
        this(grid.first, menuY, corner, grid.second)

    val playerCount: Int get() = seats.size

    /** Players at the bottom, left, top and right edge, for the spoken description of a miniature. */
    fun playersPerEdge(): List<Int> = listOf(0, 90, 180, 270).map { edge -> seats.count { it.rotation == edge } }

    companion object {
        val PLAYER_COUNTS = 2..6

        /** Offered directly on New Game, by number of players; all the others are under More layouts. */
        private val SHORTCUTS by lazy {
            listOf(TwoOpposite, ThreeSidesBottom, ThreeEmptyBottomRight, FourGrid, FourCross, FiveSidesBottom, SixGrid)
        }

        fun variants(playerCount: Int): List<TableLayout> = entries.filter { it.playerCount == playerCount }

        fun default(playerCount: Int): TableLayout = variants(playerCount).first()

        /**
         * The seven layouts on New Game. [chosen] is always one of them: a layout that is not offered directly takes
         * the place of the last shortcut with its number of players.
         */
        fun shortcuts(chosen: TableLayout): List<TableLayout> {
            if (chosen in SHORTCUTS) return SHORTCUTS
            val place = SHORTCUTS.indexOfLast { it.playerCount == chosen.playerCount }
            return SHORTCUTS.mapIndexed { i, layout -> if (i == place) chosen else layout }
        }
    }
}
