package dev.dkarski.tcglivecounter.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import com.mudita.mmd.components.lazy.LazyColumnMMD
import dev.dkarski.tcglivecounter.R
import dev.dkarski.tcglivecounter.data.TableLayout
import dev.dkarski.tcglivecounter.ui.components.LayoutTile
import dev.dkarski.tcglivecounter.ui.components.SecondaryLayout
import dev.dkarski.tcglivecounter.ui.theme.AppTheme

/** Every layout. Choosing one updates the New Game draft and returns there. */
@Composable
internal fun LayoutsScreen(selected: TableLayout, life: Int, onSelect: (TableLayout) -> Unit, onBack: () -> Unit) {
    SecondaryLayout(title = stringResource(R.string.layouts_title), onBack = onBack) { padding ->
        // Every layout, three in a row, by number of players. MMD's list scrolls in jumps with a scroll bar and
        // opens with the chosen layout in view.
        val rows = TableLayout.entries.chunked(COLUMNS)
        val list = rememberLazyListState(initialFirstVisibleItemIndex = selected.ordinal / COLUMNS)
        LazyColumnMMD(Modifier.fillMaxSize().padding(padding).navigationBarsPadding(), state = list) {
            items(rows) { row ->
                Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    row.forEach { layout ->
                        LayoutTile(layout, life, layout == selected, { onSelect(layout) }, Modifier.weight(1f))
                    }
                    repeat(COLUMNS - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

private const val COLUMNS = 3

@Preview(widthDp = 360, heightDp = 600)
@Composable
private fun LayoutsPreview() { AppTheme { LayoutsScreen(TableLayout.TwoOpposite, 20, {}, {}) } }
