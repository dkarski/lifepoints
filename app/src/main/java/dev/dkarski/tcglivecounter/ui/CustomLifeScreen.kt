package dev.dkarski.tcglivecounter.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.text.TextMMD
import com.mudita.mmd.components.text_field.TextFieldDefaultsMMD
import dev.dkarski.tcglivecounter.data.parseStartingLife
import dev.dkarski.tcglivecounter.R
import dev.dkarski.tcglivecounter.ui.components.HeaderButton
import dev.dkarski.tcglivecounter.ui.components.SecondaryLayout
import dev.dkarski.tcglivecounter.ui.theme.AppTheme

/** Saving changes the New Game draft only. Back discards this editor's independent text. */
@Composable
internal fun CustomLifeScreen(life: Int, onSave: (Int) -> Unit, onBack: () -> Unit) {
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(life.toString(), TextRange(0, life.toString().length)))
    }
    val selected = parseStartingLife(field.text)
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    fun save() { selected?.let { keyboard?.hide(); onSave(it) } }
    DisposableEffect(Unit) { onDispose { keyboard?.hide() } }
    SecondaryLayout(
        title = stringResource(R.string.custom_life),
        onBack = { keyboard?.hide(); onBack() },
        actions = { HeaderButton(stringResource(R.string.save_custom), ::save, enabled = selected != null) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextMMD(stringResource(R.string.starting_life), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            LifeInput(field, { field = it }, selected == null, ::save, Modifier.focusRequester(focus))
            TextMMD(stringResource(if (selected == null) R.string.custom_life_error else R.string.custom_life_range),
                style = MaterialTheme.typography.bodyMedium)
        }
    }
    LaunchedEffect(Unit) { focus.requestFocus(); keyboard?.show() }
}

/** Unfurling's MMD field decoration with a still caret instead of a blinking system cursor. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LifeInput(value: TextFieldValue, onChange: (TextFieldValue) -> Unit, invalid: Boolean, onDone: () -> Unit, modifier: Modifier) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val ink = MaterialTheme.colorScheme.onSurface
    val label = stringResource(R.string.home_custom_edit)
    val errorText = stringResource(R.string.custom_life_error)
    BasicTextField(
        value = value,
        // Preserve the full input, including a pasted invalid value; never silently truncate it.
        onValueChange = onChange,
        textStyle = MaterialTheme.typography.headlineMedium.copy(color = ink),
        cursorBrush = SolidColor(Color.Unspecified),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        onTextLayout = { layout = it },
        interactionSource = interaction,
        modifier = modifier.fillMaxWidth().onPreviewKeyEvent { event ->
            if (event.key != Key.Enter && event.key != Key.NumPadEnter) return@onPreviewKeyEvent false
            if (event.type == KeyEventType.KeyUp) onDone()
            true
        }.semantics { contentDescription = label; if (invalid) error(errorText) },
        decorationBox = { field ->
            TextFieldDefaultsMMD.DecorationBox(
                value = value.text,
                innerTextField = {
                    Box(Modifier.drawWithContent {
                        drawContent()
                        val result = layout
                        if (focused && value.selection.collapsed && result != null) {
                            val rect = result.getCursorRect(value.selection.end.coerceAtMost(result.layoutInput.text.length))
                            drawLine(ink, Offset(rect.left + 1f, rect.top), Offset(rect.left + 1f, rect.bottom), 2.dp.toPx())
                        }
                    }) { field() }
                },
                enabled = true,
                singleLine = false,
                visualTransformation = VisualTransformation.None,
                interactionSource = interaction,
                contentPadding = PaddingValues(vertical = 10.dp),
            )
        },
    )
}

@Preview(widthDp = 360, heightDp = 600)
@Composable
private fun CustomLifePreview() { AppTheme { CustomLifeScreen(25, {}, {}) } }
