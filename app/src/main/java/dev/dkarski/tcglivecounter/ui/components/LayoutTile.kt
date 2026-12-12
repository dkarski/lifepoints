package dev.dkarski.tcglivecounter.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.mudita.mmd.components.text.TextMMD
import dev.dkarski.tcglivecounter.R
import dev.dkarski.tcglivecounter.data.Corner
import dev.dkarski.tcglivecounter.data.Seat
import dev.dkarski.tcglivecounter.data.TableLayout
import dev.dkarski.tcglivecounter.ui.formatLife
import dev.dkarski.tcglivecounter.ui.seatRotation

/** Width to height of a miniature: the Kompakt's screen. */
private const val TABLE_RATIO = 0.6f

/**
 * A layout to choose: the table itself in small, black fields on white, with no
 * tile around it. It fills the width of its column. The chosen one has a ring, drawn in the space around it so that
 * choosing never moves anything, and shows [life] in every field, turned towards its player.
 */
@Composable
fun LayoutTile(layout: TableLayout, life: Int, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (atBottom, atLeft, atTop, atRight) = layout.playersPerEdge()
    val seats = stringResource(R.string.layout_description, layout.playerCount, atBottom, atLeft, atTop, atRight)
    val empty = when (layout.emptyCorner) {
        Corner.BottomLeft -> R.string.layout_empty_bottom_left
        Corner.BottomRight -> R.string.layout_empty_bottom_right
        Corner.TopLeft -> R.string.layout_empty_top_left
        Corner.TopRight -> R.string.layout_empty_top_right
        null -> null
    }
    val description = if (empty == null) seats else "$seats ${stringResource(empty)}"
    val ink = LocalContentColor.current
    Box(
        modifier
            .aspectRatio(TABLE_RATIO)
            .clearAndSetSemantics {
                this.selected = selected
                role = Role.RadioButton
                contentDescription = description
                onClick { onClick(); true }
            }
            .drawBehind {
                if (selected) {
                    val out = (RingSpace + RingWidth / 2).toPx()
                    drawRoundRect(
                        ink,
                        topLeft = Offset(-out, -out),
                        size = Size(size.width + 2 * out, size.height + 2 * out),
                        cornerRadius = CornerRadius(OuterCorner.toPx() + out),
                        style = Stroke(RingWidth.toPx()),
                    )
                }
            }
            .clickable(onClick = onClick, interactionSource = null, indication = null),
    ) {
        LayoutMiniature(layout, if (selected) life else null)
    }
}

private val RingWidth = 2.5.dp
private val RingSpace = 3.dp
private val OuterCorner = 10.dp
private val InnerCorner = 3.dp
private val FieldGap = 3.dp

/** The fields of [layout]: corners on the edge of the table are rounder than corners between fields. */
@Composable
private fun LayoutMiniature(layout: TableLayout, life: Int?) {
    val ink = LocalContentColor.current
    val paper = MaterialTheme.colorScheme.background
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // One gap more than the table, shifted by half of it, leaves the outer edges flush.
            val width = maxWidth + FieldGap
            val height = maxHeight + FieldGap
            fun Modifier.place(seat: Seat) = absoluteOffset(width * seat.x, height * seat.y)
                .size(width * seat.width - FieldGap, height * seat.height - FieldGap)
            layout.seats.forEach { seat ->
                Box(Modifier.place(seat).background(ink, seat.shape())) {
                    if (life != null) {
                        MiniatureLife(life, seat.rotation, width * seat.width - FieldGap, height * seat.height - FieldGap, paper)
                    }
                }
            }
            // An empty place is dotted: E Ink has no grey for the dimmed field of the references.
            layout.emptyPlace?.let { seat ->
                Canvas(Modifier.place(seat).clip(seat.shape())) {
                    val step = 5.dp.toPx()
                    var y = step / 2
                    var row = 0
                    while (y < size.height) {
                        var x = if (row % 2 == 0) step / 2 else step
                        while (x < size.width) {
                            drawCircle(ink, radius = 0.8.dp.toPx(), center = Offset(x, y))
                            x += step
                        }
                        y += step / 2
                        row++
                    }
                }
            }
        }
    }
}

private fun Seat.shape(): AbsoluteRoundedCornerShape {
    val atLeft = x < 0.01f
    val atTop = y < 0.01f
    val atRight = x + width > 0.99f
    val atBottom = y + height > 0.99f
    fun corner(outer: Boolean) = if (outer) OuterCorner else InnerCorner
    return AbsoluteRoundedCornerShape(
        topLeft = corner(atTop && atLeft),
        topRight = corner(atTop && atRight),
        bottomRight = corner(atBottom && atRight),
        bottomLeft = corner(atBottom && atLeft),
    )
}

/** The life total as its player sees it, as large as the field allows. The system font size does not apply. */
@Composable
private fun MiniatureLife(life: Int, rotation: Int, fieldWidth: Dp, fieldHeight: Dp, color: Color) {
    val text = formatLife(life)
    val sideways = rotation % 180 != 0
    val along = if (sideways) fieldHeight else fieldWidth
    val across = if (sideways) fieldWidth else fieldHeight
    val size = min(min(along / (text.length * 0.7f), across * 0.6f), 30.dp)
    Box(Modifier.fillMaxSize().seatRotation(rotation), contentAlignment = Alignment.Center) {
        TextMMD(
            text = text,
            style = TextStyle(textDirection = TextDirection.Ltr),
            fontSize = with(LocalDensity.current) { size.toSp() },
            lineHeight = with(LocalDensity.current) { size.toSp() },
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** The way to all layouts: plain text in the place of a miniature, since it is not a layout itself. */
@Composable
fun MoreTile(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.aspectRatio(TABLE_RATIO)
            .clickable(role = Role.Button, onClick = onClick, interactionSource = null, indication = null),
        contentAlignment = Alignment.Center,
    ) {
        TextMMD(
            stringResource(R.string.layouts_more), style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2,
        )
    }
}
