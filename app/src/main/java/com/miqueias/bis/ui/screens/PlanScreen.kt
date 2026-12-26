package com.miqueias.bis.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SettingsBrightness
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.miqueias.bis.data.PlanData
import com.miqueias.bis.model.Block
import com.miqueias.bis.model.WeekPlan
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.components.InfoChip
import com.miqueias.bis.ui.components.InsetDivider
import com.miqueias.bis.ui.components.ScreenHeader
import com.miqueias.bis.ui.components.SectionTitle
import com.miqueias.bis.ui.components.SegmentedControl
import com.miqueias.bis.ui.components.SegmentedOption

@Composable
fun PlanScreen(vm: MainViewModel) {
    @Suppress("UNUSED_VARIABLE")
    val weekOffset by vm.weekOffset.collectAsState()
    val themeMode by vm.themeMode.collectAsState()
    val currentWeek = vm.currentWeek()
    val currentPlan = vm.plan.first { it.week == currentWeek }
    val currentBlock = Block.of(currentWeek)
    var expandedBlock by remember { mutableStateOf<Block?>(currentBlock) }
    var expandedWeek by remember { mutableStateOf<Int?>(currentWeek) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }
        item { ScreenHeader("Plano", "12 semanas · 28/12 a 21/03") }

        // Semana atual com passo manual.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Semana atual",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(currentPlan.blockName, style = MaterialTheme.typography.headlineSmall)
                        InfoChip(label = "Avança sozinha")
                    }
                    IconButton(
                        onClick = { vm.adjustWeek(-1) },
                        enabled = currentWeek > 1,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Semana anterior")
                    }
                    Text(
                        "$currentWeek",
                        style = MaterialTheme.typography.displayLarge,
                        modifier = Modifier.width(56.dp),
                        textAlign = TextAlign.Center
                    )
                    IconButton(
                        onClick = { vm.adjustWeek(1) },
                        enabled = currentWeek < 12,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Próxima semana")
                    }
                }
            }
        }

        // Aparência compacta.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Aparência", style = MaterialTheme.typography.titleSmall)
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

        item { SectionTitle("Blocos") }

        // Linha do tempo dos 4 blocos. Toque abre as semanas.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Block.entries.forEachIndexed { index, block ->
                        val weeks = vm.plan.filter { it.week in block.weeks }
                        val isCurrent = block == currentBlock
                        val expanded = expandedBlock == block
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedBlock = if (expanded) null else block
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            // Trilho da linha do tempo.
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isCurrent) 16.dp else 12.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCurrent) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outline
                                        )
                                )
                                if (index < Block.entries.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .width(2.dp)
                                            .height(40.dp)
                                            .background(MaterialTheme.colorScheme.outlineVariant)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        block.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isCurrent) InfoChip(label = "Agora", accent = true)
                                }
                                Text(
                                    weeks.first().goal,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    InfoChip(
                                        label = if (block.weeks.first == block.weeks.last)
                                            "Semana ${block.weeks.first}"
                                        else "Semanas ${block.weeks.first} a ${block.weeks.last}"
                                    )
                                    val first = weeks.first().days.first().exercises.first()
                                    InfoChip(label = "${first.sets} × ${first.reps}")
                                    InfoChip(label = "${first.restSeconds} s")
                                }
                            }
                            Icon(
                                Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(20.dp)
                                    .rotate(if (expanded) 90f else 0f)
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Column(
                                modifier = Modifier.padding(start = 48.dp, end = 16.dp, bottom = 8.dp)
                            ) {
                                weeks.forEach { weekPlan ->
                                    WeekRow(
                                        weekPlan = weekPlan,
                                        isCurrent = weekPlan.week == currentWeek,
                                        expanded = expandedWeek == weekPlan.week,
                                        onToggle = {
                                            expandedWeek =
                                                if (expandedWeek == weekPlan.week) null
                                                else weekPlan.week
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { SectionTitle("Ajustes") }
        item { SettingsContent(vm) }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun WeekRow(
    weekPlan: WeekPlan,
    isCurrent: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isCurrent) MaterialTheme.colorScheme.surfaceVariant
                    else MaterialTheme.colorScheme.surface
                )
                .clickable { onToggle() }
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Semana ${weekPlan.week}",
                style = MaterialTheme.typography.titleSmall,
                color = if (isCurrent) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            val runs = PlanData.runSessions(weekPlan.week)
            InfoChip(label = "Corrida ${runs[0].minutes} e ${runs[1].minutes} min")
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp).rotate(if (expanded) 90f else 0f)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Ordem da semana: Seg, Ter, Qua, Qui, Sex, Dom.
                val days = weekPlan.days.associateBy { it.weekdayLabel }
                val runs = PlanData.runSessions(weekPlan.week).associateBy { it.weekdayLabel }
                listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Dom").forEach { label ->
                    val day = days[label]
                    val run = runs[label]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when {
                                run != null -> Icons.Filled.DirectionsRun
                                day != null && false ->
                                    Icons.Filled.SelfImprovement
                                else -> Icons.Filled.FitnessCenter
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            when {
                                day != null && run != null ->
                                    "$label · Treino ${day.code} · ${day.focus} + esteira"
                                run != null -> "$label · ${run.title}"
                                day != null -> "$label · Treino ${day.code} · ${day.focus}"
                                else -> label
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            when {
                                day != null && run != null -> "+${run.minutes} min"
                                run != null -> "${run.minutes} min"
                                day != null -> day.durationLabel
                                else -> ""
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        InsetDivider(start = 12)
    }
}
