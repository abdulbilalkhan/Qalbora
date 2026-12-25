package com.meriibadat.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import java.util.prefs.Preferences

@Composable
actual fun rememberPreferredLanguage() = run {
    val preferences = remember { Preferences.userNodeForPackage(PreferredLanguageMarker::class.java) }
    val state = remember { mutableStateOf(preferences.get("app_language", "en")) }
    LaunchedEffect(state.value) { preferences.put("app_language", state.value) }
    state
}
private object PreferredLanguageMarker
