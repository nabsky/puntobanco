package com.zorindisplays.baccarat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import com.zorindisplays.baccarat.model.ColorScheme
import com.zorindisplays.baccarat.model.HistoryStorageImpl
import com.zorindisplays.baccarat.model.Language
import com.zorindisplays.baccarat.model.Settings
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.i18n.stringsFor
import com.zorindisplays.baccarat.ui.screens.CloseTableScreen
import com.zorindisplays.baccarat.ui.screens.MainScreen
import com.zorindisplays.baccarat.ui.screens.MenuItem
import com.zorindisplays.baccarat.ui.screens.MenuScreen
import com.zorindisplays.baccarat.ui.screens.SettingsScreen
import com.zorindisplays.baccarat.ui.screens.StubScreen
import com.zorindisplays.baccarat.ui.screens.UpgradeScreen
import com.zorindisplays.baccarat.ui.theme.BaccaratThemeProvider
import com.zorindisplays.baccarat.ui.theme.tokensForScheme

private sealed class Screen {
    data object Main : Screen()
    data object Menu : Screen()
    data object CloseTable : Screen()
    data object Settings : Screen()
    data object Upgrade : Screen()
    data class Stub(val title: String) : Screen()
    data class History(val playbackEntry: com.zorindisplays.baccarat.model.ShoeHistoryEntry? = null) : Screen()
}

@Composable
fun App() {
    val context = LocalContext.current
    val storage = remember { HistoryStorageImpl(context) }

    var settings by remember { mutableStateOf<Settings?>(null) }
    var screen by remember { mutableStateOf<Screen>(Screen.Main) }
    var demoRequestId by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        settings = storage.loadSettings() ?: Settings()
    }

    val tokens = remember(settings?.colorScheme) { tokensForScheme(settings?.colorScheme ?: ColorScheme.CLASSIC) }
    val strings = remember(settings?.language) { stringsFor(settings?.language ?: Language.EN) }

    val bg = tokens.colors.screenBackgroundBrush
        ?: SolidColor(tokens.colors.screenBackground)

    BaccaratThemeProvider(tokens) {
        CompositionLocalProvider(LocalStrings provides strings) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(bg)
            ) {
                if (settings == null) {
                    // Можно показать сплэш или лоадер
                } else when (screen) {
                    Screen.Main -> MainScreen(
                        settings = settings!!,
                        onOpenMenu = { screen = Screen.Menu },
                        demoRequestId = demoRequestId,
                        onDemoRequestConsumed = { demoRequestId = 0 }
                    )

                    Screen.Menu -> {
                        MenuScreen(
                            onExit = { screen = Screen.Main },
                            onOpen = { item ->
                                when (item) {
                                    MenuItem.CloseTable -> screen = Screen.CloseTable

                                    MenuItem.Demo -> {
                                        demoRequestId++       // ✅ триггер для MainScreen
                                        screen = Screen.Main  // ✅ вернулись в игру
                                    }

                                    MenuItem.History  -> screen = Screen.History(null)
                                    MenuItem.Settings -> screen = Screen.Settings
                                    MenuItem.Upgrade  -> screen = Screen.Upgrade
                                    MenuItem.Exit     -> screen = Screen.Main
                                }
                            },
                            onPlayback = { entry -> screen = Screen.History(entry) }
                        )
                    }

                    Screen.CloseTable -> {
                        CloseTableScreen(onExitToGame = { screen = Screen.Main })
                    }

                    Screen.Upgrade -> {
                        UpgradeScreen(onExit = { screen = Screen.Menu })
                    }

                    Screen.Settings -> {
                        SettingsScreen(
                            initialSettings = settings!!,
                            onSave = { newSettings ->
                                settings = newSettings
                                storage.saveSettings(newSettings)
                                screen = Screen.Menu
                            },
                            onExit = {
                                screen = Screen.Menu
                            }
                        )
                    }

                    is Screen.History -> {
                        val playbackEntry = (screen as Screen.History).playbackEntry
                        if (playbackEntry == null) {
                            com.zorindisplays.baccarat.ui.screens.HistoryScreen(
                                onExit = { screen = Screen.Menu },
                                onPlayback = { entry -> screen = Screen.History(entry) }
                            )
                        } else {
                            MainScreen(
                                settings = settings!!,
                                onOpenMenu = { screen = Screen.Menu },
                                demoRequestId = 0,
                                onDemoRequestConsumed = {},
                                playbackMode = true,
                                playbackHistory = playbackEntry,
                                onExitPlayback = { screen = Screen.History(null) }
                            )
                        }
                    }

                    is Screen.Stub -> {
                        StubScreen(
                            title = (screen as Screen.Stub).title,
                            onExit = { screen = Screen.Menu }
                        )
                    }
                }
            }
        }
    }
}