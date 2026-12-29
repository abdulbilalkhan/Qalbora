package com.meriibadat.network

import com.russhwolf.settings.Settings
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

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
 * Reads the immutable OpenDua v0.0.5 catalogue. One catalogue request provides
 * the complete 132-chapter / 267-entry collection and can be retained locally
 * for offline reading. OpenDua content and audio attribution is shown in UI.
 */
class OpenDuaRepository(
    private val client: HttpClient = createPlatformHttpClient(),
    private val settings: Settings = Settings()
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val catalogueKey = "opendua_catalogue_v005"
    private val catalogueUrl = "https://opendua.org/v0.0.5/catalogue.json"
    private val refreshMutex = Mutex()

    /** Refreshes the catalogue after cached content has been rendered. */
    suspend fun refreshCatalogue(): Boolean = refreshMutex.withLock {
        val response = client.get(catalogueUrl).bodyAsText()
        val parsed = json.parseToJsonElement(response).jsonObject
        require(parsed["dataVersion"]?.stringValue() == "0.0.5") {
            "Unexpected OpenDua catalogue version."
        }
        require(((parsed["entries"] as? JsonArray)?.size ?: 0) >= 250) {
            "The downloaded Dua catalogue is incomplete."
        }
        val changed = settings.getStringOrNull(catalogueKey) != response
        settings.putString(catalogueKey, response)
        changed
    }

    suspend fun downloadForOffline(): Int {
        val response = client.get(catalogueUrl).bodyAsText()
        val root = json.parseToJsonElement(response).jsonObject
        require(root["dataVersion"]?.stringValue() == "0.0.5") {
            "Unexpected OpenDua catalogue version."
        }
        val entryCount = root["entries"]?.jsonArray?.size ?: 0
        require(entryCount >= 250) { "The downloaded Dua catalogue is incomplete." }
        settings.putString(catalogueKey, response)
        return entryCount
    }

    suspend fun chapters(): List<OpenDuaChapter> {
        val root = catalogue()
        return root["chapters"]?.jsonArray.orEmpty().mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            val id = obj.string("id") ?: return@mapNotNull null
            val title = obj.string("title") ?: return@mapNotNull null
            OpenDuaChapter(
                id = id,
                number = obj.intValue("number") ?: 0,
                title = title,
                entryCount = obj.intValue("entryCount") ?: 0
            )
        }.sortedBy { it.number }
    }

    suspend fun entries(chapterId: String): List<OpenDuaListItem> {
        val root = catalogue()
        return root["entries"]?.jsonArray.orEmpty().mapNotNull { item ->
            val obj = item as? JsonObject ?: return@mapNotNull null
            if (obj.string("chapterId") != chapterId) return@mapNotNull null
            val id = obj.string("id") ?: return@mapNotNull null
            val title = obj.string("title") ?: return@mapNotNull null
            OpenDuaListItem(id, title, obj.string("sourceReference").orEmpty())
        }
    }

    suspend fun entry(entryId: String): List<OpenDuaText> {
        val root = catalogue()
        val entry = root["entries"]?.jsonArray.orEmpty()
            .firstOrNull { (it as? JsonObject)?.string("id") == entryId } as? JsonObject
            ?: return emptyList()
        val source = entry.string("sourceReference").orEmpty()
        val result = mutableListOf<OpenDuaText>()
        val variations = entry["variations"] as? JsonArray ?: JsonArray(emptyList())
        variations.forEach { variation ->
            val steps = (variation as? JsonObject)?.get("steps") as? JsonArray ?: return@forEach
            steps.forEach { stepElement ->
                val step = stepElement as? JsonObject ?: return@forEach
                val recordings = step["recordings"] as? JsonArray ?: JsonArray(emptyList())
                val audioUrl = recordings.firstNotNullOfOrNull { recording ->
                    (recording as? JsonObject)?.string("url")
                }
                val items = step["items"] as? JsonArray ?: JsonArray(emptyList())
                items.forEach { itemElement ->
                    val item = itemElement as? JsonObject ?: return@forEach
                    val dua = item["dua"] as? JsonObject ?: return@forEach
                    val arabic = dua.string("arabic").orEmpty()
                    if (arabic.isBlank()) return@forEach
                    result += OpenDuaText(
                        id = dua.string("id") ?: entryId,
                        arabic = arabic,
                        transliteration = dua.string("transliteration").orEmpty(),
                        translation = dua.string("translation").orEmpty(),
                        sourceReference = source,
                        repeatCount = item.intValue("repeatCount")
                            ?: step.intValue("repeatCount")
                            ?: entry.intValue("repeatCount"),
                        audioUrl = audioUrl
                    )
                }
            }
        }
        return result.distinctBy { it.id to it.arabic }
    }

    fun isOfflineAvailable(): Boolean =
        settings.getStringOrNull(catalogueKey)?.isNotBlank() == true

    private suspend fun catalogue(): JsonObject {
        val cached = settings.getStringOrNull(catalogueKey)
        if (!cached.isNullOrBlank()) return json.parseToJsonElement(cached).jsonObject
        refreshCatalogue()
        return json.parseToJsonElement(settings.getString(catalogueKey, "")).jsonObject
    }

    private fun JsonObject.string(key: String): String? =
        this[key]?.jsonPrimitive?.contentOrNull

    private fun JsonObject.intValue(key: String): Int? =
        this[key]?.jsonPrimitive?.contentOrNull?.toIntOrNull()

    private fun JsonElement.stringValue(): String? =
        (this as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull
}
