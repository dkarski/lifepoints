package dev.dkarski.tcglivecounter.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NavigationTest {
    @Test fun `the counter leaves the app, the menu returns to it and settings to the menu`() {
        assertNull(Screen.Counter.parent())
        assertEquals(Screen.Counter, Screen.Menu.parent())
        assertEquals(Screen.Menu, Screen.Settings.parent())
        assertEquals(Screen.Menu, Screen.NewGame.parent())
        assertEquals(Screen.NewGame, Screen.Layouts.parent())
        assertEquals(Screen.NewGame, Screen.CustomLife.parent())
    }

    @Test fun `settings screens return to settings`() {
        listOf(Screen.Language, Screen.About, Screen.TipJar).forEach { assertEquals(Screen.Settings, it.parent()) }
    }

    @Test fun `about pages return to about`() {
        listOf(Screen.AboutPrivacy, Screen.AboutTerms, Screen.AboutLicenses).forEach { assertEquals(Screen.About, it.parent()) }
    }

    @Test fun `every screen reaches the counter`() {
        Screen.entries.forEach { start ->
            var screen = start
            repeat(Screen.entries.size) { screen.parent()?.let { screen = it } }
            assertEquals(Screen.Counter, screen)
        }
    }
}
