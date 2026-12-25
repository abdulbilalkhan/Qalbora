package com.meriibadat.ui

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
actual fun CurrentLocationButton(onLocation: (Double, Double) -> Unit) {
    OutlinedButton(onClick = { }) { Text("Location access is not available in this build") }
}
