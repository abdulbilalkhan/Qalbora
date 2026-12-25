package com.meriibadat.audio

import android.media.MediaPlayer

actual class QuranAudioPlayer actual constructor() {
    private var player: MediaPlayer? = null
    actual val supported: Boolean get() = true

    actual fun play(url: String) {
        release()
        player = MediaPlayer().apply {
            setDataSource(url)
            setOnPreparedListener { it.start() }
            setOnErrorListener { mp, _, _ -> mp.release(); player = null; true }
            prepareAsync()
        }
    }

    actual fun pause() {
        if (player?.isPlaying == true) player?.pause()
    }

    actual fun resume() {
        player?.let { if (!it.isPlaying) it.start() }
    }

    actual fun release() {
        player?.runCatching { stop() }
        player?.release()
        player = null
    }
}
