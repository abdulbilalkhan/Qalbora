package com.meriibadat.audio

import platform.AVFoundation.AVPlayer
import platform.Foundation.NSURL

actual class QuranAudioPlayer actual constructor() {
    private var player: AVPlayer? = null
    actual val supported: Boolean get() = true

    actual fun play(url: String) {
        release()
        val mediaUrl = NSURL.URLWithString(url) ?: return
        player = AVPlayer(uRL = mediaUrl)
        player?.play()
    }

    actual fun pause() {
        player?.pause()
    }

    actual fun resume() {
        player?.play()
    }

    actual fun release() {
        player?.pause()
        player = null
    }
}
