package com.meriibadat.audio

import android.media.AudioAttributes
import android.media.MediaPlayer

actual class QuranAudioPlayer actual constructor() {
    private var player: MediaPlayer? = null
    private var prepared = false
    private var playWhenPrepared = false

    actual val supported: Boolean get() = true
    actual val currentPositionMillis: Long
        get() = player?.runCatching { if (prepared) currentPosition.toLong() else 0L }?.getOrNull() ?: 0L
    actual val durationMillis: Long
        get() = player?.runCatching { if (prepared) duration.toLong() else 0L }?.getOrNull() ?: 0L

    actual fun play(url: String, onError: (String) -> Unit) {
        release()
        try {
            val next = MediaPlayer()
            player = next
            prepared = false
            playWhenPrepared = true
            next.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            next.setOnPreparedListener { mediaPlayer ->
                if (player === mediaPlayer) {
                    prepared = true
                    if (playWhenPrepared) {
                        runCatching { mediaPlayer.start() }.onFailure {
                            onError("Could not start Quran recitation. Please try again.")
                        }
                    }
                }
            }
            next.setOnErrorListener { mediaPlayer, _, _ ->
                if (player === mediaPlayer) {
                    player = null
                    prepared = false
                    playWhenPrepared = false
                }
                mediaPlayer.release()
                onError("Quran audio could not be loaded. Check your connection and try another reciter.")
                true
            }
            next.setDataSource(url)
            next.prepareAsync()
        } catch (_: Exception) {
            release()
            onError("Quran audio could not be started. Please check your connection and try again.")
        }
    }

    actual fun pause() {
        playWhenPrepared = false
        if (prepared) player?.runCatching { if (isPlaying) pause() }
    }

    actual fun resume() {
        playWhenPrepared = true
        if (prepared) player?.runCatching { if (!isPlaying) start() }
    }

    actual fun release() {
        val old = player
        player = null
        prepared = false
        playWhenPrepared = false
        old?.runCatching { if (isPlaying) stop() }
        old?.runCatching { release() }
    }
}
