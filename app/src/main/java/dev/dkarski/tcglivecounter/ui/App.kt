package dev.dkarski.tcglivecounter.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.dkarski.tcglivecounter.AppConfig
import dev.dkarski.tcglivecounter.R
import dev.dkarski.tcglivecounter.data.AppLanguages
import dev.dkarski.tcglivecounter.data.GameState
import dev.dkarski.tcglivecounter.ui.components.SecondaryLayout
import java.util.Locale

/** The saved table is the entry screen; configuration is a separate, unsaved transaction. */
enum class Screen { Counter, Menu, NewGame, CustomLife, Settings, Layouts, Language, About, AboutPrivacy, AboutTerms, AboutLicenses, TipJar }

internal enum class GameConfirmation { None, Restart, NewGame }

/** A confirmation text with the life in Western digits, as on the table; fa, mr, ne and my would use their own. */
@Composable
private fun bodyWithLife(@StringRes text: Int, life: Int): String = String.format(Locale.ROOT, stringResource(text), life)

/** Where Back goes from each screen; null = system Back (leaves the app; the game is already saved). */
internal fun Screen.parent(): Screen? = when (this) {
    Screen.Counter -> null
    Screen.Menu -> Screen.Counter
    Screen.Settings, Screen.NewGame -> Screen.Menu
    Screen.Layouts, Screen.CustomLife -> Screen.NewGame
    Screen.Language, Screen.About, Screen.TipJar -> Screen.Settings
    Screen.AboutPrivacy, Screen.AboutTerms, Screen.AboutLicenses -> Screen.About
}

/**
 * Root composable: navigation, Back handling and the active game.
 * [initialGame] is loaded (or created) by the Activity; every change is passed to [onGameChange] to be saved.
 */
@Composable
fun App(
    initialGame: GameState,
    onGameChange: (GameState) -> Unit,
    languageTag: String?,
    onLanguageChange: (String?) -> Unit,
    vibration: Boolean,
    onVibrationChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    var game by remember { mutableStateOf(initialGame) }
    fun setGame(state: GameState) {
        game = state
        onGameChange(state)
    }
    var screen by rememberSaveable { mutableStateOf(Screen.Counter) }
    // Keeps each screen's own UI state (scroll position, open sections) while another screen is shown,
    // so Back returns to the screen exactly as it was.
    val screenStates = rememberSaveableStateHolder()

    var confirmation by rememberSaveable { mutableStateOf(GameConfirmation.None) }
    var draft by rememberSaveable(stateSaver = NewGameDraft.Saver) { mutableStateOf(NewGameDraft.from(initialGame)) }

    val feedbackEnabled = AppConfig.DEVELOPER_EMAIL.isNotBlank()
    // About & Support. Version comes from the installed package (versionName in app/build.gradle.kts).
    val about = remember {
        AboutInfo(
            appName = context.getString(R.string.app_name),
            version = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty(),
            developer = AppConfig.DEVELOPER_NAME,
        )
    }
    var emailAppAvailable by remember { mutableStateOf(hasEmailApp(context)) }
    var contactCopied by rememberSaveable { mutableStateOf(false) }
    val contact = if (feedbackEnabled) {
        ContactState(AppConfig.DEVELOPER_EMAIL, canOpenEmailApp = emailAppAvailable, copied = contactCopied)
    } else {
        null
    }

    val back: () -> Unit = {
        if (confirmation != GameConfirmation.None) {
            confirmation = GameConfirmation.None
        } else {
            screen.parent()?.let { parent ->
                if (screen == Screen.NewGame) draft = NewGameDraft.from(game)
                if (screen == Screen.CustomLife) screenStates.removeState(Screen.CustomLife.name)
                screen = parent
            }
        }
    }
    BackHandler(enabled = screen.parent() != null, onBack = back)

    fun finishGame(next: GameState) {
        setGame(next)
        draft = NewGameDraft.from(next)
        confirmation = GameConfirmation.None
        screen = Screen.Counter
    }

    fun startNewGame() {
        if (game.hasProgress) confirmation = GameConfirmation.NewGame
        else finishGame(draft.newGame())
    }

    // Surface provides the theme's content colour (onBackground) to every screen, also the fullscreen ones.
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        screenStates.SaveableStateProvider(screen.name) {
            when (screen) {
                Screen.Counter -> GameCounterScreen(
                    layout = game.layout,
                    lives = game.lives,
                    onLifeChange = { player, delta ->
                        // At a life limit nothing changes: nothing to save, no indicator step, no vibration.
                        game.appliedChange(player, delta).also { applied ->
                            if (applied != 0) setGame(game.withLifeChange(player, delta))
                        }
                    },
                    onMenu = { screen = Screen.Menu },
                    vibration = vibration,
                )

                Screen.Menu -> if (confirmation == GameConfirmation.Restart) {
                    GameConfirmationScreen(
                        title = stringResource(R.string.restart_question),
                        body = bodyWithLife(R.string.restart_body, game.startingLife),
                        action = stringResource(R.string.menu_restart),
                        onConfirm = { finishGame(game.restarted()) },
                        onCancel = back,
                    )
                } else {
                    GameMenuScreen(
                        onResume = { screen = Screen.Counter },
                        onRestart = {
                            if (game.hasProgress) confirmation = GameConfirmation.Restart
                            else finishGame(game.restarted())
                        },
                        onNewGame = {
                            draft = NewGameDraft.from(game)
                            screenStates.removeState(Screen.NewGame.name)
                            screen = Screen.NewGame
                        },
                        onSettings = { screen = Screen.Settings },
                    )
                }

                Screen.NewGame -> if (confirmation == GameConfirmation.NewGame) {
                    GameConfirmationScreen(
                        title = stringResource(R.string.new_game_question),
                        body = bodyWithLife(R.string.new_game_body, draft.startingLife),
                        action = stringResource(R.string.start_game),
                        onConfirm = { finishGame(draft.newGame()) },
                        onCancel = back,
                    )
                } else {
                    NewGameScreen(
                        draft = draft,
                        onDraftChange = { draft = it },
                        onEditCustom = {
                            screenStates.removeState(Screen.CustomLife.name)
                            screen = Screen.CustomLife
                        },
                        onStart = ::startNewGame,
                        onBack = back,
                        onMoreLayouts = { screen = Screen.Layouts },
                    )
                }

                Screen.CustomLife -> CustomLifeScreen(
                    life = draft.startingLife,
                    onSave = { life ->
                        draft = draft.select(life)
                        screenStates.removeState(Screen.CustomLife.name)
                        screen = Screen.NewGame
                    },
                    onBack = back,
                )

                Screen.Layouts -> LayoutsScreen(
                    selected = draft.layout,
                    life = draft.startingLife,
                    onSelect = { layout ->
                        draft = draft.select(layout)
                        screen = Screen.NewGame
                    },
                    onBack = back,
                )

                Screen.Settings -> SecondaryLayout(title = stringResource(R.string.settings_title), onBack = back) { padding ->
                    SettingsScreen(
                        vibration = vibration,
                        onVibrationChange = onVibrationChange,
                        languageName = AppLanguages.find(languageTag)?.nativeName
                            ?: stringResource(R.string.language_system_default),
                        onLanguage = { screen = Screen.Language },
                        onAbout = {
                            contactCopied = false
                            screen = Screen.About
                        },
                        onTipJar = if (TipJarQr.URL.isNotBlank()) { { screen = Screen.TipJar } } else null,
                        contentPadding = padding,
                    )
                }

                Screen.Language -> LanguageScreen(
                    selectedTag = languageTag,
                    onSelect = { tag ->
                        // Back to Settings first: the Activity is rebuilt in the new language and restores this screen.
                        screen = Screen.Settings
                        onLanguageChange(tag)
                    },
                    onBack = back,
                )

                Screen.About -> SecondaryLayout(title = stringResource(R.string.about_title), onBack = back) { padding ->
                    AboutScreen(
                        about = about,
                        contact = contact,
                        onContact = {
                            // The check can be stale (e-mail app removed meanwhile): fall back to copying.
                            if (!openContactEmail(context, AppConfig.CONTACT_SUBJECT)) emailAppAvailable = false
                        },
                        onCopyEmail = {
                            copyDeveloperEmail(context)
                            contactCopied = true
                        },
                        onPage = { page ->
                            screen = when (page) {
                                AboutPage.Privacy -> Screen.AboutPrivacy
                                AboutPage.Terms -> Screen.AboutTerms
                                AboutPage.Licenses -> Screen.AboutLicenses
                            }
                        },
                        contentPadding = padding,
                    )
                }

                Screen.AboutPrivacy, Screen.AboutTerms, Screen.AboutLicenses -> AboutPageScreen(
                    page = when (screen) {
                        Screen.AboutPrivacy -> AboutPage.Privacy
                        Screen.AboutTerms -> AboutPage.Terms
                        else -> AboutPage.Licenses
                    },
                    about = about,
                    contact = contact,
                    onBack = back,
                )

                Screen.TipJar -> SecondaryLayout(title = stringResource(R.string.about_tip_jar), onBack = back) { padding ->
                    TipJarScreen(url = TipJarQr.URL, contentPadding = padding)
                }
            }
        }
    }
}
