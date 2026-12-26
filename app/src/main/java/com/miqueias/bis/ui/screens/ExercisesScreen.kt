package com.miqueias.bis.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.miqueias.bis.data.AnilhaCycle
import com.miqueias.bis.data.ExerciseCatalog
import com.miqueias.bis.model.ExerciseDef
import com.miqueias.bis.model.WorkoutDay
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.components.CodeBadge
import com.miqueias.bis.ui.components.IconBadge
import com.miqueias.bis.ui.components.InfoChip
import com.miqueias.bis.ui.components.InsetDivider
import com.miqueias.bis.ui.components.MuscleTile
import com.miqueias.bis.ui.components.ScreenHeader
import com.miqueias.bis.ui.components.SectionTitle
import java.time.LocalDate

private val MuscleGroups = listOf(
    "Todos", "Peito", "Costas", "Ombros", "Bíceps", "Tríceps", "Pernas", "Core", "Resistência"
)

/** Descanso ativo das semanas 1 e 2. Não é o Treino C. */
private fun WorkoutDay.isActiveRest(): Boolean =
    code == "C" && week <= 2

@Composable
fun ExercisesScreen(vm: MainViewModel, onStartWorkout: (String) -> Unit = {}) {
    var query by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf("Todos") }
    var expandedDayId by remember { mutableStateOf<String?>(null) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val today = LocalDate.now()
    val week = AnilhaCycle.weekOf(today)
    val todayDayId = AnilhaCycle.sessionFor(today).workoutDay?.id
    val weekDays = vm.plan.first { it.week == week }.days
    val all = ExerciseCatalog.all
    val plannedIds = remember(vm.plan) {
        vm.plan.flatMap { it.days }.flatMap { it.exercises }.map { it.exerciseId }.toSet()
    }
    val filtered = all.filter { def ->
        val matchesGroup = selectedGroup == "Todos" ||
            def.muscle.split("/").any { it.trim() == selectedGroup }
        val matchesQuery = query.isBlank() ||
            def.name.contains(query, ignoreCase = true) ||
            def.muscle.contains(query, ignoreCase = true)
        matchesGroup && matchesQuery
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }
        item {
            ScreenHeader(
                title = "Treino",
                subtitle = "Semana $week de 12 · ${AnilhaCycle.blockOf(today).label}"
            )
        }

        // Semana em uma lista só. Botão vermelho só no treino de hoje.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    weekDays.forEachIndexed { index, day ->
                        if (index > 0) InsetDivider(start = 76)
                        WeekDayRow(
                            vm = vm,
                            day = day,
                            isToday = day.id == todayDayId,
                            expanded = expandedDayId == day.id,
                            onToggle = {
                                expandedDayId = if (expandedDayId == day.id) null else day.id
                            },
                            onStart = { onStartWorkout(day.id) }
                        )
                    }
                }
            }
        }

        item { SectionTitle("Exercícios") }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar") },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MuscleGroups) { group ->
                    val selected = group == selectedGroup
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.clickable { selectedGroup = group }
                    ) {
                        Text(
                            group,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                Text(
                    "Nada encontrado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        }
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    filtered.forEachIndexed { index, def ->
                        if (index > 0) InsetDivider(start = 76)
                        val expanded = expandedId == def.id
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedId = if (expanded) null else def.id }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MuscleTile(def.muscle)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        def.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        def.muscle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (def.id in plannedIds) {
                                    InfoChip(label = "No plano", accent = true)
                                    Spacer(modifier = Modifier.width(8.dp))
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
                                ExerciseDetail(vm, def)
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
private fun WeekDayRow(
    vm: MainViewModel,
    day: WorkoutDay,
    isToday: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onStart: () -> Unit
) {
    val activeRest = day.isActiveRest()
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() }
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (activeRest) {
                IconBadge(Icons.Filled.SelfImprovement, accent = isToday)
            } else {
                CodeBadge(day.code, accent = isToday)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    when {
                        activeRest -> "${day.weekdayLabel} · Descanso ativo"
                        else -> "${day.weekdayLabel} · Treino ${day.code} · ${day.focus}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    InfoChip(
                        icon = if (day.location.contains("Casa")) Icons.Filled.Home
                        else Icons.Filled.Place,
                        label = day.location.substringBefore(" ·")
                    )
                    InfoChip(icon = Icons.Filled.Schedule, label = day.durationLabel)
                    if (activeRest) {
                        InfoChip(label = "Sem carga")
                    } else {
                        InfoChip(label = "${day.exercises.size} exercícios")
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (isToday) {
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Começar")
                }
            } else {
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = "Ver detalhe",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(if (expanded) 90f else 0f)
                )
            }
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(start = 76.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                day.exercises.forEach { planned ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            vm.exerciseDef(planned.exerciseId).name,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${planned.sets} × ${planned.reps}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (activeRest) {
                    InfoChip(label = "Semana 3 vira Treino C")
                }
                if (!isToday) {
                    if (activeRest) {
                        OutlinedButton(
                            onClick = onStart,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Começar descanso ativo") }
                    } else {
                        Button(
                            onClick = onStart,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Começar treino ${day.code}") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseDetail(vm: MainViewModel, def: ExerciseDef) {
    val codes = vm.plan.flatMap { it.days }
        .filter { day -> day.exercises.any { it.exerciseId == def.id } }
        .map { if (it.isActiveRest()) "Descanso ativo" else it.code }
        .distinct()
    val planned = vm.plan.flatMap { it.days }.flatMap { it.exercises }
        .firstOrNull { it.exerciseId == def.id }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 76.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (codes.isNotEmpty()) InfoChip(label = codes.joinToString(" · "))
            if (planned != null) InfoChip(label = "${planned.sets} × ${planned.reps}")
        }
        Text(def.tip, style = MaterialTheme.typography.bodyMedium)
        Text(
            "Substituto: ${def.substitute}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
