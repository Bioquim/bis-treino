package com.miqueias.bis.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.components.IconBadge
import com.miqueias.bis.ui.components.InfoChip
import com.miqueias.bis.ui.components.InsetDivider
import com.miqueias.bis.ui.components.ScreenHeader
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
    val healthAvailable by vm.healthAvailable.collectAsState()
    val healthPermsOk by vm.healthPermissionsOk.collectAsState()
    val permissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { vm.refreshHealth() }
    val runs by vm.runs.collectAsState()
    val currentWeek = vm.currentWeek()
    var tab by remember { mutableStateOf(ProgressTab.RESUMO) }
    var weight by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }

    val monday = LocalDate.now().minusDays((LocalDate.now().dayOfWeek.value - 1).toLong())
    val startOfWeekMs = monday.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val thisWeekIds = workouts.filter { it.startedAtEpochMs >= startOfWeekMs }
        .map { it.id }.toSet()
    val thisWeekVolume = allSets
        .filter { it.done && it.workoutLogId in thisWeekIds && it.weightKg != null && it.repsDone != null }
        .sumOf { it.weightKg!! * it.repsDone!! }
    val weekOfWorkout = workouts.associate { it.id to it.week }
    val weeklyCounts = (1..12).map { w -> workouts.count { it.week == w }.toFloat() }
    val weeklyVolumes = (1..12).map { w ->
        allSets.filter {
            it.done && weekOfWorkout[it.workoutLogId] == w &&
                it.weightKg != null && it.repsDone != null
        }.sumOf { it.weightKg!! * it.repsDone!! }.toFloat()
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
    val weightMeasures = measures.filter { it.weightKg != null }
    val maxWeight = weightMeasures.mapNotNull { it.weightKg }.maxOrNull() ?: 1.0
    val totalSessions = count + runs.size

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }
        item { ScreenHeader("Progresso") }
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

        when (tab) {
            ProgressTab.RESUMO -> {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard(
                            icon = Icons.Filled.FitnessCenter,
                            value = "$totalSessions",
                            label = "sessões" + (vm.adherencePercent(totalSessions)
                                ?.let { " · $it%" } ?: ""),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            icon = Icons.Filled.DirectionsRun,
                            value = "${runs.size}",
                            label = "corridas · %.1f km".format(
                                Locale("pt", "BR"),
                                runs.sumOf { it.distanceKm ?: 0.0 }
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            icon = Icons.Filled.LocalFireDepartment,
                            value = "%.0f".format(thisWeekVolume),
                            label = "kg na semana",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    WeekBarChartCard(
                        title = "Treinos por semana",
                        values = weeklyCounts,
                        currentWeek = currentWeek,
                        barColor = MaterialTheme.colorScheme.outline,
                        highlightColor = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    WeekBarChartCard(
                        title = "Volume por semana (kg)",
                        values = weeklyVolumes,
                        currentWeek = currentWeek,
                        barColor = MaterialTheme.colorScheme.outline,
                        highlightColor = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    BisCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Peso e cintura",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                InfoChip(label = "Meta 79–81 kg")
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = weight, onValueChange = { weight = it },
                                    label = { Text("Peso (kg)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f), singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                OutlinedTextField(
                                    value = waist, onValueChange = { waist = it },
                                    label = { Text("Cintura (cm)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f), singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                            Button(
                                onClick = {
                                    vm.addMeasure(
                                        weight.replace(",", ".").toDoubleOrNull(),
                                        waist.replace(",", ".").toDoubleOrNull()
                                    )
                                    weight = ""; waist = ""; saved = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) { Text("Salvar") }
                            if (saved) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Salvo.", style = MaterialTheme.typography.bodySmall)
                                }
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
                            Text("Peso", style = MaterialTheme.typography.titleMedium)
                            if (weightMeasures.isEmpty()) {
                                Text(
                                    "Sem registro ainda.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                weightMeasures.reversed().take(8).forEach { m ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text(
                                            SimpleDateFormat("dd/MM", Locale("pt", "BR"))
                                                .format(Date(m.dateEpochMs)),
                                            modifier = Modifier.width(48.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Box(
                                            modifier = Modifier
                                                .height(12.dp)
                                                .width((96 * (m.weightKg!! / maxWeight)).dp)
                                                .background(
                                                    MaterialTheme.colorScheme.primary,
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "%.1f kg".format(Locale("pt", "BR"), m.weightKg) +
                                                (m.waistCm?.let { " · %.0f cm".format(it) } ?: ""),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Favorite,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Relógio", style = MaterialTheme.typography.titleMedium)
                            }
                            if (!healthAvailable) {
                                Text(
                                    "Health Connect indisponível neste aparelho.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else if (!healthPermsOk) {
                                Text(
                                    "Sem permissão do Health Connect.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { permissionLauncher.launch(vm.health.permissions) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                ) { Text("Conectar Health Connect") }
                            } else if (snapshot == null) {
                                Text(
                                    "Sem dados sincronizados ainda.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                HealthRow("Passos hoje", snapshot?.stepsToday?.toString())
                                HealthRow(
                                    "Sono",
                                    snapshot?.sleepLastNightMinutes
                                        ?.let { "${it / 60}h${it % 60}" }
                                )
                                HealthRow(
                                    "Peso no Health Connect",
                                    snapshot?.latestWeightKg
                                        ?.let { "%.1f kg".format(Locale("pt", "BR"), it) }
                                )
                                HealthRow(
                                    "FC média",
                                    snapshot?.avgHeartRateBpm?.let { "$it bpm" }
                                )
                                HealthRow(
                                    "Sessões em 7 dias",
                                    snapshot?.exerciseSessionsLast7Days?.toString()
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    if (healthAvailable && !healthPermsOk) {
                                        permissionLauncher.launch(vm.health.permissions)
                                    } else {
                                        vm.refreshHealth()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) { Text("Atualizar") }
                        }
                    }
                }
            }

            ProgressTab.HISTORICO -> {
                if (workouts.isEmpty() && runs.isEmpty()) {
                    item {
                        Text(
                            "Nenhuma sessão ainda.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(runs, key = { "run-${it.id}" }) { run ->
                    HistoryCard(
                        icon = Icons.Filled.DirectionsRun,
                        title = run.title,
                        detail = SimpleDateFormat("dd/MM", Locale("pt", "BR"))
                            .format(Date(run.dateEpochMs)) +
                            " · Semana ${run.week}" +
                            (run.durationMin?.let { " · $it min" } ?: "") +
                            (run.distanceKm?.let {
                                " · %.1f km".format(Locale("pt", "BR"), it)
                            } ?: ""),
                        note = run.note
                    )
                }
                items(workouts, key = { it.id }) { log ->
                    val doneSets = setsByWorkout[log.id].orEmpty().count { it.done }
                    HistoryCard(
                        icon = Icons.Filled.FitnessCenter,
                        title = log.title,
                        detail = SimpleDateFormat("dd/MM", Locale("pt", "BR"))
                            .format(Date(log.finishedAtEpochMs)) +
                            " · Semana ${log.week} · $doneSets séries" +
                            (log.avgRpe?.let { " · PSE %.1f".format(it) } ?: ""),
                        note = log.sessionNote
                    )
                }
            }

            ProgressTab.RECORDES -> {
                item {
                    Text(
                        "Melhor carga por exercício",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (records.isEmpty()) {
                    item {
                        Text(
                            "Sem recordes ainda.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    item {
                        BisCard(modifier = Modifier.fillMaxWidth()) {
                            Column {
                                records.forEachIndexed { index, (_, name, best) ->
                                    if (index > 0) InsetDivider(start = 76)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconBadge(Icons.Filled.Scale)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            name,
                                            style = MaterialTheme.typography.titleSmall,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${best.weightKg} kg" +
                                                (best.repsDone?.let { " × $it" } ?: ""),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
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

@Composable
private fun MetricCard(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    BisCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(value, style = MaterialTheme.typography.headlineMedium, maxLines = 1)
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HealthRow(label: String, value: String?) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(value ?: "--", style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun HistoryCard(icon: ImageVector, title: String, detail: String, note: String) {
    BisCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(icon)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (note.isNotBlank()) {
                    Text(note, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
