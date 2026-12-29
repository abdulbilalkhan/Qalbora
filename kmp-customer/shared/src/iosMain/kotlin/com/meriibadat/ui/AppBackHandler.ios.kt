package com.meriibadat.ui

import androidx.compose.runtime.Composable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.font.FontWeight

@Composable
actual fun AppBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

@Composable
actual fun AppBackButton(onBack: () -> Unit) {
    Text("‹  Back", modifier = Modifier.clickable(onClick = onBack).padding(vertical = 4.dp),
        color = Color(0xFF087653), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
}
