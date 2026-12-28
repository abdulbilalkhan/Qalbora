package com.meriibadat.ui

import androidx.compose.runtime.Composable

@Composable
expect fun CurrentLocationButton(
    refreshKey: Int = 0,
    onLocation: (Double, Double) -> Unit
)
