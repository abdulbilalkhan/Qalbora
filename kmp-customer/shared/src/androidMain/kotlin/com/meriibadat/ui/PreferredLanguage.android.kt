package com.meriibadat.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberPreferredLanguage() = run {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("qalbora_preferences", Context.MODE_PRIVATE) }
    val state = remember(preferences) { mutableStateOf(preferences.getString("app_language", "en") ?: "en") }
    LaunchedEffect(state.value) { preferences.edit().putString("app_language", state.value).apply() }
    state
}
