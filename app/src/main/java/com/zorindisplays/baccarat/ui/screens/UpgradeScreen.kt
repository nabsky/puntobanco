package com.zorindisplays.baccarat.ui.screens

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zorindisplays.baccarat.BuildConfig
import com.zorindisplays.baccarat.KeyBus
import com.zorindisplays.baccarat.ui.theme.BaccaratTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private enum class UpgradeState { IDLE, DOWNLOADING, ERROR, DONE }
private enum class FocusTarget { EXIT, CODE, UPDATE }

@Composable
fun UpgradeScreen(
    onExit: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val updater = remember { ApkUpdater(context) }

    var code by remember { mutableStateOf("") }
    var state by remember { mutableStateOf(UpgradeState.IDLE) }
    var statusText by remember { mutableStateOf("") }
    var job by remember { mutableStateOf<Job?>(null) }

    var focus by remember { mutableStateOf(FocusTarget.EXIT) } // по умолчанию EXIT

    fun resetUi() {
        state = UpgradeState.IDLE
        statusText = ""
    }

    fun backspace() {
        if (code.isNotEmpty()) code = code.dropLast(1)
    }

    fun clearCode() {
        code = ""
        resetUi()
    }

    fun appendDigit(d: Char) {
        code += d
        resetUi()
    }

    fun doUpdate() {
        val updateCode = code.trim().lowercase()
        if (updateCode.isEmpty()) {
            state = UpgradeState.ERROR
            statusText = "ENTER CODE"
            return
        }

        job?.cancel()
        job = scope.launch {
            try {
                state = UpgradeState.DOWNLOADING
                statusText = "WAIT..."
                val url = "https://nabsky.bitbucket.io/baccarat/$updateCode.apk"
                updater.downloadAndInstall(
                    url = url,
                    fileName = "jp.apk",
                    onProgress = { /* если нужно — проценты */ }
                )
                state = UpgradeState.DONE
                statusText = "STARTING INSTALL..."
            } catch (t: Throwable) {
                state = UpgradeState.ERROR
                statusText = (t.message ?: "ERROR!").uppercase()
            }
        }
    }

    fun nextFocus() {
        focus = when (focus) {
            FocusTarget.EXIT -> FocusTarget.CODE
            FocusTarget.CODE -> FocusTarget.UPDATE
            FocusTarget.UPDATE -> FocusTarget.EXIT
        }
    }

    fun prevFocus() {
        focus = when (focus) {
            FocusTarget.EXIT -> FocusTarget.UPDATE
            FocusTarget.CODE -> FocusTarget.EXIT
            FocusTarget.UPDATE -> FocusTarget.CODE
        }
    }

    fun handleKey(keyCode: Int) {
        // во время загрузки — только выход
        if (state == UpgradeState.DOWNLOADING) {
            when (keyCode) {
                AndroidKeyEvent.KEYCODE_ESCAPE,
                AndroidKeyEvent.KEYCODE_BACK -> onExit()
            }
            return
        }

        when (keyCode) {
            AndroidKeyEvent.KEYCODE_PLUS,
            AndroidKeyEvent.KEYCODE_EQUALS,
            AndroidKeyEvent.KEYCODE_NUMPAD_ADD,
            AndroidKeyEvent.KEYCODE_DPAD_DOWN -> nextFocus()

            AndroidKeyEvent.KEYCODE_MINUS,
            AndroidKeyEvent.KEYCODE_NUMPAD_SUBTRACT,
            AndroidKeyEvent.KEYCODE_DPAD_UP -> prevFocus()

            AndroidKeyEvent.KEYCODE_ESCAPE,
            AndroidKeyEvent.KEYCODE_BACK -> onExit()

            AndroidKeyEvent.KEYCODE_ENTER,
            AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> when (focus) {
                FocusTarget.EXIT -> onExit()
                FocusTarget.UPDATE -> doUpdate()
                FocusTarget.CODE -> Unit
            }

            AndroidKeyEvent.KEYCODE_DEL,
            AndroidKeyEvent.KEYCODE_FORWARD_DEL,
            AndroidKeyEvent.KEYCODE_U -> if (focus == FocusTarget.CODE) backspace()

            AndroidKeyEvent.KEYCODE_N -> if (focus == FocusTarget.CODE) clearCode()

            AndroidKeyEvent.KEYCODE_0 -> if (focus == FocusTarget.CODE) appendDigit('0')
            AndroidKeyEvent.KEYCODE_1 -> if (focus == FocusTarget.CODE) appendDigit('1')
            AndroidKeyEvent.KEYCODE_2 -> if (focus == FocusTarget.CODE) appendDigit('2')
            AndroidKeyEvent.KEYCODE_3 -> if (focus == FocusTarget.CODE) appendDigit('3')
            AndroidKeyEvent.KEYCODE_4 -> if (focus == FocusTarget.CODE) appendDigit('4')
            AndroidKeyEvent.KEYCODE_5 -> if (focus == FocusTarget.CODE) appendDigit('5')
            AndroidKeyEvent.KEYCODE_6 -> if (focus == FocusTarget.CODE) appendDigit('6')
            AndroidKeyEvent.KEYCODE_7 -> if (focus == FocusTarget.CODE) appendDigit('7')
            AndroidKeyEvent.KEYCODE_8 -> if (focus == FocusTarget.CODE) appendDigit('8')
            AndroidKeyEvent.KEYCODE_9 -> if (focus == FocusTarget.CODE) appendDigit('9')
        }
    }

    LaunchedEffect(Unit) {
        KeyBus.events.collect { handleKey(it) }
    }

    // стиль подсветки как в меню/настройках
    val border = BaccaratTheme.colors.textPrimaryColor.copy(alpha = 0.65f)
    val focusedBg = Color(0xFF1FA7FF).copy(alpha = 0.35f)
    val focusedBorder = BaccaratTheme.colors.textPrimaryColor.copy(alpha = 0.95f)

    val versionText = BuildConfig.VERSION_NAME
    val gap = 22.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BaccaratTheme.colors.screenBackground)
            .padding(horizontal = 64.dp, vertical = 56.dp)
    ) {
        Column(Modifier.fillMaxSize()) {

            BasicText(
                text = "UPGRADE",
                style = TextStyle(
                    color = BaccaratTheme.colors.textPrimaryColor,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black
                )
            )

            Spacer(Modifier.height(10.dp))

            BasicText(
                text = "CURRENT VERSION: $versionText",
                style = TextStyle(
                    color = BaccaratTheme.colors.textPrimaryColor.copy(alpha = 0.75f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            )

            Spacer(Modifier.height(26.dp))

            // code panel
            val codeFocused = focus == FocusTarget.CODE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .border(2.dp, if (codeFocused) focusedBorder else border)
                    .background(if (codeFocused) focusedBg else Color.Transparent)
                    .pointerInput(Unit) { detectTapGestures(onTap = { focus = FocusTarget.CODE }) }
                    .padding(horizontal = 22.dp, vertical = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Column {
                    BasicText(
                        text = "ENTER CODE TO RECEIVE AND INSTALL UPDATE",
                        style = TextStyle(
                            color = BaccaratTheme.colors.textPrimaryColor.copy(alpha = 0.80f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                    BasicText(
                        text = if (code.isEmpty()) "" else code,
                        style = TextStyle(
                            color = BaccaratTheme.colors.textPrimaryColor,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            if (statusText.isNotEmpty()) {
                BasicText(
                    text = statusText,
                    style = TextStyle(
                        color = if (state == UpgradeState.ERROR) Color(0xFFFF6B6B) else BaccaratTheme.colors.textPrimaryColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(Modifier.height(18.dp))
            Spacer(Modifier.weight(1f))

// bottom actions (2 buttons одинаковой ширины, без weight)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val buttonW = (maxWidth - gap) / 2

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    ActionButton(
                        title = "UPDATE",
                        subtitle = "START INSTALLATION",
                        focused = focus == FocusTarget.UPDATE,
                        border = border,
                        focusedBg = focusedBg,
                        width = buttonW
                    ) {
                        focus = FocusTarget.UPDATE
                        doUpdate()
                    }

                    ActionButton(
                        title = "EXIT",
                        subtitle = "BACK TO MENU",
                        focused = focus == FocusTarget.EXIT,
                        border = border,
                        focusedBg = focusedBg,
                        width = buttonW
                    ) {
                        focus = FocusTarget.EXIT
                        onExit()
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun ActionButton(
    title: String,
    subtitle: String,
    focused: Boolean,
    border: Color,
    focusedBg: Color,
    width: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .requiredWidth(width)
            .height(150.dp)                 // как в меню
            .border(2.dp, border)           // как в меню
            .background(if (focused) focusedBg else Color.Transparent)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onClick() }) // только мышь/тач, НЕ Enter
            }
            .padding(horizontal = 20.dp, vertical = 16.dp), // как в меню
        contentAlignment = Alignment.CenterStart
    ) {
        Column(Modifier.fillMaxWidth()) {
            BasicText(
                text = title,
                style = TextStyle(
                    color = BaccaratTheme.colors.textPrimaryColor,
                    fontSize = 26.sp,         // как в меню title
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(6.dp))
            BasicText(
                text = subtitle,
                style = TextStyle(
                    color = BaccaratTheme.colors.textPrimaryColor.copy(alpha = 0.85f),
                    fontSize = 16.sp          // как в меню subtitle
                )
            )
        }
    }
}