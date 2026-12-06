package dev.dkarski.tcglivecounter.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.buttons.ButtonDefaultsMMD
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.mudita.mmd.components.text.TextMMD
import dev.dkarski.tcglivecounter.ui.theme.outlineBorder

val TileHeight = 56.dp

/** Taller tile used where the value carries its own caption (life, players), for a bigger touch target. */
val CaptionTileHeight = 72.dp

/** Small side padding, so four tiles fit in one row on the Kompakt's 360 dp wide screen. */
private val TilePadding = PaddingValues(horizontal = 4.dp)

/**
 * A selectable tile: filled when selected, outlined otherwise.
 * [caption] is a small line under the label (e.g. the unit "life"), so no separate section heading is needed.
 * [unavailable] marks an option that is not built yet: a dotted outline instead of grey (E Ink), still tappable.
 * [icon] is shown alone when [label] is empty, or small after the caption (e.g. an edit pencil next to "life").
 * [description] replaces the spoken text (label and caption) for screen readers.
 */
@Composable
fun ChoiceTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    caption: String? = null,
    unavailable: Boolean = false,
    @DrawableRes icon: Int? = null,
    description: String? = null,
    height: Dp = if (caption != null) CaptionTileHeight else TileHeight,
) {
    val tileModifier = modifier
        .height(height)
        .semantics {
            this.selected = selected
            role = Role.RadioButton
            contentDescription = description ?: listOfNotNull(label, caption).joinToString(" ")
        }
    val content: @Composable () -> Unit = {
        if (label.isEmpty() && icon != null) {
            Icon(painterResource(icon), contentDescription = null, tint = LocalContentColor.current, modifier = Modifier.size(28.dp))
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TextMMD(
                    text = label,
                    style = if (caption != null) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                if (caption != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextMMD(text = caption, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        if (icon != null) {
                            Icon(
                                painterResource(icon),
                                contentDescription = null,
                                tint = LocalContentColor.current,
                                modifier = Modifier.padding(start = 3.dp).size(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
    if (selected) {
        ButtonMMD(onClick = onClick, modifier = tileModifier, contentPadding = TilePadding) { content() }
    } else {
        val ink = MaterialTheme.colorScheme.onBackground
        OutlinedButtonMMD(
            onClick = onClick,
            modifier = if (unavailable) {
                tileModifier.drawBehind { drawDottedBox(ink, Offset.Zero, size, ButtonDefaultsMMD.buttonCornerRadius) }
            } else {
                tileModifier
            },
            border = if (unavailable) null else outlineBorder(),
            contentPadding = TilePadding,
        ) { content() }
    }
}
