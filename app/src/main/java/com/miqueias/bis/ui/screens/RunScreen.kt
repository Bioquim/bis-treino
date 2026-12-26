package com.miqueias.bis.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.miqueias.bis.data.AnilhaCycle
import com.miqueias.bis.data.PlanData
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

/**
 * Tela Corrida: meta do dia, progressão até os 5 km, registro manual e
 * histórico. Corrida registrada no relógio aparece via Health Connect.
 */
@Composable
fun RunScreen(vm: MainViewModel) {
    val runs by vm.runs.collectAsState()
    val syncMessage by vm.lastSyncMessage.collectAsState()
    val today = LocalDate.now()
    val week = AnilhaCycle.weekOf(today)
    val next = AnilhaCycle.nextRun(today)
    val weekRuns = PlanData.runSessions(week)
    val totalKm = runs.sumOf { it.distanceKm ?: 0.0 }

    var kind by remember { mutableStateOf("beira-rio") }
    var duration by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item {
            Text("Corrida", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Terça curta na esteira · domingo longa na beira-rio · 5 km contínuos na semana 8",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (next?.run != null) {
            item {
                BisCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.DirectionsRun,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (next.date == today) "Corrida de hoje" else "Próxima corrida",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            "${next.run.title} · ${next.run.minutes} min · ${next.run.location}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(next.run.structure, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${next.run.distanceLabel}. ${next.run.note}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            next.date.format(
                                DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale("pt", "BR"))
                            ).replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Semana $week de 12 · ${AnilhaCycle.blockOf(today).label}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    weekRuns.forEach { run ->
                        Text(
                            "${run.weekdayLabel} · ${run.title}: ${run.minutes} min — ${run.structure}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Text(
                        "Volume semanal sobe no máximo ~10%. Ritmo de conversa: " +
                            "se não dá para falar uma frase curta, está rápido demais.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (totalKm > 0) {
                        Text(
                            "Total registrado no ciclo: %.1f km".format(Locale("pt", "BR"), totalKm),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Registrar corrida", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = kind == "beira-rio",
                            onClick = { kind = "beira-rio" },
                            label = { Text("Beira-rio") }
                        )
                        FilterChip(
                            selected = kind == "esteira",
                            onClick = { kind = "esteira" },
                            label = { Text("Esteira") }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = duration,
                            onValueChange = { duration = it },
                            label = { Text("Duração (min)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = distance,
                            onValueChange = { distance = it },
                            label = { Text("Distância (km)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Anotação (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            vm.addRun(
                                kind = kind,
                                title = if (kind == "esteira") "Corrida na esteira"
                                else "Corrida na beira-rio",
                                durationMin = duration.toIntOrNull(),
                                distanceKm = distance.replace(",", ".").toDoubleOrNull(),
                                note = note
                            ) { saved = true }
                            duration = ""; distance = ""; note = ""
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Salvar corrida") }
                    if (saved && syncMessage.isNotBlank()) {
                        Text(syncMessage, style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "Corrida registrada no relógio entra pelo Health Connect; " +
                            "aqui você registra a que fez sem relógio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Text("Histórico de corridas", style = MaterialTheme.typography.titleMedium)
        }
        if (runs.isEmpty()) {
            item {
                Text(
                    "Nenhuma corrida registrada ainda. A primeira é a inaugural, " +
                        "domingo 27/12 na beira-rio: 20 min alternando corrida e caminhada.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(runs, key = { it.id }) { run ->
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(run.title, style = MaterialTheme.typography.titleSmall)
                        Text(
                            SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
                                .format(Date(run.dateEpochMs)) +
                                " · semana ${run.week}" +
                                (run.durationMin?.let { " · $it min" } ?: "") +
                                (run.distanceKm?.let {
                                    " · %.2f km".format(Locale("pt", "BR"), it)
                                } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (run.note.isNotBlank()) {
                            Text(run.note, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    IconButton(onClick = { vm.deleteRun(run.id) }) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Apagar corrida",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
