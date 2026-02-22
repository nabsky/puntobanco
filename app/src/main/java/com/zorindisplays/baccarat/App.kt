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
import com.zorindisplays.baccarat.ui.screens.MainScreen
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import com.zorindisplays.baccarat.ui.theme.BaccaratThemeProvider
import com.zorindisplays.baccarat.ui.theme.tokensForScheme

@Composable
fun App() {
    val context = LocalContext.current
    val storage = remember { HistoryStorageImpl(context) }

    var settings by remember { mutableStateOf(Settings()) }

    LaunchedEffect(Unit) {
        settings = storage.loadSettings() ?: Settings()
    }

    val tokens = remember(settings.colorScheme) {
        tokensForScheme(settings.colorScheme)
    }

    val strings = remember(settings.language) {
        stringsFor(settings.language)
    }

    BaccaratThemeProvider(tokens) {
        CompositionLocalProvider(LocalStrings provides strings) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BaccaratTheme.colors.screenBackground)
            ) {
                MainScreen(settings = settings)
            }
        }
    }
}