package com.zorindisplays.baccarat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.zorindisplays.baccarat.model.HistoryStorageImpl
import com.zorindisplays.baccarat.model.Settings
import com.zorindisplays.baccarat.ui.screens.MainScreen
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import com.zorindisplays.baccarat.ui.theme.BaccaratThemeProvider
import com.zorindisplays.baccarat.ui.theme.classicTheme

@Composable
fun App() {
    val tokens = classicTheme()

    val context = LocalContext.current
    val storage = remember { HistoryStorageImpl(context) }

    // грузим один раз, дефолт если нет сохранённых
    var settings by remember { mutableStateOf(Settings()) }

    LaunchedEffect(Unit) {
        settings = storage.loadSettings() ?: Settings()
    }

    BaccaratThemeProvider(tokens) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BaccaratTheme.colors.screenBackground)
        ) {
            MainScreen(settings = settings)
        }
    }
}