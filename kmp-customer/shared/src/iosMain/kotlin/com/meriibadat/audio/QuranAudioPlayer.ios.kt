package com.meriibadat.audio

actual class QuranAudioPlayer actual constructor() {
    actual val supported: Boolean get() = false
    actual fun play(url: String) = Unit
    actual fun pause() = Unit
    actual fun resume() = Unit
    actual fun release() = Unit
}
