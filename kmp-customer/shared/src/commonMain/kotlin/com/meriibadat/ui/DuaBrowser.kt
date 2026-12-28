package com.meriibadat.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meriibadat.network.OpenDuaChapter
import com.meriibadat.network.OpenDuaListItem
import com.meriibadat.network.OpenDuaRepository
import com.meriibadat.network.OpenDuaText
import com.meriibadat.audio.QuranAudioPlayer
import androidx.compose.material3.Slider
import com.russhwolf.settings.Settings

private data class DuaUiGroup(val title: String, val icon: String, val keywords: List<String>)

private val duaUiGroups = listOf(
    DuaUiGroup("Morning & Evening", "🌅", listOf("wake", "morning", "evening", "sleep", "night", "remembrance")),
    DuaUiGroup("Home & Family", "🏡", listOf("home", "restroom", "dress", "clothes", "family", "child", "parent", "ablution")),
    DuaUiGroup("Food & Drink", "🍽", listOf("eat", "food", "drink", "fast", "date")),
    DuaUiGroup("Joy & Distress", "🤲", listOf("worry", "grief", "anguish", "fear", "debt", "difficult", "sin", "anger", "enemy", "doubt", "tragedy", "displease", "oppression")),
    DuaUiGroup("Travel", "🧳", listOf("travel", "journey", "vehicle", "mount", "traveler", "traveller", "market", "town", "city")),
    DuaUiGroup("Prayer", "🕌", listOf("prayer", "mosque", "athan", "ruki", "sujood", "tashahhud", "witr", "istikharah")),
    DuaUiGroup("Praising Allah", "📿", listOf("glorifying", "magnifying", "blessings on the prophet", "remembering allah", "praise")),
    DuaUiGroup("Hajj & Umrah", "🕋", listOf("hajj", "umrah", "pilgrim", "black stone", "safa", "marwah", "arafat", "muzdalifah", "mina")),
    DuaUiGroup("Good Etiquette", "🌿", listOf("greeting", "salam", "sneeze", "assembly", "guest", "host", "congratulation", "praised", "good etiquette", "sitting")),
    DuaUiGroup("Nature", "🌧", listOf("wind", "rain", "thunder", "moon", "cock", "donkey", "dog")),
    DuaUiGroup("Sickness & Death", "🕊", listOf("sick", "ill", "death", "dead", "funeral", "grave", "deceased", "dying", "bereaved"))
)

private fun duaGroupFor(chapter: OpenDuaChapter): DuaUiGroup {
    val title = chapter.title.lowercase()
    return duaUiGroups.firstOrNull { group -> group.keywords.any { title.contains(it) } }
        ?: duaUiGroups.first { it.title == "Good Etiquette" }
}

@Composable
fun OpenDuaBrowser() {
    val repository = remember { OpenDuaRepository() }
    val preferences = remember { Settings() }
    val audioPlayer = remember { QuranAudioPlayer() }
    var isPlaying by remember { mutableStateOf(false) }
    var audioError by remember { mutableStateOf<String?>(null) }
    var arabicTextSize by remember { mutableStateOf(preferences.getFloat("dua_arabic_text_size", 30f).coerceIn(22f, 40f)) }
    var offlineAvailable by remember { mutableStateOf(repository.isOfflineAvailable()) }
    var downloading by remember { mutableStateOf(false) }
    var downloadMessage by remember { mutableStateOf<String?>(null) }
    DisposableEffect(audioPlayer) { onDispose { audioPlayer.release() } }
    var chapters by remember { mutableStateOf<List<OpenDuaChapter>>(emptyList()) }
    var entries by remember { mutableStateOf<List<OpenDuaListItem>>(emptyList()) }
    var reading by remember { mutableStateOf<List<OpenDuaText>>(emptyList()) }
    var selectedGroup by remember { mutableStateOf<DuaUiGroup?>(null) }
    var selectedChapter by remember { mutableStateOf<OpenDuaChapter?>(null) }
    var selectedEntry by remember { mutableStateOf<OpenDuaListItem?>(null) }
    var search by remember { mutableStateOf("") }
    var favouritesOnly by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var favourites by remember {
        mutableStateOf(preferences.getString("dua_favourites_v1", "").lineSequence()
            .filter { it.isNotBlank() }.mapNotNull { line ->
                val p = line.split("|")
                if (p.size < 3) null else p[0] to (p[1] to p[2])
            }.toMap())
    }

    fun saveFavourites() {
        preferences.putString("dua_favourites_v1", favourites.entries.joinToString("\n") {
            listOf(it.key, it.value.first.replace("|", " "), it.value.second.replace("|", " ")).joinToString("|")
        })
    }

    LaunchedEffect(Unit) {
        busy = true
        runCatching { repository.chapters() }
            .onSuccess { chapters = it; offlineAvailable = repository.isOfflineAvailable() }
            .onFailure { error = "Unable to load the Dua library. Check your connection and try again." }
        busy = false
    }
    LaunchedEffect(selectedChapter?.id) {
        val chapter = selectedChapter ?: return@LaunchedEffect
        entries = emptyList()
        selectedEntry = null
        reading = emptyList()
        busy = true
        error = null
        runCatching { repository.entries(chapter.id) }
            .onSuccess { entries = it }
            .onFailure { error = "Unable to load this chapter. Please try again." }
        busy = false
    }
    LaunchedEffect(selectedEntry?.id) {
        val item = selectedEntry ?: return@LaunchedEffect
        reading = emptyList()
        busy = true
        error = null
        runCatching { repository.entry(item.id) }
            .onSuccess { reading = it }
            .onFailure { error = "Unable to load this supplication. Please try again." }
        busy = false
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF087653))) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("حصن المسلم", color = Color(0xFFD5B46B), fontSize = 21.sp, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                Text("Hisn al-Muslim", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Supplications and remembrance for everyday life.", color = Color.White.copy(alpha = 0.84f), fontSize = 12.sp)
                Text("267 entries  •  132 chapters", color = Color(0xFFD5B46B), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        when {
            selectedEntry != null -> {
                Text("‹  " + (selectedChapter?.title ?: "Favourites"), color = Color(0xFF087653), fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { selectedEntry = null; reading = emptyList() }.padding(vertical = 4.dp))
                if (busy && reading.isEmpty()) CircularProgressIndicator(Modifier.size(22.dp), color = Color(0xFF087653), strokeWidth = 2.dp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Arabic text size", color = Color(0xFF68766F), fontSize = 11.sp)
                    Text(arabicTextSize.toInt().toString(), color = Color(0xFF087653), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Slider(value = arabicTextSize, onValueChange = {
                    arabicTextSize = it
                    preferences.putFloat("dua_arabic_text_size", it)
                }, valueRange = 22f..40f)
                audioError?.let { DuaNotice("Audio", it) }
                reading.forEachIndexed { index, dua ->
                    OpenDuaReadingCard(selectedEntry?.title.orEmpty(), index + 1, dua,
                        favourites.containsKey(selectedEntry?.id), arabicTextSize,
                        onPlayAudio = { url -> audioError = null; audioPlayer.play(url) { message -> audioError = message; isPlaying = false }; isPlaying = true },
                        onPauseAudio = { audioPlayer.pause(); isPlaying = false }, isPlaying = isPlaying) {
                        val item = selectedEntry
                        if (item != null) {
                            favourites = if (favourites.containsKey(item.id)) favourites - item.id
                                else favourites + (item.id to (item.title to (selectedChapter?.title ?: "Hisn al-Muslim")))
                            saveFavourites()
                        }
                    }
                }
                if (!busy && reading.isEmpty() && error == null) Text("No recitation text was published for this entry.", color = Color(0xFF68766F), fontSize = 12.sp)
            }
            selectedChapter != null -> {
                Text("‹  " + (selectedGroup?.title ?: "Categories"), color = Color(0xFF087653), fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { selectedChapter = null; entries = emptyList() }.padding(vertical = 4.dp))
                Text(selectedChapter!!.title, color = Color(0xFF1D2B25), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                if (busy && entries.isEmpty()) CircularProgressIndicator(Modifier.size(22.dp), color = Color(0xFF087653), strokeWidth = 2.dp)
                entries.forEachIndexed { index, item ->
                    DuaIndexRow(index + 1, item.title, "Hisn al-Muslim " + item.sourceReference,
                        favourites.containsKey(item.id)) { selectedEntry = item }
                }
            }
            selectedGroup != null -> {
                Text("‹  All categories", color = Color(0xFF087653), fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { selectedGroup = null }.padding(vertical = 4.dp))
                Text(selectedGroup!!.title, color = Color(0xFF1D2B25), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                chapters.filter { duaGroupFor(it).title == selectedGroup!!.title }.forEach { chapter ->
                    DuaCategoryCard("۞", chapter.title, chapter.entryCount.toString() + " items", chapter.number % 2 == 0) {
                        selectedChapter = chapter
                    }
                }
            }
            favouritesOnly -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Favourites", color = Color(0xFF1D2B25), fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("‹ Categories", color = Color(0xFF087653), fontSize = 12.sp,
                        modifier = Modifier.clickable { favouritesOnly = false })
                }
                favourites.forEach { (id, saved) ->
                    DuaIndexRow(0, saved.first, saved.second, true) { selectedEntry = OpenDuaListItem(id, saved.first, "") }
                }
                if (favourites.isEmpty()) Text("Your favourite duas will appear here.", color = Color(0xFF68766F), fontSize = 13.sp)
            }
            else -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (offlineAvailable) "✓ Available offline" else "Download for offline", color = Color(0xFF087653), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    androidx.compose.material3.OutlinedButton(onClick = { downloading = true; downloadMessage = null }, enabled = !downloading) {
                        Text(if (downloading) "Downloading…" else if (offlineAvailable) "Refresh" else "Download", fontSize = 10.sp)
                    }
                }
                if (downloading) LaunchedEffect(downloading) {
                    runCatching { repository.downloadForOffline() }
                        .onSuccess { count -> offlineAvailable = true; downloadMessage = "$count entries saved for offline reading." }
                        .onFailure { downloadMessage = "Download failed. Please try again when connected." }
                    downloading = false
                }
                downloadMessage?.let { Text(it, color = Color(0xFF68766F), fontSize = 10.sp) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DuaFilterChip("All", true) { favouritesOnly = false }
                    DuaFilterChip("♥ Favourites", false) { favouritesOnly = true }
                }
                OutlinedTextField(value = search, onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Search categories") }, placeholder = { Text("Morning, travel, prayer…") })
                Text("DUA CATEGORIES", color = Color(0xFF087653), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                val filtered = duaUiGroups.filter { group ->
                    group.title.contains(search, ignoreCase = true) ||
                        chapters.any { duaGroupFor(it).title == group.title && it.title.contains(search, ignoreCase = true) }
                }
                filtered.forEachIndexed { index, group ->
                    val count = chapters.filter { duaGroupFor(it).title == group.title }.sumOf { it.entryCount }
                    DuaCategoryCard(group.icon, group.title, count.toString() + " entries", index % 2 == 0) {
                        selectedGroup = group
                        search = ""
                    }
                }
                if (chapters.isEmpty() && !busy && error == null) Text("No chapters are available yet.", color = Color(0xFF68766F))
            }
        }
        if (busy && chapters.isEmpty() && selectedChapter == null && selectedEntry == null)
            CircularProgressIndicator(Modifier.size(22.dp), color = Color(0xFF087653), strokeWidth = 2.dp)
        error?.let { DuaNotice("Dua library", it) }
        Text("OpenDua dataset v0.0.5 (https://opendua.org), by Ihsan Labs at the Human Development Fund. Based on Hisn al-Muslim by Sa'id ibn Ali ibn Wahf al-Qahtani. OpenDua editorial text, dataset structure and the recitation by Muhammad Jumah are licensed CC BY 4.0. OpenDua makes no ownership claim over the underlying religious texts.",
            color = Color(0xFF68766F), fontSize = 9.sp, lineHeight = 13.sp)
        Text("https://opendua.org  •  https://opendua.org/licence/data", color = Color(0xFF087653), fontSize = 9.sp)
    }
}

@Composable
private fun OpenDuaReadingCard(title: String, index: Int, dua: OpenDuaText, favourite: Boolean, arabicTextSize: Float, onPlayAudio: (String) -> Unit, onPauseAudio: () -> Unit, isPlaying: Boolean, onFavourite: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F3EC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(index.toString() + ". " + title, color = Color(0xFF087653), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(if (favourite) "♥" else "♡", color = Color(0xFFC98291), fontSize = 23.sp,
                    modifier = Modifier.clickable(onClick = onFavourite).padding(horizontal = 5.dp))
            }
            Text(dua.arabic, modifier = Modifier.fillMaxWidth(), color = Color(0xFF1D2B25),
                fontSize = arabicTextSize.sp, textAlign = TextAlign.End, lineHeight = (arabicTextSize * 1.75f).sp)
            if (!dua.audioUrl.isNullOrBlank()) {
                androidx.compose.material3.OutlinedButton(onClick = { if (isPlaying) onPauseAudio() else onPlayAudio(dua.audioUrl) }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (isPlaying) "Ⅱ  Pause recitation" else "▶  Listen · Muhammad Jumah", fontSize = 12.sp)
                }
            }
            if (dua.transliteration.isNotBlank()) Text(dua.transliteration, color = Color(0xFF087653), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            if (dua.translation.isNotBlank()) Text(dua.translation, color = Color(0xFF68766F), fontSize = 13.sp, lineHeight = 20.sp)
            if (dua.repeatCount != null) Text("REPEAT  •  " + dua.repeatCount + " TIMES", color = Color(0xFF087653), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("SOURCE  •  Hisn al-Muslim " + dua.sourceReference, color = Color(0xFF68766F), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DuaCategoryCard(icon: String, title: String, subtitle: String, alternate: Boolean, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (alternate) Color(0xFFF8F2F8) else Color(0xFFEAF4EF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color.White.copy(alpha = 0.78f), shape = RoundedCornerShape(13.dp)) {
                Text(icon, Modifier.padding(11.dp), fontSize = 21.sp)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Color(0xFF1D2B25), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color(0xFF68766F), fontSize = 11.sp)
            }
            Text("›", color = Color(0xFF087653), fontSize = 25.sp)
        }
    }
}

@Composable
private fun DuaIndexRow(number: Int, title: String, subtitle: String, favourite: Boolean, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F3EC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0xFFEAF4EF), shape = RoundedCornerShape(11.dp)) {
                Text(if (number > 0) number.toString() else "♥", color = Color(0xFF087653), fontSize = 12.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Color(0xFF1D2B25), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color(0xFF68766F), fontSize = 10.sp)
            }
            Text(if (favourite) "♥" else "›", color = if (favourite) Color(0xFFC98291) else Color(0xFF087653), fontSize = 18.sp)
        }
    }
}

@Composable
private fun DuaFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) androidx.compose.material3.Button(onClick = onClick,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color(0xFF087653)),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
        Text(label, fontSize = 11.sp)
    } else androidx.compose.material3.OutlinedButton(onClick = onClick,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
        Text(label, fontSize = 11.sp)
    }
}

@Composable
private fun DuaNotice(title: String, message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF4E2E5)), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Color(0xFF1D2B25), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(message, color = Color(0xFF68766F), fontSize = 11.sp)
        }
    }
}
