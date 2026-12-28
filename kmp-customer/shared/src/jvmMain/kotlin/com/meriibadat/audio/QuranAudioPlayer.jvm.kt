package com.meriibadat.audio

actual class QuranAudioPlayer actual constructor() {
    actual val supported: Boolean get() = false
    actual val currentPositionMillis: Long get() = 0L
    actual val durationMillis: Long get() = 0L
    actual fun play(url: String, onError: (String) -> Unit) = onError("Audio playback is not available on this platform.")
    actual fun pause() = Unit
    actual fun resume() = Unit
    actual fun release() = Unit
}
