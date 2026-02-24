package com.zorindisplays.baccarat

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object KeyBus {
    private val _events = MutableSharedFlow<Int>(
        replay = 0,
        extraBufferCapacity = 64
    )
    val events = _events.asSharedFlow()

    fun emit(keyCode: Int) {
        _events.tryEmit(keyCode)
    }
}