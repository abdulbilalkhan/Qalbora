package com.meriibadat.network

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class OpenDuaChapter(
    val id: String,
    val number: Int,
    val title: String,
    val entryCount: Int
)

data class OpenDuaListItem(
    val id: String,
    val title: String,
    val sourceReference: String
)

data class OpenDuaText(
    val id: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val sourceReference: String,
    val repeatCount: Int?,
    val audioUrl: String?
)

/**
 * OpenDua's versioned Hisn al-Muslim API. English editorial text and the
 * dataset structure are CC BY 4.0; attribution is shown in the Dua browser.
 */
class OpenDuaRepository(
    private val client: HttpClient = createPlatformHttpClient()
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val baseUrl = "https://api.opendua.org/v2"

    suspend fun chapters(): List<OpenDuaChapter> {
        val root = json.parseToJsonElement(
            client.get("$baseUrl/collections/hisn-al-muslim/chapters").bodyAsText()
        )
        return findArrays(root).flatten().mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            val id = obj.string("id") ?: return@mapNotNull null
            val title = obj.string("title") ?: return@mapNotNull null
            OpenDuaChapter(
                id = id,
                number = obj.string("number")?.toIntOrNull() ?: 0,
                title = title,
                entryCount = obj.string("entryCount")?.toIntOrNull() ?: 0
            )
        }.distinctBy { it.id }.sortedBy { it.number }
    }

    suspend fun entries(chapterId: String): List<OpenDuaListItem> {
        val root = json.parseToJsonElement(
            client.get("$baseUrl/collections/hisn-al-muslim/chapters/$chapterId/entries").bodyAsText()
        )
        return findArrays(root).flatten().mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            val id = obj.string("id") ?: return@mapNotNull null
            val title = obj.string("title") ?: return@mapNotNull null
            OpenDuaListItem(id, title, obj.string("sourceReference").orEmpty())
        }.distinctBy { it.id }
    }

    suspend fun entry(entryId: String): List<OpenDuaText> {
        val root = json.parseToJsonElement(
            client.get("$baseUrl/entries/$entryId").bodyAsText()
        )
        val entryObject = root as? JsonObject
        val source = entryObject?.string("sourceReference").orEmpty()
        val texts = mutableListOf<OpenDuaText>()
        fun visit(element: JsonElement) {
            when (element) {
                is JsonObject -> {
                    if (element.string("arabic") != null) {
                        val arabic = element.string("arabic").orEmpty()
                        val transliteration = element.string("transliteration").orEmpty()
                        val translation = element.string("translation").orEmpty()
                        if (arabic.isNotBlank()) {
                            texts += OpenDuaText(
                                id = element.string("id") ?: entryId,
                                arabic = arabic,
                                transliteration = transliteration,
                                translation = translation,
                                sourceReference = source,
                                repeatCount = element.string("repeatCount")?.toIntOrNull()
                                    ?: element.string("count")?.toIntOrNull(),
                                audioUrl = null
                            )
                        }
                    }
                    element.values.forEach(::visit)
                }
                is JsonArray -> element.forEach(::visit)
                else -> Unit
            }
        }
        visit(root)
        return texts.distinctBy { it.id to it.arabic }
    }

    private fun JsonObject.string(key: String): String? =
        this[key]?.jsonPrimitive?.contentOrNull

    private fun findArrays(element: JsonElement): List<List<JsonElement>> = when (element) {
        is JsonArray -> listOf(element.toList()) + element.flatMap(::findArrays)
        is JsonObject -> element.values.flatMap(::findArrays)
        else -> emptyList()
    }
}
