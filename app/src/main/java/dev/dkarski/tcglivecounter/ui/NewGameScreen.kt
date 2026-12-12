package dev.dkarski.tcglivecounter.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.text.TextMMD
import dev.dkarski.tcglivecounter.R
import dev.dkarski.tcglivecounter.ui.components.SecondaryLayout
import dev.dkarski.tcglivecounter.ui.components.TileHeight
import dev.dkarski.tcglivecounter.ui.theme.AppTheme

@Composable
internal fun NewGameScreen(
    draft: NewGameDraft,
    onDraftChange: (NewGameDraft) -> Unit,
    onStart: () -> Unit,
    onBack: () -> Unit,
    onMoreLayouts: () -> Unit,
    onEditCustom: () -> Unit,
) {
    SecondaryLayout(title = stringResource(R.string.new_game), onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).navigationBarsPadding().imePadding()) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp)) {
                TableSettings(draft, onDraftChange, onMoreLayouts, onEditCustom)
            }
            ButtonMMD(onClick = onStart, modifier = Modifier.fillMaxWidth().padding(16.dp).height(TileHeight)) {
                TextMMD(stringResource(R.string.start_game), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 600)
@Composable
private fun NewGamePreview() { AppTheme { NewGameScreen(NewGameDraft(20), {}, {}, {}, {}, {}) } }
