package com.meriibadat.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meriibadat.design.MeriIbadatPalette

private val Sage = Color(0xFFDCEBDD)
private val Mint = Color(0xFFEAF4EC)
private val Forest = Color(0xFF315B43)
private val Gold = Color(0xFFF3E4B7)
private val AntiqueGold = Color(0xFFB18A3B)
private val Blush = Color(0xFFF6E1E6)
private val Rose = Color(0xFFC98291)
private val WarmWhite = Color(0xFFFFFCF7)
private val Ink = Color(0xFF26352B)
private val MutedInk = Color(0xFF657267)

@Composable
private fun QalboraBrandMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val unit = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = Forest, radius = unit * 0.48f, center = center)
        drawCircle(color = Gold, radius = unit * 0.30f, center = Offset(center.x - unit * 0.055f, center.y + unit * 0.015f))
        drawCircle(color = Forest, radius = unit * 0.30f, center = Offset(center.x + unit * 0.085f, center.y - unit * 0.075f))
        val star = Path().apply {
            moveTo(center.x + unit * 0.23f, center.y - unit * 0.39f)
            lineTo(center.x + unit * 0.275f, center.y - unit * 0.285f)
            lineTo(center.x + unit * 0.39f, center.y - unit * 0.275f)
            lineTo(center.x + unit * 0.305f, center.y - unit * 0.20f)
            lineTo(center.x + unit * 0.33f, center.y - unit * 0.085f)
            lineTo(center.x + unit * 0.23f, center.y - unit * 0.145f)
            lineTo(center.x + unit * 0.13f, center.y - unit * 0.085f)
            lineTo(center.x + unit * 0.155f, center.y - unit * 0.20f)
            lineTo(center.x + unit * 0.07f, center.y - unit * 0.275f)
            lineTo(center.x + unit * 0.185f, center.y - unit * 0.285f)
            close()
        }
        drawPath(path = star, color = Gold)
    }
}

@Composable
fun MeriIbadatApp() {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest,
            onPrimary = Color.White,
            secondary = AntiqueGold,
            onSecondary = Ink,
            tertiary = Rose,
            onTertiary = Ink,
            background = WarmWhite,
            onBackground = Ink,
            surface = WarmWhite,
            onSurface = Ink
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = WarmWhite) {
            CustomerHomeScreen()
        }
    }
}

@Composable
private fun CustomerHomeScreen() {
    var activeTab by remember { mutableStateOf("Home") }
    var selectedSection by remember { mutableStateOf<String?>(null) }
    var showScriptPicker by remember { mutableStateOf(false) }
    if (selectedSection != null) { SectionDetailScreen(section = selectedSection!!, onBack = { selectedSection = null }); return }
    if (showScriptPicker) { QuranScriptScreen(onBack = { showScriptPicker = false }); return }
    Column(Modifier.fillMaxSize().background(WarmWhite)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            when (activeTab) {
                "Home" -> QalboraHomeScreen(onNavigate = { activeTab = it }, onSection = { selectedSection = it })
                "Ibaadaat" -> IbaadaatScreen(onSection = { selectedSection = it }, onNavigate = { activeTab = it })
                "Qibla" -> QiblaScreen()
                "Quran" -> QuranScreen(onScript = { showScriptPicker = true })
                "Profile" -> ProfileSettingsScreen()
            }
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            listOf("Home", "Ibaadaat", "Qibla", "Quran", "Profile").forEach { tab ->
                Column(Modifier.weight(1f).clickable { activeTab = tab }.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(when (tab) { "Home" -> "⌂"; "Ibaadaat" -> "☾"; "Qibla" -> "⌖"; "Quran" -> "▤"; else -> "●" },
                        color = if (activeTab == tab) Forest else MutedInk, fontSize = 20.sp)
                    Text(tab, color = if (activeTab == tab) Forest else MutedInk, fontSize = 10.sp,
                        fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
private fun QalboraHomeScreen(onNavigate: (String) -> Unit, onSection: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Assalamu Alaikum", color = MutedInk, fontSize = 13.sp)
            Text("QALBORA", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("A calmer way to stay connected.", color = MutedInk, fontSize = 12.sp)
        }
        Surface(color = Gold, shape = RoundedCornerShape(18.dp)) { QalboraBrandMark(Modifier.padding(8.dp).size(42.dp)) }
    }
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("YOUR DAILY WORSHIP", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Make space for what matters.", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            Text("Prayer times and reminders become available after you set your location and preferences.", color = MutedInk, fontSize = 13.sp)
            Text("Set prayer preferences  →", color = Forest, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onNavigate("Profile") }.padding(top = 4.dp))
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Your Ibaadaat", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.weight(1f))
        Text("View all  →", color = Forest, fontSize = 12.sp, modifier = Modifier.clickable { onNavigate("Ibaadaat") })
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HomeTile("📖", "Al Quran", Mint, Modifier.weight(1f)) { onNavigate("Quran") }
        HomeTile("🧭", "Qibla", Blush, Modifier.weight(1f)) { onNavigate("Qibla") }
        HomeTile("📿", "Tasbih", Gold, Modifier.weight(1f)) { onSection("duas") }
    }
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Mint)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("DUA OF THE DAY", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("رَبِّ زِدْنِي عِلْمًا", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
            Text("Rabbi zidni ilma", color = Forest, fontSize = 13.sp)
            Text("My Lord, increase me in knowledge.", color = MutedInk, fontSize = 13.sp)
            Text("Quran 20:114", color = AntiqueGold, fontSize = 11.sp)
        }
    }
    Text("Explore more", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    FeatureCard("🤲", "Duas & Azkar", "Supplications for every moment", Mint, onClick = { onSection("duas") })
    FeatureCard("🕌", "How to Pray", "Learn salah step by step", Sage, onClick = { onSection("prayer") })
    FeatureCard("💚", "Zakat & Giving", "Give with knowledge and care", Gold, onClick = { onSection("giving") })
}

@Composable
private fun HomeTile(icon: String, title: String, background: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.clickable(onClick = onClick), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = background)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 17.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(icon, fontSize = 25.sp); Text(title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun IbaadaatScreen(onSection: (String) -> Unit, onNavigate: (String) -> Unit) {
    Text("Ibaadaat", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Text("Your everyday acts of worship, all in one place.", color = MutedInk, fontSize = 13.sp)
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("A MOMENT OF REFLECTION", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Small, consistent deeds are beloved.", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Text("Build a gentle daily routine at your own pace.", color = MutedInk, fontSize = 12.sp)
        }
    }
    FeatureCard("📖", "Al Quran", "Read and continue your recitation", Mint, onClick = { onNavigate("Quran") })
    FeatureCard("🧭", "Qibla", "Find the direction of the Kaaba", Blush, onClick = { onNavigate("Qibla") })
    FeatureCard("📿", "Tasbih", "Keep track of your daily dhikr", Gold, onClick = { onSection("duas") })
    FeatureCard("🤲", "Duas & Azkar", "Morning, evening and daily supplications", Mint, onClick = { onSection("duas") })
    FeatureCard("🕌", "How to Pray", "Salah steps and rakats", Sage, onClick = { onSection("prayer") })
    FeatureCard("💚", "Zakat & Giving", "Zakat, Fitra and sadaqah", Gold, onClick = { onSection("giving") })
    FeatureCard("🌙", "Ramadan", "Fasting and seasonal worship", Blush, onClick = { onSection("duas") })
}

@Composable
private fun QiblaScreen() {
    Text("Qibla", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Text("Face the direction of the Kaaba.", color = MutedInk, fontSize = 13.sp)
    Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
        Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("🕋", fontSize = 30.sp); Text("QIBLA COMPASS", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Surface(color = WarmWhite, shape = RoundedCornerShape(120.dp)) {
                Column(Modifier.padding(28.dp).size(190.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween) {
                    Text("N", color = Forest, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("◉", color = AntiqueGold, fontSize = 76.sp)
                    Text("S", color = MutedInk, fontSize = 13.sp)
                }
            }
            Text("Compass calibration required", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text("Live direction needs device compass and location access. This screen is a preview; it does not yet report a measured Qibla bearing.", color = MutedInk, fontSize = 12.sp)
        }
    }
    Text("For best accuracy, keep your phone away from magnetic objects and calibrate the compass when prompted.", color = MutedInk, fontSize = 12.sp)
}

@Composable
private fun QuranScreen(onScript: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val surahs = listOf("Al-Fatihah" to "الفاتحة • 7 verses", "Al-Baqarah" to "البقرة • 286 verses",
        "Ali 'Imran" to "آل عمران • 200 verses", "An-Nisa" to "النساء • 176 verses",
        "Al-Ma'idah" to "المائدة • 120 verses", "Al-An'am" to "الأنعام • 165 verses",
        "Al-A'raf" to "الأعراف • 206 verses", "Al-Anfal" to "الأنفال • 75 verses",
        "At-Tawbah" to "التوبة • 129 verses", "Yunus" to "يونس • 109 verses",
        "Hud" to "هود • 123 verses", "Yusuf" to "يوسف • 111 verses")
    Text("Al Quran", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Text("The Noble Quran", color = MutedInk, fontSize = 13.sp)
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Mint)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("READING PREFERENCE", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("Arabic script: choose your Mushaf style", color = Ink, fontSize = 14.sp)
            Text("Change script  →", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onScript))
        }
    }
    androidx.compose.material3.OutlinedTextField(value = query, onValueChange = { query = it },
        modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Search surah") })
    surahs.filter { it.first.contains(query, ignoreCase = true) }.forEachIndexed { index, surah ->
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Sage, shape = RoundedCornerShape(10.dp)) { Text("${index + 1}", modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp), color = Forest, fontSize = 12.sp) }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(surah.first, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(surah.second.substringAfter(" • "), color = MutedInk, fontSize = 11.sp)
                }
                Text(surah.second.substringBefore(" • "), color = Forest, fontSize = 18.sp)
            }
        }
    }
    Text("Showing an initial surah catalogue. Full Quran text and recitation require reviewed, licensed source data before release.", color = MutedInk, fontSize = 11.sp)
}

@Composable
private fun QuranScriptScreen(onBack: () -> Unit) {
    var selected by remember { mutableStateOf("Uthmani") }
    Text("‹  Back", color = Forest, fontSize = 15.sp, modifier = Modifier.clickable(onClick = onBack).padding(vertical = 6.dp))
    Text("Quran script", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
    Text("Choose the Arabic script style used for reading.", color = MutedInk, fontSize = 13.sp)
    listOf("Indo-Pak", "Uthmani").forEach { style ->
        Card(modifier = Modifier.fillMaxWidth().clickable { selected = style }, shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = if (selected == style) Sage else Color.White)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(style, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (style == "Indo-Pak") "Common South Asian print style" else "Madina Mushaf / standard Uthmani style", color = MutedInk, fontSize = 12.sp)
                }
                Text(if (selected == style) "✓" else "○", color = Forest, fontSize = 21.sp)
            }
        }
    }
    Text("Selected: $selected", color = Forest, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Text("The preference is held for this session. Persisting it to the user's account and switching the actual Quran text source are follow-up integration work.", color = MutedInk, fontSize = 12.sp)
}

@Composable
private fun ProfileSettingsScreen() {
    Text("Profile & Settings", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    Text("Manage your account and app preferences.", color = MutedInk, fontSize = 13.sp)
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = WarmWhite, shape = RoundedCornerShape(40.dp)) { Text("👤", modifier = Modifier.padding(15.dp), fontSize = 24.sp) }
            Column(Modifier.padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Your Qalbora profile", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("Sign in to sync your preferences", color = MutedInk, fontSize = 12.sp)
            }
        }
    }
    Text("PERSONALISATION", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    SettingsRow("Prayer preferences", "Calculation method, madhhab and reminders")
    SettingsRow("Location", "Set your city for prayer times and Qibla")
    SettingsRow("Quran preferences", "Arabic script, translation and reciter")
    SettingsRow("Notifications", "Prayer reminders and daily reflections")
    Text("APP & SUPPORT", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    SettingsRow("Language", "Choose your preferred app language")
    SettingsRow("Appearance", "Light theme")
    SettingsRow("Privacy & permissions", "Manage location and notification access")
    SettingsRow("Help & feedback", "Get support and share feedback")
    SettingsRow("About Qalbora", "Version and app information")
}

@Composable
private fun SettingsRow(title: String, subtitle: String) {
    Card(shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = MutedInk, fontSize = 11.sp)
            }
            Text("›", color = Forest, fontSize = 22.sp)
        }
    }
}

@Composable
private fun FeatureCard(
    icon: String,
    title: String,
    subtitle: String,
    background: Color,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = Color.White.copy(alpha = 0.72f), shape = RoundedCornerShape(14.dp)) {
                Text(icon, modifier = Modifier.padding(12.dp), fontSize = 22.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                Text(subtitle, color = MutedInk, fontSize = 12.sp)
            }
        }
    }
}


@Composable
private fun SectionDetailScreen(section: String, onBack: () -> Unit) {
    var selectedSchool by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier.fillMaxSize().background(WarmWhite)
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("‹  Back", color = Forest, fontSize = 16.sp,
            modifier = Modifier.clickable(onClick = onBack).padding(vertical = 8.dp))
        when (section) {
            "duas" -> {
                Text("Duas & Azkar", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("A daily supplication library, organized by the moments of your day.", color = MutedInk)
                val categories = listOf(
                    "After every salah", "After Fajr", "After Dhuhr", "After Asr", "After Maghrib", "After Isha", "Janazah supplications", "Before eating", "After eating",
                    "Before drinking", "After drinking", "Before sleeping", "After waking",
                    "Before wudu", "After wudu", "Entering the toilet", "Leaving the toilet",
                    "Entering home", "Leaving home", "Entering the masjid", "Leaving the masjid",
                    "Morning adhkar", "Evening adhkar", "Travel duas", "Dressing",
                    "Sneezing", "Illness and healing", "Rain", "For parents and family",
                    "Distress and anxiety"
                )
                categories.forEach { CategoryRow(it, "Arabic • transliteration • translation • source") }
                Text("Religious text will be published only after source, authenticity, translation and licensing review.", color = MutedInk, fontSize = 12.sp)
            }
            "prayer" -> {
                Text("How to Pray", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Daily obligatory Fard rakats", color = Forest, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                listOf("Fajr" to "2 Fard", "Dhuhr" to "4 Fard", "Asr" to "4 Fard", "Maghrib" to "3 Fard", "Isha" to "4 Fard").forEach { CategoryRow(it.first, it.second) }
                Text("Select your madhhab", color = Forest, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Hanafi", "Shafi", "Maliki", "Hanbali").forEach { school ->
                        Surface(
                            modifier = Modifier.clickable { selectedSchool = school },
                            color = if (selectedSchool == school) Sage else Mint,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(school, modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp), color = Forest, fontSize = 12.sp)
                        }
                    }
                }
                Text(
                    selectedSchool?.let { "Selected: $it. School-reviewed Sunnah, Nafl and Witr details will be loaded when the reviewed guide is published." }
                        ?: "Choose a madhhab to see its reviewed Sunnah Muakkadah, Sunnah Ghair Muakkadah, Nafl and Witr guidance. No school is preselected.",
                    color = MutedInk
                )
                Text("Prayer sequence", color = Forest, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                listOf("Prepare and face the Qibla", "Make intention and begin with Takbir", "Stand for recitation (Qiyam)", "Perform Ruku", "Rise from Ruku", "Perform Sujood", "Sit between the two prostrations", "Complete the remaining rakats", "Final Tashahhud, salawat and Salam").forEachIndexed { index, step -> CategoryRow("${index + 1}. $step", "Learning illustration and evidence reviewed before publication") }
                Text("Other learning guides", color = Forest, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                listOf("Wudu step-by-step", "Janazah prayer (separate guide; not a normal rakat prayer)", "Jumuah and travel prayer").forEach { CategoryRow(it, "Step-by-step guide • evidence references • reviewed") }
                Text("Prayer guides will include school-specific differences and references reviewed by qualified scholars.", color = MutedInk, fontSize = 12.sp)
            }
            "giving" -> {
                Text("Zakat & Giving", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Learn, calculate and give through verified charitable organizations.", color = MutedInk)
                listOf(
                    "Zakat" to "A guided calculator with assets, eligible liabilities, nisab basis and scholar-method notes.",
                    "Zakat al-Fitr (Fitra)" to "Per-person amount and local authority guidance for the selected country and year.",
                    "Sadaqah" to "Voluntary giving to eligible causes.",
                    "Sadaqah Jariyah" to "Ongoing-benefit projects such as water, education and sustainable services.",
                    "Fidya" to "Guidance and locally reviewed rates where applicable.",
                    "Kaffarah" to "Guidance with the relevant scholarly and local authority references.",
                    "Ushr" to "Agricultural giving guidance where applicable.",
                    "Qurbani / Udhiyah" to "Seasonal options with transparent animal, region and distribution details.",
                    "General charity" to "Food, clean water, healthcare, education, shelter, orphans, refugees and disaster relief."
                ).forEach { CategoryRow(it.first, it.second) }
                CategoryRow("Request assistance", "People and families can request food, clean water, medical care, education, shelter, clothing, emergency cash, livelihood or disaster support.")
                CategoryRow("Aid delivery and impact", "Track approved distributions and privacy-safe impact reports by region and cause.")
                Text("No fixed global rates are assumed. Calculations depend on currency, date, local authority and scholarly method. Charity organizations must be verified before donations are enabled; fees, restrictions and impact reports will be shown.", color = MutedInk, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CategoryRow(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Mint)
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MutedInk, fontSize = 12.sp)
        }
    }
}
