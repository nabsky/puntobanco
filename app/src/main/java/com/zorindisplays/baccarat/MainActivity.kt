package com.zorindisplays.baccarat

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.zorindisplays.baccarat.ui.RegistrationGate

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            RegistrationGate {
                App()
            }
        }

        hideSystemUI()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (isInteresting(keyCode)) {
            KeyBus.emit(keyCode)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        if (isInteresting(keyCode)) {
            return true // съедаем UP тоже
        }
        return super.onKeyUp(keyCode, event)
    }

    private fun isInteresting(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_0,              // ✅ quick EXIT
        KeyEvent.KEYCODE_1,
        KeyEvent.KEYCODE_2,
        KeyEvent.KEYCODE_3,
        KeyEvent.KEYCODE_4,
        KeyEvent.KEYCODE_5,
        KeyEvent.KEYCODE_6,
        KeyEvent.KEYCODE_7,
        KeyEvent.KEYCODE_8,
        KeyEvent.KEYCODE_9,

        KeyEvent.KEYCODE_PLUS,           // ✅ up
        KeyEvent.KEYCODE_MINUS,          // ✅ down
        KeyEvent.KEYCODE_EQUALS,         // часто “+” приходит как '=' + SHIFT (на всякий)
        KeyEvent.KEYCODE_NUMPAD_ADD,     // numpad +
        KeyEvent.KEYCODE_NUMPAD_SUBTRACT,// numpad -

        KeyEvent.KEYCODE_ESCAPE,         // ✅ EXIT (часто так)
        KeyEvent.KEYCODE_BACK,           // ✅ тоже можно съедать (если нужно)
        KeyEvent.KEYCODE_M,           // ✅ открыть меню (если хочешь)

        KeyEvent.KEYCODE_R,
        KeyEvent.KEYCODE_N,
        KeyEvent.KEYCODE_U,
        KeyEvent.KEYCODE_D,
        KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_NUMPAD_ENTER -> true
        else -> false
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUI()
    }

    private fun hideSystemUI() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let { controller ->
                controller.hide(
                    WindowInsets.Type.statusBars() or
                            WindowInsets.Type.navigationBars()
                )
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                        View.SYSTEM_UI_FLAG_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
    }
}