package com.meriibadat.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

@Composable
actual fun rememberPreferredLanguage() = remember { mutableStateOf("en") }
