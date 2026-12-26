package com.miqueias.bis.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.components.SegmentedControl
import com.miqueias.bis.ui.components.SegmentedOption

@Composable
fun PlanScreen(vm: MainViewModel) {
    // Recompõe quando o passo −/+ muda a semana.
    @Suppress("UNUSED_VARIABLE")
    val weekOffset by vm.weekOffset.collectAsState()
    val themeMode by vm.themeMode.collectAsState()
    val currentWeek = vm.currentWeek()
    val currentPlan = vm.plan.first { it.week == currentWeek }
    var expandedWeek by remember { mutableStateOf<Int?>(currentWeek) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item {
            Text("Plano", style = MaterialTheme.typography.headlineLarge)
            Text(
                "12 semanas · 28/12/2026 a 21/03/2027 · força A/B/C/D + corrida terça e domingo · sábado fora",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Semana atual + passo − / +.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Semana atual",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(currentPlan.blockName, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Avança sozinha a cada 7 dias",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { vm.adjustWeek(-1) },
                        enabled = currentWeek > 1,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Semana anterior", modifier = Modifier.size(28.dp))
                    }
                    Text(
                        "$currentWeek",
                        style = MaterialTheme.typography.displayLarge,
                        modifier = Modifier.width(64.dp),
                        textAlign = TextAlign.Center
                    )
                    IconButton(
                        onClick = { vm.adjustWeek(1) },
                        enabled = currentWeek < 12,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Próxima semana", modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
        // Aparência.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Aparência", style = MaterialTheme.typography.titleMedium)
                    SegmentedControl(
                        options = listOf(
                            SegmentedOption("Sistema", Icons.Filled.SettingsBrightness),
                            SegmentedOption("Claro", Icons.Filled.LightMode),
                            SegmentedOption("Escuro", Icons.Filled.DarkMode)
                        ),
                        selectedIndex = when (themeMode) {
                            "claro" -> 1
                            "escuro" -> 2
                            else -> 0
                        },
                        onSelect = { index ->
                            vm.setThemeMode(
                                when (index) {
                                    1 -> "claro"
                                    2 -> "escuro"
                                    else -> "sistema"
                                }
                            )
                        }
                    )
                }
            }
        }
        item {
            Text("Periodização", style = MaterialTheme.typography.headlineSmall)
        }
        items(vm.plan, key = { it.week }) { weekPlan ->
            val isCurrent = weekPlan.week == currentWeek
            val expanded = expandedWeek == weekPlan.week
            val firstPlanned = weekPlan.days.first().exercises.first()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedWeek = if (expanded) null else weekPlan.week },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface
                ),
                border = if (isCurrent) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "%02d".format(weekPlan.week),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(48.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(weekPlan.blockName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                weekPlan.goal,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${firstPlanned.sets} × ${firstPlanned.reps}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "${firstPlanned.restSeconds} s",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (expanded) {
                        Spacer(modifier = Modifier.height(12.dp))
                        com.miqueias.bis.data.PlanData.runSessions(weekPlan.week).forEach { run ->
                            Text(
                                "${run.weekdayLabel} · ${run.title}: ${run.minutes} min — ${run.structure}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "${run.location} · ${run.distanceLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        weekPlan.days.forEach { day ->
                            Text(
                                "${day.weekdayLabel} · Treino ${day.code}: ${day.focus} (${day.location})",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                day.exercises.joinToString(", ") { vm.exerciseDef(it.exerciseId).name },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
        // Ajustes (Health Connect, Samsung Health, reiniciar plano) — antes era uma aba.
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Ajustes e sincronização", style = MaterialTheme.typography.headlineSmall)
        }
        item {
            SettingsContent(vm)
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
