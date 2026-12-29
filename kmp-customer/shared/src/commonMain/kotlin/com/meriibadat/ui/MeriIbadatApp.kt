package com.meriibadat.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.meriibadat.audio.QuranAudioPlayer
import com.meriibadat.auth.QalboraAuthRepository
import com.meriibadat.auth.QalboraSupabaseClient
import com.meriibadat.auth.AuthResult
import io.github.jan.supabase.auth.auth
import com.meriibadat.network.LivePrayerTimes
import com.meriibadat.network.NearbyMasjid
import com.meriibadat.network.QalboraLiveRepository
import com.meriibadat.network.QuranVerse
import com.meriibadat.network.JuzVerse
import com.meriibadat.network.SurahSummary
import com.russhwolf.settings.Settings
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import kotlin.math.roundToInt

private val Forest = Color(0xFF087653)
private val Sage = Color(0xFFEAF4EF)
private val Mint = Color(0xFFF8F2F8)
private val Gold = Color(0xFFD5B46B)
private val Blush = Color(0xFFF4E2E5)
private val WarmWhite = Color(0xFFFFFFFF)
private val Ink = Color(0xFF1D2B25)
private val Muted = Color(0xFF68766F)
private val Rose = Color(0xFFC98291)

private enum class QalboraLanguage(val code: String, val label: String) { ENGLISH("en", "English"), HINDI("hi", "हिन्दी"), URDU("ur", "اردو") }
private enum class QalboraTab(val title: String, val symbol: String) { HOME("Home", "⌂"), READING("Reading", "📖"), IBAADAAT("Ibaadaat", "🕌"), QIBLA("Qibla", "🧭"), SETTINGS("Settings", "⚙"), PRAYER("Prayer", "◷"), QURAN("Quran", "۞"), MORE("More", "☰") }
private fun appText(language: QalboraLanguage, key: String): String {
    val table = mapOf(
        "Home" to listOf("Home", "होम", "صفحۂ اول"), "Reading" to listOf("Reading", "पढ़ना", "مطالعہ"), "Ibaadaat" to listOf("Ibaadaat", "इबादत", "عبادات"), "Qibla" to listOf("Qibla", "क़िबला", "قبلہ"), "Settings" to listOf("Settings", "सेटिंग्स", "ترتیبات"), "Prayer" to listOf("Prayer", "नमाज़", "نماز"),
        "Quran" to listOf("Quran", "क़ुरआन", "قرآن"), "More" to listOf("More", "और", "مزید"),
        "Assalamu Alaikum" to listOf("Assalamu Alaikum", "अस्सलामु अलैकुम", "السلام علیکم"),
        "Your day with Qalbora" to listOf("Your day with Qalbora", "Qalbora के साथ आपका दिन", "Qalbora کے ساتھ آپ کا دن"),
        "Continue your worship" to listOf("Continue your worship", "अपनी इबादत जारी रखें", "اپنی عبادت جاری رکھیں"),
        "Explore more" to listOf("Explore more", "और देखें", "مزید دیکھیں"), "Daily prayer" to listOf("Daily prayer", "आज की नमाज़", "آج کی نماز"),
        "Prayer Times" to listOf("Prayer Times", "नमाज़ के समय", "نماز کے اوقات"),
        "Al Quran" to listOf("Al Quran", "अल-क़ुरआन", "القرآن"),
        "Nearby Masjids" to listOf("Nearby Masjids", "आस-पास की मस्जिदें", "قریبی مساجد"),
        "Tasbih" to listOf("Tasbih", "तस्बीह", "تسبیح"),
        "Duas & Azkar" to listOf("Duas & Azkar", "दुआएँ और अज़कार", "دعائیں اور اذکار"),
        "Ramadan" to listOf("Ramadan", "रमज़ान", "رمضان"),
        "How to Pray" to listOf("How to Pray", "नमाज़ कैसे पढ़ें", "نماز کیسے پڑھیں"),
        "Zakat & Giving" to listOf("Zakat & Giving", "ज़कात और दान", "زکوٰۃ اور عطیہ"),
        "Qibla" to listOf("Qibla", "क़िबला", "قبلہ"),
        "Read & listen" to listOf("Read & listen", "पढ़ें और सुनें", "پڑھیں اور سنیں"),
        "Find places nearby" to listOf("Find places nearby", "पास की जगहें खोजें", "قریبی مقامات تلاش کریں"),
        "Surah list" to listOf("Surah list", "सूरह सूची", "سورتوں کی فہرست"),
        "Listen to this Surah" to listOf("Listen to this Surah", "इस सूरह को सुनें", "اس سورت کو سنیں"),
        "Choose Qari" to listOf("Choose Qari", "क़ारी चुनें", "قاری منتخب کریں"),
        "Places around you" to listOf("Places around you", "आपके आस-पास की जगहें", "آپ کے آس پاس کے مقامات"),
        "Salah & Wudu" to listOf("Salah & Wudu", "नमाज़ और वुज़ू", "نماز اور وضو"),
        "Estimate & giving" to listOf("Estimate & giving", "अनुमान और दान", "اندازہ اور عطیہ"),
        "Sehri & Iftar" to listOf("Sehri & Iftar", "सहरी और इफ़्तार", "سحری اور افطار"),
        "Explore Qalbora" to listOf("Explore Qalbora", "Qalbora देखें", "Qalbora دریافت کریں"),
        "Open feature" to listOf("Open feature", "फ़ीचर खोलें", "فیچر کھولیں"),
        "A moment of reflection" to listOf("A moment of reflection", "चिंतन का एक पल", "غور و فکر کا ایک لمحہ"),
        "Make room for prayer, gratitude and remembrance in your day." to listOf("Make room for prayer, gratitude and remembrance in your day.", "अपने दिन में नमाज़, शुक्र और ज़िक्र के लिए जगह बनाएँ।", "اپنے دن میں نماز، شکر اور ذکر کے لیے جگہ بنائیں۔"),
        "Load prayer times" to listOf("Load prayer times", "नमाज़ के समय देखें", "نماز کے اوقات دیکھیں"),
        "VIEW ALL  ›" to listOf("VIEW ALL  ›", "सभी देखें  ›", "سب دیکھیں  ›"),
        "List" to listOf("List", "सूची", "فہرست"),
        "Map" to listOf("Map", "नक्शा", "نقشہ"),
        "View on map" to listOf("View on map", "नक्शे पर देखें", "نقشے پر دیکھیں")
    )
    val index = when(language) { QalboraLanguage.ENGLISH -> 0; QalboraLanguage.HINDI -> 1; QalboraLanguage.URDU -> 2 }
    return table[key]?.get(index) ?: key
}

@Composable
fun MeriIbadatApp() {
    val repository = remember { QalboraLiveRepository() }
    val authRepository = remember { QalboraAuthRepository(QalboraSupabaseClient.instance) }
    var tab by remember { mutableStateOf(QalboraTab.HOME) }
    val onboardingPreferences = remember { Settings() }
    var onboardingComplete by remember { mutableStateOf(onboardingPreferences.getBoolean("onboarding_completed", false)) }
    val learningPreferences = remember { Settings() }
    var lastReadSurahNumber by remember { mutableIntStateOf(learningPreferences.getInt("quran_last_surah", 0)) }
    var onboardingPage by remember { mutableIntStateOf(0) }
    var showSplash by remember { mutableStateOf(!onboardingComplete) }
    var accountEmail by remember { mutableStateOf("") }
    var signedInEmail by remember { mutableStateOf(authRepository.signedInEmail()) }
    var accountPassword by remember { mutableStateOf("") }
    var accountNewPassword by remember { mutableStateOf("") }
    var authMode by remember { mutableStateOf("signin") }
    var authMessage by remember { mutableStateOf<String?>(null) }
    var authBusy by remember { mutableStateOf(false) }
    val savedLanguage = rememberPreferredLanguage()
    val language = QalboraLanguage.entries.firstOrNull { it.code == savedLanguage.value } ?: QalboraLanguage.ENGLISH
    var languageMenu by remember { mutableStateOf(false) }
    var feature by remember { mutableStateOf<String?>(null) }
    var qaidaLessonReturn by remember { mutableStateOf(false) }
    var islamicEventsReturn by remember { mutableStateOf(false) }
    var latitude by remember { mutableStateOf("19.0760") }
    var longitude by remember { mutableStateOf("72.8777") }
    val compassHeading = rememberCompassHeading(latitude.toDoubleOrNull() ?: 19.0760, longitude.toDoubleOrNull() ?: 72.8777)
    var city by remember { mutableStateOf("Mumbai, India") }
    var method by remember { mutableIntStateOf(1) }
    var hanafi by remember { mutableStateOf(true) }
    var prayer by remember { mutableStateOf<LivePrayerTimes?>(null) }
    var qibla by remember { mutableStateOf<Double?>(null) }
    val quranCacheSettings = remember { Settings() }
    fun readCachedSurahs(): List<SurahSummary> = quranCacheSettings.getString("quran_surah_catalog_v1", "").lineSequence().mapNotNull { line ->
        val parts = line.split("|")
        if (parts.size != 6) null else runCatching {
            SurahSummary(parts[0].toInt(), parts[1], parts[2], parts[3], parts[4].toInt(), parts[5])
        }.getOrNull()
    }.toList()
    var surahs by remember { mutableStateOf(readCachedSurahs()) }
    var quranSearchExpanded by remember { mutableStateOf(false) }
    var verses by remember { mutableStateOf<List<QuranVerse>>(emptyList()) }
    var selectedSurah by remember { mutableStateOf<SurahSummary?>(null) }
    var selectedJuz by remember { mutableIntStateOf(0) }
    var juzVerses by remember { mutableStateOf<List<JuzVerse>>(emptyList()) }
    var juzPageVerses by remember { mutableStateOf<List<JuzVerse>>(emptyList()) }
    var quranSearch by remember { mutableStateOf("") }
    var quranBrowseMode by remember { mutableStateOf("Surah") }
    var selectedTranslation by remember { mutableStateOf("en.sahih") }
    var masjids by remember { mutableStateOf<List<NearbyMasjid>>(emptyList()) }
    var ramadanRows by remember { mutableStateOf<List<LivePrayerTimes>>(emptyList()) }
    var ramadanMonth by remember { mutableStateOf("3") }
    var ramadanYear by remember { mutableStateOf("2027") }
    val tasbihStore = remember { com.meriibadat.domain.TasbihLocalStore() }
    var tasbihSnapshot by remember { mutableStateOf(tasbihStore.load()) }
    val tasbihStats = remember(tasbihSnapshot.totalCount) { tasbihStore.stats() }
    val tasbihCount = tasbihSnapshot.subhanAllahCount + tasbihSnapshot.alhamdulillahCount + tasbihSnapshot.AllahuAkbarCount
    val tasbihTarget = tasbihSnapshot.target
    val dhikr = tasbihSnapshot.dhikr
    fun updateTasbih(snapshot: com.meriibadat.domain.TasbihSnapshot) {
        tasbihSnapshot = snapshot
        tasbihStore.save(snapshot)
    }
    fun countTasbih() {
        val s = tasbihSnapshot
        val next = when {
            s.subhanAllahCount < 33 -> s.copy(
                subhanAllahCount = s.subhanAllahCount + 1,
                count = s.subhanAllahCount + 1,
                target = 33,
                dhikr = "SubhanAllah",
                arabic = "سُبْحَانَ اللّٰهِ",
                transliteration = "SubhanAllah",
                translation = "Glory be to Allah",
                totalCount = s.totalCount + 1
            )
            s.alhamdulillahCount < 33 -> s.copy(
                alhamdulillahCount = s.alhamdulillahCount + 1,
                count = s.alhamdulillahCount + 1,
                target = 33,
                dhikr = "Alhamdulillah",
                arabic = "الْحَمْدُ لِلّٰهِ",
                transliteration = "Alhamdulillah",
                translation = "All praise is for Allah",
                totalCount = s.totalCount + 1
            )
            s.AllahuAkbarCount < 34 -> s.copy(
                AllahuAkbarCount = s.AllahuAkbarCount + 1,
                count = s.AllahuAkbarCount + 1,
                target = 34,
                dhikr = "Allahu Akbar",
                arabic = "اللّٰهُ أَكْبَرُ",
                transliteration = "Allahu Akbar",
                translation = "Allah is the Greatest",
                totalCount = s.totalCount + 1
            )
            else -> s
        }
        if (next != s) {
            updateTasbih(next)
            tasbihStore.recordCount()
        }
    }
    fun undoTasbih() {
        if (tasbihSnapshot.count > 0) {
            updateTasbih(tasbihSnapshot.copy(count = tasbihSnapshot.count - 1, totalCount = (tasbihSnapshot.totalCount - 1).coerceAtLeast(0)))
            tasbihStore.recordUndo()
        }
    }
    var assets by remember { mutableStateOf("0") }
    var liabilities by remember { mutableStateOf("0") }
    var nisab by remember { mutableStateOf("0") }
    var zakatResult by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val mainScrollState = rememberScrollState()
    var locationRefreshKey by remember { mutableIntStateOf(1) }
    LaunchedEffect(tab, feature) { mainScrollState.scrollTo(0) }

    fun runRemote(block: suspend () -> Unit) {
        scope.launch {
            loading = true
            error = null
            try { block() } catch (_: Exception) {
                error = "Unable to refresh right now. Please check your connection and try again."
            } finally { loading = false }
        }
    }

    LaunchedEffect(Unit) {
        if (showSplash) {
            delay(1100)
            showSplash = false
        }
        if (surahs.isEmpty()) runRemote {
            val loaded = repository.surahs()
            surahs = loaded
            quranCacheSettings.putString("quran_surah_catalog_v1", loaded.joinToString("\n") {
                listOf(it.number, it.arabicName, it.englishName, it.englishMeaning, it.ayahCount, it.revelationType).joinToString("|")
            })
        }
    }

    LaunchedEffect(latitude, longitude, method, hanafi) {
        runRemote {
            val lat = latitude.toDouble()
            val lon = longitude.toDouble()
            city = repository.reverseGeocode(lat, lon)
            prayer = repository.prayerTimes(lat, lon, method, if (hanafi) 1 else 0, city)
        }
    }

    LaunchedEffect(feature, latitude, longitude) {
        if (feature == "Qibla") runRemote {
            qibla = repository.qibla(latitude.toDouble(), longitude.toDouble()).directionDegrees
        }
    }

    LaunchedEffect(locationRefreshKey, feature, latitude, longitude) {
        if (locationRefreshKey > 1) {
            when (feature) {
                "Qibla" -> runRemote {
                    qibla = repository.qibla(latitude.toDouble(), longitude.toDouble()).directionDegrees
                }
                "Nearby Masjids" -> runRemote {
                    masjids = repository.nearbyMasjids(latitude.toDouble(), longitude.toDouble())
                }
                "Ramadan" -> runRemote {
                    ramadanRows = repository.ramadanCalendar(
                        latitude.toDouble(), longitude.toDouble(), ramadanYear.toInt(),
                        ramadanMonth.toInt(), method, if (hanafi) 1 else 0
                    )
                }
            }
        }
    }

    fun navigateBack() {
        when {
            selectedJuz > 0 -> { selectedJuz = 0; juzVerses = emptyList(); juzPageVerses = emptyList() }
            selectedSurah != null -> { selectedSurah = null; verses = emptyList() }
            feature != null -> {
                if (islamicEventsReturn && feature!!.startsWith("Islamic Event|")) {
                    feature = "Islamic Events"
                    islamicEventsReturn = false
                } else if (qaidaLessonReturn && (feature!!.startsWith("Qaida Lesson ") || feature == "Qaida Letter Forms" || feature == "Qaida Arabic Alphabet")) {
                    feature = "Qaida Learning"
                    qaidaLessonReturn = false
                } else {
                    feature = null
                    if (tab == QalboraTab.PRAYER || tab == QalboraTab.QURAN || tab == QalboraTab.QIBLA) tab = QalboraTab.HOME
                }
            }
            else -> tab = QalboraTab.HOME
        }
    }
    AppBackHandler(enabled = feature != null || selectedSurah != null || selectedJuz > 0 || tab != QalboraTab.HOME, onBack = ::navigateBack)

    CompositionLocalProvider(LocalLayoutDirection provides if (language == QalboraLanguage.URDU) LayoutDirection.Rtl else LayoutDirection.Ltr) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Forest, onPrimary = Color.White, secondary = Gold,
            tertiary = Rose, background = WarmWhite, surface = WarmWhite,
            onSurface = Ink, onBackground = Ink
        )
    ) {
        Surface(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding(), color = WarmWhite) {
            Column(Modifier.fillMaxSize()) {
                if (!onboardingComplete) {
                    FirstRunExperience(
                        showSplash = showSplash,
                        page = onboardingPage,
                        onPageChange = { onboardingPage = it },
                        email = accountEmail,
                        onEmail = { accountEmail = it },
                        password = accountPassword,
                        onPassword = { accountPassword = it },
                        mode = authMode,
                        onMode = { authMode = it; authMessage = null },
                        authMessage = authMessage,
                        authBusy = authBusy,
                        onSignIn = {
                            scope.launch {
                                authBusy = true
                                val result = authRepository.signIn(accountEmail, accountPassword)
                                authMessage = when (result) {
                                    is AuthResult.SignedIn -> "Signed in as ${result.email}"
                                    is AuthResult.Failed -> result.message
                                    else -> "Please check your account details."
                                }
                                if (result is AuthResult.SignedIn) {
                                    signedInEmail = result.email
                                    onboardingPreferences.putBoolean("onboarding_completed", true)
                                    onboardingComplete = true
                                }
                                authBusy = false
                            }
                        },
                        onSignUp = {
                            scope.launch {
                                authBusy = true
                                val result = authRepository.signUp(accountEmail, accountPassword)
                                authMessage = when (result) {
                                    is AuthResult.SignedIn -> "Account created and signed in."
                                    is AuthResult.EmailConfirmationRequired -> "Confirmation email sent to ${result.email}. Open the email on this device to confirm."
                                    is AuthResult.Failed -> result.message
                                    else -> "Registration could not be completed."
                                }
                                if (result is AuthResult.SignedIn) {
                                    signedInEmail = result.email
                                    onboardingPreferences.putBoolean("onboarding_completed", true)
                                    onboardingComplete = true
                                }
                                authBusy = false
                            }
                        },
                        onPasswordReset = {
                            scope.launch {
                                authBusy = true
                                val result = authRepository.sendPasswordReset(accountEmail)
                                authMessage = when (result) {
                                    is AuthResult.PasswordResetSent -> "Password reset email sent to ${result.email}."
                                    is AuthResult.Failed -> result.message
                                    else -> "Unable to send reset email."
                                }
                                authBusy = false
                            }
                        },
                        onContinueAsGuest = {
                            onboardingPreferences.putBoolean("onboarding_completed", true)
                            onboardingComplete = true
                        }
                    )
                } else {
                Column(
                    Modifier.weight(1f)
                        .pointerInput(mainScrollState, latitude, longitude, method, hanafi, tab) {
                            var pullDistance = 0f
                            detectVerticalDragGestures(
                                onVerticalDrag = { _, dragAmount ->
                                    if (tab == QalboraTab.HOME && mainScrollState.value == 0 && dragAmount > 0f) pullDistance += dragAmount
                                },
                                onDragEnd = {
                                    if (pullDistance > 90f) locationRefreshKey++
                                    pullDistance = 0f
                                },
                                onDragCancel = { pullDistance = 0f }
                            )
                        }
                        .verticalScroll(mainScrollState)
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (error != null) {
                        InfoCard("Unable to refresh", "Please check your internet connection or location settings, then pull down to try again.", Blush)
                    }
                    if (loading) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Loading live data…", color = Muted, fontSize = 13.sp)
                    }
                    CurrentLocationButton(refreshKey = locationRefreshKey) { lat, lon ->
                        latitude = lat.toString()
                        longitude = lon.toString()
                        city = "Locating…"
                    }
                    if ((feature != null && feature != "Duas & Azkar") || selectedSurah != null || selectedJuz > 0) {
                        AppBackButton(onBack = ::navigateBack)
                    }
                    when {
                        selectedJuz > 0 -> JuzReaderContent(
                            juz = selectedJuz,
                            verses = juzVerses,
                            pageVerses = juzPageVerses,
                            translationEdition = selectedTranslation,
                            onPageChange = { page ->
                                juzPageVerses = emptyList()
                                runRemote { juzPageVerses = repository.quranPage(page, selectedTranslation) }
                            },
                            onTranslationChange = { edition -> selectedTranslation = edition },
                            onBack = { selectedJuz = 0; juzVerses = emptyList(); juzPageVerses = emptyList() }
                        )
                        selectedSurah != null -> QuranReader(
                            surah = selectedSurah!!, verses = verses, language = language,
                            translationEdition = selectedTranslation,
                            onTranslationChange = { edition ->
                                selectedTranslation = edition
                                runRemote { verses = repository.surahVerses(selectedSurah!!.number, edition) }
                            },
                            onBack = { selectedSurah = null; verses = emptyList() }
                        )
                        feature == "App Language" -> LanguageSelectionContent(
                            language = language,
                            onSelect = { savedLanguage.value = it },
                            onBack = { feature = null }
                        )
                        feature == "Notifications" -> NotificationSettingsPage(
                            prayer = prayer,
                            onBack = { feature = null }
                        )
                        feature == "Time Format" -> TimeFormatSettingsPage(
                            onBack = { feature = null }
                        )
                        feature != null -> FeatureDetail(
                            feature = feature!!,
                            onFeature = { next ->
                                if (feature == "Qaida Learning" && (next == "Qaida Arabic Alphabet" || next == "Qaida Letter Forms" || next.startsWith("Qaida Lesson "))) qaidaLessonReturn = true
                                if (feature == "Islamic Events" && next.startsWith("Islamic Event|")) islamicEventsReturn = true
                                feature = next
                            },
                            language = language,
                            latitude = latitude, onLatitude = { latitude = it },
                            longitude = longitude, onLongitude = { longitude = it },
                            city = city, onCity = { city = it },
                            method = method, onMethod = { method = it },
                            hanafi = hanafi, onHanafi = { hanafi = it },
                            prayer = prayer,
                            onLoadPrayer = { runRemote {
                                prayer = repository.prayerTimes(
                                    latitude.toDouble(), longitude.toDouble(), method,
                                    if (hanafi) 1 else 0, city
                                )
                            } },
                            qibla = qibla, compassHeading = compassHeading,
                            onLoadQibla = { runRemote {
                                qibla = repository.qibla(latitude.toDouble(), longitude.toDouble()).directionDegrees
                            } },
                            onBack = {
                                if (islamicEventsReturn && feature?.startsWith("Islamic Event|") == true) {
                                    feature = "Islamic Events"
                                    islamicEventsReturn = false
                                } else if (qaidaLessonReturn && (feature?.startsWith("Qaida Lesson ") == true || feature == "Qaida Letter Forms" || feature == "Qaida Arabic Alphabet")) {
                                    feature = "Qaida Learning"
                                    qaidaLessonReturn = false
                                } else {
                                    feature = null
                                    if (tab == QalboraTab.PRAYER || tab == QalboraTab.QURAN) tab = QalboraTab.HOME
                                }
                            },
                            surahs = surahs, onLoadSurahs = { runRemote { surahs = repository.surahs() } },
                            onSelectSurah = { s ->
                                lastReadSurahNumber = s.number
                                learningPreferences.putInt("quran_last_surah", s.number)
                                runRemote {
                                    selectedSurah = s
                                    verses = repository.surahVerses(s.number, selectedTranslation)
                                }
                            },
                            masjids = masjids, onLoadMasjids = { runRemote {
                                masjids = repository.nearbyMasjids(latitude.toDouble(), longitude.toDouble())
                            } },
                            tasbihCount = tasbihCount, onTasbihCount = { value ->
                                if (value > tasbihCount) countTasbih() else if (value < tasbihCount) undoTasbih()
                            },
                            tasbihTarget = tasbihTarget, onTasbihTarget = { value ->
                                updateTasbih(tasbihSnapshot.copy(target = value.coerceIn(1, 100000)))
                            },
                            dhikr = dhikr, onDhikr = { value ->
                                updateTasbih(tasbihSnapshot.copy(dhikr = value, transliteration = value))
                            },
                            tasbihArabic = tasbihSnapshot.arabic,
                            tasbihTransliteration = tasbihSnapshot.transliteration,
                            tasbihTranslation = tasbihSnapshot.translation,
                            tasbihTotal = tasbihSnapshot.totalCount,
                            tasbihStats = tasbihStats,
                            onTasbihArabic = { value -> updateTasbih(tasbihSnapshot.copy(arabic = value)) },
                            onTasbihTransliteration = { value -> updateTasbih(tasbihSnapshot.copy(transliteration = value)) },
                            onTasbihTranslation = { value -> updateTasbih(tasbihSnapshot.copy(translation = value)) },
                            onTasbihCountTap = { countTasbih() },
                            onTasbihUndo = { undoTasbih() },
                            onTasbihReset = { updateTasbih(tasbihSnapshot.copy(count = 0, totalCount = 0, subhanAllahCount = 0, alhamdulillahCount = 0, AllahuAkbarCount = 0, target = 33, dhikr = "SubhanAllah", arabic = "سُبْحَانَ اللّٰهِ", transliteration = "SubhanAllah", translation = "Glory be to Allah")) },
                            assets = assets, onAssets = { assets = it },
                            liabilities = liabilities, onLiabilities = { liabilities = it },
                            nisab = nisab, onNisab = { nisab = it },
                            zakatResult = zakatResult, onZakatResult = { zakatResult = it },
                            ramadanMonth = ramadanMonth, onRamadanMonth = { ramadanMonth = it },
                            ramadanYear = ramadanYear, onRamadanYear = { ramadanYear = it },
                            ramadanRows = ramadanRows, onLoadRamadan = { runRemote {
                                ramadanRows = repository.ramadanCalendar(
                                    latitude.toDouble(), longitude.toDouble(),
                                    ramadanYear.toInt(), ramadanMonth.toInt(), method,
                                    if (hanafi) 1 else 0
                                )
                            } }
                        )
                        tab == QalboraTab.HOME -> HomeContent(
                            city = city, prayer = prayer, language = language,
                            onPrayer = { feature = "Prayer Times" },
                            onOpenQuran = { tab = QalboraTab.READING; feature = null },
                            onQaida = { feature = "Qaida Learning" },
                            onIslamicEvents = { feature = "Islamic Events" },
                            onLoadPrayer = { locationRefreshKey++ },
                            onRefreshLocation = { locationRefreshKey++ }
                        )
                        tab == QalboraTab.READING -> {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("Al Quran", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Surface(
                                    modifier = Modifier.size(42.dp).clickable { quranSearchExpanded = !quranSearchExpanded; if (!quranSearchExpanded) quranSearch = "" },
                                    color = Sage, shape = RoundedCornerShape(14.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) { Text(if (quranSearchExpanded) "×" else "⌕", color = Forest, fontSize = 25.sp) }
                                }
                            }
                            if (quranSearchExpanded) {
                                OutlinedTextField(
                                    value = quranSearch, onValueChange = { quranSearch = it },
                                    label = { Text("Search Surah by name or number") },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true
                                )
                            }
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ChoiceChip("Surah", quranBrowseMode == "Surah") { quranBrowseMode = "Surah" }
                                ChoiceChip("Juz", quranBrowseMode == "Para") { quranBrowseMode = "Para" }
                            }
                            if (quranBrowseMode == "Surah") {
                                if (surahs.isEmpty()) {
                                    Text("Loading Surah catalogue…", color = Muted, fontSize = 13.sp)
                                    PrimaryAction("Retry loading Surahs") {
                                        runRemote {
                                            val loaded = repository.surahs()
                                            surahs = loaded
                                            quranCacheSettings.putString("quran_surah_catalog_v1", loaded.joinToString("\n") {
                                                listOf(it.number, it.arabicName, it.englishName, it.englishMeaning, it.ayahCount, it.revelationType).joinToString("|")
                                            })
                                        }
                                    }
                                }
                                surahs.filter {
                                    quranSearch.isBlank() || it.number.toString().contains(quranSearch.trim()) ||
                                        it.englishName.contains(quranSearch.trim(), ignoreCase = true) ||
                                        it.englishMeaning.contains(quranSearch.trim(), ignoreCase = true) ||
                                        it.arabicName.contains(quranSearch.trim())
                                }.forEach { surah ->
                                    Card(Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable {
                                        lastReadSurahNumber = surah.number
                                        learningPreferences.putInt("quran_last_surah", surah.number)
                                        selectedSurah = surah
                                        runRemote { verses = repository.surahVerses(surah.number, selectedTranslation) }
                                    }, colors = CardDefaults.cardColors(containerColor = Mint), shape = RoundedCornerShape(18.dp)) {
                                        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Surface(color = Sage, shape = RoundedCornerShape(12.dp)) {
                                                Text(surah.number.toString(), Modifier.padding(horizontal = 11.dp, vertical = 9.dp), color = Forest, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(Modifier.width(13.dp))
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(surah.englishName, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                                Text("${surah.englishMeaning}  •  ${surah.ayahCount} Ayahs  •  ${surah.revelationType}", color = Muted, fontSize = 11.sp)
                                            }
                                            Text(surah.arabicName, color = Forest, fontSize = 20.sp)
                                        }
                                    }
                                }
                                if (surahs.isNotEmpty() && surahs.none {
                                    quranSearch.isBlank() || it.number.toString().contains(quranSearch.trim()) ||
                                        it.englishName.contains(quranSearch.trim(), ignoreCase = true) ||
                                        it.englishMeaning.contains(quranSearch.trim(), ignoreCase = true) ||
                                        it.arabicName.contains(quranSearch.trim())
                                }) Text("No Surah matches your search.", color = Muted)
                            } else {
                                Text("Browse the Quran by its 30 Juz.", color = Muted, fontSize = 13.sp)
                                (1..30).forEach { juz ->
                                    Card(Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable {
                                        selectedJuz = juz
                                        juzVerses = emptyList()
                                        juzPageVerses = emptyList()
                                        runRemote {
                                            try { juzVerses = repository.juzVerses(juz, selectedTranslation) }
                                            catch (e: Exception) { selectedJuz = 0; juzPageVerses = emptyList(); throw e }
                                        }
                                    }, colors = CardDefaults.cardColors(containerColor = if (juz % 2 == 0) Sage else Mint), shape = RoundedCornerShape(18.dp)) {
                                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Surface(color = Color.White, shape = RoundedCornerShape(12.dp)) {
                                                Text(juz.toString().padStart(2, '0'), Modifier.padding(horizontal = 12.dp, vertical = 9.dp), color = Forest, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(Modifier.width(13.dp))
                                            Column(Modifier.weight(1f)) {
                                                Text("Juz $juz", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Text("Para $juz", color = Muted, fontSize = 11.sp)
                                            }
                                            Text("Read  ›", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                        tab == QalboraTab.IBAADAAT -> IbaadaatContent(
                            language = language, prayer = prayer,
                            latitude = latitude, longitude = longitude,
                            onPreviousDay = { delta ->
                                runRemote {
                                    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
                                    val selected = today.plus(kotlinx.datetime.DatePeriod(days = delta))
                                    prayer = repository.prayerTimesForDate(
                                        latitude.toDouble(), longitude.toDouble(), selected,
                                        method, if (hanafi) 1 else 0, city
                                    )
                                }
                            },
                            onUseLocation = { lat, lon ->
                                latitude = lat.toString()
                                longitude = lon.toString()
                                city = "Current device location"
                            },
                            onPrayerTimes = { feature = "Prayer Times" }, onNotificationSettings = { feature = "Notifications" }, onFeature = { feature = it }
                        )
                        tab == QalboraTab.SETTINGS -> SettingsContent(
                            language = language,
                            signedInEmail = signedInEmail,
                            prayer = prayer,
                            onLanguagePage = { feature = "App Language" },
                            onFeature = { feature = it },
                            onSignIn = { authMode = "signin"; onboardingPage = 3; onboardingComplete = false; showSplash = false },
                            onSignUp = { authMode = "signup"; onboardingPage = 3; onboardingComplete = false; showSplash = false },
                            onSignOut = {
                                scope.launch {
                                    authBusy = true
                                    val result = authRepository.signOut()
                                    if (result is AuthResult.SignedOut) signedInEmail = null
                                    authMessage = if (result is AuthResult.Failed) result.message else "You have been signed out."
                                    authBusy = false
                                }
                            }
                        )
                        tab == QalboraTab.QIBLA -> Text("Open the Qibla compass", color = Muted, fontSize = 13.sp)
                        tab == QalboraTab.PRAYER || tab == QalboraTab.QURAN || tab == QalboraTab.MORE ->
                            MoreContent(language = language, compassAvailable = compassHeading != null, onFeature = { feature = it })
                        else -> MoreContent(language = language, compassAvailable = compassHeading != null, onFeature = { feature = it })
                    }
                }
                Surface(color = Color.White, shadowElevation = 12.dp, shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                        listOf(QalboraTab.HOME, QalboraTab.READING, QalboraTab.IBAADAAT, QalboraTab.QIBLA, QalboraTab.SETTINGS).forEach { item ->
                            val selected = tab == item
                            Column(Modifier.weight(1f).clickable {
                                feature = if (item == QalboraTab.QIBLA) "Qibla" else null; selectedSurah = null; tab = item

                            }.padding(vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Surface(color = if (selected) Sage else Color.Transparent, shape = RoundedCornerShape(12.dp)) {
                                    Text(item.symbol, Modifier.padding(horizontal = 9.dp, vertical = 4.dp), color = if (selected) Forest else Muted, fontSize = 25.sp)
                                }
                                Text(appText(language, item.title), color = if (selected) Forest else Muted, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }
                }
            }
        }
    }
    }
}

@Composable
private fun FirstRunExperience(
    showSplash: Boolean,
    page: Int,
    onPageChange: (Int) -> Unit,
    email: String,
    onEmail: (String) -> Unit,
    password: String,
    onPassword: (String) -> Unit,
    mode: String,
    onMode: (String) -> Unit,
    authMessage: String?,
    authBusy: Boolean,
    onSignIn: () -> Unit,
    onSignUp: () -> Unit,
    onPasswordReset: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    if (showSplash) {
        Box(Modifier.fillMaxSize().background(Forest), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("۞", color = Gold, fontSize = 64.sp)
                Text("QALBORA", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text("A little closer, every day.", color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp)
            }
        }
        return
    }
    val titles = listOf("Welcome to QALBORA", "Read and learn", "Build a daily habit")
    val descriptions = listOf(
        "A calm space for prayer, Quran, remembrance and everyday Islamic learning.",
        "Explore the Quran, listen to recitation and continue your Qaida learning journey.",
        "Keep your worship and learning progress together as you move forward."
    )
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("۞", color = Forest, fontSize = 58.sp)
        if (page < 3) {
            Text(titles[page], color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(descriptions[page], color = Muted, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                (0..2).forEach { index ->
                    Surface(color = if (index == page) Forest else Sage, shape = RoundedCornerShape(8.dp)) {
                        Spacer(Modifier.width(if (index == page) 24.dp else 8.dp).height(8.dp))
                    }
                }
            }
            PrimaryAction(if (page == 2) "Continue to sign in" else "Continue") { onPageChange(page + 1) }
            OutlinedButton(onClick = onContinueAsGuest, modifier = Modifier.fillMaxWidth()) { Text("Explore as guest") }
        } else {
            Text(if (mode == "signup") "Create your QALBORA account" else "Welcome back", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Your Quran and Qaida learning progress can follow your account across devices.", color = Muted, fontSize = 13.sp)
            OutlinedTextField(value = email, onValueChange = onEmail, modifier = Modifier.fillMaxWidth(), label = { Text("Email address") }, singleLine = true)
            OutlinedTextField(value = password, onValueChange = onPassword, modifier = Modifier.fillMaxWidth(), label = { Text("Password (at least 8 characters)") }, singleLine = true)
            if (authMessage != null) InfoCard("Account", authMessage, if (authMessage.contains("sent", true) || authMessage.contains("signed", true)) Sage else Color(0xFFFFF3D9))
            if (mode == "signup") PrimaryAction("Create account", onSignUp)
            else PrimaryAction("Sign in", onSignIn)
            if (authBusy) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            Text(if (mode == "signup") "Already have an account? Sign in" else "New to QALBORA? Create an account",
                modifier = Modifier.clickable { onMode(if (mode == "signup") "signin" else "signup") }.padding(8.dp),
                color = Forest, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("Forgot password? Send a reset email",
                modifier = Modifier.clickable(onClick = onPasswordReset).padding(8.dp),
                color = Forest, fontSize = 12.sp)
            OutlinedButton(onClick = onContinueAsGuest, modifier = Modifier.fillMaxWidth()) { Text("Continue without an account") }
            Text("Guest progress stays on this device. Email confirmation may be required before your first sign-in.", color = Muted, fontSize = 11.sp)
        }
    }
}

private fun arabicIndicDigits(value: String): String = value.map { character ->
    if (character in '0'..'9') ('٠'.code + (character.code - '0'.code)).toChar() else character
}.joinToString("")

private fun localizedHijriMonth(month: String, language: QalboraLanguage): String {
    val names = mapOf(
        "Muharram" to listOf("Muharram", "मुहर्रम", "محرم"), "Safar" to listOf("Safar", "सफ़र", "صفر"),
        "Rabi' al-Awwal" to listOf("Rabi al-Awwal", "रबीउल अव्वल", "ربیع الاول"),
        "Rabi' al-Thani" to listOf("Rabi al-Thani", "रबीउल आखिर", "ربیع الآخر"),
        "Jumada al-Awwal" to listOf("Jumada al-Awwal", "जुमादल अव्वल", "جمادی الاول"),
        "Jumada al-Thani" to listOf("Jumada al-Thani", "जुमादल आखिर", "جمادی الآخر"),
        "Rajab" to listOf("Rajab", "रजब", "رجب"), "Sha'ban" to listOf("Sha'ban", "शाबान", "شعبان"),
        "Ramadan" to listOf("Ramadan", "रमज़ान", "رمضان"), "Shawwal" to listOf("Shawwal", "शव्वाल", "شوال"),
        "Dhu al-Qi'dah" to listOf("Dhu al-Qi'dah", "ज़िलक़ादा", "ذوالقعدہ"),
        "Dhu al-Hijjah" to listOf("Dhu al-Hijjah", "ज़िलहिज्जा", "ذوالحجہ")
    )
    val index = when (language) { QalboraLanguage.ENGLISH -> 0; QalboraLanguage.HINDI -> 1; QalboraLanguage.URDU -> 2 }
    return names.entries.firstOrNull { it.key.equals(month, ignoreCase = true) }?.value?.get(index) ?: month
}

@Composable
private fun PrayerDayArc(prayer: LivePrayerTimes) {
    var now by remember { mutableStateOf(Clock.System.now()) }
    LaunchedEffect(prayer.dateLabel, prayer.timeZoneId) {
        while (true) { now = Clock.System.now(); delay(10_000) }
    }
    val zone = remember(prayer.timeZoneId) {
        runCatching { TimeZone.of(prayer.timeZoneId) }.getOrElse { TimeZone.currentSystemDefault() }
    }
    val localTime = now.toLocalDateTime(zone).time
    val progress = remember(localTime, prayer.fajr, prayer.isha) {
        runCatching { com.meriibadat.domain.PrayerDayProgress.fraction(localTime, prayer.fajr, prayer.isha) }.getOrDefault(0f)
    }.coerceIn(0f, 1f)
    val points = listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")
    val times = listOf(prayer.fajr, prayer.sunrise, prayer.dhuhr, prayer.asr, prayer.maghrib, prayer.isha)
    val navy = Color(0xFF061D37)
    val gold = Color(0xFFFFC16B)
    val labels = listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(22.dp))) {
            Canvas(Modifier.fillMaxSize()) {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF092B4D), navy, Color(0xFF0A3450))))
                val horizonY=size.height*.69f
                val hills=Path().apply {
                    moveTo(0f,horizonY)
                    cubicTo(size.width*.17f,horizonY-size.height*.17f,size.width*.24f,horizonY+size.height*.10f,size.width*.43f,horizonY)
                    cubicTo(size.width*.65f,horizonY-size.height*.13f,size.width*.76f,horizonY+size.height*.07f,size.width,horizonY-size.height*.01f)
                    lineTo(size.width,size.height);lineTo(0f,size.height);close()
                }
                drawPath(hills,Color(0xFF16445A))
                drawRect(Brush.verticalGradient(listOf(Color.Transparent,Color(0xFF061B32))),topLeft=Offset(0f,horizonY),size=Size(size.width,size.height-horizonY))
                val arc=Rect(size.width*.12f,size.height*.15f,size.width*.88f,size.height*1.25f)
                drawArc(
                    color = Color(0xFFD9C18A).copy(alpha = .85f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = arc.topLeft,
                    size = arc.size,
                    style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())))
                )
                val markerFractions=listOf(0f,.2f,.5f,.7f,.88f,1f)
                markerFractions.forEachIndexed { i,f ->
                    val a=Math.PI-Math.PI*f
                    val x=arc.center.x+kotlin.math.cos(a).toFloat()*arc.width/2
                    val y=arc.center.y-kotlin.math.sin(a).toFloat()*arc.height/2
                    drawLine(gold.copy(alpha=.55f),Offset(x,y-8.dp.toPx()),Offset(x,y+8.dp.toPx()),1.dp.toPx())
                    drawCircle(gold.copy(alpha=.22f),11.dp.toPx(),Offset(x,y))
                    drawCircle(gold,5.dp.toPx(),Offset(x,y))
                }
                val a=Math.PI-Math.PI*progress
                val sun=Offset(arc.center.x+kotlin.math.cos(a).toFloat()*arc.width/2,arc.center.y-kotlin.math.sin(a).toFloat()*arc.height/2)
                drawCircle(gold.copy(alpha=.12f),26.dp.toPx(),sun)
                drawCircle(gold.copy(alpha=.28f),17.dp.toPx(),sun)
                drawCircle(Color(0xFFFFD58B),10.dp.toPx(),sun)
                val dialCenter=Offset(size.width*.5f,size.height*.80f)
                drawOval(Color(0xFFB58B5D).copy(alpha=.32f),Offset(size.width*.30f,size.height*.73f),Size(size.width*.40f,size.height*.16f))
                drawOval(Color(0xFFD6AD72).copy(alpha=.85f),Offset(size.width*.30f,size.height*.73f),Size(size.width*.40f,size.height*.16f),style=Stroke(1.5.dp.toPx()))
                drawLine(Color(0xFFFFD58B),Offset(dialCenter.x,dialCenter.y),Offset(dialCenter.x,dialCenter.y-size.height*.25f),3.dp.toPx())
            }
            val xPositions=listOf(.07f,.22f,.50f,.72f,.91f,.94f)
            labels.forEachIndexed { i,label ->
                Text(label,color=Color.White,fontSize=9.sp,fontWeight=FontWeight.SemiBold,
                    modifier=Modifier.align(Alignment.TopStart).padding(start=maxWidth*xPositions[i],top=if(i==2) 8.dp else 38.dp))
            }
            Text("SUN PATH  •  LIVE",color=Color.White.copy(alpha=.8f),fontSize=9.sp,fontWeight=FontWeight.Bold,
                modifier=Modifier.align(Alignment.BottomCenter).padding(bottom=8.dp))
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
            times.forEachIndexed { index,time ->
                Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.weight(1f)) {
                    Text(time,color=Ink,fontSize=9.sp,fontWeight=FontWeight.Bold)
                    Text(points[index],color=Muted,fontSize=8.sp)
                }
            }
        }
    }
}

@Composable
private fun HomeContent(
    city: String, prayer: LivePrayerTimes?, language: QalboraLanguage,
    onPrayer: () -> Unit, onOpenQuran: () -> Unit, onLoadPrayer: () -> Unit, onQaida: () -> Unit,
    onIslamicEvents: () -> Unit, onRefreshLocation: () -> Unit,
) {
    val hijriParts = prayer?.hijriDate?.split(" ") ?: emptyList()
    val month = hijriParts.getOrNull(1)?.let { localizedHijriMonth(it, language) }
    val greeting = when (language) {
        QalboraLanguage.ENGLISH -> "Welcome back"
        QalboraLanguage.HINDI -> "वापसी पर स्वागत है"
        QalboraLanguage.URDU -> "خوش آمدید"
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(greeting, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text(if (hijriParts.size >= 3 && month != null) hijriParts[0] + " " + month + " " + hijriParts[2] + " AH" else "Islamic calendar", color = Muted, fontSize = 13.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        prayer?.cityLabel?.takeIf { it.isNotBlank() } ?: city,
                        color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                    )
                    Surface(
                        modifier = Modifier.size(28.dp).clickable(onClick = onRefreshLocation),
                        color = Sage,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("↻", color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(Modifier.weight(1f).height(116.dp).clickable(onClick = onOpenQuran), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
                Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("القرآن الكريم", color = Forest, fontSize = 23.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Quran Learning", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Continue Reading", color = Muted, fontSize = 11.sp)
                    }
                }
            }
            Card(Modifier.weight(1f).height(116.dp).clickable(onClick = onQaida), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Blush)) {
                Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("ا ب ت", color = Rose, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Qaida Learning", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Coming soon", color = Muted, fontSize = 11.sp)
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth().clickable(onClick = onPrayer), shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("PRAYER TIMES", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    Text("VIEW  ›", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                if (prayer == null) {
                    Text("Load today's prayer times for your location.", color = Ink, fontSize = 13.sp)
                    Button(onClick = onLoadPrayer, colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text("Show prayer times") }
                } else {
                    CurrentNextPrayerCards(prayer)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(15.dp)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("SUHOOR ENDS · IMSAK", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(displayPrayerTime(prayer.imsak.ifBlank { prayer.fajr }), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(15.dp)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("IFTAR · MAGHRIB", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(displayPrayerTime(prayer.maghrib), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("SUNRISE", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(displayPrayerTime(prayer.sunrise), color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Card(Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("SUNSET", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(displayPrayerTime(prayer.sunset), color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F7F2))) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("QURAN • DAILY REFLECTION", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Medium)
                Text(when (language) {
                    QalboraLanguage.ENGLISH -> "For indeed, with hardship comes ease."
                    QalboraLanguage.HINDI -> "निश्चय ही कठिनाई के साथ आसानी है।"
                    QalboraLanguage.URDU -> "پس بے شک مشکل کے ساتھ آسانی ہے۔"
                }, color = Ink, fontSize = 14.sp)
                Text("Surah Ash-Sharh (94:5)", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        UpcomingEventsDashboardCard(onClick = onIslamicEvents)
    }
}

private data class IslamicCalendarEvent(
    val id: String,
    val title: String,
    val hijriDate: String,
    val hijriMonth: String,
    val date: LocalDate,
    val icon: String,
    val summary: String,
    val detail: String
)

private val islamicEvents2027 = listOf(
    IslamicCalendarEvent("isra-miraj", "Shab-e-Mi'raj", "27 Rajab 1448 AH", "Rajab", LocalDate(2027, 1, 5), "🕌",
        "A night associated with the Prophet's night journey and ascension.",
        "Al-Isra wal-Mi'raj is remembered as the night journey and ascension of Prophet Muhammad ﷺ. The event is connected in Islamic tradition with the command of the five daily prayers. Muslims may use the occasion to reflect on Salah, faith and devotion. Specific forms of celebration and additional devotional practices differ among scholars and communities; focus on established worship and avoid treating optional customs as obligatory."),
    IslamicCalendarEvent("shab-barat", "Shab-e-Bara'at", "15 Sha'ban 1448 AH", "Sha'ban", LocalDate(2027, 1, 23), "🌙",
        "The middle night of Sha'ban, observed in some Muslim communities.",
        "The 15th night of Sha'ban is known by names including Laylat al-Bara'ah and Shab-e-Bara'at. Its observance and the strength of reports about particular practices are discussed differently by scholars. Many people use the night for personal dua, repentance and remembrance. Keep worship sincere, follow reliable guidance and do not regard a particular ritual as compulsory without sound evidence."),
    IslamicCalendarEvent("ramadan", "Beginning of Ramadan", "1 Ramadan 1448 AH", "Ramadan", LocalDate(2027, 2, 9), "🌙",
        "The beginning of the month of fasting, Quran and increased worship.",
        "Ramadan is the month in which the Quran was revealed as guidance for humanity. Fasting from dawn to sunset is obligatory for eligible Muslims. The month encourages taqwa, patience, gratitude, charity, Quran recitation and care for others. Suhoor is taken before Fajr and the fast is broken at Maghrib. Exemptions and make-up requirements apply in specified circumstances; consult a trusted scholar for personal rulings."),
    IslamicCalendarEvent("laylat-qadr", "Laylat al-Qadr (commonly observed)", "27 Ramadan 1448 AH", "Ramadan", LocalDate(2027, 3, 6), "✨",
        "Seek the Night of Decree throughout the last ten nights of Ramadan.",
        "The Quran describes Laylat al-Qadr as better than a thousand months. Authentic guidance encourages seeking it in the last ten nights of Ramadan, especially the odd nights. The 27th night is widely observed in many communities, but the exact night is not definitively fixed. Increase prayer, Quran recitation, dua and remembrance throughout the final ten nights rather than limiting worship to one date."),
    IslamicCalendarEvent("eid-fitr", "Eid al-Fitr", "1 Shawwal 1448 AH", "Shawwal", LocalDate(2027, 3, 10), "🌅",
        "The celebration marking the completion of Ramadan.",
        "Eid al-Fitr begins the month of Shawwal and marks the completion of Ramadan. Muslims gather for the Eid prayer, give Zakat al-Fitr before the prayer according to the applicable rulings, visit family and share food and generosity. The day is a time for gratitude to Allah for enabling worship during Ramadan. Local prayer arrangements and the confirmed date depend on the moon sighting."),
    IslamicCalendarEvent("arafah", "Day of Arafah", "9 Dhu al-Hijjah 1448 AH", "Dhu al-Hijjah", LocalDate(2027, 5, 16), "🤲",
        "A significant day during Hajj, with recommended fasting for those not performing Hajj.",
       "The Day of Arafah is the ninth day of Dhu al-Hijjah, when pilgrims gather at the plain of Arafah during Hajj. For those not performing Hajj, fasting on this day is strongly recommended in the Sunnah and is associated with expiation of sins of the previous and coming year, as described in an authentic hadith. Pilgrims at Arafah follow the rites and guidance of their Hajj group."),
    IslamicCalendarEvent("eid-adha", "Eid al-Adha", "10 Dhu al-Hijjah 1448 AH", "Dhu al-Hijjah", LocalDate(2027, 5, 17), "🕋",
        "The festival of sacrifice during the days of Hajj.",
        "Eid al-Adha commemorates Prophet Ibrahim's devotion and submission to Allah. Muslims perform the Eid prayer and those for whom Qurbani is required or prescribed offer the sacrifice according to their school and circumstances. The meat is shared with family and those in need. The days of Tashreeq follow; remember Allah, show generosity and observe the rulings of sacrifice responsibly."),
    IslamicCalendarEvent("hijri-new-year", "Islamic New Year", "1 Muharram 1449 AH", "Muharram", LocalDate(2027, 6, 6), "🌙",
        "The beginning of a new Hijri year and a moment for reflection.",
        "The first day of Muharram marks the beginning of a new Hijri year. The Hijri calendar is lunar and its months are connected with important moments in Islamic history. There is no prescribed special prayer for the new year established in the authentic Sunnah. Use the occasion to reflect, renew good intentions and plan consistent acts of worship."),
    IslamicCalendarEvent("ashura", "Day of Ashura", "10 Muharram 1449 AH", "Muharram", LocalDate(2027, 6, 15), "🌙",
        "The tenth of Muharram; fasting is recommended in the Sunnah.",
        "The Day of Ashura is the tenth day of Muharram. The Prophet ﷺ fasted this day and intended to fast the ninth as well, distinguishing the practice. Fasting on Ashura is recommended and is associated with expiation of the previous year's minor sins. Some communities also remember other historical events on this date; follow reliable scholarship and maintain respect for differing traditions."),
    IslamicCalendarEvent("mawlid", "Mawlid an-Nabi", "12 Rabi al-Awwal 1449 AH", "Rabi al-Awwal", LocalDate(2027, 8, 15), "🕌",
        "A date on which many communities remember the Prophet's birth and life.",
        "Many Muslims mark 12 Rabi al-Awwal as the birth date of Prophet Muhammad ﷺ, while historical reports differ on the exact date. Communities differ on commemorating Mawlid. The universally important way to honour the Prophet is to learn his authentic Seerah, send blessings upon him, follow his Sunnah, show excellent character and extend mercy to others.")
)

private fun eventGregorianLabel(date: LocalDate): String {
    val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    return "${date.dayOfMonth} ${months[date.monthNumber - 1]} ${date.year}"
}

@Composable
private fun UpcomingEventsDashboardCard(onClick: () -> Unit) {
    var now by remember { mutableStateOf(Clock.System.now()) }
    LaunchedEffect(Unit) {
        while (true) { delay(60_000); now = Clock.System.now() }
    }
    val today = now.toLocalDateTime(TimeZone.currentSystemDefault()).date
    val next = islamicEvents2027.firstOrNull { it.date.toEpochDays() >= today.toEpochDays() }
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Blush)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("UPCOMING ISLAMIC EVENTS", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("Important days in the Hijri calendar", color = Muted, fontSize = 12.sp)
                }
                Text("VIEW ALL  ›", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            if (next != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Color.White), contentAlignment = Alignment.Center) {
                        Text(next.icon, fontSize = 25.sp)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(next.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("${next.hijriDate}  ·  ${eventGregorianLabel(next.date)}", color = Muted, fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text((next.date.toEpochDays() - today.toEpochDays()).toString(), color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("DAYS LEFT", color = Forest, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text("More event dates will be added to the next calendar year.", color = Ink, fontSize = 12.sp)
            }
            Text("Dates are estimates and may vary with local moon sighting.", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun IslamicEventsContent(onFeature: (String) -> Unit) {
    var now by remember { mutableStateOf(Clock.System.now()) }
    LaunchedEffect(Unit) {
        while (true) { delay(60_000); now = Clock.System.now() }
    }
    val today = now.toLocalDateTime(TimeZone.currentSystemDefault()).date
    val upcoming = islamicEvents2027.filter { it.date.toEpochDays() >= today.toEpochDays() }
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Plan ahead for important days in the Islamic calendar.", color = Muted, fontSize = 13.sp)
        upcoming.groupBy { it.hijriMonth }.forEach { (month, events) ->
            Text("$month Events", color = Forest, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            events.forEach { event ->
                val daysLeft = event.date.toEpochDays() - today.toEpochDays()
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onFeature("Islamic Event|${event.id}") },
                    shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(containerColor = Sage)
                ) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Color.White), contentAlignment = Alignment.Center) {
                            Text(event.icon, fontSize = 25.sp)
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(event.hijriDate + "  ·  " + eventGregorianLabel(event.date), color = Rose, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            Text(event.title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(event.summary, color = Muted, fontSize = 10.sp, maxLines = 2)
                        }
                        Column(Modifier.clip(RoundedCornerShape(10.dp)).background(Mint).padding(horizontal = 8.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(daysLeft.toString(), color = Forest, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("DAYS LEFT", color = Forest, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        InfoCard("Moon-sighting note", "Gregorian dates are estimated for India. The start of an Islamic date is at sunset, and local moon-sighting announcements may shift observances by a day. Follow your local mosque or recognised moon-sighting authority for confirmation.", Gold)
    }
}

@Composable
private fun IslamicEventDetailContent(event: IslamicCalendarEvent) {
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Row(
            Modifier.fillMaxWidth().height(168.dp).clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Forest, Color(0xFF164C42)))),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text(event.icon, fontSize = 58.sp)
                Text(event.hijriDate, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(event.title, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(eventGregorianLabel(event.date), color = Muted, fontSize = 12.sp)
            }
            Text(" ${event.hijriDate.substringBefore(" AH")}", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        InfoCard("About this occasion", event.detail, Mint)
        InfoCard("A reminder", "Use this occasion to strengthen sincere worship, good character, remembrance of Allah and care for others. Follow authentic guidance and the practice of your trusted local scholars.", Blush)
        InfoCard("Date guidance", "This is an estimated India calendar date. Islamic observances may begin at sunset on the preceding evening and can shift with local moon sighting.", Gold)
    }
}

@Composable
private fun CurrentNextPrayerCards(prayer: LivePrayerTimes) {
    var now by remember { mutableStateOf(Clock.System.now()) }
    LaunchedEffect(prayer.dateLabel, prayer.timeZoneId) {
        while (true) { now = Clock.System.now(); delay(30_000) }
    }
    val zone = remember(prayer.timeZoneId) { runCatching { TimeZone.of(prayer.timeZoneId) }.getOrElse { TimeZone.currentSystemDefault() } }
    val local = now.toLocalDateTime(zone)
    val timeline = remember(local.time, prayer.fajr, prayer.sunrise, prayer.dhuhr, prayer.asr, prayer.maghrib, prayer.isha) {
        runCatching { com.meriibadat.domain.PrayerTimelineResolver.resolve(local.time, prayer.fajr, prayer.sunrise, prayer.dhuhr, prayer.asr, prayer.maghrib, prayer.isha) }.getOrNull()
    }
    val currentStart = timeline?.currentPrayerStartTime?.let { displayPrayerTime("%02d:%02d".format(it.hour, it.minute)) } ?: "—"
    val currentEnd = timeline?.currentPrayerEndTime?.let { displayPrayerTime("%02d:%02d".format(it.hour, it.minute)) } ?: displayPrayerTime(prayer.fajr)
    val nextStart = timeline?.nextPrayerTime?.let { displayPrayerTime("%02d:%02d".format(it.hour, it.minute)) } ?: "—"
    val nextEnd = timeline?.nextPrayerEndTime?.let { displayPrayerTime("%02d:%02d".format(it.hour, it.minute)) } ?: displayPrayerTime(prayer.sunrise)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Card(Modifier.weight(1f).height(104.dp), shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF0C765F))) {
            Column(Modifier.fillMaxSize().padding(horizontal = 11.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.Start) {
                Text("CURRENT PRAYER", color = Color.White.copy(alpha = .82f), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text((timeline?.currentPrayer ?: "—") + " · " + currentStart, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("Ends " + currentEnd, color = Color.White.copy(alpha = .88f), fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            }
        }
        Card(Modifier.weight(1f).height(104.dp), shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFD8EEE3))) {
            Column(Modifier.fillMaxSize().padding(horizontal = 11.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.Start) {
                Text("UP NEXT", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text((timeline?.nextPrayer ?: "—") + " · " + nextStart, color = Forest, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("Ends " + nextEnd + if (timeline?.nextPrayerIsTomorrow == true) " · Tomorrow" else "", color = Forest.copy(alpha = .9f), fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun NextPrayerCountdown(prayer: LivePrayerTimes) {
    var now by remember { mutableStateOf(Clock.System.now()) }
    LaunchedEffect(prayer) {
        while (true) {
            now = Clock.System.now()
            delay(1_000)
        }
    }
    val zone = remember(prayer.timeZoneId) {
        runCatching { TimeZone.of(prayer.timeZoneId) }.getOrElse { TimeZone.currentSystemDefault() }
    }
    val localNow = now.toLocalDateTime(zone)
    val timeline = remember(localNow.time, prayer.fajr, prayer.sunrise, prayer.dhuhr, prayer.asr, prayer.maghrib, prayer.isha) {
        runCatching {
            com.meriibadat.domain.PrayerTimelineResolver.resolve(
                localNow.time, prayer.fajr, prayer.sunrise, prayer.dhuhr, prayer.asr, prayer.maghrib, prayer.isha
            )
        }.getOrNull()
    }
    val seconds = timeline?.let { resolved ->
        val targetMinutes = resolved.nextPrayerTime.hour * 60 + resolved.nextPrayerTime.minute
        val currentMinutes = localNow.hour * 60 + localNow.minute
        val minuteDelta = if (resolved.nextPrayerIsTomorrow) {
            24 * 60 - currentMinutes + targetMinutes
        } else {
            targetMinutes - currentMinutes
        }
        (minuteDelta * 60L - localNow.second).coerceAtLeast(0L)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Forest)
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("CURRENT PRAYER", color = Color(0xFFCDE9D9), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            if (timeline == null || seconds == null) {
                Text("Prayer schedule unavailable", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Check the timetable and location settings.", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
            } else {
                Text(timeline.currentPrayer, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("NEXT: " + timeline.nextPrayer + " · " +
                    displayPrayerTime("%02d:%02d".format(timeline.nextPrayerTime.hour, timeline.nextPrayerTime.minute)) +
                    if (timeline.nextPrayerIsTomorrow) " • TOMORROW" else "",
                    color = Color(0xFFCDE9D9), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                val hours = seconds / 3600
                val minutes = (seconds % 3600) / 60
                val remainder = seconds % 60
                Text(
                    hours.toString().padStart(2, '0') + ":" + minutes.toString().padStart(2, '0') + ":" + remainder.toString().padStart(2, '0'),
                    color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp
                )
                Text("Time remaining until " + timeline.nextPrayer, color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun FeatureCard(icon: String, title: String, subtitle: String, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color.White.copy(alpha = 0.75f), shape = RoundedCornerShape(13.dp)) {
                Text(icon, Modifier.padding(11.dp), fontSize = 22.sp)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            Text("›", color = Forest, fontSize = 25.sp)
        }
    }
}

@Composable
private fun TasbihStatCard(label: String, value: Long, modifier: Modifier = Modifier, suffix: String = "") {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Sage), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value.toString() + suffix, color = Forest, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun FeatureDetail(
    feature: String,
    onFeature: (String) -> Unit,
    language: QalboraLanguage,
    latitude: String, onLatitude: (String) -> Unit,
    longitude: String, onLongitude: (String) -> Unit,
    city: String, onCity: (String) -> Unit,
    method: Int, onMethod: (Int) -> Unit,
    hanafi: Boolean, onHanafi: (Boolean) -> Unit,
    prayer: LivePrayerTimes?, onLoadPrayer: () -> Unit,
    qibla: Double?, compassHeading: Double?, onLoadQibla: () -> Unit,
    onBack: () -> Unit,
    surahs: List<SurahSummary>, onLoadSurahs: () -> Unit,
    onSelectSurah: (SurahSummary) -> Unit,
    masjids: List<NearbyMasjid>, onLoadMasjids: () -> Unit,
    tasbihCount: Int, onTasbihCount: (Int) -> Unit,
    tasbihTarget: Int, onTasbihTarget: (Int) -> Unit,
    dhikr: String, onDhikr: (String) -> Unit,
    tasbihArabic: String, tasbihTransliteration: String, tasbihTranslation: String,
    tasbihTotal: Long, tasbihStats: com.meriibadat.domain.TasbihStats,
    onTasbihArabic: (String) -> Unit, onTasbihTransliteration: (String) -> Unit,
    onTasbihTranslation: (String) -> Unit, onTasbihCountTap: () -> Unit,
    onTasbihUndo: () -> Unit, onTasbihReset: () -> Unit,
    assets: String, onAssets: (String) -> Unit,
    liabilities: String, onLiabilities: (String) -> Unit,
    nisab: String, onNisab: (String) -> Unit,
    zakatResult: String?, onZakatResult: (String?) -> Unit,
    ramadanMonth: String, onRamadanMonth: (String) -> Unit,
    ramadanYear: String, onRamadanYear: (String) -> Unit,
    ramadanRows: List<LivePrayerTimes>, onLoadRamadan: () -> Unit
) {
    var selectedDua by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val selectedEvent = remember(feature) {
            if (feature.startsWith("Islamic Event|")) islamicEvents2027.firstOrNull { it.id == feature.substringAfter("|") } else null
        }
        if (feature.substringBefore("|") !in setOf("Prayers", "How to Pray", "Tasbih", "Duas & Azkar", "Hajj & Umrah")) {
            Text(
                selectedEvent?.let { "${it.hijriMonth} Events" } ?: appText(language, feature.substringBefore("|")),
                color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold
            )
        }
        when (feature.substringBefore("|")) {
            "Islamic Events" -> IslamicEventsContent(onFeature)

            "Prayers" -> {
                var selectedFiqh by remember { mutableStateOf("Hanafi") }
                Text("CHOOSE YOUR SCHOOL OF FIQH", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Prayer details adapt to the school selected. Follow a trusted local scholar consistently; this is a learning aid, not a fatwa.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("Hanafi", "Shafi'i", "Maliki", "Hanbali").forEach { school ->
                        Surface(Modifier.clickable { selectedFiqh = school }, shape = RoundedCornerShape(18.dp), color = if (selectedFiqh == school) Forest else Sage) {
                            Text(school, Modifier.padding(horizontal = 14.dp, vertical = 9.dp), color = if (selectedFiqh == school) Color.White else Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                InfoCard("Selected: $selectedFiqh", "The five obligatory prayers remain 2, 4, 4, 3 and 4 Fard rakats. Sunnah and Nafl are additional and their emphasis/customary counts differ. Open a prayer for details.", Mint)
                Text("DAILY FIVE PRAYERS", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                listOf("Fajr Prayer", "Dhuhr Prayer", "Asr Prayer", "Maghrib Prayer", "Isha Prayer").forEach { title ->
                    val fardCount = when (title) { "Fajr Prayer" -> "2"; "Dhuhr Prayer", "Asr Prayer", "Isha Prayer" -> "4"; else -> "3" }
                    FeatureCard("۞", title, "$fardCount Fard • $selectedFiqh Sunnah / Nafl guide", Mint) { onFeature("$title|$selectedFiqh") }
                }
                Text("OTHER PRAYERS", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                listOf("Jumu'ah Prayer", "Eid Prayer", "Tahajjud Prayer", "Witr Prayer", "Duha Prayer", "Janazah Prayer").forEach { title ->
                    FeatureCard("☾", title, "When to pray, method and school-specific notes", Sage) { onFeature("$title|$selectedFiqh") }
                }
                InfoCard("Remember", "Sunnah Mu'akkadah, Sunnah Ghair Mu'akkadah and Nafl are not the same as Fard. Optional rakats are not part of the obligatory count.", Gold)
            }
            "Prayer Times" -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Forest)
                ) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("YOUR DAILY salah", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                        Text("Prayer, at the heart of your day", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("Personalise your location and calculation preferences to view today's prayer schedule.", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
                    }
                }
                Text("LOCATION", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                OutlinedTextField(city, onCity, label = { Text("City / location label") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                LocationFields(latitude, onLatitude, longitude, onLongitude)
                Text("CALCULATION METHOD", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1 to "Karachi", 2 to "ISNA", 5 to "Egypt").forEach { (id, label) ->
                        ChoiceChip(label, method == id) { onMethod(id) }
                    }
                }
                Text("ASR JURISTIC METHOD", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChoiceChip("Hanafi", hanafi) { onHanafi(true) }
                    ChoiceChip("Shafi / Maliki / Hanbali", !hanafi) { onHanafi(false) }
                }
                PrimaryAction("Update prayer schedule", onLoadPrayer)
                prayer?.let {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Sage)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("TODAY'S PRAYER SCHEDULE", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text(it.dateLabel, color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text(it.cityLabel + " • Hijri " + it.hijriDate, color = Muted, fontSize = 12.sp)
                            Surface(Modifier.fillMaxWidth().height(1.dp), color = Forest.copy(alpha = 0.12f)) {}
                            listOf("Fajr" to it.fajr, "Sunrise" to it.sunrise, "Dhuhr" to it.dhuhr, "Asr" to it.asr, "Maghrib" to it.maghrib, "Isha" to it.isha).forEach { (name, time) -> PrayerTimeRow(name, time) }
                            Text("Calculation: " + it.calculationMethod, color = Muted, fontSize = 10.sp)
                        }
                    }
                }
                InfoCard("Prayer time accuracy", "Calculated prayer start times are estimates, not a Masjid's Jamaat times. Android reminders use inexact system alarms and may be delayed by battery controls. Open Qalbora daily to refresh the schedule; local notifications are not a substitute for a verified local timetable.", Gold)
            }
            "Qibla" -> {
                Text("The compass rotates with your phone. Follow the Kaaba marker and the turn instruction to face Qibla.", color = Muted)
                qibla?.let { bearing ->
                    if (compassHeading != null) {
                        val relativeBearing = ((bearing - compassHeading + 540.0) % 360.0) - 180.0
                        val cardinal = cardinalDirection(bearing)
                        val turnText = when {
                            kotlin.math.abs(relativeBearing) <= 5.0 -> "You are facing Qibla"
                            relativeBearing > 0.0 -> "Turn right " + kotlin.math.abs(relativeBearing).roundToInt() + "°"
                            else -> "Turn left " + kotlin.math.abs(relativeBearing).roundToInt() + "°"
                        }
                        Card(colors = CardDefaults.cardColors(containerColor = Sage), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp)) {
                            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("QIBLA COMPASS", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.3.sp)
                                Text(cardinal, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text(bearing.roundToInt().toString() + "° clockwise from true north", color = Forest, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Surface(color = if (kotlin.math.abs(relativeBearing) <= 5.0) Color(0xFFDDF2E4) else Color.White, shape = RoundedCornerShape(16.dp)) {
                                    Text(turnText, Modifier.padding(horizontal = 18.dp, vertical = 11.dp), color = Forest, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                                QiblaCompassDial(relativeBearing = relativeBearing.toFloat(), phoneHeading = compassHeading.toFloat())
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("QIBLA BEARING", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold); Text(bearing.roundToInt().toString() + "°", color = Forest, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("PHONE HEADING", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold); Text(compassHeading.roundToInt().toString() + "°", color = Forest, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                                }
                                Text("The 🕋 marker shows the direction to turn. N / E / S / W are compass directions.", color = Muted, fontSize = 11.sp)
                                Text("Keep the phone flat. Move away from magnets and metal; calibrate by moving the phone in a figure-eight if the heading jumps.", color = Muted, fontSize = 11.sp)
                            }
                        }
                    } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Qibla is toward " + cardinalDirection(bearing), color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text(bearing.roundToInt().toString() + "° clockwise from true north", color = Forest, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        InfoCard("Live compass unavailable", "This device or platform does not provide a supported live compass heading. Use the displayed true-north bearing with a physical compass.", Gold)
                    }
                } ?: InfoCard("Finding Qibla", "Calculating the Qibla bearing for your selected coordinates…", Sage)
                OutlinedButton(onClick = onLoadQibla, modifier = Modifier.fillMaxWidth()) { Text("Refresh Qibla direction") }
            }
            "Al Quran" -> {
                Text("Browse the complete Surah index from the live Quran data provider.", color = Muted)
                PrimaryAction("Load 114 Surahs", onLoadSurahs)
                surahs.forEach { surah ->
                    Card(Modifier.fillMaxWidth().clickable { onSelectSurah(surah) },
                        colors = CardDefaults.cardColors(containerColor = Mint), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(surah.number.toString(), color = Forest, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(surah.englishName, color = Ink, fontWeight = FontWeight.SemiBold)
                                Text("${surah.englishMeaning} • ${surah.ayahCount} Ayahs • ${surah.revelationType}", color = Muted, fontSize = 11.sp)
                            }
                            Text(surah.arabicName, color = Forest, fontSize = 18.sp)
                        }
                    }
                }
                InfoCard("Content attribution", "Arabic text and Sahih International English translation are retrieved from AlQuran Cloud. Confirm redistribution and display rights for your chosen editions before production release.", Gold)
            }
            "Tasbih" -> {
                val activeName = when {
                    tasbihCount < 33 -> "SubhanAllah"
                    tasbihCount < 66 -> "Alhamdulillah"
                    tasbihCount < 100 -> "Allahu Akbar"
                    else -> "Tasbeeh complete"
                }
                val activeArabic = when {
                    tasbihCount < 33 -> "سُبْحَانَ اللّٰهِ"
                    tasbihCount < 66 -> "الْحَمْدُ لِلّٰهِ"
                    tasbihCount < 100 -> "اللّٰهُ أَكْبَرُ"
                    else -> "سُبْحَانَ اللّٰهِ"
                }
                val activeCount = when {
                    tasbihCount < 33 -> tasbihCount
                    tasbihCount < 66 -> tasbihCount - 33
                    tasbihCount < 100 -> tasbihCount - 66
                    else -> 34
                }
                val activeTarget = if (tasbihCount < 66) 33 else 34
                val completedBeads = activeCount.coerceIn(0, activeTarget)
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("↻", color = Forest, fontSize = 26.sp, modifier = Modifier.clickable(onClick = onTasbihReset).padding(8.dp))
                        Text("Tasbih Counter", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.size(42.dp))
                    }
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(activeName, color = Forest, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Surface(color = Color(0xFFEAF2EE), shape = RoundedCornerShape(14.dp)) {
                            Text(activeArabic, modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp), color = Forest, fontSize = 30.sp)
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(330.dp), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.size(300.dp)) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val ringRadius = size.minDimension * 0.405f
                            val beadRadius = size.minDimension * 0.034f
                            repeat(activeTarget) { index ->
                                val angle = (2.0 * Math.PI * index / activeTarget.toDouble()) - Math.PI / 2.0
                                val point = Offset(center.x + (kotlin.math.cos(angle) * ringRadius).toFloat(), center.y + (kotlin.math.sin(angle) * ringRadius).toFloat())
                                val completed = index < completedBeads
                                val nextBead = index == completedBeads && completedBeads < activeTarget
                                drawCircle(
                                    color = when { completed -> Color(0xFF087F78); nextBead -> Color(0xFF31C6AE); else -> Color(0xFFB9CBC8) },
                                    radius = beadRadius * if (nextBead) 1.18f else 1f,
                                    center = point
                                )
                                drawCircle(Color.White.copy(alpha = 0.45f), beadRadius * 0.22f, Offset(point.x - beadRadius * 0.28f, point.y - beadRadius * 0.28f))
                            }
                            drawRoundRect(Color(0xFF087F78), Offset(center.x - beadRadius * 0.58f, center.y - ringRadius - beadRadius * 1.9f), androidx.compose.ui.geometry.Size(beadRadius * 1.16f, beadRadius * 2.2f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(beadRadius * 0.35f))
                        }
                        Surface(Modifier.size(166.dp).clickable(onClick = onTasbihCountTap), shape = RoundedCornerShape(100), color = Color(0xFF0B9B91), shadowElevation = 8.dp) {
                            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Text(activeCount.toString(), color = Color.White, fontSize = 43.sp, fontWeight = FontWeight.Bold)
                                Text("/ $activeTarget", color = Color.White.copy(alpha = 0.78f), fontSize = 15.sp)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        TasbihStatCard("Total", tasbihTotal, Modifier.weight(1f))
                        Surface(Modifier.width(1.dp).height(42.dp), color = Sage) {}
                        TasbihStatCard("Progress", (tasbihCount.coerceAtMost(100) * 100L / 100L), Modifier.weight(1f), suffix = "%")
                        Surface(Modifier.width(1.dp).height(42.dp), color = Sage) {}
                        TasbihStatCard("Target", 100L, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Text("SubhanAllah  ${if (tasbihCount >= 33) "✓" else tasbihCount.toString() + "/33"}", color = if (tasbihCount >= 33) Forest else Muted, fontSize = 11.sp)
                        Text("Alhamdulillah  ${if (tasbihCount >= 66) "✓" else (tasbihCount - 33).coerceAtLeast(0).toString() + "/33"}", color = if (tasbihCount >= 66) Forest else Muted, fontSize = 11.sp)
                        Text("Allahu Akbar  ${if (tasbihCount >= 100) "✓" else (tasbihCount - 66).coerceAtLeast(0).toString() + "/34"}", color = if (tasbihCount >= 100) Forest else Muted, fontSize = 11.sp)
                    }
                    Text(if (tasbihCount >= 100) "Tasbeeh complete · tap reset to start again" else "Tap the centre bead to count", modifier = Modifier.fillMaxWidth(), color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
            "Nearby Masjids" -> {
                val uriHandler = LocalUriHandler.current
                var mapMode by remember { mutableStateOf(false) }
                Text("Find nearby Muslim places of worship. Community map listings are not verified Jamaat schedules.", color = Muted)
                LocationFields(latitude, onLatitude, longitude, onLongitude)
                PrimaryAction("Find nearby Masjids (5 km)", onLoadMasjids)
                if (masjids.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChoiceChip(appText(language, "List"), !mapMode) { mapMode = false }
                        ChoiceChip(appText(language, "Map"), mapMode) { mapMode = true }
                    }
                    if (mapMode) {
                        Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F3EC)), shape = RoundedCornerShape(22.dp)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Masjids around you", color = Forest, fontWeight = FontWeight.Bold)
                                Text("Open a live map search for nearby Masjids around your current location.", color = Muted, fontSize = 12.sp)
                                PrimaryAction("Open nearby Masjids on map") {
                                    val lat = latitude.toDoubleOrNull() ?: 19.0760
                                    val lon = longitude.toDoubleOrNull() ?: 72.8777
                                    uriHandler.openUri("https://www.google.com/maps/search/?api=1&query=masjid+near+" + lat + "%2C" + lon)
                                }
                            }
                        }
                        masjids.forEach { place -> InfoCard(place.name, (place.distanceKm * 1000).roundToInt().toString() + " m away", Mint) }
                    } else {
                        masjids.forEach { place ->
                            Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F3EC)), shape = RoundedCornerShape(18.dp)) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text(place.name, color = Ink, fontWeight = FontWeight.SemiBold)
                                    Text((place.distanceKm * 1000).roundToInt().toString() + " m away • " + place.latitude + ", " + place.longitude, color = Muted, fontSize = 12.sp)
                                    OutlinedButton(onClick = { uriHandler.openUri("https://www.google.com/maps/search/?api=1&query=" + place.latitude + "%2C" + place.longitude) }) { Text(appText(language, "View on map")) }
                                }
                            }
                        }
                    }
                } else Text("No results loaded yet. Tap Find nearby Masjids.", color = Muted)
                InfoCard("Verification", "OpenStreetMap listings are community maintained. Confirm Masjid details and Jamaat times locally.", Gold)
            }
            "Ramadan" -> {
                Text("Load a location-based calendar and review the Hijri date returned for each day. Ramadan dates remain subject to local moon-sighting authority.", color = Muted)
                LocationFields(latitude, onLatitude, longitude, onLongitude)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(ramadanMonth, onRamadanMonth, label = { Text("Gregorian month 1–12") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(ramadanYear, onRamadanYear, label = { Text("Gregorian year") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                PrimaryAction("Load monthly Sehri / Iftar timetable", onLoadRamadan)
                ramadanRows.forEach {
                    InfoCard("${it.dateLabel} • ${it.hijriDate}", "Sehri ends (Fajr): ${it.fajr}\nIftar (Maghrib): ${it.maghrib}\nSource: ${it.calculationMethod}", Mint)
                }
                InfoCard("Local authority", "Calculated Fajr and Maghrib are estimates for the selected method. Follow a verified local Ramadan timetable where available.", Gold)
            }
            "Duas & Azkar" -> OpenDuaBrowser(onExit = onBack)
            "How to Pray" -> SalahLearningContent()
            "Qaida Learning" -> QaidaLearningContent(onFeature)
            "Qaida Arabic Alphabet" -> QaidaArabicAlphabetContent()
            "Qaida Letter Forms" -> QaidaLetterFormsContent()
            "Qaida Lesson 3", "Qaida Lesson 4", "Qaida Lesson 5", "Qaida Lesson 6", "Qaida Lesson 7", "Qaida Lesson 8", "Qaida Lesson 9", "Qaida Lesson 10", "Qaida Lesson 11", "Qaida Lesson 12", "Qaida Lesson 13", "Qaida Lesson 14", "Qaida Lesson 15" -> QaidaLessonContent(feature.substringAfter("Qaida Lesson ").toIntOrNull() ?: 3)
            "Hajj & Umrah" -> HajjUmrahContent()
            "Fajr Prayer", "Dhuhr Prayer", "Asr Prayer", "Maghrib Prayer", "Isha Prayer",
            "Jumu'ah Prayer", "Eid Prayer", "Tahajjud Prayer", "Witr Prayer", "Duha Prayer", "Janazah Prayer" ->
                SalahPrayerDetail(feature)
            "Zakat & Giving" -> {
                Text("Estimate Zakat using your own nisab threshold and eligible asset figures. This is an estimate, not a religious ruling.", color = Muted)
                OutlinedTextField(assets, onAssets, label = { Text("Eligible assets (INR)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(liabilities, onLiabilities, label = { Text("Eligible short-term liabilities (INR)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(nisab, onNisab, label = { Text("Nisab threshold (INR, selected basis)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                PrimaryAction("Calculate 2.5% estimate") {
                    val net = (assets.toDoubleOrNull() ?: 0.0) - (liabilities.toDoubleOrNull() ?: 0.0)
                    val threshold = nisab.toDoubleOrNull() ?: 0.0
                    onZakatResult(if (threshold <= 0.0) "Enter a valid nisab threshold first."
                    else if (net < threshold) "Net eligible assets: ₹${net.coerceAtLeast(0.0).roundToInt()}. Below the entered nisab threshold; no estimate calculated."
                    else "Net eligible assets: ₹${net.roundToInt()}. Indicative 2.5%: ₹${(net * 0.025).roundToInt()}. Confirm lunar-year/haul and your chosen scholarly method.")
                }
                zakatResult?.let { InfoCard("Your estimate", it, Sage) }
                listOf("Zakat", "Zakat al-Fitr / Fitra", "Sadaqah", "Sadaqah Jariyah", "Fidya", "Kaffarah", "Ushr", "Qurbani / Udhiyah", "General charity").forEach {
                    InfoCard(it, "Verified organizations and published campaigns will appear after the giving API and payment provider are configured.", Mint)
                }
                InfoCard("Donation safety", "No donation is collected in this build. Only verified organizations, eligible campaigns, fee disclosures and a secure payment provider should be enabled.", Gold)
            }
            else -> when {
                feature.startsWith("Islamic Event|") -> selectedEvent?.let { IslamicEventDetailContent(it) }
                    ?: InfoCard("Event unavailable", "This event is not in the current calendar.", Gold)
                feature.startsWith("Qaida Lesson ") -> QaidaLessonContent(feature.removePrefix("Qaida Lesson ").toIntOrNull() ?: 0)
                else -> InfoCard("Coming into the customer workflow", "This module is being connected to its live data and reviewed content source.", Gold)
            }
        }
    }
}

private fun cardinalDirection(degrees: Double): String {
    val directions = listOf("North", "North-Northeast", "Northeast", "East-Northeast", "East", "East-Southeast", "Southeast", "South-Southeast", "South", "South-Southwest", "Southwest", "West-Southwest", "West", "West-Northwest", "Northwest", "North-Northwest")
    val index = (((degrees % 360.0 + 360.0) % 360.0) / 22.5).toInt() % 16
    return directions[index]
}

@Composable
private fun QiblaCompassDial(relativeBearing: Float, phoneHeading: Float) {
    val northAngle = -phoneHeading * kotlin.math.PI.toFloat() / 180f
    val eastAngle = (90f - phoneHeading) * kotlin.math.PI.toFloat() / 180f
    val southAngle = (180f - phoneHeading) * kotlin.math.PI.toFloat() / 180f
    val westAngle = (270f - phoneHeading) * kotlin.math.PI.toFloat() / 180f
    val northX = (kotlin.math.sin(northAngle) * 105f).dp
    val northY = (-kotlin.math.cos(northAngle) * 105f).dp
    val eastX = (kotlin.math.sin(eastAngle) * 105f).dp
    val eastY = (-kotlin.math.cos(eastAngle) * 105f).dp
    val southX = (kotlin.math.sin(southAngle) * 105f).dp
    val southY = (-kotlin.math.cos(southAngle) * 105f).dp
    val westX = (kotlin.math.sin(westAngle) * 105f).dp
    val westY = (-kotlin.math.cos(westAngle) * 105f).dp
    val markerX = (kotlin.math.sin(relativeBearing * kotlin.math.PI.toFloat() / 180f) * 91f).dp
    val markerY = (-kotlin.math.cos(relativeBearing * kotlin.math.PI.toFloat() / 180f) * 91f).dp
    Box(Modifier.size(280.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.46f
            drawCircle(color = Color.White, radius = radius, center = center)
            drawCircle(color = Forest.copy(alpha = 0.28f), radius = radius, center = center, style = Stroke(width = 3.dp.toPx()))
            drawCircle(color = Gold.copy(alpha = 0.55f), radius = radius * 0.78f, center = center, style = Stroke(width = 1.dp.toPx()))
            for (i in 0 until 72) {
                val angle = Math.PI * 2.0 * i / 72.0 - Math.PI / 2.0 - phoneHeading * Math.PI / 180.0
                val outer = radius * 0.93f
                val inner = if (i % 6 == 0) radius * 0.78f else if (i % 3 == 0) radius * 0.83f else radius * 0.87f
                val start = Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner)
                val end = Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer)
                drawLine(if (i % 6 == 0) Forest else Muted.copy(alpha = 0.45f), start, end, strokeWidth = if (i % 6 == 0) 2.dp.toPx() else 1.dp.toPx())
            }
            val angle = Math.PI * relativeBearing / 180.0 - Math.PI / 2.0
            val tip = Offset(center.x + kotlin.math.cos(angle).toFloat() * radius * 0.68f, center.y + kotlin.math.sin(angle).toFloat() * radius * 0.68f)
            val baseLeft = Offset(center.x + kotlin.math.cos(angle + 2.55).toFloat() * radius * 0.18f, center.y + kotlin.math.sin(angle + 2.55).toFloat() * radius * 0.18f)
            val baseRight = Offset(center.x + kotlin.math.cos(angle - 2.55).toFloat() * radius * 0.18f, center.y + kotlin.math.sin(angle - 2.55).toFloat() * radius * 0.18f)
            val arrow = Path().apply { moveTo(tip.x, tip.y); lineTo(baseLeft.x, baseLeft.y); lineTo(baseRight.x, baseRight.y); close() }
            drawLine(Gold, center, tip, strokeWidth = 5.dp.toPx())
            drawPath(arrow, Gold)
            drawCircle(Forest, radius = 8.dp.toPx(), center = center)
        }
        Text("N", color = Forest, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, modifier = Modifier.offset(x = northX, y = northY))
        Text("E", color = Muted, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.offset(x = eastX, y = eastY))
        Text("S", color = Muted, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.offset(x = southX, y = southY))
        Text("W", color = Muted, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.offset(x = westX, y = westY))
        Surface(color = Gold, shape = RoundedCornerShape(18.dp), shadowElevation = 3.dp, modifier = Modifier.offset(x = markerX, y = markerY)) {
            Text("🕋", Modifier.padding(horizontal = 6.dp, vertical = 4.dp), fontSize = 17.sp)
        }
    }
}

@Composable
private fun QuranReader(
    surah: SurahSummary,
    verses: List<QuranVerse>,
    language: QalboraLanguage,
    translationEdition: String,
    onTranslationChange: (String) -> Unit,
    onBack: () -> Unit
) {
    val audioPlayer = remember { QuranAudioPlayer() }
    var audioPlaying by remember { mutableStateOf(false) }
    var audioStarted by remember { mutableStateOf(false) }
    var playingSingleAyah by remember { mutableStateOf(false) }
    var activeAyah by remember { mutableIntStateOf(0) }
    var audioMessage by remember { mutableStateOf<String?>(null) }
    var selectedQari by remember { mutableStateOf("ar.alafasy") }
    var playbackPosition by remember { mutableStateOf(0L) }
    var playbackDuration by remember { mutableStateOf(0L) }
    var playbackGeneration by remember { mutableIntStateOf(0) }
    var qariMenu by remember { mutableStateOf(false) }
    val qaris = listOf(
        "Mishary Rashid Alafasy" to "ar.alafasy",
        "Abdurrahman As-Sudais" to "ar.sudais",
        "Mahmoud Khalil Al-Husary" to "ar.husary"
    )
    DisposableEffect(audioPlayer) { onDispose { audioPlayer.release() } }
    LaunchedEffect(audioPlayer, audioStarted, audioPlaying, playbackGeneration) {
        while (audioStarted) {
            playbackPosition = audioPlayer.currentPositionMillis
            playbackDuration = audioPlayer.durationMillis
            if (audioPlaying && playbackDuration > 0L && playbackPosition >= playbackDuration) {
                audioPlaying = false
                audioStarted = false
                activeAyah = 0
                playingSingleAyah = false
                break
            }
            delay(500)
        }
    }
    LaunchedEffect(playbackPosition, playbackDuration, audioStarted, playingSingleAyah) {
        if (audioStarted && playbackDuration > 0L && !playingSingleAyah) {
            val ratio = (playbackPosition.toDouble() / playbackDuration.toDouble()).coerceIn(0.0, 0.999999)
            activeAyah = ((ratio * surah.ayahCount).toInt() + 1).coerceIn(1, surah.ayahCount)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("‹  " + appText(language, "Surah list"), color = Forest, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { audioPlayer.release(); audioPlaying = false; audioStarted = false; activeAyah = 0; playingSingleAyah = false; onBack() }.padding(vertical = 7.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Forest)
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("AL QURAN", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                Text(surah.arabicName, color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                Text(surah.englishName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(surah.ayahCount.toString() + " Ayahs • " + surah.revelationType, color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp)
            }
        }
        var translationMenu by remember { mutableStateOf(false) }
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Sage), shape = RoundedCornerShape(18.dp)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TRANSLATION", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(when (translationEdition) {
                        "hi.hindi" -> "Hindi"
                        "ur.jalandhry" -> "Urdu"
                        else -> "English (Saheeh International)"
                    }, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(onClick = { translationMenu = true }) { Text("Change ▾") }
                DropdownMenu(expanded = translationMenu, onDismissRequest = { translationMenu = false }) {
                    listOf("English" to "en.sahih", "हिन्दी" to "hi.hindi", "اردو" to "ur.jalandhry").forEach { option ->
                        DropdownMenuItem(text = { Text(option.first) }, onClick = {
                            translationMenu = false
                            if (translationEdition != option.second) onTranslationChange(option.second)
                        })
                    }
                }
            }
        }
        if (audioPlayer.supported) {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Sage), shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(appText(language, "Listen to this Surah"), color = Forest, fontWeight = FontWeight.SemiBold)
                        Text(qaris.first { it.second == selectedQari }.first + " • streamed audio", color = Muted, fontSize = 11.sp)
                        OutlinedButton(onClick = { qariMenu = true }) { Text(appText(language, "Choose Qari") + " ▾") }
                        DropdownMenu(expanded = qariMenu, onDismissRequest = { qariMenu = false }) {
                            qaris.forEach { qari ->
                                DropdownMenuItem(text = { Text(qari.first) }, onClick = {
                                    selectedQari = qari.second
                                    qariMenu = false
                                    audioPlayer.release()
                                    audioStarted = false
                                    audioPlaying = false
                                    activeAyah = 0
                                    playingSingleAyah = false
                                    audioMessage = null
                                })
                            }
                        }
                    }
                    Button(onClick = {
                        if (audioPlaying) {
                            audioPlayer.pause()
                            audioPlaying = false
                        } else if (audioStarted) {
                            audioPlayer.resume()
                            audioPlaying = true
                        } else {
                            audioMessage = null
                            audioStarted = true
                            audioPlaying = true
                            activeAyah = 0
                            playingSingleAyah = false
                            playbackPosition = 0L
                            playbackDuration = 0L
                            playbackGeneration++
                            audioPlayer.play(
                                "https://cdn.islamic.network/quran/audio-surah/128/" + selectedQari + "/" + surah.number + ".mp3"
                            ) { message ->
                                audioMessage = message
                                audioPlaying = false
                                audioStarted = false
                            }
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Forest)) {
                        Text(if (audioPlaying) "Ⅱ Pause" else if (audioStarted) "▶ Resume" else "▶ Play")
                    }
                }
            }
        }
        if (audioStarted || audioMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F5EF))
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(if (audioPlaying) "NOW PLAYING" else "QURAN AUDIO", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text(surah.englishName + if (activeAyah > 0) " · Ayah $activeAyah" else "", color = Ink, fontWeight = FontWeight.SemiBold)
                            Text(qaris.first { it.second == selectedQari }.first, color = Muted, fontSize = 11.sp)
                        }
                        if (audioStarted) {
                            OutlinedButton(onClick = {
                                audioPlayer.release()
                                audioPlaying = false
                                audioStarted = false
                                activeAyah = 0
                                playingSingleAyah = false
                                playbackPosition = 0L
                                playbackDuration = 0L
                            }) { Text("Stop") }
                        }
                    }
                    if (audioStarted && playbackDuration > 0L) {
                        val progress = (playbackPosition.toFloat() / playbackDuration.toFloat()).coerceIn(0f, 1f)
                        androidx.compose.material3.LinearProgressIndicator(
                            progress = { progress }, modifier = Modifier.fillMaxWidth(), color = Forest
                        )
                        Text(
                            "%d:%02d / %d:%02d".format(
                                playbackPosition / 60000L, (playbackPosition / 1000L) % 60L,
                                playbackDuration / 60000L, (playbackDuration / 1000L) % 60L
                            ),
                            color = Muted, fontSize = 10.sp
                        )
                    }
                    audioMessage?.let { Text(it, color = Color(0xFF9B3B36), fontSize = 12.sp) }
                }
            }
        }
        verses.forEach { verse ->
            val active = audioStarted && activeAyah == verse.numberInSurah
            Card(colors = CardDefaults.cardColors(containerColor = if (active) Color(0xFFDDF1E5) else Color(0xFFF1F3ED)),
                modifier = Modifier.fillMaxWidth().clickable {
                    audioMessage = null
                    activeAyah = verse.numberInSurah
                    playingSingleAyah = true
                    playbackPosition = 0L
                    playbackDuration = 0L
                    playbackGeneration++
                    audioPlaying = true
                    audioStarted = true
                    audioPlayer.play(
                        "https://cdn.islamic.network/quran/audio/128/" + selectedQari + "/" + verse.globalNumber + ".mp3"
                    ) { message ->
                        audioMessage = message
                        audioPlaying = false
                        audioStarted = false
                    }
                }, shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (active) 4.dp else 1.dp)) {
                Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("AYAH " + verse.numberInSurah, color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(Modifier.weight(1f))
                        Text(if (active) "▶ PLAYING" else "▶ Play Ayah", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(verse.arabic, modifier = Modifier.fillMaxWidth(), color = Ink, fontSize = 28.sp)
                    Text(verse.translation, color = Muted, fontSize = 14.sp)
                }
            }
        }
        if (verses.isEmpty()) Text("Loading verses…", color = Muted)
    }

}
@Composable
private fun IbaadaatContent(
    language: QalboraLanguage, prayer: LivePrayerTimes?,
    latitude: String, longitude: String,
    onPreviousDay: (Int) -> Unit, onUseLocation: (Double, Double) -> Unit,
    onPrayerTimes: () -> Unit, onNotificationSettings: () -> Unit, onFeature: (String) -> Unit
) {
    var dayOffset by remember { mutableIntStateOf(0) }
    val selectedLabel = when (dayOffset) { 0 -> "Today"; -1 -> "Yesterday"; 1 -> "Tomorrow"; else -> if (dayOffset < 0) "${-dayOffset} days ago" else "In $dayOffset days" }
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F5EF))) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(42.dp).clickable { dayOffset--; onPreviousDay(dayOffset) },
                    shape = RoundedCornerShape(21.dp), color = Forest.copy(alpha = .10f)
                ) { Box(contentAlignment = Alignment.Center) { Text("‹", color = Forest, fontSize = 34.sp, fontWeight = FontWeight.Medium) } }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(prayer?.hijriDate ?: "Islamic date", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(selectedLabel + " • " + (prayer?.dateLabel ?: ""), color = Muted, fontSize = 11.sp)
                }
                Surface(
                    modifier = Modifier.size(42.dp).clickable { dayOffset++; onPreviousDay(dayOffset) },
                    shape = RoundedCornerShape(21.dp), color = Forest.copy(alpha = .10f)
                ) { Box(contentAlignment = Alignment.Center) { Text("›", color = Forest, fontSize = 34.sp, fontWeight = FontWeight.Medium) } }
            }
        }
        Card(Modifier.fillMaxWidth().clickable(onClick = onPrayerTimes), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("PRAYER TIMES • $selectedLabel", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Surface(
                        modifier = Modifier.clickable(onClick = onNotificationSettings),
                        shape = RoundedCornerShape(18.dp),
                        color = Forest.copy(alpha = 0.09f)
                    ) {
                        Row(
                            Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text("🔔", fontSize = 12.sp)
                            Text("Notification", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (prayer != null) {
                    listOf("Fajr" to prayer.fajr, "Sunrise" to prayer.sunrise, "Dhuhr" to prayer.dhuhr, "Asr" to prayer.asr, "Maghrib" to prayer.maghrib, "Sunset" to prayer.sunset, "Isha" to prayer.isha).forEach { (name, time) ->
                        PrayerTimeRow(name, time)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(Modifier.weight(1f), shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("SUHOOR ENDS", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(displayPrayerTime(prayer.imsak.ifBlank { prayer.fajr }), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Card(Modifier.weight(1f), shape = RoundedCornerShape(15.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("IFTAR", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(displayPrayerTime(prayer.maghrib), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text("Prayer times are based on your selected location.", color = Muted, fontSize = 10.sp)
                } else Text("Allow precise device location to calculate accurate prayer times.", color = Muted, fontSize = 12.sp)
                Text("Open full timetable  ›", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
        Text("PRAYERS", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        FeatureCard("۞", "Prayers", "Daily five prayers, Jumu'ah, Eid, Tahajjud, Witr and other salah guides", Mint) { onFeature("Prayers") }
        Text("WORSHIP & REMEMBRANCE", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        FeatureCard("🧎", appText(language, "How to Pray"), "Salah, Wudu and Janazah guides", Mint) { onFeature("How to Pray") }
        FeatureCard("📿", appText(language, "Tasbih"), "Keep count of your dhikr", Sage) { onFeature("Tasbih") }
        FeatureCard("🤲", appText(language, "Duas & Azkar"), "Daily supplications and remembrance", Mint) { onFeature("Duas & Azkar") }
        Text("PILGRIMAGE", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        FeatureCard("🕋", "Hajj & Umrah", "Ihram, Niyyah, Talbiyah, Tawaf, Sa'i and duas", Sage) { onFeature("Hajj & Umrah") }
    }
}

@Composable
private fun SalahPrayerDetail(name: String) {
    val prayerName = name.substringBefore("|")
    val school = name.substringAfter("|", "Hanafi")
    val fard = when (prayerName) { "Fajr Prayer" -> 2; "Dhuhr Prayer", "Asr Prayer", "Isha Prayer" -> 4; "Maghrib Prayer" -> 3; else -> 0 }
    val sunnah = when (school) {
        "Hanafi" -> mapOf("Fajr Prayer" to "2 Mu'akkadah before", "Dhuhr Prayer" to "4 Mu'akkadah before + 2 Mu'akkadah after; optional 2 Nafl", "Asr Prayer" to "4 Ghair Mu'akkadah before", "Maghrib Prayer" to "2 Mu'akkadah after; optional Nafl", "Isha Prayer" to "4 Ghair Mu'akkadah before + 2 Mu'akkadah after; 3 Witr (Wajib)")
        "Shafi'i" -> mapOf("Fajr Prayer" to "2 Mu'akkadah before", "Dhuhr Prayer" to "2 before + 2 after (additional 2 before/after recommended)", "Asr Prayer" to "4 Ghair Mu'akkadah before (optional)", "Maghrib Prayer" to "2 Sunnah after", "Isha Prayer" to "2 Sunnah after; Witr Sunnah, commonly 1 or 3")
        "Maliki" -> mapOf("Fajr Prayer" to "2 emphasised Sunnah before", "Dhuhr Prayer" to "Common practice: 2 before + 2 after; additional voluntary prayer permitted", "Asr Prayer" to "No regular rawatib is emphasised; voluntary prayer subject to timing", "Maghrib Prayer" to "2 Sunnah after", "Isha Prayer" to "2 Sunnah after; Witr confirmed Sunnah, commonly 1 after Shaf'")
        else -> mapOf("Fajr Prayer" to "2 Mu'akkadah before", "Dhuhr Prayer" to "4 Sunnah before + 2 after; additional 2 after recommended", "Asr Prayer" to "4 Ghair Mu'akkadah before (optional)", "Maghrib Prayer" to "2 Sunnah after", "Isha Prayer" to "2 Sunnah after; Witr Sunnah, commonly 1 or 3")
    }
    val detail = when (prayerName) {
        "Fajr Prayer" -> "2 Fard. Recitation is audible in the appropriate setting. The two Sunnah before Fard are strongly emphasised."
        "Dhuhr Prayer" -> "4 Fard with silent recitation. Sunnah before/after are separate prayers, not part of the 4 Fard."
        "Asr Prayer" -> "4 Fard with silent recitation. Optional Sunnah before it differs in emphasis by school."
        "Maghrib Prayer" -> "3 Fard. First two rakats are audible when leading; third is silent. Two Sunnah after are commonly taught."
        "Isha Prayer" -> "4 Fard. First two rakats are audible when leading; remaining two are silent. Witr follows Isha; ruling and method differ by school."
        "Jumu'ah Prayer" -> "Friday congregational prayer replaces Dhuhr for those for whom it is obligatory. Khutbah precedes the two-rakat congregational Fard. Conditions and accompanying Sunnah differ."
        "Eid Prayer" -> "Two rakats with additional takbirs. Number and placement differ between schools; follow your local imam."
        "Tahajjud Prayer" -> "Voluntary night prayer after Isha and sleep, before Fajr. Commonly prayed in pairs of two rakats."
        "Witr Prayer" -> "Closing odd-numbered prayer after Isha. Number, method and legal status differ by school."
        "Duha Prayer" -> "Voluntary mid-morning prayer after sunrise has passed and before the sun reaches its zenith."
        else -> "Janazah is a communal funeral prayer performed standing, with four takbirs in the commonly taught method. It has no ruku or sujud."
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        InfoCard("Selected school: $school", "This page uses a common introductory summary for the selected school. Local scholars may teach additional valid details.", Gold)
        InfoCard("Obligatory Fard", if (fard > 0) "$fard Fard rakats. Sunnah and Nafl are separate from the obligatory count." else "This prayer has a distinct method; see the notes below.", Sage)
        sunnah[prayerName]?.let { InfoCard("$school • Sunnah / Nafl", it, Mint) }
        InfoCard("How this prayer is performed", detail, Sage)
        InfoCard("Before Salah", "Check that the time has entered; perform Wudu (and Ghusl if required); ensure body, clothes and place are clean; cover the required area; face Qibla; remove distractions; and make intention in your heart. In congregation, follow the imam without moving ahead.", Mint)
        InfoCard("After Salah", "A commonly taught remembrance: Astaghfirullah three times, then Allahumma antas-salam wa minkas-salam tabarakta ya dhal-jalali wal-ikram. Recite Ayat al-Kursi and tasbih: SubhanAllah 33, Alhamdulillah 33, Allahu Akbar 33, completing the narrated form you follow.", Sage)
        InfoCard("Making dua", "Praise Allah, send salawat upon Prophet Muhammad ﷺ, seek forgiveness and ask sincerely for guidance, family, protection and goodness in this life and the Hereafter. You may make dua in your own language. Raising hands after every Fard is not a condition of Salah.", Mint)
        InfoCard("Important fiqh note", "Counts shown are commonly taught summaries, not a complete madhhab ruling. Sunnah classifications, rawatib, Witr, Jumu'ah and local practice have nuance. Confirm with a qualified scholar from your school.", Gold)
    }
}

@Composable
private fun SalahLearningContent() {
    var school by remember { mutableStateOf("Hanafi") }
    var tab by remember { mutableStateOf("Before") }
    var expanded by remember { mutableStateOf(-1) }
    val steps = listOf(
        Triple("🧍", "Stand and begin", "Stand facing Qibla if able. Make intention in your heart and say Allahu Akbar. Place hands as taught in your school."),
        Triple("📖", "Recite standing", "Recite Thana where taught, seek refuge, say Bismillah, then recite Al-Fatihah. Add Quran recitation in the rakats where required."),
        Triple("🙇", "Ruku • bowing", "Say Allahu Akbar as you bow. Settle with hands on knees and say Subhana Rabbiyal-Adheem, commonly three times."),
        Triple("🧍", "Rise from ruku", "Rise with Sami'Allahu liman hamidah where applicable, then Rabbana wa lakal-hamd. Pause calmly while standing."),
        Triple("🤲", "First sujud", "Say Allahu Akbar and prostrate on the required points. Say Subhana Rabbiyal-A'la, commonly three times."),
        Triple("🪑", "Sit between sujud", "Rise saying Allahu Akbar, sit calmly and say Rabbighfir li as commonly taught."),
        Triple("🤲", "Second sujud", "Perform the second prostration with its remembrance. This completes one rakat."),
        Triple("📿", "Tashahhud and salam", "After the required rakats, sit for Tashahhud; send salawat in the final sitting and complete with salam as taught.")
    )
    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Forest)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SALAH • STEP-BY-STEP", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Build your prayer with confidence", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Prepare, understand each posture, then remember Allah and make dua.", color = Color.White.copy(alpha = 0.86f), fontSize = 12.sp, lineHeight = 18.sp)
                Text("🧼 Wudu     🧭 Qibla     🕌 Salah     🤲 Dua", color = Color.White, fontSize = 12.sp)
            }
        }
        Text("SELECT YOUR IMAM / SCHOOL", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Hanafi", "Shafi'i", "Maliki", "Hanbali").forEach { option ->
                Surface(Modifier.clickable { school = option }, shape = RoundedCornerShape(18.dp), color = if (school == option) Forest else Sage) {
                    Text(option, Modifier.padding(horizontal = 13.dp, vertical = 9.dp), color = if (school == option) Color.White else Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        InfoCard("Your selected school: $school", "These are the four major Sunni schools of jurisprudence, not four different prayer leaders. Core pillars are shared; some details differ. Follow a reliable teacher consistently.", Gold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf("Before", "During", "After", "Make Dua").forEach { option ->
                Surface(Modifier.clickable { tab = option; expanded = -1 }, shape = RoundedCornerShape(18.dp), color = if (tab == option) Forest else Sage) {
                    Text(option, Modifier.padding(horizontal = 14.dp, vertical = 9.dp), color = if (tab == option) Color.White else Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        when (tab) {
            "Before" -> {
                InfoCard("1 • Cleanliness and Wudu", "Perform Wudu correctly. If Ghusl is required, complete it first. Ensure body, clothes and prayer place are clean.", Sage)
                InfoCard("2 • Time and clothing", "Check the prayer time. Cover the required area with clean, permissible clothing. Silence your phone and remove distractions.", Mint)
                InfoCard("3 • Qibla and intention", "Face Qibla and intend the specific prayer in your heart. A fixed spoken formula is not compulsory.", Sage)
                InfoCard("4 • Sunnah before Fard", "If your school teaches Sunnah before the Fard, complete it first. Keep Sunnah and Fard counts separate.", Mint)
            }
            "During" -> {
                steps.forEachIndexed { index, step ->
                    Card(Modifier.fillMaxWidth().clickable { expanded = if (expanded == index) -1 else index }, shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = if (index % 2 == 0) Sage else Mint)) {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(step.first, fontSize = 28.sp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("STEP ${index + 1}", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text(step.second, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(if (expanded == index) step.third else "Tap to see posture and recitation", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
                            }
                            Text(if (expanded == index) "−" else "+", color = Forest, fontSize = 19.sp)
                        }
                    }
                }
                InfoCard("Learn the exact recitation", "Al-Fatihah, Quran recitation, ruku and sujud tasbih, Tashahhud, Salawat and salam have school-specific details. Learn pronunciation from a qualified teacher; transliteration alone cannot teach correct articulation.", Gold)
            }
            "After" -> {
                InfoCard("1 • Istighfar (3 times)", "أَسْتَغْفِرُ اللَّهَ\n\nAstaghfirullah.\n\nI seek Allah's forgiveness.", Sage)
                InfoCard("2 • Salam remembrance", "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ\n\nAllahumma antas-salam wa minkas-salam tabarakta ya dhal-jalali wal-ikram.\n\nO Allah, You are Peace and from You is peace.", Mint)
                InfoCard("3 • Ayat al-Kursi", "آية الكرسي • Al-Baqarah 2:255\n\nRecite Ayat al-Kursi after the obligatory prayer from a verified Quran text.", Sage)
                InfoCard("4 • Tasbih", "سُبْحَانَ اللَّهِ (33) • الْحَمْدُ لِلَّهِ (33) • اللَّهُ أَكْبَرُ (33)\n\nSubhanAllah 33, Alhamdulillah 33, Allahu Akbar 33. Complete with the narrated final tahlil or the 34 Allahu Akbar form you follow.", Mint)
                InfoCard("5 • Further remembrance", "Continue with established daily adhkar, Quran recitation and personal dua. Optional practices should not be treated as compulsory.", Sage)
            }
            else -> {
                InfoCard("A simple way to make dua", "1. Praise Allah.\n2. Send salawat upon Prophet Muhammad ﷺ.\n3. Seek forgiveness and make sincere tawbah.\n4. Ask clearly for guidance, family, protection, provision and the Hereafter.\n5. Be humble, hopeful and patient.\n6. End with salawat and Ameen.", Sage)
                InfoCard("A Quranic dua", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ\n\nRabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar.\n\nOur Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.", Mint)
                InfoCard("Ask in your own language", "You do not need elaborate words. Speak honestly to Allah, admit your need and ask for what is good. Do not despair if an answer is not immediate.", Sage)
                InfoCard("Dua etiquette", "Be sincere, seek halal provision, repent from wrongdoing, avoid asking for sin or severing family ties, and take responsible action. Raising hands is not a compulsory step after every Fard.", Gold)
            }
        }
        InfoCard("For learning safely", "This overview does not replace a qualified imam, especially for missed prayers, travel, illness, congregation, menstruation/postnatal rulings or mistakes in Salah.", Gold)
    }
}
@Composable
private fun QaidaLearningContent(onFeature: (String) -> Unit) {
    val stages = listOf(
        3 to ("Makharij and articulation" to "Learn where Arabic letters are produced."),
        4 to ("Harakat" to "Practise Fatha, Kasra and Damma."),
        5 to ("Tanween" to "Recognise double vowel marks and their sounds."),
        6 to ("Sukoon / Jazm" to "Blend a sakin letter with the preceding sound."),
        7 to ("Madd and long vowels" to "Distinguish short vowels from long vowels."),
        8 to ("Shaddah" to "Read doubled consonants correctly."),
        9 to ("Word building" to "Join letters and read complete words."),
        10 to ("Noon Sakinah and Tanween" to "Learn Izhar, Idgham, Iqlab and Ikhfa."),
        11 to ("Meem Sakinah" to "Practise the three Meem Sakinah rules."),
        12 to ("Qalqalah" to "Recognise the five Qalqalah letters."),
        13 to ("Lam, Ra and sound qualities" to "Practise heavy and light pronunciation."),
        14 to ("Waqf and Ibtida" to "Learn common stopping and starting signs."),
        15 to ("Guided Quran reading" to "Bring the rules together in short Surahs.")
    )
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Learn to read the Quran", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Start with the Arabic letters, learn how they join, then build your reading and Tajweed skills step by step.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Forest)) {
            Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR LEARNING PATH", color = Color(0xFFCDE9D9), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Build a strong foundation", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Move at your own pace. Practise aloud and ask a qualified teacher to check your pronunciation.", color = Color.White.copy(alpha = 0.86f), fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
        Text("START HERE", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Card(Modifier.fillMaxWidth().clickable { onFeature("Qaida Arabic Alphabet") }, shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("ا ب ت", color = Forest, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Arabic Alphabet", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Learn all 28 Arabic letters and their names.", color = Muted, fontSize = 12.sp)
                }
                Text("›", color = Forest, fontSize = 25.sp)
            }
        }
        Card(Modifier.fillMaxWidth().clickable { onFeature("Qaida Letter Forms") }, shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = Mint)) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("بـ ـبـ ـب", color = Forest, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Letter Forms & Joining", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Compare isolated, beginning, middle and ending forms.", color = Muted, fontSize = 12.sp)
                }
                Text("›", color = Forest, fontSize = 25.sp)
            }
        }
        Text("LESSON STAGES", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        stages.forEach { (number, detail) ->
            Card(Modifier.fillMaxWidth().clickable { onFeature("Qaida Lesson $number") }, shape = RoundedCornerShape(15.dp),
                colors = CardDefaults.cardColors(containerColor = if (number % 2 == 0) Sage else Mint)) {
                Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(39.dp).clip(RoundedCornerShape(12.dp)).background(Color.White), contentAlignment = Alignment.Center) {
                        Text(number.toString(), color = Forest, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(detail.first, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(detail.second, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                    Text("›", color = Forest, fontSize = 24.sp)
                }
            }
        }
        InfoCard("Learn with a teacher", "This course provides written explanations and practice examples. Correct Quranic pronunciation requires listening and feedback from a qualified teacher; do not treat a completed screen as certification.", Gold)
    }
}

@Composable
private fun QaidaLessonContent(lessonNumber: Int) {
    val lessons = listOf(
        "Makharij and articulation" to "Learn where each Arabic letter is produced. Begin with the five broad articulation areas, then compare letters that sound similar.",
        "Harakat: Fatha, Kasra and Damma" to "Learn the three short vowel marks and combine them with every letter without stretching the sound.",
        "Tanween" to "Recognise the double vowel marks and read their n-sound endings. Connect this lesson to the rules of Noon Sakinah.",
        "Sukoon / Jazm" to "Read a letter without a vowel and blend it smoothly with the preceding sound.",
        "Madd and long vowels" to "Distinguish short vowels from long vowels and practise the three basic Madd letters.",
        "Shaddah" to "Understand a doubled consonant as two parts: the first sakin and the second vowelled.",
        "Word building and basic reading" to "Join letters, identify their marks and blend complete words from right to left.",
        "Noon Sakinah and Tanween" to "Recognise Izhar, Idgham, Iqlab and Ikhfa and learn when each rule applies.",
        "Meem Sakinah" to "Practise Ikhfa Shafawi, Idgham Shafawi and Izhar Shafawi.",
        "Qalqalah" to "Recognise the five Qalqalah letters and produce a controlled echo when they are sakin.",
        "Lam, Ra and sound qualities" to "Understand heavy and light pronunciation and learn the basic contexts for Lam and Ra.",
        "Waqf and Ibtida" to "Recognise common stopping signs and resume reading without changing the meaning.",
        "Guided Quran reading" to "Bring the skills together in Al-Fatihah and short Surahs with teacher feedback."
    )
    val examples = listOf(
        listOf("ح", "ه", "ع", "ء", "ق", "ك", "س", "ص", "ت", "ط", "ذ", "ز"),
        listOf("بَ", "بِ", "بُ", "تَ", "تِ", "تُ", "ثَ", "ثِ", "ثُ"),
        listOf("بًا", "بٍ", "بٌ", "تًا", "تٍ", "تٌ", "قَلَمٌ", "كِتَابٌ"),
        listOf("أَبْ", "أَتْ", "أَجْ", "يَكْتُبْ", "مِنْ", "عَنْ"),
        listOf("بَ", "بَا", "بُ", "بُو", "بِ", "بِي"),
        listOf("بَّ", "بِّ", "بُّ", "إِنَّ", "ثُمَّ", "رَبِّ"),
        listOf("بَابٌ", "كِتَابٌ", "قَلَمٌ", "مَسْجِدٌ", "رَحْمَةٌ"),
        listOf("مِنْ هَادٍ", "مِنْ رَبِّهِمْ", "مِنْ بَعْدِ", "مِنْ شَرٍّ"),
        listOf("هُمْ بِهِ", "لَكُمْ مَا", "عَلَيْهِمْ وَلَا", "هُمْ فِيهَا"),
        listOf("يَقْطَعُونَ", "أَطْعَمَهُمْ", "أَحَدٌ", "الْفَلَقِ"),
        listOf("اللّٰهُ", "بِاللّٰهِ", "رَبِّ", "الرَّحْمٰنِ"),
        listOf("م", "لا", "ج", "صلى", "قلى"),
        listOf("الْحَمْدُ لِلّٰهِ", "الرَّحْمٰنِ الرَّحِيمِ", "قُلْ هُوَ اللّٰهُ أَحَدٌ")
    )
    val index = lessonNumber - 3
    val title = lessons.getOrNull(index)?.first
    val explanation = lessons.getOrNull(index)?.second
    val practice = examples.getOrNull(index).orEmpty()
    var selectedTab by remember(lessonNumber) { mutableStateOf("Learn") }
    var selectedExample by remember(lessonNumber) { mutableIntStateOf(0) }
    var understood by remember(lessonNumber) { mutableStateOf(false) }
    if (title == null) {
        InfoCard("Lesson unavailable", "Return to the Qaida course and choose an available lesson.", Gold)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("STAGE $lessonNumber OF 15", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(title, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth().background(Sage, RoundedCornerShape(14.dp)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("Learn", "Practice", "Check").forEach { tabName ->
                Box(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (selectedTab == tabName) Forest else Color.Transparent)
                    .clickable { selectedTab = tabName }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(tabName, color = if (selectedTab == tabName) Color.White else Forest, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        when (selectedTab) {
            "Learn" -> {
                InfoCard("What you will learn", explanation.orEmpty(), Blush)
                InfoCard("Step 1 · Understand", "Look carefully at the mark or letter. Say its name, identify where it appears, and notice how it changes the sound. Read from right to left.", Mint)
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF202923))) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("LOOK AT THE ARABIC EXAMPLE", color = Color(0xFFB9D9C5), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(practice.firstOrNull() ?: "بَ", modifier = Modifier.fillMaxWidth(), color = Color.White, fontSize = 42.sp, lineHeight = 58.sp, textAlign = TextAlign.Center)
                        }
                        Text("Read slowly. Notice the letter, its mark and the sound together.", color = Color(0xFFD0D8D2), fontSize = 12.sp)
                    }
                }
                InfoCard("Step 2 · Listen and repeat", "First listen to a qualified Quran teacher or a trusted recitation. Repeat the sound slowly, then say it without looking. This guide provides written examples; it does not generate or verify audio pronunciation.", Sage)
                InfoCard("Step 3 · Common mistake", "Do not guess pronunciation from English spelling alone, lengthen short vowels, or add an extra vowel to a sakin letter. Ask a teacher to correct the sound.", Gold)
            }
            "Practice" -> {
                Text("Tap an example to focus on it, then read each one aloud from right to left.", color = Muted, fontSize = 13.sp)
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF202923))) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("YOUR PRACTICE EXAMPLE", color = Color(0xFFB9D9C5), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(practice.getOrNull(selectedExample) ?: "بَ", modifier = Modifier.fillMaxWidth(), color = Color.White, fontSize = 46.sp, lineHeight = 62.sp, textAlign = TextAlign.Center)
                        }
                        Text("${selectedExample + 1} of ${practice.size}", color = Color(0xFFD0D8D2), fontSize = 11.sp)
                    }
                }
                practice.chunked(3).forEachIndexed { rowIndex, rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEachIndexed { colIndex, example ->
                            val itemIndex = rowIndex * 3 + colIndex
                            Card(Modifier.weight(1f).height(70.dp).clickable { selectedExample = itemIndex }, shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = if (selectedExample == itemIndex) Blush else Mint)) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(example, color = Ink, fontSize = 25.sp, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                        repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { selectedExample = (selectedExample - 1).coerceAtLeast(0) }, modifier = Modifier.weight(1f), enabled = selectedExample > 0) { Text("Previous") }
                    Button(onClick = { selectedExample = (selectedExample + 1).coerceAtMost(practice.lastIndex) }, modifier = Modifier.weight(1f), enabled = selectedExample < practice.lastIndex,
                        colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text("Next example") }
                }
                InfoCard("Daily practice", "Repeat each pattern five times slowly. Mix the order after the first round so you recognise the rule instead of memorising a sequence.", Gold)
            }
            else -> {
                Text("Check whether you are ready to continue. Read the examples aloud and ask a teacher to verify your pronunciation.", color = Muted, fontSize = 13.sp)
                InfoCard("Can you explain it?", "Describe the rule in your own words without reading the lesson notes.", Mint)
                InfoCard("Can you recognise it?", "Find this rule in a new word or Quranic phrase. Do not rely only on the examples shown here.", Sage)
                InfoCard("Can you read it correctly?", "Read slowly with correct articulation, vowel length and stopping. A qualified teacher should confirm pronunciation.", Blush)
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = if (understood) Sage else Mint)) {
                    Row(Modifier.fillMaxWidth().clickable { understood = !understood }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(if (understood) "Marked as practised" else "I have practised this lesson", color = Forest, fontWeight = FontWeight.Bold)
                            Text("This is a personal reminder, not an assessment or teacher certification.", color = Muted, fontSize = 11.sp)
                        }
                        Text(if (understood) "✓" else "○", color = Forest, fontSize = 24.sp)
                    }
                }
            }
        }
        InfoCard("Teacher guidance", "A written course can explain rules and provide practice patterns, but Quranic recitation must be heard and corrected. Learn with a qualified teacher before treating a stage as mastered.", Gold)
    }
}

@Composable
private fun QaidaLetterFormsContent() {
    data class LetterForms(val name: String, val isolated: String, val initial: String, val medial: String, val final: String, val note: String = "")
    val forms = listOf(
        LetterForms("Alif", "ا", "ا", "ـا", "ـا", "Does not connect to the following letter."),
        LetterForms("Baa", "ب", "بـ", "ـبـ", "ـب"),
        LetterForms("Taa", "ت", "تـ", "ـتـ", "ـت"),
        LetterForms("Thaa", "ث", "ثـ", "ـثـ", "ـث"),
        LetterForms("Jeem", "ج", "جـ", "ـجـ", "ـج"),
        LetterForms("Haa", "ح", "حـ", "ـحـ", "ـح"),
        LetterForms("Khaa", "خ", "خـ", "ـخـ", "ـخ"),
        LetterForms("Daal", "د", "د", "ـد", "ـد", "Does not connect to the following letter."),
        LetterForms("Thaal", "ذ", "ذ", "ـذ", "ـذ", "Does not connect to the following letter."),
        LetterForms("Raa", "ر", "ر", "ـر", "ـر", "Does not connect to the following letter."),
        LetterForms("Zaay", "ز", "ز", "ـز", "ـز", "Does not connect to the following letter."),
        LetterForms("Seen", "س", "سـ", "ـسـ", "ـس"),
        LetterForms("Sheen", "ش", "شـ", "ـشـ", "ـش"),
        LetterForms("Saad", "ص", "صـ", "ـصـ", "ـص"),
        LetterForms("Daad", "ض", "ضـ", "ـضـ", "ـض"),
        LetterForms("Taa", "ط", "طـ", "ـطـ", "ـط"),
        LetterForms("Zhaa", "ظ", "ظـ", "ـظـ", "ـظ"),
        LetterForms("Ayn", "ع", "عـ", "ـعـ", "ـع"),
        LetterForms("Ghayn", "غ", "غـ", "ـغـ", "ـغ"),
        LetterForms("Faa", "ف", "فـ", "ـفـ", "ـف"),
        LetterForms("Qaaf", "ق", "قـ", "ـقـ", "ـق"),
        LetterForms("Kaaf", "ك", "كـ", "ـكـ", "ـك"),
        LetterForms("Laam", "ل", "لـ", "ـلـ", "ـل"),
        LetterForms("Meem", "م", "مـ", "ـمـ", "ـم"),
        LetterForms("Noon", "ن", "نـ", "ـنـ", "ـن"),
        LetterForms("Haa", "ه", "هـ", "ـهـ", "ـه"),
        LetterForms("Waaw", "و", "و", "ـو", "ـو", "Does not connect to the following letter."),
        LetterForms("Yaa", "ي", "يـ", "ـيـ", "ـي")
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Letter Forms & Joining", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Arabic letters change shape according to their position in a word. Compare the four forms below.", color = Muted, fontSize = 13.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Isolated", "Beginning", "Middle", "Ending").forEach { label ->
                Text(label, modifier = Modifier.weight(1f), color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }
        forms.forEach { letter ->
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Mint)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(letter.name, color = Forest, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(letter.isolated, letter.initial, letter.medial, letter.final).forEach { form ->
                            Box(
                                Modifier.weight(1f).height(76.dp).background(Sage, RoundedCornerShape(10.dp)).padding(horizontal = 2.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        form,
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Ink,
                                        fontSize = 34.sp,
                                        lineHeight = 52.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    if (letter.note.isNotEmpty()) Text(letter.note, color = Muted, fontSize = 11.sp)
                }
            }
        }
        Text("How joining works", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        InfoCard("Right to left", "Arabic is written and joined from right to left. Most letters connect to the letter before and after them, so their shape changes depending on position.", Gold)
        InfoCard("Six letters that do not join forward", "ا د ذ ر ز و connect to the preceding letter when possible, but they do not connect to the next letter. This creates a visible break in the word.", Sage)
        InfoCard("Practice", "Try joining ب + ت + ث to form بتث, then compare the isolated and connected shapes. Practise slowly and check the correct letter shapes in a trusted Qaida with a teacher.", Blush)
        Text("Note: Some letter shapes are visually similar across fonts. Learn pronunciation and joining with a qualified teacher.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun QaidaArabicAlphabetContent() {
    val letters = listOf(
        "ا" to "Alif", "ب" to "Baa", "ت" to "Taa", "ث" to "Thaa",
        "ج" to "Jeem", "ح" to "Haa", "خ" to "Khaa", "د" to "Daal",
        "ذ" to "Thaal", "ر" to "Raa", "ز" to "Zaay", "س" to "Seen",
        "ش" to "Sheen", "ص" to "Saad", "ض" to "Daad", "ط" to "Taa",
        "ظ" to "Zhaa", "ع" to "Ayn", "غ" to "Ghayn", "ف" to "Faa",
        "ق" to "Qaaf", "ك" to "Kaaf", "ل" to "Laam", "م" to "Meem",
        "ن" to "Noon", "ه" to "Haa", "و" to "Waaw", "ي" to "Yaa"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Arabic Alphabet", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Learn all 28 Arabic letters and their names.", color = Muted, fontSize = 13.sp)
        letters.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { (letter, name) ->
                    Card(Modifier.weight(1f), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 15.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    letter,
                                    modifier = Modifier.height(78.dp),
                                    color = Forest,
                                    fontSize = 50.sp,
                                    lineHeight = 66.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Text(name, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        InfoCard("Practice tip", "Say each letter aloud slowly. Pay attention to letters with similar shapes and dots. Ask a qualified teacher to correct your makharij.", Gold)
    }
}

@Composable
private fun JuzReaderContent(
    juz: Int,
    verses: List<JuzVerse>,
    pageVerses: List<JuzVerse>,
    translationEdition: String,
    onPageChange: (Int) -> Unit,
    onTranslationChange: (String) -> Unit,
    onBack: () -> Unit
) {
    val pages = remember(juz, verses) { verses.groupBy { it.page }.toSortedMap().entries.toList() }
    var pageIndex by remember(juz) { mutableIntStateOf(0) }
    var translationMenu by remember { mutableStateOf(false) }
    LaunchedEffect(juz, pages.size) { pageIndex = 0 }

    val current = pages.getOrNull(pageIndex)
    LaunchedEffect(current?.key, translationEdition) {
        current?.key?.let(onPageChange)
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("‹  Back to Quran", color = Forest, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable(onClick = onBack).padding(vertical = 7.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Para $juz · Juz $juz", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Mushaf-style page reading", color = Muted, fontSize = 12.sp)
            }
            OutlinedButton(onClick = { translationMenu = true }) {
                Text(when (translationEdition) {
                    "hi.hindi" -> "Hindi ▾"
                    "ur.jalandhry" -> "Urdu ▾"
                    else -> "English ▾"
                })
            }
            DropdownMenu(expanded = translationMenu, onDismissRequest = { translationMenu = false }) {
                listOf("English" to "en.sahih", "हिन्दी" to "hi.hindi", "اردو" to "ur.jalandhry").forEach { option ->
                    DropdownMenuItem(text = { Text(option.first) }, onClick = {
                        translationMenu = false
                        if (translationEdition != option.second) onTranslationChange(option.second)
                    })
                }
            }
        }
        if (verses.isEmpty()) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Sage)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Forest)
                    Spacer(Modifier.height(10.dp))
                    Text("Loading Para $juz…", color = Muted)
                }
            }
        } else if (pageVerses.isEmpty()) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Sage)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Forest)
                    Spacer(Modifier.height(10.dp))
                    Text("Loading Mushaf page…", color = Muted)
                    OutlinedButton(onClick = { current?.key?.let(onPageChange) }) { Text("Retry page") }
                }
            }
        } else if (current != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9EA)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("الْقُرْآنُ الْكَرِيمُ", color = Forest, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("PARA $juz", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    androidx.compose.material3.HorizontalDivider(color = Gold.copy(alpha = .65f))
                    pageVerses.groupBy { it.surahName }.forEach { (surahName, ayahs) ->
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                ayahs.first().surahArabicName.ifBlank { surahName },
                                modifier = Modifier.fillMaxWidth(),
                                color = Forest,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                ayahs.joinToString("   ۞   ") { verse ->
                                    verse.arabic + " ﴿" + verse.numberInSurah + "﴾"
                                },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                color = Color(0xFF28251F),
                                fontSize = 25.sp,
                                lineHeight = 43.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            ayahs.forEach { verse ->
                                Text(
                                    "${verse.numberInSurah}. ${verse.translation}",
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Muted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Start
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    androidx.compose.material3.HorizontalDivider(color = Gold.copy(alpha = .65f))
                    Text("Mushaf page ${current.key}", modifier = Modifier.fillMaxWidth(),
                        color = Forest, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = { pageIndex = (pageIndex - 1).coerceAtLeast(0) },
                    enabled = pageIndex > 0,
                    modifier = Modifier.weight(1f)
                ) { Text("‹ Previous page") }
                Text("${pageIndex + 1} / ${pages.size}", color = Muted, fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp))
                Button(
                    onClick = { pageIndex = (pageIndex + 1).coerceAtMost(pages.lastIndex) },
                    enabled = pageIndex < pages.lastIndex,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest)
                ) { Text("Next page ›") }
            }
            Text(
                "${pageVerses.size} ayahs on this Mushaf page · ${verses.size} ayahs in Para $juz",
                modifier = Modifier.fillMaxWidth(), color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LanguageSelectionContent(language: QalboraLanguage, onSelect: (String) -> Unit, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("‹", Modifier.clickable(onClick = onBack), color = Forest, fontSize = 30.sp)
            Text("App Language", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Text("LANGUAGE", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        QalboraLanguage.entries.forEach { option ->
            Card(Modifier.fillMaxWidth().clickable { onSelect(option.code) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (language == option) Sage else Mint)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(option.label, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(option.code.uppercase(), color = Muted, fontSize = 10.sp)
                    }
                    Text(if (language == option) "✓ Selected" else "Select", color = Forest, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        PrimaryAction("Apply language") { onBack() }
        Text("Your selection is saved on this device and applies to translated interface text. Quran Arabic text remains unchanged; translation editions can be selected in the reader.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun HajjUmrahContent() {
    var selectedSection by remember { mutableStateOf("Journey") }
    var expandedTopic by remember { mutableStateOf(-1) }
    var completedChecklist by remember { mutableStateOf(emptySet<Int>()) }
    val sections = listOf("Journey", "Compare", "Who", "Umrah", "Hajj", "Duas", "After", "Checklist")
    val checklist = listOf(
        "Passport, visa, permits and confirmed travel documents",
        "Check current Saudi authority / Nusuk instructions and operator itinerary",
        "Confirm the correct miqat and Ihram procedure for my route",
        "Learn the rites for my Hajj type or Umrah",
        "Pack suitable clothing, footwear and essential personal items",
        "Carry prescribed medicines, documents and emergency contacts",
        "Save hotel location, group leader number and meeting point",
        "Learn Talbiyah and the key supplications",
        "Understand health, heat, hydration and crowd-safety guidance",
        "Discuss personal questions and exemptions with a qualified scholar"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Forest)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("THE SACRED JOURNEY", color = Color(0xFFCDE9D9), fontSize = 10.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Hajj & Umrah", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Learn the meaning, prepare with confidence, and understand each step of your pilgrimage.",
                    color = Color.White.copy(alpha = 0.86f), fontSize = 13.sp, lineHeight = 19.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    listOf("🕋" to "Worship", "🤲" to "Duas", "🧭" to "Guidance").forEach { item ->
                        Surface(color = Color.White.copy(alpha = 0.13f), shape = RoundedCornerShape(14.dp)) {
                            Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(item.first, fontSize = 17.sp)
                                Text(item.second, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }

        Text("EXPLORE THE GUIDE", color = Forest, fontSize = 10.sp,
            fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            sections.forEach { section ->
                val active = selectedSection == section
                Surface(
                    modifier = Modifier.clickable { selectedSection = section; expandedTopic = -1 },
                    shape = RoundedCornerShape(20.dp),
                    color = if (active) Forest else Sage
                ) {
                    Text(section, modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                        color = if (active) Color.White else Forest, fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        }

        when (selectedSection) {
            "Journey" -> {
                Text("Begin with the big picture", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Both are acts of worship centred on the Ka'bah, but they are not the same pilgrimage.",
                    color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("🕋" to "Hajj" to "Specific days of Dhul Hijjah", "🌙" to "Umrah" to "Can be performed through the year").forEach { item ->
                        Card(Modifier.weight(1f), shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Sage)) {
                            Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(item.first.first, fontSize = 28.sp)
                                Text(item.first.second, color = Forest, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(item.second, color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                            }
                        }
                    }
                }
                InfoCard("What makes the journey meaningful?",
                    "Pilgrimage is not only travel or completing a route. It is worship with sincerity, patience, humility, remembrance of Allah, care for fellow pilgrims and a commitment to return with better character.", Mint)
                InfoCard("First decision: which pilgrimage?",
                    "Umrah is the shorter pilgrimage with Ihram, Tawaf, Sa'i and hair trimming/shaving. Hajj is the major pilgrimage in the days of Dhul Hijjah and includes the essential standing at Arafat and other rites. Hajj has different forms: Tamattu, Qiran and Ifrad.", Sage)
                InfoCard("A note on rulings",
                    "This is a learning guide, not a personal fatwa. Some details differ by madhhab, Hajj type, health, ability and personal circumstances. Confirm your own sequence, obligations, concessions and compensation rulings with a qualified scholar and your authorised group.", Gold)
            }
            "Compare" -> {
                Text("Hajj vs Umrah", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("A quick comparison of purpose, timing and rites.", color = Muted, fontSize = 12.sp)
                val comparisons = listOf(
                    "Status" to "Hajj is obligatory once in a lifetime for a Muslim who fulfils its conditions and is able. The ruling on Umrah differs among recognised schools; ask your scholar.",
                    "Time" to "Hajj is performed in its prescribed days in Dhul Hijjah. Umrah may generally be performed throughout the year, subject to current access arrangements.",
                    "Core rites" to "Umrah: Ihram, Tawaf, Sa'i and hair cutting/shaving. Hajj includes these elements where applicable plus standing at Arafat, Mina, Muzdalifah and the Jamarat rites.",
                    "Duration" to "Umrah can often be completed in a few hours, depending on crowding and circumstances. Hajj spans several days and requires a planned group itinerary.",
                    "Arafat" to "Standing at Arafat during its valid time is a pillar of Hajj. It is not a rite of Umrah.",
                    "Sacrifice" to "A sacrifice is associated with certain Hajj forms and circumstances, including Tamattu and Qiran. It is not a standard Umrah rite.",
                    "Ihram exit" to "Umrah ends after Sa'i and hair cutting/shaving. In Hajj, the timing and stages of leaving Ihram depend on the Hajj type and completion of applicable rites."
                )
                comparisons.forEachIndexed { index, item ->
                    Card(Modifier.fillMaxWidth().clickable { expandedTopic = if (expandedTopic == index) -1 else index },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = if (index % 2 == 0) Mint else Sage)) {
                        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.first, modifier = Modifier.weight(1f), color = Forest, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(if (expandedTopic == index) "−" else "+", color = Forest, fontSize = 20.sp)
                            }
                            if (expandedTopic == index) Text(item.second, color = Ink, fontSize = 13.sp, lineHeight = 19.sp)
                            else Text("Tap to understand", color = Muted, fontSize = 11.sp)
                        }
                    }
                }
            }
            "Who" -> {
                Text("Who should do what?", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                InfoCard("Who is Hajj obligatory for?",
                    "In general, Hajj is obligatory once in a lifetime for a Muslim who is adult, of sound understanding and has istita'ah (ability). Ability includes financial means without neglecting dependants' essential needs, physical capacity or a suitable arrangement where needed, safe access and other relevant conditions. Apply the details to your circumstances with a scholar.", Mint)
                InfoCard("If someone is elderly, ill or disabled",
                    "Do not assume every person must travel regardless of harm. The rules for permanent inability, temporary illness, assistance and appointing someone to perform Hajj on one's behalf are detailed matters. Seek individual guidance before booking or making a proxy arrangement.", Gold)
                InfoCard("Women and family circumstances",
                    "Requirements and concessions relating to a woman's travel, accompanying person, safety and group arrangements differ across schools and current regulations. Do not rely on a generic app rule: confirm both the religious ruling with a trusted scholar and the current Saudi travel requirements.", Sage)
                InfoCard("Who should perform Umrah?",
                    "A Muslim who wishes and is able to perform Umrah should learn its rites and the ruling followed in their school. Whether it is obligatory or emphasised Sunnah is a recognised area of juristic difference. Do not pressure someone into travel beyond their means.", Mint)
                InfoCard("Children",
                    "A child may perform pilgrimage with a guardian, and it can be a valuable learning experience. A child's Hajj does not replace the obligatory Hajj after they reach adulthood if they then meet its conditions. Ask your scholar about the child's specific rites and responsibilities.", Sage)
                InfoCard("For every pilgrim",
                    "Respect others, avoid arguments, follow crowd instructions, protect health, keep the group contact details and ask before acting when unsure. The validity of a rite and the best way to complete it are more important than rushing.", Gold)
            }
            "Umrah" -> {
                Text("Umrah: step by step", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Follow your route and scholar's guidance, especially for the miqat and Ihram details.", color = Muted, fontSize = 12.sp)
                val steps = listOf(
                    "🧼" to ("Prepare before Miqat" to "Attend to personal grooming, perform Ghusl if appropriate and prepare your clothing before reaching the miqat. For air travel, follow the airline and group instructions so you are ready in time."),
                    "🕊️" to ("Enter Ihram with intention" to "Make the intention in your heart for Umrah at the correct miqat. Ihram is a sacred state, not merely the clothing. Men commonly wear two unstitched cloths; women wear modest permissible clothing."),
                    "🤲" to ("Recite the Talbiyah" to "Begin the Talbiyah after entering Ihram and repeat it frequently. Men generally recite audibly without disturbing others; women recite quietly. Learn when to stop according to your rite and school."),
                    "🕋" to ("Perform Tawaf" to "Complete seven circuits around the Ka'bah, keeping it to your left and beginning at the Black Stone line. If safe, gesture towards it; never push or harm others. There is no required fixed dua for every circuit."),
                    "🙏" to ("Pray and drink Zamzam" to "Pray two rak'ahs after Tawaf where safe and permitted; do not obstruct people. Drink Zamzam if available and make sincere dua."),
                    "🚶" to ("Perform Sa'i" to "Walk seven lengths between Safa and Marwah, beginning at Safa and ending at Marwah. Safa to Marwah is one length. Men may briskly walk in the marked area when safe; women walk normally."),
                    "✂️" to ("Cut or shave the hair" to "After Sa'i, men shave or shorten the hair evenly; women trim a small amount from the ends according to their school's guidance. This completes Umrah and releases you from its Ihram restrictions.")
                )
                steps.forEachIndexed { index, step ->
                    Card(Modifier.fillMaxWidth().clickable { expandedTopic = if (expandedTopic == index) -1 else index },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = if (index % 2 == 0) Sage else Mint)) {
                        Row(Modifier.padding(15.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(step.first, fontSize = 27.sp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("STEP ${index + 1}", color = Forest, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text(step.second.first, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                if (expandedTopic == index) Text(step.second.second, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                                else Text("Tap to read details", color = Muted, fontSize = 11.sp)
                            }
                            Text(if (expandedTopic == index) "−" else "+", color = Forest, fontSize = 20.sp)
                        }
                    }
                }
                InfoCard("Common Umrah mistakes",
                    "Crossing the miqat without Ihram when intending Umrah; pushing to touch the Black Stone; losing count during Tawaf or Sa'i; assuming a special dua is compulsory for each round; cutting hair before Sa'i; and following an online instruction that conflicts with your scholar's guidance.", Gold)
            }
            "Hajj" -> {
                Text("Hajj: the days and the rites", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("A general learning timeline. Your Hajj type, school and authorised group schedule determine the exact order and concessions.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                val days = listOf(
                    "8 Dhul Hijjah" to ("⛺ Mina" to "Those performing Tamattu enter Ihram for Hajj at the prescribed time. Proceed to Mina with the group, perform the prayers as instructed, remember Allah and rest."),
                    "9 Dhul Hijjah" to ("🤲 Arafat" to "Standing at Arafat during its valid time is the central pillar of Hajj. Spend the time in dua and remembrance. Stay within the boundary and do not leave before the authorised movement."),
                    "Night of 9th" to ("🌌 Muzdalifah" to "Move with the group after sunset. Pray Maghrib and Isha as instructed, rest and collect pebbles if following that practice. Never risk injury or separate from the group."),
                    "10 Dhul Hijjah" to ("🕋 Eid / Yawm an-Nahr" to "Rites include stoning Jamrat al-Aqabah, sacrifice where required, shaving or shortening hair, and Tawaf al-Ifadah with Sa'i where applicable. The sequence and concessions vary: follow your scholar."),
                    "11–12 Dhul Hijjah" to ("🪨 Mina & Jamarat" to "Remain in Mina for the required days and stone the three Jamarat at authorised times and routes. Keep distance, follow crowd control and never push. Some pilgrims remain for the 13th."),
                    "Before leaving Makkah" to ("🕋 Farewell Tawaf" to "Perform Tawaf al-Wada when required before departure. Recognised exemptions apply in certain circumstances and rulings differ; confirm your case with your scholar.")
                )
                days.forEachIndexed { index, day ->
                    Card(Modifier.fillMaxWidth().clickable { expandedTopic = if (expandedTopic == index) -1 else index },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = if (index % 2 == 0) Mint else Sage)) {
                        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(day.first.uppercase(), color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(day.second.first.substringBefore(" "), fontSize = 25.sp)
                                Text(day.second.first.substringAfter(" "), color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                            if (expandedTopic == index) Text(day.second.second, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                            else Text("Tap for guidance", color = Muted, fontSize = 11.sp)
                        }
                    }
                }
                InfoCard("Three types of Hajj",
                    "Tamattu: Umrah during the Hajj months, exit Ihram, then enter Ihram again for Hajj; sacrifice is generally due. Qiran: combine Umrah and Hajj in one Ihram; sacrifice is generally due. Ifrad: enter Ihram for Hajj alone; no Hady is required solely because of Ifrad. Confirm details and exceptions with your scholar.", Gold)
                InfoCard("The most important reminder",
                    "Standing at Arafat is a pillar of Hajj. If you are ill, delayed, separated or unsure about a rite, contact your group scholar and official support immediately. Do not decide on compensation or repeat rites based on guesswork.", Sage)
            }
            "Duas" -> {
                InfoCard("Talbiyah", "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ، إِنَّ الْحَمْدَ وَالنِّعْمَةَ لَكَ وَالْمُلْكَ، لَا شَرِيكَ لَكَ\n\nLabbayka Allahumma labbayk. Labbayka la shareeka laka labbayk. Innal-hamda wan-ni'mata laka wal-mulk, la shareeka lak.\n\nHere I am, O Allah, here I am. You have no partner; here I am. All praise, blessings and dominion belong to You.", Sage)
                InfoCard("Entering the Masjid", "بِسْمِ اللَّهِ، وَالصَّلَاةُ وَالسَّلَامُ عَلَى رَسُولِ اللَّهِ، اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ\n\nBismillah, wassalatu wassalamu 'ala Rasulillah. Allahummaftah li abwaba rahmatik.\n\nIn the name of Allah; O Allah, open for me the gates of Your mercy.", Mint)
                InfoCard("Between the Rukn al-Yamani and the Black Stone", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ\n\nRabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar.\n\nOur Lord, grant us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.", Sage)
                InfoCard("Arafah remembrance", "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ\n\nLa ilaha illallahu wahdahu la shareeka lah, lahul-mulku wa lahul-hamd, wa huwa 'ala kulli shay'in qadeer.\n\nThere is no deity worthy of worship except Allah alone. His is the dominion and all praise, and He has power over all things.", Mint)
                InfoCard("Make personal dua", "Ask Allah for forgiveness, acceptance, steadfastness, your family, the Ummah and goodness in this life and the Hereafter. You may make dua in your own language. Transliteration is only an aid; listen to a qualified reciter for pronunciation.", Gold)
            }
            "After" -> {
                Text("After Hajj or Umrah", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("The journey should continue in your everyday character and worship.", color = Muted, fontSize = 13.sp)
                listOf(
                    "🌱" to ("Protect your prayers" to "Keep the five daily prayers central. Build a realistic routine of salah, Quran and remembrance rather than expecting change to happen all at once."),
                    "🤍" to ("Continue sincere repentance" to "Leave sins you have repented from, seek forgiveness when you slip and renew your intention. Do not despair or assume you must become perfect overnight."),
                    "🌿" to ("Show better character" to "Be patient, truthful, gentle with family, fair in dealings and considerate towards neighbours and strangers. Avoid arguments, pride and looking down on others."),
                    "🤝" to ("Repair relationships and rights" to "Return trusts, settle debts where possible, apologise for harm and fulfil people's rights. Worship does not remove the responsibility to treat people justly."),
                    "📖" to ("Keep a small daily connection" to "Choose a manageable Quran reading target, morning/evening adhkar and regular dua. Consistency matters more than an unsustainable burst."),
                    "🕊️" to ("Do not claim guaranteed acceptance" to "Hope that Allah accepts your worship, ask Him to do so and look for its fruits in your conduct. Avoid judging another person's pilgrimage or claiming certainty about acceptance."),
                    "🧭" to ("Share lessons with humility" to "Help family prepare if they ask, share reliable learning and correct mistakes kindly. Do not turn your journey into a status symbol or pressure others to travel.")
                ).forEachIndexed { index, item ->
                    Card(Modifier.fillMaxWidth().clickable { expandedTopic = if (expandedTopic == index) -1 else index },
                        shape = RoundedCornerShape(17.dp), colors = CardDefaults.cardColors(containerColor = if (index % 2 == 0) Sage else Mint)) {
                        Row(Modifier.padding(15.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(item.first, fontSize = 26.sp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(item.second.first, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (expandedTopic == index) Text(item.second.second, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                                else Text("Tap to explore", color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                }
                InfoCard("A beautiful dua to make",
                    "رَبَّنَا تَقَبَّلْ مِنَّا إِنَّكَ أَنْتَ السَّمِيعُ الْعَلِيمُ\n\nRabbana taqabbal minna innaka Antas-Sami'ul-'Alim.\n\nOur Lord, accept this from us. Indeed, You are the All-Hearing, the All-Knowing.", Gold)
            }
            "Checklist" -> {
                val completed = completedChecklist.size
                Text("Prepare before you depart", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Tick each item as you complete it. Your progress stays on this screen while it remains open.", color = Muted, fontSize = 12.sp)
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Forest)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("$completed / ${checklist.size} completed", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.22f))) {
                            Box(Modifier.fillMaxWidth(completed.toFloat() / checklist.size).height(8.dp)
                                .clip(RoundedCornerShape(8.dp)).background(Color(0xFFCDE9D9)))
                        }
                        Text(if (completed == checklist.size) "You have reviewed every item. May Allah make your journey easy." else "A little preparation makes the journey calmer.",
                            color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                    }
                }
                checklist.forEachIndexed { index, item ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = if (index in completedChecklist) Sage else Mint)) {
                        Row(Modifier.fillMaxWidth().clickable {
                            completedChecklist = if (index in completedChecklist) completedChecklist - index else completedChecklist + index
                        }.padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Checkbox(
                                checked = index in completedChecklist,
                                onCheckedChange = { checked -> completedChecklist = if (checked) completedChecklist + index else completedChecklist - index }
                            )
                            Text(item, Modifier.weight(1f), color = Ink, fontSize = 12.sp, lineHeight = 17.sp)
                        }
                    }
                }
                OutlinedButton(onClick = { completedChecklist = emptySet() }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(13.dp)) { Text("Reset checklist", color = Forest) }
                InfoCard("Before booking",
                    "Check current visa, permit, health, transport and accommodation requirements through official Saudi channels and your authorised operator. These rules can change; this guide does not replace official travel instructions.", Gold)
            }
        }
    }
}

@Composable
private fun SettingsContent(
    language: QalboraLanguage,
    signedInEmail: String?,
    prayer: LivePrayerTimes?,
    onLanguagePage: () -> Unit,
    onFeature: (String) -> Unit,
    onSignIn: () -> Unit,
    onSignUp: () -> Unit,
    onSignOut: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("APP SETTINGS", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        SettingsNavigationCard("Notification", "Prayer reminders and alarm preferences") { onFeature("Notifications") }
        SettingsNavigationCard("Time Format", "Choose 12-hour or 24-hour clock") { onFeature("Time Format") }
        SettingsNavigationCard("App Language", language.label) { onLanguagePage() }
        Text("ACCOUNT", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        if (signedInEmail == null) {
            FeatureCard("↗", "Sign in", "Sign in to sync your Qalbora account", Mint, onClick = onSignIn)
            FeatureCard("＋", "Create account", "Create an account to keep your progress", Sage, onClick = onSignUp)
        } else {
            InfoCard("Signed in", signedInEmail, Sage)
            FeatureCard("↪", "Sign out", "Sign out from this device", Mint, onClick = onSignOut)
        }
    }
}

@Composable
private fun SettingsNavigationCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
            Text("›", color = Forest, fontSize = 26.sp)
        }
    }
}

@Composable
private fun NotificationSettingsPage(prayer: LivePrayerTimes?, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("‹", Modifier.clickable(onClick = onBack), color = Forest, fontSize = 30.sp)
            Text("Notification", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Text("PRAYER REMINDERS", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        val prayerTimes = prayer?.let { listOf("Fajr" to it.fajr, "Dhuhr" to it.dhuhr, "Asr" to it.asr, "Maghrib" to it.maghrib, "Isha" to it.isha) } ?: emptyList()
        if (prayerTimes.isEmpty()) {
            InfoCard("Prayer times unavailable", "Load prayer times for your location to configure daily reminders.", Sage)
        } else {
            val currentPrayer = prayer
            if (currentPrayer != null) {
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp)) {
                        PrayerNotificationSettings(prayerTimes = prayerTimes, dateLabel = currentPrayer.dateLabel, cityLabel = currentPrayer.cityLabel, timeZoneId = currentPrayer.timeZoneId)
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeFormatSettingsPage(onBack: () -> Unit) {
    val preferences = remember { Settings() }
    var use24Hour by remember { mutableStateOf(preferences.getBoolean("time_format_24_hour", true)) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("‹", Modifier.clickable(onClick = onBack), color = Forest, fontSize = 30.sp)
            Text("Time Format", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Text("TIME DISPLAY", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Sage)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("24-hour time", color = Ink, fontWeight = FontWeight.SemiBold)
                    Text(if (use24Hour) "Example: 19:28" else "Example: 7:28 PM", color = Muted, fontSize = 12.sp)
                }
                Switch(checked = use24Hour, onCheckedChange = {
                    use24Hour = it
                    preferences.putBoolean("time_format_24_hour", it)
                })
            }
        }
    }
}

@Composable
private fun MoreContent(language: QalboraLanguage, compassAvailable: Boolean, onFeature: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Explore Qalbora", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Your everyday tools for worship and remembrance.", color = Muted, fontSize = 13.sp)
        }
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Forest)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR FAITH, EVERY DAY", color = Color(0xFFCDE9D9), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("A little closer, every day.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Prayer • Quran • Remembrance • Giving", color = Color.White.copy(alpha = 0.82f), fontSize = 12.sp)
            }
        }
        Text("WORSHIP & REMEMBRANCE", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        FeatureCard("📿", appText(language, "Tasbih"), "Keep count of your dhikr", Color(0xFFF8F2F8)) { onFeature("Tasbih") }
        FeatureCard("🤲", appText(language, "Duas & Azkar"), "Daily supplications and remembrance", Sage) { onFeature("Duas & Azkar") }
        FeatureCard("📖", appText(language, "Al Quran"), "Read and listen to the Quran", Color(0xFFF8F2F8)) { onFeature("Al Quran") }
        FeatureCard("🧎", appText(language, "How to Pray"), "Salah, Wudu and Janazah guides", Sage) { onFeature("How to Pray") }
        Text("PLACES & ISLAMIC CALENDAR", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        FeatureCard("🕌", appText(language, "Nearby Masjids"), "Find nearby places of worship", Color(0xFFF8F2F8)) { onFeature("Nearby Masjids") }
        FeatureCard("🌙", appText(language, "Ramadan"), "Sehri and Iftar calendar", Sage) { onFeature("Ramadan") }

        Text("GIVING", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        FeatureCard("💚", appText(language, "Zakat & Giving"), "Zakat estimate, Fitra and charity", Sage) { onFeature("Zakat & Giving") }
        InfoCard("Settings & privacy", "Language preference is saved. Account sign-in, cloud sync, prayer reminders and full privacy controls remain part of the production integration.", Color(0xFFFFF3D9))
    }
}

@Composable
private fun DuaDetailCard(title: String, arabic: String, transliteration: String, meaning: String, reference: String, sourceUrl: String) {
    val uriHandler = LocalUriHandler.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F3EC))
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(title, color = Forest, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(arabic, modifier = Modifier.fillMaxWidth(), color = Ink, fontSize = 25.sp)
            Text(transliteration, color = Forest, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(meaning, color = Muted, fontSize = 13.sp)
            Text("SOURCE  •  $reference", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { uriHandler.openUri(sourceUrl) }) { Text("Read original narration") }
        }
    }
}

@Composable
private fun LocationFields(latitude: String, onLatitude: (String) -> Unit, longitude: String, onLongitude: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(latitude, onLatitude, label = { Text("Latitude") }, modifier = Modifier.weight(1f), singleLine = true)
        OutlinedTextField(longitude, onLongitude, label = { Text("Longitude") }, modifier = Modifier.weight(1f), singleLine = true)
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = Forest),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
        Text(label, fontSize = 11.sp)
    } else OutlinedButton(onClick = onClick,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
        Text(label, fontSize = 11.sp)
    }
}

@Composable
private fun PrimaryAction(label: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Forest)) { Text(label) }
}

@Composable
private fun PrayerTimeRow(name: String, time: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White.copy(alpha = 0.82f),
        shape = RoundedCornerShape(13.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(name, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(time, color = Forest, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String, color: Color) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(body, color = Muted, fontSize = 12.sp)
        }
    }
}



internal fun displayPrayerTime(raw: String): String {
    val use24Hour = Settings().getBoolean("time_format_24_hour", true)
    val value = raw.trim()
    val parts = value.substringBefore(' ').split(":")
    if (parts.size < 2) return value
    val hour = parts[0].toIntOrNull() ?: return value
    val minute = parts[1].toIntOrNull() ?: return value
    if (hour !in 0..23 || minute !in 0..59) return value
    if (use24Hour) return "%02d:%02d".format(hour, minute)
    val suffix = if (hour < 12) "AM" else "PM"
    val hour12 = if (hour % 12 == 0) 12 else hour % 12
    return "$hour12:%02d $suffix".format(minute)
}
