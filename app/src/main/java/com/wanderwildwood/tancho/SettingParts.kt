package com.wanderwildwood.tancho

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.switcher.SwitchMMD
import com.mudita.mmd.components.text.TextMMD
import com.mudita.mmd.components.text_field.TextFieldMMD

/*
 * The rows of the settings screen and what a press on one opens: the name large, the value it
 * is on quiet beneath it, and the explanation and the choices one press away.
 */

/** A setting's name, and under it what it is on. [warning] is one short line that stays on the row. */
@Composable
internal fun SettingRow(label: String, value: String?, onClick: () -> Unit, warning: String? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        RowName(label)
        if (value != null) TextMMD(text = value, style = MaterialTheme.typography.bodyMedium)
        if (warning != null) TextMMD(text = warning, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
internal fun RowName(text: String, fontWeight: FontWeight = FontWeight.Normal) {
    TextMMD(text = text, style = MaterialTheme.typography.titleLarge, fontWeight = fontWeight)
}

/**
 * On or off, on the row. Where there is something to explain, [onOpen] is given and the row has
 * two presses: the switch turns it, the name opens the explanation. Without it the whole row
 * turns the switch.
 */
@Composable
internal fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onOpen: (() -> Unit)? = null,
) {
    val whole = Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onOpen == null) whole else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (onOpen == null) Modifier
                    else Modifier.clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.settings_explain),
                        onClick = onOpen,
                    ),
                )
                .heightIn(min = 48.dp)
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            RowName(label)
        }
        Box(
            modifier = Modifier
                .then(if (onOpen == null) Modifier else whole.semantics { contentDescription = label })
                .heightIn(min = 48.dp)
                .widthIn(min = 48.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            SwitchMMD(checked = checked, onCheckedChange = null, modifier = Modifier.clearAndSetSemantics {})
        }
    }
}

/**
 * One setting opened: its name, the technical name where the row uses a plainer one, the whole
 * explanation, and the values side by side [perRow] at a time. A press on a value sets it and
 * closes.
 */
@Composable
internal fun ChoiceDialog(
    title: String,
    explanation: String,
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
    technical: String? = null,
    perRow: Int = 1,
) {
    EInkDialog(onDismiss = onDismiss) {
        val lines = options.chunked(perRow)
        FitOrPage(2 + lines.size, Modifier.weight(1f, fill = false).fillMaxWidth()) { row ->
            when (row) {
                0 -> DialogHeading(title, technical)
                1 -> Explanation(explanation)
                else -> {
                    val before = (row - 2) * perRow
                    HouseChoiceRow(
                        options = lines[row - 2],
                        selected = selected - before,
                        onSelect = {
                            onSelect(before + it)
                            onDismiss()
                        },
                        modifier = Modifier.padding(top = 8.dp),
                        compact = true,
                    )
                }
            }
        }
        CloseButton(onDismiss)
    }
}

/**
 * Where the phone is taken to be: from the phone itself, or a pair typed in. It holds a text
 * field, so it is always the paged list: swapping layouts as the keyboard rose would drop the
 * field's focus.
 */
@Composable
internal fun LocationDialog(settings: Settings, onDismiss: () -> Unit) {
    EInkDialog(onDismiss = onDismiss) {
        PagedColumn(modifier = Modifier.weight(1f, fill = false).fillMaxWidth()) {
            item { DialogHeading(stringResource(R.string.settings_location), null) }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = settings.manualLocation,
                            role = Role.Switch,
                            onValueChange = { settings.manualLocation = it },
                        )
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextMMD(
                        text = stringResource(R.string.manual_location),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f).padding(end = 16.dp),
                    )
                    SwitchMMD(
                        checked = settings.manualLocation,
                        onCheckedChange = null,
                        modifier = Modifier.clearAndSetSemantics {},
                    )
                }
            }
            if (settings.manualLocation) item {
                Column {
                    TextFieldMMD(
                        value = settings.manualLocationValue,
                        onValueChange = { settings.manualLocationValue = it },
                        singleLine = true,
                        isError = !settings.manualLocationIsValid,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        supportingText = {
                            if (!settings.manualLocationIsValid) {
                                TextMMD(
                                    text = stringResource(R.string.error_invalid_GPS),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done,
                        ),
                        // What is typed is kept as it is typed, so Done is Close.
                        keyboardActions = KeyboardActions(onDone = { onDismiss() }),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    )
                    TextMMD(
                        text = stringResource(R.string.place_manual_hint),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            item { Explanation(stringResource(R.string.summary_manual_location)) }
        }
        CloseButton(onDismiss)
    }
}

@Composable
private fun DialogHeading(title: String, technical: String?) {
    Column(modifier = Modifier.fillMaxWidth()) {
        TextMMD(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() },
        )
        if (technical != null) TextMMD(text = technical, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun Explanation(text: String) {
    TextMMD(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    )
}

@Composable
private fun ColumnScope.CloseButton(onClick: () -> Unit) {
    Spacer(Modifier.height(14.dp))
    HouseButton(label = stringResource(R.string.close), onClick = onClick, modifier = Modifier.fillMaxWidth())
}

/**
 * [count] rows at their own height where they fit, so a short dialog stays short; where they do not
 * (sideways, a large font) the house's paged list, which takes all the height there is.
 */
@Composable
private fun FitOrPage(count: Int, modifier: Modifier = Modifier, row: @Composable (Int) -> Unit) {
    SubcomposeLayout(modifier) { constraints ->
        val whole = subcompose("whole") { Column { repeat(count) { row(it) } } }
            .first()
            .measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
        val shown = if (whole.height <= constraints.maxHeight) {
            whole
        } else {
            subcompose("paged") {
                PagedColumn(modifier = Modifier.fillMaxSize()) { items(count) { row(it) } }
            }.first().measure(constraints.copy(minHeight = constraints.maxHeight))
        }
        layout(shown.width, shown.height) { shown.place(0, 0) }
    }
}
