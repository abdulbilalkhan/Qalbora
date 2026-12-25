package com.meriibadat.ui

import androidx.compose.runtime.Composable

@Composable
expect fun rememberCompassHeading(latitude: Double, longitude: Double): Double?
