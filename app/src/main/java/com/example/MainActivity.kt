package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupAndTestScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.theme.BanglaKeyboardTheme

enum class AppTab(val label: String, val icon: ImageVector, val tag: String) {
    SETUP("Setup & Test", Icons.Rounded.Keyboard, "tab_setup"),
    THEMES("Themes", Icons.Rounded.Palette, "tab_themes"),
    SETTINGS("Settings", Icons.Rounded.Tune, "tab_settings")
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val startTabName = intent?.getStringExtra(EXTRA_START_TAB)
        val initialTab = when (startTabName) {
            TAB_SETTINGS -> AppTab.SETTINGS
            TAB_THEMES -> AppTab.THEMES
            else -> AppTab.SETUP
        }

        setContent {
            BanglaKeyboardTheme {
                BanglaKeyboardCompanionApp(
                    viewModel = viewModel,
                    initialTab = initialTab
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshSystemStatus()
    }

    companion object {
        const val EXTRA_START_TAB = "start_tab"
        const val TAB_SETTINGS = "settings"
        const val TAB_THEMES = "themes"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BanglaKeyboardCompanionApp(
    viewModel: MainViewModel,
    initialTab: AppTab = AppTab.SETUP
) {
    var activeTab by rememberSaveable { mutableStateOf(initialTab) }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val imeStatus by viewModel.imeStatus.collectAsStateWithLifecycle()
    val previewPage by viewModel.previewPage.collectAsStateWithLifecycle()
    val playgroundText by viewModel.playgroundText.collectAsStateWithLifecycle()

    if (activeTab != AppTab.SETUP) {
        BackHandler { activeTab = AppTab.SETUP }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(activeTab.label) },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        AppTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                when (activeTab) {
                    AppTab.SETUP -> SetupAndTestScreen(
                        imeStatus = imeStatus,
                        settings = settings,
                        previewPage = previewPage,
                        playgroundText = playgroundText,
                        onSelectPreviewPage = viewModel::setPreviewPage,
                        onPlaygroundTextChange = viewModel::updatePlaygroundText,
                        onAppendToPlayground = viewModel::appendToPlayground,
                        onBackspacePlayground = viewModel::backspacePlayground,
                        onRefreshStatus = viewModel::refreshSystemStatus,
                        modifier = Modifier.weight(1f)
                    )
                    AppTab.THEMES -> ThemesScreen(
                        settings = settings,
                        onSelectPreset = viewModel::setThemePreset,
                        onCustomBgColor = viewModel::setCustomBgColor,
                        onCustomKeyColor = viewModel::setCustomKeyColor,
                        onCustomTextColor = viewModel::setCustomTextColor,
                        onCornerRadiusChange = viewModel::setCornerRadius,
                        onKeySpacingChange = viewModel::setKeySpacing,
                        onFontSizeChange = viewModel::setFontSize,
                        onHeightMultiplierChange = viewModel::setHeightMultiplier,
                        modifier = Modifier.weight(1f)
                    )
                    AppTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        imeStatus = imeStatus,
                        onDefaultLanguageChange = viewModel::setDefaultLanguage,
                        onBanglaEnabledChange = viewModel::setBanglaEnabled,
                        onEnglishEnabledChange = viewModel::setEnglishEnabled,
                        onShowNumberRowChange = viewModel::setShowNumberRow,
                        onShowSuggestionsChange = viewModel::setShowSuggestions,
                        onAutocorrectChange = viewModel::setAutocorrectEnabled,
                        onAutoCapsChange = viewModel::setAutoCapitalizeEnglish,
                        onVibrationChange = viewModel::setVibrationEnabled,
                        onVibrationDurationChange = viewModel::setVibrationDuration,
                        onSoundChange = viewModel::setSoundEnabled,
                        onSoundVolumeChange = viewModel::setSoundVolume,
                        onClipboardEnabledChange = viewModel::setClipboardHistoryEnabled,
                        onClearClipboard = viewModel::clearClipboardHistory,
                        onClearLearnedWords = viewModel::clearLearnedWords,
                        onRefreshStatus = viewModel::refreshSystemStatus,
                        onResetDefaults = viewModel::resetAllSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
