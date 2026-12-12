package dev.dkarski.tcglivecounter.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.dkarski.tcglivecounter.R
import dev.dkarski.tcglivecounter.data.GameState
import dev.dkarski.tcglivecounter.data.TableLayout
import dev.dkarski.tcglivecounter.ui.components.CaptionTileHeight
import dev.dkarski.tcglivecounter.ui.components.ChoiceTile
import dev.dkarski.tcglivecounter.ui.components.LayoutTile
import dev.dkarski.tcglivecounter.ui.components.MoreTile

/** The life tiles and the player layouts. The pencil and More open their own screens. */
@Composable
internal fun TableSettings(
    draft: NewGameDraft,
    onDraftChange: (NewGameDraft) -> Unit,
    onMoreLayouts: () -> Unit,
    onEditCustom: () -> Unit,
) {
    val lifeUnit = stringResource(R.string.home_unit_life)
    val custom = draft.startingLife !in GameState.PRESETS
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GameState.PRESETS.forEach { preset ->
                ChoiceTile(label = preset.toString(), caption = lifeUnit, selected = draft.startingLife == preset,
                    onClick = { onDraftChange(draft.select(preset)) }, modifier = Modifier.weight(1f))
            }
            ChoiceTile(
                label = if (custom) draft.startingLife.toString() else "", caption = if (custom) lifeUnit else null,
                selected = custom, icon = R.drawable.ic_edit, height = CaptionTileHeight,
                description = if (custom) stringResource(R.string.custom_life_value, draft.startingLife) else stringResource(R.string.custom_life),
                onClick = onEditCustom, modifier = Modifier.weight(1f),
            )
        }
        // Seven miniatures and More, in the columns of the life tiles.
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            (TableLayout.shortcuts(draft.layout) + null).chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { layout ->
                        if (layout == null) {
                            MoreTile(onClick = onMoreLayouts, modifier = Modifier.weight(1f))
                        } else {
                            LayoutTile(
                                layout, draft.startingLife, layout == draft.layout,
                                { onDraftChange(draft.select(layout)) }, Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}
