package com.meriibadat.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.URLBuilder
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

data class LivePrayerTimes(
    val dateLabel: String,
    val hijriDate: String,
    val cityLabel: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val calculationMethod: String,
    val timeZoneId: String = "UTC",
    val hijriDateArabic: String = hijriDate,
    val sunset: String = "",
    val imsak: String = ""
)

data class SurahSummary(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishMeaning: String,
    val ayahCount: Int,
    val revelationType: String
)

data class QuranVerse(
    val numberInSurah: Int,
    val arabic: String,
    val translation: String,
    val globalNumber: Int = numberInSurah
)

data class JuzVerse(
    val surahName: String,
    val numberInSurah: Int,
    val arabic: String,
    val translation: String,
    val globalNumber: Int,
    val page: Int = 1,
    val juz: Int = 1,
    val surahArabicName: String = ""
)

data class ResolvedLocation(
    val latitude: Double,
    val longitude: Double,
    val label: String
)

data class LiveQibla(
    val directionDegrees: Double
)

data class NearbyMasjid(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double
)

class QalboraLiveRepository(
    private val client: HttpClient = createPlatformHttpClient()
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun prayerTimes(
        latitude: Double,
        longitude: Double,
        method: Int = 1,
        school: Int = 0,
        cityLabel: String
    ): LivePrayerTimes {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
        val response = client.get(
            "https://api.aladhan.com/v1/timings?latitude=$latitude&longitude=$longitude&method=$method&school=$school"
        ).bodyAsText()
        val root = json.parseToJsonElement(response).jsonObject
        val data = root.getValue("data").jsonObject
        val timings = data.getValue("timings").jsonObject
        val date = data.getValue("date").jsonObject
        val readable = date.getValue("readable").jsonPrimitive.content
        val hijri = date.getValue("hijri").jsonObject
        val hijriDay = hijri.getValue("day").jsonPrimitive.content
        val hijriYear = hijri.getValue("year").jsonPrimitive.content
        val hijriMonth = hijri.getValue("month").jsonObject
        val hijriLabel = listOf(hijriDay, hijriMonth.getValue("en").jsonPrimitive.content, hijriYear).joinToString(" ")
        val hijriLabelArabic = listOf(hijriDay, hijriMonth.getValue("ar").jsonPrimitive.content, hijriYear).joinToString(" ")
        val metadata = data.getValue("meta").jsonObject
        val methodName = metadata.getValue("method").jsonObject.getValue("name").jsonPrimitive.content
        val timeZoneId = metadata["timezone"]?.jsonPrimitive?.content ?: "UTC"
        fun time(key: String) = timings.getValue(key).jsonPrimitive.content.substringBefore(" ")
        return LivePrayerTimes(
            readable, hijriLabel, cityLabel,
            time("Fajr"), time("Sunrise"), time("Dhuhr"),
            time("Asr"), time("Maghrib"), time("Isha"), methodName, timeZoneId, hijriLabelArabic,
            time("Sunset"), time("Imsak").ifBlank { time("Fajr") }
        )
    }

    suspend fun prayerTimesForDate(
        latitude: Double,
        longitude: Double,
        date: kotlinx.datetime.LocalDate,
        method: Int = 1,
        school: Int = 0,
        cityLabel: String = "Current device location"
    ): LivePrayerTimes {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
        val datePath = "%02d-%02d-%04d".format(date.dayOfMonth, date.monthNumber, date.year)
        val response = client.get(
            "https://api.aladhan.com/v1/timings/$datePath?latitude=$latitude&longitude=$longitude&method=$method&school=$school"
        ).bodyAsText()
        val data = json.parseToJsonElement(response).jsonObject.getValue("data").jsonObject
        val timings = data.getValue("timings").jsonObject
        val dateInfo = data.getValue("date").jsonObject
        val hijri = dateInfo.getValue("hijri").jsonObject
        val month = hijri.getValue("month").jsonObject
        val day = hijri.getValue("day").jsonPrimitive.content
        val year = hijri.getValue("year").jsonPrimitive.content
        val metadata = data.getValue("meta").jsonObject
        val methodName = metadata.getValue("method").jsonObject.getValue("name").jsonPrimitive.content
        val zone = metadata["timezone"]?.jsonPrimitive?.content ?: "UTC"
        fun time(key: String) = timings[key]?.jsonPrimitive?.content?.substringBefore(" ") ?: ""
        return LivePrayerTimes(
            dateInfo.getValue("readable").jsonPrimitive.content,
            "$day ${month.getValue("en").jsonPrimitive.content} $year",
            cityLabel, time("Fajr"), time("Sunrise"), time("Dhuhr"), time("Asr"),
            time("Maghrib"), time("Isha"), methodName, zone,
            "$day ${month.getValue("ar").jsonPrimitive.content} $year",
            time("Sunset"), time("Imsak").ifBlank { time("Fajr") }
        )
    }

    suspend fun surahs(): List<SurahSummary> {
        val response = client.get("https://api.alquran.cloud/v1/surah").bodyAsText()
        val data = json.parseToJsonElement(response).jsonObject.getValue("data").jsonArray
        return data.map { item ->
            val obj = item.jsonObject
            SurahSummary(
                number = obj.getValue("number").jsonPrimitive.content.toInt(),
                arabicName = obj.getValue("name").jsonPrimitive.content,
                englishName = obj.getValue("englishName").jsonPrimitive.content,
                englishMeaning = obj.getValue("englishNameTranslation").jsonPrimitive.content,
                ayahCount = obj.getValue("numberOfAyahs").jsonPrimitive.content.toInt(),
                revelationType = obj.getValue("revelationType").jsonPrimitive.content
            )
        }
    }

    suspend fun surahVerses(number: Int, translationEdition: String = "en.sahih"): List<QuranVerse> {
        require(number in 1..114)
        require(translationEdition in setOf("en.sahih", "hi.hindi", "ur.jalandhry"))
        val response = client.get(
            "https://api.alquran.cloud/v1/surah/$number/editions/quran-uthmani,$translationEdition"
        ).bodyAsText()
        val editions = json.parseToJsonElement(response).jsonObject.getValue("data").jsonArray
        val arabicAyahs = editions[0].jsonObject.getValue("ayahs").jsonArray
        val translatedAyahs = editions[1].jsonObject.getValue("ayahs").jsonArray
        return arabicAyahs.mapIndexed { index, ayah ->
            val arabic = ayah.jsonObject.getValue("text").jsonPrimitive.content
            val translation = translatedAyahs[index].jsonObject.getValue("text").jsonPrimitive.content
            val numberInSurah = ayah.jsonObject.getValue("numberInSurah").jsonPrimitive.content.toInt()
            val globalNumber = ayah.jsonObject.getValue("number").jsonPrimitive.content.toInt()
            QuranVerse(numberInSurah, arabic, translation, globalNumber)
        }
    }

    suspend fun juzVerses(number: Int, translationEdition: String = "en.sahih"): List<JuzVerse> {
        require(number in 1..30)
        require(translationEdition in setOf("en.sahih", "hi.hindi", "ur.jalandhry"))

        // The Juz endpoint accepts one edition per request. Fetch the Arabic text
        // and selected translation separately, then join by the Quran-wide ayah number.
        val (arabicResponse, translationResponse) = coroutineScope {
            val arabic = async {
                client.get("https://api.alquran.cloud/v1/juz/$number/quran-uthmani").bodyAsText()
            }
            val translated = async {
                client.get("https://api.alquran.cloud/v1/juz/$number/$translationEdition").bodyAsText()
            }
            arabic.await() to translated.await()
        }

        val arabicAyahs = json.parseToJsonElement(arabicResponse)
            .jsonObject.getValue("data").jsonObject.getValue("ayahs").jsonArray
        val translatedAyahs = json.parseToJsonElement(translationResponse)
            .jsonObject.getValue("data").jsonObject.getValue("ayahs").jsonArray
        val translationsByNumber = translatedAyahs.associate { item ->
            val obj = item.jsonObject
            obj.getValue("number").jsonPrimitive.content.toInt() to
                obj.getValue("text").jsonPrimitive.content
        }

        return arabicAyahs.map { ayah ->
            val obj = ayah.jsonObject
            val globalNumber = obj.getValue("number").jsonPrimitive.content.toInt()
            val surah = obj.getValue("surah").jsonObject
            JuzVerse(
                surahName = surah.getValue("englishName").jsonPrimitive.content,
                numberInSurah = obj.getValue("numberInSurah").jsonPrimitive.content.toInt(),
                arabic = obj.getValue("text").jsonPrimitive.content,
                translation = translationsByNumber[globalNumber]
                    ?: error("Translation missing for Quran ayah $globalNumber."),
                globalNumber = globalNumber,
                page = obj["page"]?.jsonPrimitive?.content?.toIntOrNull() ?: 1,
                juz = obj["juz"]?.jsonPrimitive?.content?.toIntOrNull() ?: number,
                surahArabicName = surah["name"]?.jsonPrimitive?.content ?: ""
            )
        }
    }
    suspend fun quranPage(page: Int, translationEdition: String = "en.sahih"): List<JuzVerse> {
        require(page in 1..604)
        require(translationEdition in setOf("en.sahih", "hi.hindi", "ur.jalandhry"))

        // Fetch the complete printed Mushaf page in both editions. A page can cross
        // a Juz boundary, so this is intentionally separate from the Juz ayah list.
        val (arabicResponse, translationResponse) = coroutineScope {
            val arabic = async {
                client.get("https://api.alquran.cloud/v1/page/$page/quran-uthmani").bodyAsText()
            }
            val translated = async {
                client.get("https://api.alquran.cloud/v1/page/$page/$translationEdition").bodyAsText()
            }
            arabic.await() to translated.await()
        }

        val arabicAyahs = json.parseToJsonElement(arabicResponse)
            .jsonObject.getValue("data").jsonObject.getValue("ayahs").jsonArray
        val translatedAyahs = json.parseToJsonElement(translationResponse)
            .jsonObject.getValue("data").jsonObject.getValue("ayahs").jsonArray
        val translationsByNumber = translatedAyahs.associate { item ->
            val obj = item.jsonObject
            obj.getValue("number").jsonPrimitive.content.toInt() to
                obj.getValue("text").jsonPrimitive.content
        }

        return arabicAyahs.map { ayah ->
            val obj = ayah.jsonObject
            val globalNumber = obj.getValue("number").jsonPrimitive.content.toInt()
            val surah = obj.getValue("surah").jsonObject
            JuzVerse(
                surahName = surah.getValue("englishName").jsonPrimitive.content,
                numberInSurah = obj.getValue("numberInSurah").jsonPrimitive.content.toInt(),
                arabic = obj.getValue("text").jsonPrimitive.content,
                translation = translationsByNumber[globalNumber]
                    ?: error("Translation missing for Quran ayah $globalNumber."),
                globalNumber = globalNumber,
                page = page,
                juz = obj["juz"]?.jsonPrimitive?.content?.toIntOrNull() ?: 1,
                surahArabicName = surah["name"]?.jsonPrimitive?.content ?: ""
            )
        }
    }

    suspend fun searchLocation(query: String): ResolvedLocation? {
        val normalizedQuery = query.trim()
        require(normalizedQuery.length >= 2) { "Enter at least two characters to search for a location." }
        val url = URLBuilder("https://nominatim.openstreetmap.org/search").apply {
            parameters.append("q", normalizedQuery)
            parameters.append("format", "jsonv2")
            parameters.append("limit", "1")
            parameters.append("addressdetails", "1")
        }.buildString()
        val results = json.parseToJsonElement(client.get(url).bodyAsText()).jsonArray
        val first = results.firstOrNull()?.jsonObject ?: return null
        val latitude = first["lat"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: return null
        val longitude = first["lon"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: return null
        val address = first["address"]?.jsonObject
        val label = listOfNotNull(
            address?.get("suburb")?.jsonPrimitive?.content,
            address?.get("city")?.jsonPrimitive?.content
                ?: address?.get("town")?.jsonPrimitive?.content
                ?: address?.get("village")?.jsonPrimitive?.content,
            address?.get("state")?.jsonPrimitive?.content,
            address?.get("country")?.jsonPrimitive?.content
        ).distinct().joinToString(", ").ifBlank {
            first["display_name"]?.jsonPrimitive?.content ?: normalizedQuery
        }
        return ResolvedLocation(latitude, longitude, label)
    }

    suspend fun qibla(latitude: Double, longitude: Double): LiveQibla {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
        val response = client.get("https://api.aladhan.com/v1/qibla/$latitude/$longitude").bodyAsText()
        val data = json.parseToJsonElement(response).jsonObject.getValue("data").jsonObject
        return LiveQibla(data.getValue("direction").jsonPrimitive.content.toDouble())
    }

    suspend fun ramadanCalendar(
        latitude: Double,
        longitude: Double,
        year: Int,
        month: Int,
        method: Int = 1,
        school: Int = 0
    ): List<LivePrayerTimes> {
        require(month in 1..12)
        val response = client.get(
            "https://api.aladhan.com/v1/calendar/$year/$month?latitude=$latitude&longitude=$longitude&method=$method&school=$school"
        ).bodyAsText()
        val days = json.parseToJsonElement(response).jsonObject.getValue("data").jsonArray
        return days.map { item ->
            val data = item.jsonObject
            val timings = data.getValue("timings").jsonObject
            val date = data.getValue("date").jsonObject
            val hijri = date.getValue("hijri").jsonObject
            fun time(key: String) = timings.getValue(key).jsonPrimitive.content.substringBefore(" ")
            val timeZoneId = data["meta"]?.jsonObject?.get("timezone")?.jsonPrimitive?.content ?: "UTC"
            val hijriDay = hijri.getValue("day").jsonPrimitive.content
            val hijriMonth = hijri.getValue("month").jsonObject
            val hijriYear = hijri.getValue("year").jsonPrimitive.content
            LivePrayerTimes(
                date.getValue("readable").jsonPrimitive.content,
                "$hijriDay ${hijriMonth.getValue("en").jsonPrimitive.content} $hijriYear",
                "Selected location", time("Fajr"), time("Sunrise"), time("Dhuhr"),
                time("Asr"), time("Maghrib"), time("Isha"), "AlAdhan", timeZoneId,
                "$hijriDay ${hijriMonth.getValue("ar").jsonPrimitive.content} $hijriYear",
                time("Sunset")
            )
        }
    }

    suspend fun reverseGeocode(latitude: Double, longitude: Double): String {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
        val response = client.get(
            "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=$latitude&lon=$longitude&zoom=16&addressdetails=1"
        ).bodyAsText()
        val address = json.parseToJsonElement(response).jsonObject["address"]?.jsonObject
            ?: return "Selected location"
        // Prefer the most specific sub-locality, then fall back to the locality.
        val subLocalityKeys = listOf(
            "neighbourhood", "suburb", "quarter", "residential", "hamlet",
            "allotments", "isolated_dwelling", "city_district"
        )
        val localityKeys = listOf("village", "town", "city", "municipality", "county")
        val subLocality = subLocalityKeys.firstNotNullOfOrNull { key ->
            address[key]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
        }
        val locality = localityKeys.firstNotNullOfOrNull { key ->
            address[key]?.jsonPrimitive?.content?.takeIf { it.isNotBlank() }
        }
        return listOfNotNull(subLocality, locality).distinct().joinToString(", ")
            .ifBlank { "Selected location" }
    }

    suspend fun nearbyMasjids(latitude: Double, longitude: Double, radiusMeters: Int = 5000): List<NearbyMasjid> {
        require(latitude in -90.0..90.0 && longitude in -180.0..180.0)
        require(radiusMeters in 250..20000)
        val query = """
            [out:json][timeout:20];
            (
              node["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$latitude,$longitude);
              way["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$latitude,$longitude);
              relation["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$latitude,$longitude);
            );
            out center tags;
        """.trimIndent()
        val url = URLBuilder("https://overpass-api.de/api/interpreter").apply {
            parameters.append("data", query)
        }.buildString()
        val response = client.get(url).bodyAsText()
        val elements = json.parseToJsonElement(response).jsonObject.getValue("elements").jsonArray
        return elements.mapNotNull { element ->
            val obj = element.jsonObject
            val tags = obj["tags"]?.jsonObject ?: return@mapNotNull null
            val name = tags["name"]?.jsonPrimitive?.content ?: return@mapNotNull null
            val lat = obj["lat"]?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: obj["center"]?.jsonObject?.get("lat")?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: return@mapNotNull null
            val lon = obj["lon"]?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: obj["center"]?.jsonObject?.get("lon")?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: return@mapNotNull null
            val id = obj["id"]?.jsonPrimitive?.content?.toLongOrNull() ?: return@mapNotNull null
            val dLat = (lat - latitude) * 111.0
            val dLon = (lon - longitude) * 111.0 * kotlin.math.cos(latitude * kotlin.math.PI / 180.0)
            NearbyMasjid(id, name, lat, lon, kotlin.math.sqrt(dLat * dLat + dLon * dLon))
        }.sortedBy { it.distanceKm }
    }

    fun close() = client.close()
}
