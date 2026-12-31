package com.wanderwildwood.tancho

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.text.TextMMD

/**
 * Settings.
 *
 * Everything here is a tap. Upstream drew this screen with the Material preference
 * library - grey switch tracks, two sliders and a dialog - and sliders in particular are the
 * wrong tool on a panel that repaints in tenths of a second. A row is a name and the value it
 * is on; a press opens its explanation and its choices; a setting that is on or off is a
 * switch on the row.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: Settings,
    birdNames: String,
    onChooseLanguage: () -> Unit,
    onExportLog: () -> Unit,
    onSaveBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onDeleteLog: () -> Unit,
    logGone: Boolean = false,
    onUndoLog: () -> Unit = {},
) {
    val context = LocalContext.current
    var showAbout by rememberSaveable { mutableStateOf(false) }
    if (showAbout) {
        AboutDialog(onDismiss = { showAbout = false })
    }
    var opened by rememberSaveable { mutableStateOf<Opened?>(null) }
    opened?.let { OpenedSetting(it, settings, onDismiss = { opened = null }) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBarMMD(
            title = { TextMMD(text = stringResource(R.string.destination_settings)) },
            actions = { BarButton(R.drawable.ic_info_24dp, R.string.about) { showAbout = true } },
        )
        // MMD's list, not a scrolling Column: it steps four rows to a swipe and stops, with no
        // scrollbar beside it. A settings screen that coasts was the one
        // screen in the app that did not behave like the phone it is on.
        PagedColumn(modifier = Modifier.weight(1f)) {
            item {
                SettingRow(
                    label = stringResource(R.string.settings_microphone),
                    value = stringResource(settings.audioSource.label),
                    onClick = { opened = Opened.MICROPHONE },
                )
            }
            item {
                SettingRow(
                    label = stringResource(R.string.settings_sureness),
                    value = stringResource(R.string.settings_threshold_value, settings.threshold.toString()),
                    onClick = { opened = Opened.SURENESS },
                )
            }
            item {
                SettingRow(
                    label = stringResource(R.string.settings_low_sounds),
                    value = highPassText(settings.highPass),
                    warning = if (settings.highPass > 0) stringResource(R.string.settings_low_sounds_warning) else null,
                    onClick = { opened = Opened.LOW_SOUNDS },
                )
            }
            item {
                SettingRow(
                    label = stringResource(R.string.settings_location),
                    value = if (settings.manualLocation) {
                        settings.manualLocationValue
                    } else {
                        stringResource(R.string.settings_location_phone)
                    },
                    warning = if (settings.manualLocation && !settings.manualLocationIsValid) {
                        stringResource(R.string.error_invalid_GPS)
                    } else {
                        null
                    },
                    onClick = { opened = Opened.LOCATION },
                )
            }
            if (DarkMode.ownSwitch(context)) item {
                SwitchRow(
                    label = stringResource(R.string.settings_dark),
                    checked = DarkMode.on,
                    onCheckedChange = { DarkMode.set(context, it) },
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
            item {
                SwitchRow(
                    label = stringResource(R.string.ignore_non_birds),
                    checked = settings.ignoreNonBirds,
                    onCheckedChange = { settings.ignoreNonBirds = it },
                    onOpen = { opened = Opened.BIRDS_ONLY },
                )
            }
            item {
                SwitchRow(
                    label = stringResource(R.string.list_repeats),
                    checked = settings.listRepeats,
                    onCheckedChange = { settings.listRepeats = it },
                    onOpen = { opened = Opened.REPEATS },
                )
            }
            item {
                SwitchRow(
                    label = stringResource(R.string.photo_while_listening),
                    checked = settings.photoWhileListening,
                    onCheckedChange = { settings.photoWhileListening = it },
                    onOpen = { opened = Opened.PHOTO },
                )
            }
            item {
                SwitchRow(
                    label = stringResource(R.string.settings_notification_sound),
                    checked = settings.notificationSound,
                    onCheckedChange = { settings.notificationSound = it },
                )
            }
            item {
                SwitchRow(
                    label = stringResource(R.string.save_wav),
                    checked = settings.saveWav,
                    onCheckedChange = { settings.saveWav = it },
                    onOpen = { opened = Opened.SAVE_WAV },
                )
            }
            // Both of these act on the recordings, so neither is offered when there are none
            // to act on. A switch that is on and does nothing is worse than no switch.
            if (settings.saveWav) {
                item {
                    SwitchRow(
                        label = stringResource(R.string.show_spectrogram),
                        checked = settings.showSpectrogram,
                        onCheckedChange = { settings.showSpectrogram = it },
                        onOpen = { opened = Opened.SPECTROGRAM },
                    )
                }
                item {
                    SwitchRow(
                        label = stringResource(R.string.clear_recordings),
                        checked = settings.clearRecordings,
                        onCheckedChange = { settings.clearRecordings = it },
                    )
                }
            }
            item {
                SwitchRow(
                    label = stringResource(R.string.bluetooth_connection),
                    checked = settings.bluetooth,
                    onCheckedChange = { settings.bluetooth = it },
                    onOpen = { opened = Opened.BLUETOOTH },
                )
            }
            item {
                SwitchRow(
                    label = stringResource(R.string.share_place),
                    checked = settings.sharePlace,
                    onCheckedChange = { settings.sharePlace = it },
                    onOpen = { opened = Opened.SHARE_PLACE },
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
            item {

                // The names the birds are read out under. Not "Language": the app's own words
                // still follow the phone, and this is the only thing the row changes.
                SettingRow(
                    label = stringResource(R.string.bird_names),
                    value = birdNames,
                    onClick = onChooseLanguage,
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
            item {

                // A heading groups them; the labels carry the rest. A row that needs a
                // paragraph has the wrong label.
                SectionHeading(stringResource(R.string.log_heading))
            }
            item {
                ActionRow(label = stringResource(R.string.export_log), onClick = onExportLog)
            }
            item {
                ActionRow(label = stringResource(R.string.save_backup), onClick = onSaveBackup)
            }
            item {
                // Restoring replaces the log rather than merging into it, so it asks the same
                // way deleting does: the row itself, not a dialog.
                ConfirmingRow(
                    label = R.string.restore_backup,
                    armedLabel = R.string.restore_backup_confirm,
                    onConfirmed = onRestoreBackup,
                )
            }
            item {
                DeleteRow(onConfirmed = onDeleteLog)
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
            item {

                // Resetting throws away every choice on this screen, so it asks the way
                // deleting the log does. A button here and a row there were two shapes for
                // one kind of action, on one screen.
                ConfirmingRow(
                    label = R.string.settings_reset,
                    armedLabel = R.string.settings_reset_confirm,
                    onConfirmed = settings::reset,
                )
            }
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        if (logGone) UndoStrip(stringResource(R.string.deleted_log), onUndo = onUndoLog)
        DestinationRowCompose(current = Destination.SETTINGS)
    }
}

/** The settings a press opens. An enum, so the open one survives a turn and process death. */
private enum class Opened {
    MICROPHONE, SURENESS, LOW_SOUNDS, LOCATION,
    BIRDS_ONLY, REPEATS, PHOTO, SAVE_WAV, SPECTROGRAM, BLUETOOTH, SHARE_PLACE,
}

@Composable
private fun highPassText(hertz: Int): String =
    if (hertz == 0) stringResource(R.string.settings_off)
    else stringResource(R.string.settings_highpass_value, hertz.toString())

@Composable
private fun OpenedSetting(opened: Opened, settings: Settings, onDismiss: () -> Unit) {
    @Composable
    fun onOff(@StringRes title: Int, @StringRes explanation: Int, on: Boolean, set: (Boolean) -> Unit) {
        ChoiceDialog(
            title = stringResource(title),
            explanation = stringResource(explanation),
            options = listOf(stringResource(R.string.settings_off), stringResource(R.string.settings_on)),
            selected = if (on) 1 else 0,
            onSelect = { set(it == 1) },
            onDismiss = onDismiss,
            perRow = 2,
        )
    }
    when (opened) {
        Opened.MICROPHONE -> ChoiceDialog(
            title = stringResource(R.string.settings_microphone),
            technical = stringResource(R.string.settings_audiosource),
            explanation = stringResource(R.string.summary_settings_audiosource),
            options = AudioSource.entries.map { stringResource(it.label) },
            selected = settings.audioSource.ordinal,
            onSelect = { settings.audioSource = AudioSource.entries[it] },
            onDismiss = onDismiss,
        )
        Opened.SURENESS -> ChoiceDialog(
            title = stringResource(R.string.settings_sureness),
            technical = stringResource(R.string.settings_threshold),
            explanation = stringResource(R.string.summary_settings_threshold),
            options = THRESHOLD_STEPS.map { stringResource(R.string.settings_threshold_value, it.toString()) },
            selected = THRESHOLD_STEPS.indexOf(settings.threshold),
            onSelect = { settings.threshold = THRESHOLD_STEPS[it] },
            onDismiss = onDismiss,
            perRow = 4,
        )
        Opened.LOW_SOUNDS -> ChoiceDialog(
            title = stringResource(R.string.settings_low_sounds),
            technical = stringResource(R.string.settings_highpass),
            explanation = stringResource(R.string.summary_settings_highpass),
            options = HIGH_PASS_STEPS.map { highPassText(it) },
            selected = HIGH_PASS_STEPS.indexOf(settings.highPass),
            onSelect = { settings.highPass = HIGH_PASS_STEPS[it] },
            onDismiss = onDismiss,
            perRow = 3,
        )
        Opened.LOCATION -> LocationDialog(settings, onDismiss)
        Opened.BIRDS_ONLY -> onOff(R.string.ignore_non_birds, R.string.summary_ignore_non_birds, settings.ignoreNonBirds) { settings.ignoreNonBirds = it }
        Opened.REPEATS -> onOff(R.string.list_repeats, R.string.summary_list_repeats, settings.listRepeats) { settings.listRepeats = it }
        Opened.PHOTO -> onOff(R.string.photo_while_listening, R.string.summary_photo_while_listening, settings.photoWhileListening) { settings.photoWhileListening = it }
        Opened.SAVE_WAV -> onOff(R.string.save_wav, R.string.summary_save_wav, settings.saveWav) { settings.saveWav = it }
        Opened.SPECTROGRAM -> onOff(R.string.show_spectrogram, R.string.summary_show_spectrogram, settings.showSpectrogram) { settings.showSpectrogram = it }
        Opened.BLUETOOTH -> onOff(R.string.bluetooth_connection, R.string.summary_bluetooth_connection, settings.bluetooth) { settings.bluetooth = it }
        Opened.SHARE_PLACE -> onOff(R.string.share_place, R.string.summary_share_place, settings.sharePlace) { settings.sharePlace = it }
    }
}

/**
 * Clearing the log cannot be undone, so it asks first - but on the row itself rather than
 * in a dialog. A dialog is two full-panel repaints to ask one question; this is one row
 * changing what it says. The row stays armed, with no timer, until the next other touch,
 * Back or leaving the screen; Back only disarms it.
 */
@Composable
private fun DeleteRow(onConfirmed: () -> Unit) =
    ConfirmingRow(R.string.delete_log, R.string.delete_log_confirm, onConfirmed)

/** A row that asks once. See the note above DeleteRow for why this is not a dialog. */
@Composable
private fun ConfirmingRow(label: Int, armedLabel: Int, onConfirmed: () -> Unit) {
    var armed by rememberArmedFlag()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (armed) {
                    armed = false
                    onConfirmed()
                } else {
                    armed = true
                }
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        RowName(
            text = stringResource(if (armed) armedLabel else label),
            fontWeight = if (armed) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

/**
 * The only heading this app draws. The listening screen wants every pixel and says what it
 * is by what is on it; a settings list does not, and without a name at the top the "i" in
 * the corner has nothing to sit beside.
 */
@Composable
private fun BarButton(@DrawableRes icon: Int, @StringRes description: Int, onClick: () -> Unit) {
    // A 22dp mark in a 48dp target, the same three numbers as every other app of this shop.
    // What stood here was a 24dp Image with clickable hung off it -- half the target.
    Box(
        modifier = Modifier.size(48.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = stringResource(description),
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun ActionRow(label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        RowName(label)
    }
}

/** A heading over a group of rows, so a list of verbs reads as being about one thing. */
@Composable
private fun SectionHeading(text: String) {
    TextMMD(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}
