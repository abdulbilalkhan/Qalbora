package com.meriibadat.ui

import androidx.compose.runtime.Composable

@Composable
expect fun CurrentLocationButton(onLocation: (Double, Double) -> Unit)
