package com.meriibadat.customer.domain

data class QuranReciter(
    val id: String,
    val displayName: String,
    val languageTag: String,
    val audioBaseUrl: String,
    val attribution: String,
    val licenseId: String,
    val supportsOfflineDownload: Boolean
)

data class QuranEdition(
    val id: String,
    val languageTag: String,
    val displayName: String,
    val sourceName: String,
    val licenseId: String
)

data class OfflineDownload(
    val contentId: String,
    val fileUri: String,
    val sizeBytes: Long,
    val checksumSha256: String,
    val completedAtEpochMillis: Long
)
