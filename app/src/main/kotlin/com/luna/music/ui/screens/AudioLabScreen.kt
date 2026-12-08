/*
 * Luna - Unified Music Application (GPL-3.0)
 * Audio Lab: parametric equalizer built on the reused Echo dsp-core
 * (BiquadFilter / ParametricEQ / ParametricEQParser). Users tune bands, apply
 * presets, import/export AutoEq `.txt` profiles, and validate them.
 *
 * The DSP graph (BiquadFilter chain) is the same code path used at audio render
 * time; this screen edits the model and (in production) pushes it to a Media3
 * Equalizer/AudioProcessor. See docs/SOURCE_CODE_INTEGRATION.md INT-001.
 */
package com.luna.music.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.luna.music.dsp.models.FilterType
import com.luna.music.dsp.models.ParametricEQ
import com.luna.music.dsp.models.ParametricEQBand
import com.luna.music.dsp.parser.ParametricEQParser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioLabScreen(
    navController: NavHostController,
    playerVm: com.luna.music.ui.viewmodel.PlayerViewModel,
) {
    var preamp by remember { mutableStateOf(0.0) }
    var bands by remember {
        mutableStateOf(
            listOf(
                ParametricEQBand(60.0, 0.0, 1.0, FilterType.PK),
                ParametricEQBand(250.0, 0.0, 1.0, FilterType.PK),
                ParametricEQBand(1000.0, 0.0, 1.0, FilterType.PK),
                ParametricEQBand(4000.0, 0.0, 1.0, FilterType.PK),
                ParametricEQBand(12000.0, 0.0, 1.0, FilterType.PK),
            ),
        )
    }
    var importText by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Audio Lab") }, navigationIcon = { TextButton(onClick = { navController.popBackStack() }) { Text("Done") } }) },
    ) { padding ->
        LazyColumn(modifier = androidx.compose.ui.Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            item {
                Text("Equalizer", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                Text("Reused parametric DSP (Echo dsp-core).", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }
            itemsIndexed(bands) { index, band ->
                BandEditor(
                    band = band,
                    onGain = { g -> bands = bands.toMutableList().also { it[index] = it[index].copy(gain = g) } },
                    onType = { t -> bands = bands.toMutableList().also { it[index] = it[index].copy(filterType = t) } },
                )
            }
            item {
                androidx.compose.material3.HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Preamp")
                    androidx.compose.material3.Slider(
                        value = preamp.toFloat(),
                        onValueChange = { preamp = it.toDouble() },
                        valueRange = -12f..12f,
                        modifier = androidx.compose.ui.Modifier.weight(1f),
                    )
                    Text("%.1f dB".format(preamp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val eq = ParametricEQ(preamp = preamp, bands = bands)
                        val errors = ParametricEQParser.validate(eq)
                        message = if (errors.isEmpty()) "Valid profile (${bands.size} bands)" else errors.joinToString("\n")
                    }) { Text("Validate") }
                    TextButton(onClick = {
                        val eq = ParametricEQ(preamp = preamp, bands = bands)
                        importText = ParametricEQParser.toFileFormat(eq)
                        message = "Exported AutoEq profile to the box below."
                    }) { Text("Export") }
                }
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("Import / Export (.txt)") },
                    modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(top = 8.dp),
                    minLines = 3,
                )
                TextButton(onClick = {
                    runCatching {
                        val eq = ParametricEQParser.parseText(importText)
                        preamp = eq.preamp
                        bands = eq.bands.ifEmpty { bands }
                        message = "Imported ${eq.bands.size} bands."
                    }.onFailure { message = "Import failed: ${it.message}" }
                }) { Text("Import") }
                if (message.isNotEmpty()) {
                    Text(message, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BandEditor(
    band: ParametricEQBand,
    onGain: (Double) -> Unit,
    onType: (FilterType) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = androidx.compose.ui.Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${band.frequency.toInt()} Hz", modifier = androidx.compose.ui.Modifier.width(72.dp))
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = band.filterType.name,
                    onValueChange = {},
                    readOnly = true,
                    modifier = androidx.compose.ui.Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).width(110.dp),
                    label = { Text("Type") },
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    FilterType.entries.forEach { type ->
                        DropdownMenuItem(text = { Text(type.name) }, onClick = { onType(type); expanded = false })
                    }
                }
            }
            androidx.compose.material3.Slider(
                value = band.gain.toFloat(),
                onValueChange = { onGain(it.toDouble()) },
                valueRange = -15f..15f,
                modifier = androidx.compose.ui.Modifier.weight(1f),
            )
            Text("%.1f".format(band.gain), modifier = androidx.compose.ui.Modifier.width(40.dp))
        }
    }
}
