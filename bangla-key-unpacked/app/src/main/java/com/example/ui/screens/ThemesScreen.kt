package com.example.ui.screens

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ime.layout.BanglaLayouts
import com.example.ime.prefs.KeyboardSettings
import com.example.ime.theme.KeyboardThemePalette
import com.example.ime.theme.KeyboardThemePreset
import com.example.ime.ui.BanglaKeyboardView
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemesScreen(
    settings: KeyboardSettings,
    onSelectPreset: (KeyboardThemePreset) -> Unit,
    onCustomBgColor: (Int?) -> Unit,
    onCustomKeyColor: (Int?) -> Unit,
    onCustomTextColor: (Int?) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onKeySpacingChange: (Float) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onHeightMultiplierChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePalette = settings.toPalette()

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
            // Live Theme Preview
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Live Theme Preview",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(activePalette.keyboardBackground),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                BanglaKeyboardView(ctx).apply {
                                    setInteractivePreviewMode(true)
                                }
                            },
                            update = { view ->
                                view.setThemePalette(activePalette)
                                view.setKeyboardLayout(BanglaLayouts.forPage(com.example.ime.layout.KeyboardPage.BANGLA_PAGE_1, settings.showNumberRow))
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 5 Theme Presets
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
                        text = "Theme Presets",
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KeyboardThemePreset.entries.forEach { preset ->
                            val preview = KeyboardThemePalette.forPreset(preset)
                            val isSelected = settings.themePreset == preset
                            ThemePresetTile(
                                preset = preset,
                                bgColor = Color(preview.keyboardBackground),
                                keyColor = Color(preview.keyBackground),
                                textColor = Color(preview.keyTextColor),
                                selected = isSelected,
                                onClick = { onSelectPreset(preset) }
                            )
                        }
                    }
                }
            }

            // Custom Colors
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Custom Colors",
                        style = MaterialTheme.typography.titleMedium
                    )
                    ColorSwatchRow(
                        label = "Keyboard Background",
                        selectedColor = settings.customBgColor,
                        swatches = listOf(
                            AndroidColor.parseColor("#343436"),
                            AndroidColor.parseColor("#0A0A0C"),
                            AndroidColor.parseColor("#0F172A"),
                            AndroidColor.parseColor("#1E1B2E"),
                            AndroidColor.parseColor("#ECEFF4"),
                            AndroidColor.parseColor("#1B262C")
                        ),
                        onSelect = onCustomBgColor
                    )
                    ColorSwatchRow(
                        label = "Key Background",
                        selectedColor = settings.customKeyColor,
                        swatches = listOf(
                            AndroidColor.parseColor("#717171"),
                            AndroidColor.parseColor("#222226"),
                            AndroidColor.parseColor("#1E293B"),
                            AndroidColor.parseColor("#2E2A45"),
                            AndroidColor.parseColor("#FFFFFF"),
                            AndroidColor.parseColor("#0F4C75")
                        ),
                        onSelect = onCustomKeyColor
                    )
                    ColorSwatchRow(
                        label = "Character & Icon Color",
                        selectedColor = settings.customTextColor,
                        swatches = listOf(
                            AndroidColor.WHITE,
                            AndroidColor.parseColor("#FDE047"),
                            AndroidColor.parseColor("#38BDF8"),
                            AndroidColor.parseColor("#34D399"),
                            AndroidColor.parseColor("#181A1F"),
                            AndroidColor.parseColor("#FDA4AF")
                        ),
                        onSelect = onCustomTextColor
                    )
                }
            }

            // Size & Shape Customization
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Dimensions & Typography",
                        style = MaterialTheme.typography.titleMedium
                    )
                    LabeledSlider(
                        label = "Keyboard Height",
                        valueText = "${(settings.heightMultiplier * 100).roundToInt()}%",
                        value = settings.heightMultiplier,
                        valueRange = 0.80f..1.25f,
                        testTag = "slider_keyboard_height",
                        onValueChange = onHeightMultiplierChange
                    )
                    LabeledSlider(
                        label = "Key Corner Radius",
                        valueText = "${settings.cornerRadiusDp.roundToInt()} dp",
                        value = settings.cornerRadiusDp,
                        valueRange = 2f..16f,
                        testTag = "slider_corner_radius",
                        onValueChange = onCornerRadiusChange
                    )
                    LabeledSlider(
                        label = "Key Spacing",
                        valueText = "${settings.keySpacingDp.roundToInt()} dp",
                        value = settings.keySpacingDp,
                        valueRange = 2f..9f,
                        testTag = "slider_key_spacing",
                        onValueChange = onKeySpacingChange
                    )
                    LabeledSlider(
                        label = "Font Size",
                        valueText = "${settings.fontSizeSp.roundToInt()} sp",
                        value = settings.fontSizeSp,
                        valueRange = 16f..26f,
                        testTag = "slider_font_size",
                        onValueChange = onFontSizeChange
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ThemePresetTile(
    preset: KeyboardThemePreset,
    bgColor: Color,
    keyColor: Color,
    textColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(10.dp)
            .testTag("theme_preset_${preset.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(width = 88.dp, height = 46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("ক", "খ", "গ").forEach { glyph ->
                    Box(
                        modifier = Modifier
                            .size(width = 22.dp, height = 28.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(keyColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = glyph, color = textColor, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = preset.displayName,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorSwatchRow(
    label: String,
    selectedColor: Int?,
    swatches: List<Int>,
    onSelect: (Int?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            if (selectedColor != null) {
                TextButton(onClick = { onSelect(null) }) {
                    Text("Use Preset")
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            swatches.forEach { colorInt ->
                val isSelected = selectedColor == colorInt
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(colorInt))
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                        .clickable { onSelect(colorInt) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected color",
                            tint = if (colorInt == AndroidColor.WHITE) Color.Black else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
