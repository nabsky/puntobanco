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

    // ✅ Самый надежный хук для аппаратной клавиатуры
    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        val interesting = when (event.keyCode) {
            android.view.KeyEvent.KEYCODE_1,
            android.view.KeyEvent.KEYCODE_2,
            android.view.KeyEvent.KEYCODE_3,
            android.view.KeyEvent.KEYCODE_4,
            android.view.KeyEvent.KEYCODE_5,
            android.view.KeyEvent.KEYCODE_6,
            android.view.KeyEvent.KEYCODE_7,
            android.view.KeyEvent.KEYCODE_8,
            android.view.KeyEvent.KEYCODE_9,
            android.view.KeyEvent.KEYCODE_ENTER,
            android.view.KeyEvent.KEYCODE_NUMPAD_ENTER -> true
            else -> false
        }

        if (interesting) {
            if (event.action == android.view.KeyEvent.ACTION_DOWN) {
                KeyBus.emit(event.keyCode) // или твой обработчик
            }
            return true // ✅ съедаем и DOWN и UP
        }

        return super.dispatchKeyEvent(event)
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
