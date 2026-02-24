package com.zorindisplays.baccarat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.zorindisplays.baccarat.model.HistoryStorageImpl
import com.zorindisplays.baccarat.model.Settings
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.i18n.stringsFor
import com.zorindisplays.baccarat.ui.screens.CloseTableScreen
import com.zorindisplays.baccarat.ui.screens.MainScreen
import com.zorindisplays.baccarat.ui.screens.MenuItem
import com.zorindisplays.baccarat.ui.screens.MenuScreen
import com.zorindisplays.baccarat.ui.screens.StubScreen
import com.zorindisplays.baccarat.ui.screens.UpgradeScreen
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import com.zorindisplays.baccarat.ui.theme.BaccaratThemeProvider
import com.zorindisplays.baccarat.ui.theme.tokensForScheme

private sealed class Screen {
    data object Main : Screen()
    data object Menu : Screen()
    data object CloseTable : Screen()
    data object Upgrade : Screen()
    data class Stub(val title: String) : Screen()
}

@Composable
fun App() {
    val context = LocalContext.current
    val storage = remember { HistoryStorageImpl(context) }

    var settings by remember { mutableStateOf(Settings()) }
    var screen by remember { mutableStateOf<Screen>(Screen.Main) }

    LaunchedEffect(Unit) {
        settings = storage.loadSettings() ?: Settings()
    }

    val tokens = remember(settings.colorScheme) { tokensForScheme(settings.colorScheme) }
    val strings = remember(settings.language) { stringsFor(settings.language) }

    BaccaratThemeProvider(tokens) {
        CompositionLocalProvider(LocalStrings provides strings) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(BaccaratTheme.colors.screenBackground)
            ) {
                when (val s = screen) {
                    Screen.Main -> {
                        MainScreen(
                            settings = settings,
                            onOpenMenu = { screen = Screen.Menu } // ✅ добавим параметр
                        )
                    }
                    Screen.Menu -> {
                        MenuScreen(
                            onExit = { screen = Screen.Main },
                            onOpen = { item ->
                                screen = when (item) {
                                    MenuItem.CloseTable -> Screen.CloseTable
                                    MenuItem.Demo      -> Screen.Stub("DEMO")
                                    MenuItem.History   -> Screen.Stub("HISTORY")
                                    MenuItem.Settings  -> Screen.Stub("SETTINGS")
                                    MenuItem.Upgrade   -> Screen.Upgrade
                                    MenuItem.Exit      -> Screen.Main
                                }
                            }
                        )
                    }
                    Screen.CloseTable -> {
                        CloseTableScreen(onExitToGame = { screen = Screen.Main })
                    }
                    Screen.Upgrade -> {
                        UpgradeScreen(onExit = { screen = Screen.Menu })
                    }
                    is Screen.Stub -> {
                        StubScreen(
                            title = s.title,
                            onExit = { screen = Screen.Menu }
                        )
                    }
                }
            }
        }
    }
}