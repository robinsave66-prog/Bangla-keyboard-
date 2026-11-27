package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ime.layout.AlternateKey
import com.example.ime.layout.BanglaLayouts
import com.example.ime.layout.EnglishLayouts
import com.example.ime.layout.KeyAction
import com.example.ime.layout.KeySpec
import com.example.ime.layout.KeyboardPage
import com.example.ime.prefs.KeyboardSettings
import com.example.ime.ui.BanglaKeyboardView
import com.example.ui.ImeStatus
import com.example.ui.theme.NotoBengaliFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupAndTestScreen(
    imeStatus: ImeStatus,
    settings: KeyboardSettings,
    previewPage: KeyboardPage,
    playgroundText: String,
    onSelectPreviewPage: (KeyboardPage) -> Unit,
    onPlaygroundTextChange: (String) -> Unit,
    onAppendToPlayground: (String) -> Unit,
    onBackspacePlayground: () -> Unit,
    onRefreshStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var livePage by remember(previewPage) { mutableStateOf(previewPage) }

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
            // Hero Header Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ক",
                            fontFamily = NotoBengaliFontFamily,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bangla Keyboard",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "System-wide Bengali & English IME with 4 exact layouts",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Activation Steps Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "System Activation",
                        style = MaterialTheme.typography.titleMedium
                    )

                    StatusStepRow(
                        stepNumber = "1",
                        title = "Enable in On-Screen Keyboard",
                        subtitle = if (imeStatus.isEnabledInSystem) {
                            "Enabled in Android Settings"
                        } else {
                            "Turn on Bangla Keyboard in Languages & input"
                        },
                        completed = imeStatus.isEnabledInSystem,
                        buttonText = if (imeStatus.isEnabledInSystem) "Manage" else "Enable",
                        buttonTag = "enable_ime_button",
                        icon = Icons.Rounded.Settings,
                        onClick = {
                            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    )

                    StatusStepRow(
                        stepNumber = "2",
                        title = "Select as Active Keyboard",
                        subtitle = if (imeStatus.isSelectedAsDefault) {
                            "Currently active across all apps"
                        } else {
                            "Choose Bangla Keyboard as your input method"
                        },
                        completed = imeStatus.isSelectedAsDefault,
                        buttonText = if (imeStatus.isSelectedAsDefault) "Switch" else "Select",
                        buttonTag = "select_ime_button",
                        icon = Icons.Rounded.SwapHoriz,
                        onClick = {
                            val imm = context.getSystemService(InputMethodManager::class.java)
                            imm?.showInputMethodPicker()
                        }
                    )

                    OutlinedButton(
                        onClick = onRefreshStatus,
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("refresh_ime_status_button")
                    ) {
                        Text("Refresh Status")
                    }
                }
            }

            // Live Test Playground & 4-Page Inspector
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Live Keyboard Test & 4-Page Inspector",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tap any key below or tap the text box to test the system IME",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Keyboard,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedTextField(
                        value = playgroundText,
                        onValueChange = onPlaygroundTextChange,
                        label = { Text("Test typing (বাংলা / English)") },
                        textStyle = TextStyle(
                            fontFamily = NotoBengaliFontFamily,
                            fontSize = 17.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("playground_input"),
                        minLines = 2,
                        maxLines = 4
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssistChip(
                            onClick = { onPlaygroundTextChange("") },
                            label = { Text("Clear Text") },
                            modifier = Modifier.testTag("clear_playground_button")
                        )
                        AssistChip(
                            onClick = { onPlaygroundTextChange("বাংলাদেশ ১২৩৪৫৬৭৮৯০") },
                            label = { Text("Sample: বাংলাদেশ") }
                        )
                    }

                    // Page Selector Chips
                    val pageOptions = listOf(
                        KeyboardPage.BANGLA_PAGE_1 to "Page 1",
                        KeyboardPage.BANGLA_PAGE_2 to "Page 2 (Shift)",
                        KeyboardPage.BANGLA_PAGE_3 to "Page 3 (১২৩)",
                        KeyboardPage.BANGLA_PAGE_4 to "Page 4 (#+=)",
                        KeyboardPage.ENGLISH_LOWER to "English"
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pageOptions.forEach { (page, label) ->
                            FilterChip(
                                selected = livePage == page,
                                onClick = {
                                    livePage = page
                                    onSelectPreviewPage(page)
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("inspector_chip_${page.name.lowercase()}")
                            )
                        }
                    }

                    // Embedded live interactive BanglaKeyboardView
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(settings.toPalette().keyboardBackground),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("live_keyboard_preview")
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                BanglaKeyboardView(ctx).apply {
                                    setInteractivePreviewMode(true)
                                }
                            },
                            update = { view ->
                                val spec = when (livePage) {
                                    KeyboardPage.BANGLA_PAGE_1,
                                    KeyboardPage.BANGLA_PAGE_2,
                                    KeyboardPage.BANGLA_PAGE_3,
                                    KeyboardPage.BANGLA_PAGE_4 -> BanglaLayouts.forPage(livePage, settings.showNumberRow)
                                    else -> EnglishLayouts.forPage(livePage, settings.showNumberRow)
                                }
                                view.setThemePalette(settings.toPalette())
                                view.setKeyboardLayout(spec)
                                view.listener = object : BanglaKeyboardView.Listener {
                                    override fun onKeyPressed(key: KeySpec) {
                                        when (key.action) {
                                            KeyAction.CHARACTER -> {
                                                onAppendToPlayground(key.commitText)
                                                if (livePage == KeyboardPage.BANGLA_PAGE_2) {
                                                    livePage = KeyboardPage.BANGLA_PAGE_1
                                                } else if (livePage == KeyboardPage.ENGLISH_UPPER) {
                                                    livePage = KeyboardPage.ENGLISH_LOWER
                                                }
                                            }
                                            KeyAction.SPACE -> onAppendToPlayground(" ")
                                            KeyAction.ENTER -> onAppendToPlayground("\n")
                                            KeyAction.BACKSPACE -> onBackspacePlayground()
                                            KeyAction.SHIFT -> {
                                                livePage = key.targetPage ?: livePage
                                            }
                                            KeyAction.SWITCH_PAGE -> {
                                                key.targetPage?.let { livePage = it }
                                            }
                                            KeyAction.EMOJI -> onAppendToPlayground("😊")
                                        }
                                    }

                                    override fun onAlternateSelected(alternate: AlternateKey) {
                                        onAppendToPlayground(alternate.commitText)
                                    }

                                    override fun onGlobePressed() {
                                        livePage = if (livePage.name.startsWith("BANGLA")) {
                                            KeyboardPage.ENGLISH_LOWER
                                        } else {
                                            KeyboardPage.BANGLA_PAGE_1
                                        }
                                    }

                                    override fun onGlobeLongPressed() {}
                                    override fun onMicPressed() {}
                                    override fun onShiftDoubleTapped() {
                                        if (livePage == KeyboardPage.ENGLISH_LOWER || livePage == KeyboardPage.ENGLISH_UPPER) {
                                            livePage = KeyboardPage.ENGLISH_CAPS
                                        } else if (livePage == KeyboardPage.ENGLISH_CAPS) {
                                            livePage = KeyboardPage.ENGLISH_LOWER
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Offline & Privacy Pledge
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Privacy guaranteed",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "100% Offline Typing & Local Privacy: Your keystrokes, learned words, and clipboard never leave your device. Password fields are never logged or suggested.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatusStepRow(
    stepNumber: String,
    title: String,
    subtitle: String,
    completed: Boolean,
    buttonText: String,
    buttonTag: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    if (completed) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            if (completed) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Completed",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = stepNumber,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (completed) {
            FilledTonalButton(
                onClick = onClick,
                modifier = Modifier.testTag(buttonTag)
            ) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(buttonText)
            }
        } else {
            Button(
                onClick = onClick,
                modifier = Modifier.testTag(buttonTag)
            ) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(buttonText)
            }
        }
    }
}
