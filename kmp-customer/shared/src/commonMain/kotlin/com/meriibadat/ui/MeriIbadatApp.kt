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
    var selectedSection by remember { mutableStateOf<String?>(null) }
    selectedSection?.let { section ->
        SectionDetailScreen(section = section, onBack = { selectedSection = null })
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmWhite)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Assalamu Alaikum", color = Forest, fontSize = 14.sp)
                Text(
                    "QALBORA",
                    color = Ink,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Connect With Your Faith.", color = MutedInk, fontSize = 14.sp)
            }
            Surface(color = Gold, shape = RoundedCornerShape(20.dp)) {
                QalboraBrandMark(Modifier.padding(9.dp).size(48.dp))
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Sage)
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("TODAY'S PRAYER TIMES", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Set your location", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Prayer times will be shown after location and calculation preferences are configured.",
                    color = MutedInk,
                    fontSize = 14.sp
                )
                Text("Calculation + verified Masjid timetable supported", color = Forest, fontSize = 12.sp)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Your daily essentials", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(8.dp))
            Text("✦", color = AntiqueGold, fontSize = 17.sp)
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard("📖", "Al Quran", "Read, listen and continue your recitation", Mint)
            FeatureCard("🧭", "Qibla", "Find the direction of the Kaaba", Blush)
            FeatureCard("📿", "Tasbih", "Keep your daily dhikr close", Gold)
            FeatureCard("🕌", "Nearby Masjids", "Discover verified local prayer schedules", Sage)
            FeatureCard("🌙", "Ramadan", "Sehri, Iftar and fasting calendar", Blush)
            FeatureCard("🤲", "Duas & Azkar", "Daily supplications for everyday life", Mint, onClick = { selectedSection = "duas" })
            FeatureCard("🕌", "How to Pray", "Salah steps and Fard, Sunnah and Nafl rakats", Sage, onClick = { selectedSection = "prayer" })
            FeatureCard("💚", "Zakat & Giving", "Zakat, Fitra, Sadaqah and trusted causes", Gold, onClick = { selectedSection = "giving" })
        }

        Text(
            "Thoughtfully designed with soft sage, warm gold and blush accents.",
            color = MutedInk,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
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
