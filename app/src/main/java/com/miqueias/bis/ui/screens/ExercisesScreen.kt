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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.miqueias.bis.data.AnilhaCycle
import com.miqueias.bis.data.ExerciseCatalog
import com.miqueias.bis.ui.components.BisCard
import androidx.compose.material3.Button
import java.time.LocalDate
import com.miqueias.bis.model.ExerciseDef
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.MuscleDot
import com.miqueias.bis.ui.components.MuscleTile
import com.miqueias.bis.ui.components.muscleStyle

private val MuscleGroups = listOf(
    "Todos", "Peito", "Costas", "Ombros", "Bíceps", "Tríceps", "Pernas", "Core", "Resistência"
)

@Composable
fun ExercisesScreen(vm: MainViewModel, onStartWorkout: (String) -> Unit = {}) {
    var query by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf("Todos") }
    var expandedId by remember { mutableStateOf<String?>(null) }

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
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item {
            Text("Treino", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Força da semana ${AnilhaCycle.weekOf(LocalDate.now())} · academia e casa · " +
                    "${all.size} exercícios no catálogo",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Sessões de força da semana atual, com um toque para começar.
        items(
            vm.plan.first { it.week == AnilhaCycle.weekOf(LocalDate.now()) }.days,
            key = { it.id }
        ) { day ->
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "${day.weekdayLabel} · ${day.title}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "${day.location} · ${day.durationLabel} · " +
                            day.exercises.joinToString(", ") { vm.exerciseDef(it.exerciseId).name },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onStartWorkout(day.id) },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Começar treino ${day.code}") }
                }
            }
        }
        item {
            Text("Catálogo de exercícios", style = MaterialTheme.typography.titleMedium)
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Buscar exercício") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MuscleGroups) { group ->
                    val selected = group == selectedGroup
                    val dotColor = if (group == "Todos") MaterialTheme.colorScheme.primary
                    else muscleStyle(group).tint
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.clickable { selectedGroup = group }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MuscleDot(dotColor)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                group,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                Text(
                    "Nenhum exercício encontrado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        }
        items(filtered, key = { it.id }) { def ->
            val expanded = expandedId == def.id
            val inPlan = def.id in plannedIds
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedId = if (expanded) null else def.id }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MuscleTile(def.muscle)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(def.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            def.muscle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (inPlan) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                "No plano",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(if (expanded) 90f else 0f)
                    )
                }
                if (expanded) {
                    ExerciseDetail(vm, def)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ExerciseDetail(vm: MainViewModel, def: ExerciseDef) {
    val codes = vm.plan.flatMap { it.days }
        .filter { day -> day.exercises.any { it.exerciseId == def.id } }
        .map { it.code }
        .distinct()
    val planned = vm.plan.flatMap { it.days }.flatMap { it.exercises }
        .firstOrNull { it.exerciseId == def.id }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 68.dp, end = 8.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (codes.isNotEmpty()) {
            Text(
                "Usado nos treinos: ${codes.joinToString(" · ")}" +
                    (planned?.let { "  •  ${it.sets} séries de ${it.reps} reps" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Text("Dica: ${def.tip}", style = MaterialTheme.typography.bodyMedium)
        Text(
            "Se faltar tempo/espaço: ${def.substitute}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
