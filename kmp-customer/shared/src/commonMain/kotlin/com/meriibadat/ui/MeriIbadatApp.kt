package com.meriibadat.ui

import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
                    "Meri Ibadat",
                    color = Ink,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("A calmer way to stay connected.", color = MutedInk, fontSize = 14.sp)
            }
            Surface(color = Gold, shape = RoundedCornerShape(18.dp)) {
                Text("☾", modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp), fontSize = 26.sp, color = Forest)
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
            FeatureCard("🤲", "Duas & Azkar", "Daily supplications and remembrance", Mint)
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
    background: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
