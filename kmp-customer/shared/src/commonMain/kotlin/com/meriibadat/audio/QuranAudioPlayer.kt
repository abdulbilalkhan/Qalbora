package com.meriibadat.audio

expect class QuranAudioPlayer() {
    val supported: Boolean
    fun play(url: String)
    fun pause()
    fun resume()
    fun release()
}
