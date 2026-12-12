package dev.dkarski.tcglivecounter.data

import org.junit.Assert.*
import org.junit.Test

class TableLayoutTest {
    @Test fun `the layouts of the references are offered by number of players`() {
        assertEquals(listOf(2, 6, 2, 6, 2), TableLayout.PLAYER_COUNTS.map { TableLayout.variants(it).size })
        assertEquals(TableLayout.entries.map { it.playerCount }.sorted(), TableLayout.entries.map { it.playerCount })
        assertEquals(TableLayout.entries.size, TableLayout.entries.map { it.seats.toSet() }.toSet().size)
        assertEquals(TableLayout.TwoOpposite, TableLayout.default(2))
    }

    @Test fun `the chosen layout is always among the seven on New Game`() {
        TableLayout.entries.forEach { chosen ->
            val shortcuts = TableLayout.shortcuts(chosen)
            assertTrue(chosen.name, chosen in shortcuts)
            assertEquals(chosen.name, 7, shortcuts.toSet().size)
            assertEquals(chosen.name, TableLayout.PLAYER_COUNTS.toList(), shortcuts.map { it.playerCount }.distinct())
        }
    }

    @Test fun `fields stay on the table and never overlap`() {
        val slack = 0.001f
        TableLayout.entries.forEach { layout ->
            layout.seats.forEachIndexed { i, a ->
                assertTrue(layout.name, a.x >= 0f && a.y >= 0f && a.x + a.width <= 1f + slack && a.y + a.height <= 1f + slack)
                assertTrue(layout.name, a.rotation in listOf(0, 90, 180, 270))
                layout.seats.drop(i + 1).forEach { b ->
                    val apart = a.x + a.width <= b.x + slack || b.x + b.width <= a.x + slack ||
                        a.y + a.height <= b.y + slack || b.y + b.height <= a.y + slack
                    assertTrue(layout.name, apart)
                }
            }
        }
    }

    @Test fun `every field faces the edge it touches`() {
        TableLayout.entries.forEach { layout ->
            layout.seats.forEach { seat ->
                val edge = when (seat.rotation) {
                    90 -> seat.x
                    180 -> seat.y
                    270 -> 1f - seat.x - seat.width
                    else -> 1f - seat.y - seat.height
                }
                assertEquals(layout.name, 0f, edge, 0.001f)
            }
        }
    }

    @Test fun `the menu button sits where lines between fields meet`() {
        TableLayout.entries.filter { it.playerCount > 2 }.forEach { layout ->
            val touching = (layout.seats + listOfNotNull(layout.emptyPlace)).count {
                0.5f in (it.x - 0.001f)..(it.x + it.width + 0.001f) &&
                    layout.menuY in (it.y - 0.001f)..(it.y + it.height + 0.001f)
            }
            assertTrue(layout.name, touching >= 3)
        }
        TableLayout.variants(2).forEach { assertEquals(0.5f, it.menuY) }
    }

    @Test fun `layouts of one player count read differently to a screen reader`() {
        TableLayout.PLAYER_COUNTS.forEach { count ->
            val spoken = TableLayout.variants(count).map { it.playersPerEdge() to it.emptyCorner }
            assertEquals(spoken.size, spoken.toSet().size)
        }
    }
}
