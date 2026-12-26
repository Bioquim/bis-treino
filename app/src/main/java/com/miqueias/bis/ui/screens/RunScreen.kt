package com.miqueias.bis.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Place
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
import com.miqueias.bis.ui.components.IconBadge
import com.miqueias.bis.ui.components.InfoChip
import com.miqueias.bis.ui.components.InsetDivider
import com.miqueias.bis.ui.components.ScreenHeader
import com.miqueias.bis.ui.components.SectionTitle
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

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
        item { Spacer(modifier = Modifier.height(4.dp)) }
        item { ScreenHeader("Corrida", "Terça pós-treino · domingo longa") }

        // Próxima corrida em destaque, número grande.
        if (next?.run != null) {
            item {
                BisCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Filled.DirectionsRun, accent = true)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    if (next.date == today) "Hoje" else "Próxima",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    next.date.format(
                                        DateTimeFormatter.ofPattern(
                                            "EEEE, d 'de' MMM", Locale("pt", "BR")
                                        )
                                    ).replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "${next.run.minutes}",
                                style = MaterialTheme.typography.displayLarge
                            )
                            Text(
                                " min",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                next.run.title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Text(next.run.structure, style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            InfoChip(
                                icon = Icons.Filled.Place,
                                label = next.run.location.substringBefore(" ·")
                            )
                            InfoChip(label = next.run.distanceLabel)
                        }
                    }
                }
            }
        }

        // As duas corridas da semana, sem repetir texto.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Semana $week",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        if (totalKm > 0) {
                            InfoChip(
                                label = "Total %.1f km".format(Locale("pt", "BR"), totalKm)
                            )
                        }
                    }
                    weekRuns.forEach { run ->
                        InsetDivider(start = 16)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${run.weekdayLabel} · ${run.title}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    run.location.substringBefore(" ·"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${run.minutes} min",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }
            }
        }

        // Registro simples.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Registrar", style = MaterialTheme.typography.titleMedium)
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
                            label = { Text("Minutos") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = distance,
                            onValueChange = { distance = it },
                            label = { Text("Km") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Nota (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) { Text("Salvar") }
                    if (saved && syncMessage.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(syncMessage, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item { SectionTitle("Histórico") }
        if (runs.isEmpty()) {
            item {
                Text(
                    "Nenhuma corrida ainda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            item {
                BisCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        runs.forEachIndexed { index, run ->
                            if (index > 0) InsetDivider(start = 16)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(run.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        SimpleDateFormat("dd/MM", Locale("pt", "BR"))
                                            .format(Date(run.dateEpochMs)) +
                                            (run.durationMin?.let { " · $it min" } ?: "") +
                                            (run.distanceKm?.let {
                                                " · %.1f km".format(Locale("pt", "BR"), it)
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
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
