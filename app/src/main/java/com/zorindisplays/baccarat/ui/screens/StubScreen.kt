package com.zorindisplays.baccarat.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme

@Composable
fun StubScreen(title: String, onExit: () -> Unit) {
    LaunchedEffect(Unit) {
        KeyBus.events.collect { key ->
            if (key == android.view.KeyEvent.KEYCODE_ESCAPE ||
                key == android.view.KeyEvent.KEYCODE_BACK ||
                key == android.view.KeyEvent.KEYCODE_0
            ) onExit()
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(BaccaratTheme.colors.screenBackground),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.text.BasicText(
            text = title,
            style = TextStyle(color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Bold)
        )
    }
}