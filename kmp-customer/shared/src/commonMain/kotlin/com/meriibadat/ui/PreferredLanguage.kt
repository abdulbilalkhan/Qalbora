package com.meriibadat.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState

@Composable
expect fun rememberPreferredLanguage(): MutableState<String>
