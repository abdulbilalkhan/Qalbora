package com.meriibadat.domain

data class QuranReciter(
    val id: String,
    val displayName: String,
    val languageTag: String,
    val audioBaseUrl: String,
    val licenseName: String,
    val attribution: String,
    val allowsOfflineDownload: Boolean
)

data class QuranAudioPreference(
    val selectedReciterIds: Set<String> = emptySet(),
    val downloadOnWifiOnly: Boolean = true,
    val keepDownloadedAudio: Boolean = true
)
