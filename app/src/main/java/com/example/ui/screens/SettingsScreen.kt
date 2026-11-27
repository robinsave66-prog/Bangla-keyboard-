package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ime.layout.KeyboardLanguage
import com.example.ime.prefs.KeyboardSettings
import com.example.ui.ImeStatus
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: KeyboardSettings,
    imeStatus: ImeStatus,
    onDefaultLanguageChange: (KeyboardLanguage) -> Unit,
    onBanglaEnabledChange: (Boolean) -> Unit,
    onEnglishEnabledChange: (Boolean) -> Unit,
    onShowNumberRowChange: (Boolean) -> Unit,
    onShowSuggestionsChange: (Boolean) -> Unit,
    onAutocorrectChange: (Boolean) -> Unit,
    onAutoCapsChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onVibrationDurationChange: (Int) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onClipboardEnabledChange: (Boolean) -> Unit,
    onClearClipboard: () -> Unit,
    onClearLearnedWords: () -> Unit,
    onRefreshStatus: () -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onRefreshStatus()
        statusBanner = if (granted) "Voice typing microphone permission granted." else "Microphone permission denied."
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset to Default Settings?") },
            text = {
                Text("This restores the Dark Grey reference theme, layout options, feedback preferences, and dimensions back to defaults.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDefaults()
                        showResetDialog = false
                        statusBanner = "Settings reset to defaults."
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (statusBanner != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusBanner!!,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Languages
            SettingsSectionCard(title = "Languages") {
                Text(
                    text = "Default Keyboard Language",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KeyboardLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = settings.defaultLanguage == lang,
                            onClick = { onDefaultLanguageChange(lang) },
                            label = { Text(lang.label) },
                            modifier = Modifier.testTag("default_lang_${lang.code}")
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SwitchRow(
                    title = "Enable Bangla (বাংলা)",
                    subtitle = "4-page exact Bengali Unicode keyboard",
                    checked = settings.banglaEnabled,
                    testTag = "switch_bangla_enabled",
                    onCheckedChange = onBanglaEnabledChange
                )
                SwitchRow(
                    title = "Enable English (QWERTY)",
                    subtitle = "Switch anytime using the Globe key",
                    checked = settings.englishEnabled,
                    testTag = "switch_english_enabled",
                    onCheckedChange = onEnglishEnabledChange
                )
            }

            // Typing & Suggestions
            SettingsSectionCard(title = "Typing & Layout") {
                SwitchRow(
                    title = "Dedicated Number Row",
                    subtitle = "Show ১–০ / 1–0 row above the top letter row",
                    checked = settings.showNumberRow,
                    testTag = "switch_number_row",
                    onCheckedChange = onShowNumberRowChange
                )
                SwitchRow(
                    title = "Word Suggestions Bar",
                    subtitle = "Offline Bangla & English next-word predictions",
                    checked = settings.showSuggestions,
                    testTag = "switch_suggestions",
                    onCheckedChange = onShowSuggestionsChange
                )
                SwitchRow(
                    title = "Autocorrection",
                    subtitle = "Automatically correct misspelled words on Space",
                    checked = settings.autocorrectEnabled,
                    testTag = "switch_autocorrect",
                    onCheckedChange = onAutocorrectChange
                )
                SwitchRow(
                    title = "Auto-Capitalization (English)",
                    subtitle = "Capitalize the first word of each English sentence",
                    checked = settings.autoCapitalizeEnglish,
                    testTag = "switch_auto_caps",
                    onCheckedChange = onAutoCapsChange
                )
            }

            // Sound & Haptics
            SettingsSectionCard(title = "Sound & Haptic Feedback") {
                SwitchRow(
                    title = "Vibrate on Keypress",
                    subtitle = "Tactile feedback when pressing keys",
                    checked = settings.vibrationEnabled,
                    testTag = "switch_vibration",
                    onCheckedChange = onVibrationChange
                )
                if (settings.vibrationEnabled) {
                    Text(
                        text = "Vibration Strength: ${settings.vibrationDurationMs} ms",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = settings.vibrationDurationMs.toFloat(),
                        onValueChange = { onVibrationDurationChange(it.roundToInt()) },
                        valueRange = 5f..45f
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SwitchRow(
                    title = "Keypress Sound",
                    subtitle = "Play subtle click sound on key tap",
                    checked = settings.soundEnabled,
                    testTag = "switch_sound",
                    onCheckedChange = onSoundChange
                )
                if (settings.soundEnabled) {
                    Text(
                        text = "Sound Volume: ${(settings.soundVolume * 100).roundToInt()}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = settings.soundVolume,
                        onValueChange = onSoundVolumeChange,
                        valueRange = 0.1f..1.0f
                    )
                }
            }

            // Voice & Clipboard Privacy
            SettingsSectionCard(title = "Voice Typing & Privacy") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Voice Typing Microphone", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = if (imeStatus.hasMicPermission) "Permission granted" else "Grant permission for inline voice typing",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        enabled = !imeStatus.hasMicPermission,
                        modifier = Modifier.testTag("grant_mic_button")
                    ) {
                        Text(if (imeStatus.hasMicPermission) "Granted" else "Allow")
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SwitchRow(
                    title = "Clipboard History",
                    subtitle = "Store copied text locally (never captures password fields)",
                    checked = settings.clipboardHistoryEnabled,
                    testTag = "switch_clipboard_history",
                    onCheckedChange = onClipboardEnabledChange
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            onClearClipboard()
                            statusBanner = "Clipboard history cleared."
                        },
                        modifier = Modifier.testTag("clear_clipboard_button")
                    ) {
                        Text("Clear Clipboard")
                    }
                    OutlinedButton(
                        onClick = {
                            onClearLearnedWords()
                            statusBanner = "Learned personal words cleared."
                        },
                        modifier = Modifier.testTag("clear_learned_words_button")
                    ) {
                        Text("Clear Learned Words")
                    }
                }
            }

            // Reset to Defaults
            Button(
                onClick = { showResetDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("reset_defaults_button")
            ) {
                Text("Reset to Default Settings", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
