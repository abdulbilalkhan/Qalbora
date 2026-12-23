package com.meriibadat.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.meriibadat.customer.domain.CustomerFeature
import com.meriibadat.customer.domain.Madhhab

@Composable
fun MeriIbadatApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.padding(PaddingValues(24.dp)),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("MeriIbadat", style = MaterialTheme.typography.headlineLarge)
                Text("Your daily companion for prayer and Quran")
                Text("Prayer schools supported: " +
                    Madhhab.entries.joinToString { it.displayName })
                Text("Explore")
                CustomerFeature.entries.forEach { feature ->
                    Text(feature.name.replace('_', ' ').lowercase()
                        .replaceFirstChar { it.uppercase() })
                }
            }
        }
    }
}
