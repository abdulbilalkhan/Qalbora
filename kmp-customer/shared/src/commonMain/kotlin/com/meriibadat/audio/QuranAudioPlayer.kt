package com.meriibadat.audio

expect class QuranAudioPlayer() {
    val supported: Boolean
    val currentPositionMillis: Long
    val durationMillis: Long
    fun play(url: String, onError: (String) -> Unit = {})
    fun pause()
    fun resume()
    fun release()
}
