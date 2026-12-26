package com.miqueias.bis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.components.SegmentedControl
import com.miqueias.bis.ui.components.SegmentedOption
import com.miqueias.bis.ui.components.WeekBarChartCard
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

private enum class ProgressTab { RESUMO, HISTORICO, RECORDES }

@Composable
fun ProgressScreen(vm: MainViewModel) {
    val measures by vm.measures.collectAsState()
    val count by vm.workoutCount.collectAsState()
    val workouts by vm.workouts.collectAsState()
    val allSets by vm.allSets.collectAsState()
    val snapshot by vm.healthSnapshot.collectAsState()
    val runs by vm.runs.collectAsState()
    val currentWeek = vm.currentWeek()
    var tab by remember { mutableStateOf(ProgressTab.RESUMO) }
    var weight by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }

    // Semana atual (segunda a domingo) para as métricas "nesta semana".
    val monday = LocalDate.now().minusDays((LocalDate.now().dayOfWeek.value - 1).toLong())
    val startOfWeekMs = monday.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val thisWeekWorkouts = workouts.filter { it.startedAtEpochMs >= startOfWeekMs }
    val thisWeekIds = thisWeekWorkouts.map { it.id }.toSet()
    val thisWeekVolume = allSets
        .filter { it.done && it.workoutLogId in thisWeekIds && it.weightKg != null && it.repsDone != null }
        .sumOf { it.weightKg!! * it.repsDone!! }

    val weekOfWorkout = workouts.associate { it.id to it.week }
    val weeklyCounts = (1..12).map { w -> workouts.count { it.week == w }.toFloat() }
    val weeklyVolumes = (1..12).map { w ->
        allSets.filter { it.done && weekOfWorkout[it.workoutLogId] == w && it.weightKg != null && it.repsDone != null }
            .sumOf { it.weightKg!! * it.repsDone!! }.toFloat()
    }
    val setsByWorkout = allSets.groupBy { it.workoutLogId }
    val records = allSets
        .filter { it.done && it.weightKg != null }
        .groupBy { it.exerciseId }
        .map { (id, sets) ->
            val best = sets.maxByOrNull { it.weightKg!! }!!
            Triple(id, best.exerciseName, best)
        }
        .sortedByDescending { it.third.weightKg }

    val maxWeight = (measures.mapNotNull { it.weightKg }.maxOrNull() ?: 1.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item {
            Text("Progresso", style = MaterialTheme.typography.headlineLarge)
        }
        item {
            SegmentedControl(
                options = listOf(
                    SegmentedOption("Resumo"),
                    SegmentedOption("Histórico"),
                    SegmentedOption("Recordes")
                ),
                selectedIndex = tab.ordinal,
                onSelect = { tab = ProgressTab.entries[it] }
            )
        }
        if (tab == ProgressTab.RESUMO) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard(
                            icon = Icons.Filled.FitnessCenter,
                            iconTint = MaterialTheme.colorScheme.primary,
                            value = "${count + runs.size}",
                            label = "sessões no ciclo" + (vm.adherencePercent(count + runs.size)
                                ?.let { " · $it%" } ?: ""),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            icon = Icons.Filled.LocalFireDepartment,
                            iconTint = Color(0xFF2E7D32),
                            value = "${runs.size}",
                            label = "corridas · %.1f km".format(
                                java.util.Locale("pt", "BR"),
                                runs.sumOf { it.distanceKm ?: 0.0 }
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            icon = Icons.Filled.LocalFireDepartment,
                            iconTint = Color(0xFF8C6D2F),
                            value = "%.0f".format(thisWeekVolume),
                            label = "kg na semana",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    WeekBarChartCard(
                        title = "Treinos por semana do plano",
                        values = weeklyCounts,
                        currentWeek = currentWeek,
                        barColor = Color(0xFFE8B4AE),
                        highlightColor = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    WeekBarChartCard(
                        title = "Volume por semana (kg)",
                        values = weeklyVolumes,
                        currentWeek = currentWeek,
                        barColor = Color(0xFFE3CFA3),
                        highlightColor = Color(0xFFB98A2F)
                    )
                }
                item {
                    BisCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Registrar peso e cintura · meta 79–81 kg", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = weight, onValueChange = { weight = it },
                                    label = { Text("Peso (kg)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f), singleLine = true
                                )
                                OutlinedTextField(
                                    value = waist, onValueChange = { waist = it },
                                    label = { Text("Cintura (cm)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f), singleLine = true
                                )
                            }
                            Button(onClick = {
                                vm.addMeasure(
                                    weight.replace(",", ".").toDoubleOrNull(),
                                    waist.replace(",", ".").toDoubleOrNull()
                                )
                                weight = ""; waist = ""; saved = true
                            }) { Text("Salvar medida") }
                            if (saved) Text("Medida salva.")
                            Text(
                                "Meça sempre no mesmo horário e nas mesmas condições (ex.: de manhã, em jejum). " +
                                    "O peso registrado também é gravado no Health Connect.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                item {
                    BisCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Peso ao longo do tempo", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            if (measures.filter { it.weightKg != null }.isEmpty()) {
                                Text(
                                    "Sem medidas registradas ainda. Registre a primeira acima.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                measures.filter { it.weightKg != null }.forEach { m ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            SimpleDateFormat("dd/MM", Locale("pt", "BR")).format(Date(m.dateEpochMs)),
                                            modifier = Modifier.width(56.dp),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Box(
                                            modifier = Modifier
                                                .height(16.dp)
                                                .width((120 * (m.weightKg!! / maxWeight)).dp)
                                                .background(
                                                    MaterialTheme.colorScheme.primary,
                                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                                                )
                                        )
                                        Text(
                                            "  ${m.weightKg} kg" + (m.waistCm?.let { "  •  $it cm" } ?: ""),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            }
                        }
                    }
                }
                item {
                    BisCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Dados do relógio (Health Connect)", style = MaterialTheme.typography.titleMedium)
                            if (snapshot == null) {
                                Text(
                                    "Sem dados sincronizados. Ligue em Plano → Ajustes e sincronização.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text("Passos hoje: " + (snapshot?.stepsToday?.toString() ?: "sem dados sincronizados"))
                                Text("Sono da última noite: " + (snapshot?.sleepLastNightMinutes?.let { "$it min" } ?: "sem dados sincronizados"))
                                Text("Peso mais recente no Health Connect: " + (snapshot?.latestWeightKg?.let { "$it kg" } ?: "sem dados sincronizados"))
                                Text("FC média hoje: " + (snapshot?.avgHeartRateBpm?.let { "$it bpm" } ?: "sem dados sincronizados"))
                                Text("Sessões de exercício (7 dias): " + (snapshot?.exerciseSessionsLast7Days?.toString() ?: "sem dados sincronizados"))
                                snapshot?.latestExerciseTitle?.let {
                                    Text("Última sessão no Health Connect: $it")
                                }
                                Text(
                                    "Estes números são informativos e não diagnosticam nada. Se um valor parecer estranho, confira se o relógio estava no pulso e se a sincronização está ativa.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(onClick = { vm.refreshHealth() }) { Text("Atualizar dados do relógio") }
                        }
                    }
                }
                items(measures.reversed()) { m ->
                    Text(
                        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(Date(m.dateEpochMs)) +
                            " — peso: ${m.weightKg ?: "—"} kg, cintura: ${m.waistCm ?: "—"} cm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (tab == ProgressTab.HISTORICO) {
                if (workouts.isEmpty() && runs.isEmpty()) {
                    item {
                        Text(
                            "Nenhuma sessão concluída ainda. Quando terminar a primeira, ela aparece aqui.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(runs, key = { "run-${it.id}" }) { run ->
                    BisCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                SimpleDateFormat("EEEE, dd/MM/yyyy", Locale("pt", "BR"))
                                    .format(Date(run.dateEpochMs))
                                    .replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(run.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Semana ${run.week}" +
                                    (run.durationMin?.let { "  •  $it min" } ?: "") +
                                    (run.distanceKm?.let {
                                        "  •  %.2f km".format(Locale("pt", "BR"), it)
                                    } ?: ""),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (run.note.isNotBlank()) {
                                Text(run.note, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                items(workouts, key = { it.id }) { log ->
                    val doneSets = setsByWorkout[log.id].orEmpty().count { it.done }
                    BisCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                SimpleDateFormat("EEEE, dd/MM/yyyy", Locale("pt", "BR"))
                                    .format(Date(log.finishedAtEpochMs))
                                    .replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(log.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Semana ${log.week}  •  $doneSets séries concluídas" +
                                    (log.avgRpe?.let { "  •  PSE médio %.1f".format(it) } ?: ""),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (log.sessionNote.isNotBlank()) {
                                Text(
                                    log.sessionNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                if (records.isEmpty()) {
                    item {
                        Text(
                            "Sem recordes ainda. Registre as cargas nos treinos e sua melhor carga de cada exercício aparece aqui.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(records, key = { it.first }) { (_, name, best) ->
                    BisCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Scale,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Melhor carga registrada",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${best.weightKg} kg" + (best.repsDone?.let { " × $it" } ?: ""),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    BisCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
