/*
 * Luna - Unified Music Application (GPL-3.0)
 * Settings: theme, playback speed, privacy-first defaults, about/license.
 */
package com.luna.music.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.luna.music.ui.theme.LunaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavHostController) {
    var theme by remember { mutableStateOf("system") }
    var speed by remember { mutableStateOf(1.0f) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) },
    ) { padding ->
        Column(modifier = androidx.compose.ui.Modifier.fillMaxSize().padding(padding)) {
            Text("Appearance", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
            listOf("system" to "System", "light" to "Light", "dark" to "Dark").forEach { (value, label) ->
                ListItem(
                    headlineContent = { Text(label) },
                    leadingContent = { RadioButton(selected = theme == value, onClick = { theme = value }) },
                    modifier = Modifier.selectable(selected = theme == value, onClick = { theme = value }),
                )
            }

            Text("Playback", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
            ListItem(
                headlineContent = { Text("Default speed: ${"%.2f".format(speed)}x") },
                supportingContent = { androidx.compose.material3.Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.5f..2f, steps = 15) },
            )

            Text("Privacy", style = androidx.compose.material3.MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
            ListItem(headlineContent = { Text("No analytics or telemetry") }, supportingContent = { Text("Luna stores your data on-device only.") })

            ListItem(
                headlineContent = { Text("Licenses") },
                supportingContent = { Text("GPL-3.0. Reuses VIVI, Echo, and Mochy under attribution.") },
            )
            TextButton(onClick = { /* open source screen / external */ }) { Text("View NOTICE & source attribution") }

            Text("Luna is not affiliated with any music service.", style = androidx.compose.material3.MaterialTheme.typography.labelMedium, modifier = Modifier.padding(16.dp))
        }
    }
}
