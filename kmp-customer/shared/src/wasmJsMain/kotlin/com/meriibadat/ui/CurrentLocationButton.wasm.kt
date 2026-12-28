package com.meriibadat.ui

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
actual fun CurrentLocationButton(refreshKey: Int, onLocation: (Double, Double) -> Unit) {
    OutlinedButton(onClick = { }) { Text("Device location is unavailable on this platform") }
}
