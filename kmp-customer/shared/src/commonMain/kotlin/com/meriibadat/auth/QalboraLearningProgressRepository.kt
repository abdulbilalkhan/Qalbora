package com.meriibadat.auth

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuranProgressRecord(
    @SerialName("user_id") val userId: String,
    @SerialName("surah_number") val surahNumber: Int,
    @SerialName("last_ayah_number") val lastAyahNumber: Int,
    @SerialName("completed_ayahs") val completedAyahs: List<Int> = emptyList()
)

@Serializable
data class QaidaProgressRecord(
    @SerialName("user_id") val userId: String,
    @SerialName("lesson_id") val lessonId: String,
    @SerialName("last_position") val lastPosition: Int = 0,
    @SerialName("is_completed") val isCompleted: Boolean = false,
    @SerialName("completed_at") val completedAt: String? = null
)

class QalboraLearningProgressRepository(private val client: SupabaseClient) {
    private fun userId(): String = client.auth.currentUserOrNull()?.id
        ?: error("Sign in to sync your learning progress.")

    suspend fun saveQuranProgress(surah: Int, lastAyah: Int, completedAyahs: List<Int>) {
        require(surah in 1..114 && lastAyah >= 0 && completedAyahs.all { it > 0 })
        val user = userId()
        client.from("quran_reading_progress").upsert(
            QuranProgressRecord(user, surah, lastAyah, completedAyahs.distinct().sorted())
        ) { onConflict = "user_id,surah_number" }
    }

    suspend fun loadQuranProgress(): List<QuranProgressRecord> {
        val user = userId()
        return client.from("quran_reading_progress").select {
            filter { eq("user_id", user) }
        }.decodeList()
    }

    suspend fun saveQaidaProgress(lessonId: String, lastPosition: Int, completed: Boolean) {
        require(lessonId.isNotBlank() && lessonId.length <= 120 && lastPosition >= 0)
        val user = userId()
        client.from("qaida_lesson_progress").upsert(
            QaidaProgressRecord(user, lessonId, lastPosition, completed, null)
        ) { onConflict = "user_id,lesson_id" }
    }

    suspend fun loadQaidaProgress(): List<QaidaProgressRecord> {
        val user = userId()
        return client.from("qaida_lesson_progress").select {
            filter { eq("user_id", user) }
        }.decodeList()
    }
}
