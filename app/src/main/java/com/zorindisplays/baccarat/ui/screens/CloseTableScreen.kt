package com.zorindisplays.baccarat.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.ui.i18n.LocalStrings
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme

@Composable
fun CloseTableScreen(
    onExitToGame: () -> Unit
) {
    val s = LocalStrings.current

    LaunchedEffect(Unit) {
        KeyBus.events.collect { key ->
            when (key) {
                AndroidKeyEvent.KEYCODE_ESCAPE,
                AndroidKeyEvent.KEYCODE_BACK,
                AndroidKeyEvent.KEYCODE_0,
                AndroidKeyEvent.KEYCODE_ENTER,
                AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> onExitToGame()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BaccaratTheme.colors.screenBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            BasicText(
                text = s.tableClosedTitle,
                style = TextStyle(
                    color = BaccaratTheme.colors.textPrimaryColor,
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Black
                )
            )
            Spacer(Modifier.height(18.dp))
            BasicText(
                text = s.tableClosedSubtitle,
                style = TextStyle(
                    color = BaccaratTheme.colors.textPrimaryColor.copy(alpha = 0.85f),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}