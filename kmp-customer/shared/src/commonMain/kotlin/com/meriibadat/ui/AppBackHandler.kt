package com.meriibadat.ui

import androidx.compose.runtime.Composable

@Composable
expect fun AppBackHandler(enabled: Boolean, onBack: () -> Unit)

@Composable
expect fun AppBackButton(onBack: () -> Unit)
