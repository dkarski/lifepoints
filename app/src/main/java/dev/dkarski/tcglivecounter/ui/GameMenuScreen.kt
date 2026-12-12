package dev.dkarski.tcglivecounter.ui

import androidx.annotation.StringRes
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.foundation.clickable
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.mudita.mmd.components.text.TextMMD
import dev.dkarski.tcglivecounter.R
import dev.dkarski.tcglivecounter.ui.theme.outlineBorder
import dev.dkarski.tcglivecounter.ui.theme.AppTheme

private val MenuButtonHeight = 64.dp
private val ButtonGap = 16.dp

/** Space reserved for the app icon above the actions. */
private val HeaderHeight = 112.dp

/** Visible size of the app icon (the launcher artwork without its transparent margin). */
private val IconSize = 80.dp

/** Three game actions and an independent global-settings action. */
@Composable
fun GameMenuScreen(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onNewGame: () -> Unit,
    onSettings: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        MenuLayout {
            MenuButton(R.string.menu_continue, filled = true, onClick = onResume)
            Spacer(Modifier.height(ButtonGap))
            MenuButton(R.string.menu_restart, filled = false, onClick = onRestart)
            Spacer(Modifier.height(ButtonGap))
            MenuButton(R.string.new_game, filled = false, onClick = onNewGame)
        }
        Box(modifier = Modifier.align(AbsoluteAlignment.TopRight).statusBarsPadding().padding(8.dp).size(48.dp)
            .clickable(onClick = onSettings, role = Role.Button, interactionSource = null, indication = null), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_settings), contentDescription = stringResource(R.string.settings_title), modifier = Modifier.size(28.dp))
        }
    }
}

/** A static confirmation screen, with only the confirm and cancel actions. */
@Composable
fun GameConfirmationScreen(title: String, body: String, action: String, onConfirm: () -> Unit, onCancel: () -> Unit) {
    MenuLayout {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TextMMD(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            TextMMD(body, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(ButtonGap))
        ButtonMMD(onClick = onConfirm, modifier = Modifier.fillMaxWidth().height(MenuButtonHeight)) {
            TextMMD(action, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(ButtonGap))
        MenuButton(R.string.cancel, filled = false, onClick = onCancel)
    }
}

@Composable
private fun MenuLayout(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.fillMaxWidth().height(HeaderHeight), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.size(IconSize), contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.ic_launcher_foreground), contentDescription = null,
                    modifier = Modifier.requiredSize(IconSize * 108 / 72))
            }
        }
        Spacer(Modifier.height(ButtonGap))
        content()
        Spacer(Modifier.height(HeaderHeight + ButtonGap))
    }
}

@Composable
private fun MenuButton(@StringRes text: Int, filled: Boolean, onClick: () -> Unit) {
    val modifier = Modifier.fillMaxWidth().height(MenuButtonHeight)
    val label: @Composable () -> Unit = {
        TextMMD(stringResource(text), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
    if (filled) ButtonMMD(onClick = onClick, modifier = modifier) { label() } else OutlinedButtonMMD(onClick = onClick, modifier = modifier, border = outlineBorder()) { label() }
}

@Preview(widthDp = 320, heightDp = 533)
@Composable
private fun GameMenuPreview() {
    AppTheme { GameMenuScreen({}, {}, {}, {}) }
}

@Preview(widthDp = 320, heightDp = 533)
@Composable
private fun GameMenuConfirmPreview() {
    AppTheme { GameConfirmationScreen(stringResource(R.string.restart_question), stringResource(R.string.restart_body, 20), stringResource(R.string.menu_restart), {}, {}) }
}
