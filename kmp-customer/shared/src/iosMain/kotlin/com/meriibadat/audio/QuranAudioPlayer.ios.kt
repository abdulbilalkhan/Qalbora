package com.meriibadat.audio

import platform.AVFoundation.AVPlayer
import platform.Foundation.NSURL

actual class QuranAudioPlayer actual constructor() {
    private var player: AVPlayer? = null
    actual val supported: Boolean get() = true
    actual val currentPositionMillis: Long
        get() = ((player?.currentTime()?.seconds ?: 0.0) * 1000.0).toLong().coerceAtLeast(0L)
    actual val durationMillis: Long
        get() = ((player?.currentItem?.duration?.seconds ?: 0.0) * 1000.0).toLong().coerceAtLeast(0L)

    actual fun play(url: String, onError: (String) -> Unit) {
        release()
        val mediaUrl = NSURL.URLWithString(url)
        if (mediaUrl == null) {
            onError("The selected Quran audio address is invalid.")
            return
        }
        player = AVPlayer(uRL = mediaUrl)
        player?.play()
    }

    actual fun pause() { player?.pause() }
    actual fun resume() { player?.play() }
    actual fun release() {
        player?.pause()
        player = null
    }
}
