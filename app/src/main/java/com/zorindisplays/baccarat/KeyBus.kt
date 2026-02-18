package com.zorindisplays.baccarat

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

object KeyBus {
    // keyCode from android.view.KeyEvent.KEYCODE_*
    private val _events = MutableSharedFlow<Int>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    val events: SharedFlow<Int> = _events

    fun emit(keyCode: Int) {
        _events.tryEmit(keyCode)
    }
}
