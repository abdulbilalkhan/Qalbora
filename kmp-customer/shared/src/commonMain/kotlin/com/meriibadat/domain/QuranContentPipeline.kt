package com.meriibadat.domain

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.URLBuilder
import io.ktor.http.appendPathSegments
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

enum class QuranScriptEdition(val apiField: String, val label: String) {
    UTHMANI("text_uthmani", "Uthmani"),
    INDO_PAK("text_indopak", "Indo-Pak")
}

enum class QuranTranslationLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"), HINDI("hi", "Hindi"), URDU("ur", "Urdu")
}

data class QuranContentPreferences(
    val editions: Set<QuranScriptEdition> = setOf(QuranScriptEdition.UTHMANI, QuranScriptEdition.INDO_PAK),
    val translations: Set<QuranTranslationLanguage> = setOf(QuranTranslationLanguage.ENGLISH, QuranTranslationLanguage.HINDI, QuranTranslationLanguage.URDU),
    val arabicAvailableOffline: Boolean = true,
    val translationsAvailableOffline: Boolean = false
)

@Serializable data class QuranChapter(
    val id: Int,
    @SerialName("name_simple") val nameSimple: String,
    @SerialName("name_arabic") val nameArabic: String,
    @SerialName("verses_count") val versesCount: Int,
    @SerialName("revelation_place") val revelationPlace: String? = null
)
@Serializable data class QuranChapterResponse(val chapters: List<QuranChapter>)
@Serializable data class QuranVerse(
    val id: Int,
    @SerialName("verse_key") val verseKey: String,
    @SerialName("text_uthmani") val textUthmani: String? = null,
    @SerialName("text_indopak") val textIndopak: String? = null,
    val translations: List<QuranVerseTranslation> = emptyList()
)
@Serializable data class QuranVerseTranslation(
    val id: Int,
    @SerialName("resource_id") val resourceId: Int? = null,
    val text: String,
    @SerialName("language_name") val languageName: String? = null
)
@Serializable data class QuranVerseResponse(val verses: List<QuranVerse>)

/** Persist only Arabic editions populated from an approved Content Sync snapshot. */
interface QuranContentStore {
    suspend fun getChapters(): List<QuranChapter>
    suspend fun saveChapters(chapters: List<QuranChapter>)
    suspend fun getArabicChapter(chapterId: Int, edition: QuranScriptEdition): List<QuranVerse>
    suspend fun saveArabicChapter(chapterId: Int, edition: QuranScriptEdition, verses: List<QuranVerse>)
    suspend fun getLastArabicSyncEpochSeconds(): Long?
    suspend fun setLastArabicSyncEpochSeconds(epochSeconds: Long)
}

/** Calls Qalbora backend only; never put Quran Foundation client_secret in a KMP client. */
class QuranFoundationProxyDataSource(private val client: HttpClient, private val baseUrl: String, private val json: Json = Json { ignoreUnknownKeys = true }) {
    suspend fun chapters(): List<QuranChapter> {
        val url = URLBuilder(baseUrl).apply { appendPathSegments("quran", "chapters") }.build()
        val payload: String = client.get(url).body()
        return json.decodeFromString<QuranChapterResponse>(payload).chapters
    }
    suspend fun verses(chapterId: Int, translationIds: List<Int>): List<QuranVerse> {
        val url = URLBuilder(baseUrl).apply {
            appendPathSegments("quran", "chapters", chapterId.toString(), "verses")
            if (translationIds.isNotEmpty()) parameters.append("translation_ids", translationIds.joinToString(","))
        }.build()
        val payload: String = client.get(url).body()
        return json.decodeFromString<QuranVerseResponse>(payload).verses
    }
}

/** Offline-first Arabic reads; translations are fetched online and not persisted. */
class QuranContentRepository(private val store: QuranContentStore, private val remote: QuranFoundationProxyDataSource) {
    suspend fun chapters(): List<QuranChapter> = store.getChapters().ifEmpty { remote.chapters().also { store.saveChapters(it) } }
    suspend fun arabicVerses(chapterId: Int, edition: QuranScriptEdition): List<QuranVerse> {
        val cached = store.getArabicChapter(chapterId, edition)
        if (cached.isNotEmpty()) return cached
        // A normal Content API response must not be turned into an offline copy.
        // Until the Content Sync adapter is wired, return online data without storing it.
        return remote.verses(chapterId, emptyList())
    }
    suspend fun translatedVerses(chapterId: Int, translationResourceIds: List<Int>): List<QuranVerse> =
        remote.verses(chapterId, translationResourceIds)
}

object QuranContentAttribution {
    const val QURAN_FOUNDATION = "Quran data provided by Quran Foundation."
    const val TANZIL = "Tanzil Quran Text. Copyright (C) 2007-2021 Tanzil Project. License: Creative Commons Attribution 3.0. Verbatim use only; text must not be changed. Source: https://tanzil.net"
}