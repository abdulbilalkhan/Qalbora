package com.meriibadat.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

@Composable
actual fun rememberPreferredLanguage() = run {
    val defaults = NSUserDefaults.standardUserDefaults
    val state = remember { mutableStateOf(defaults.stringForKey("qalbora_app_language") ?: "en") }
    LaunchedEffect(state.value) { defaults.setObject(state.value, forKey = "qalbora_app_language") }
    state
}
