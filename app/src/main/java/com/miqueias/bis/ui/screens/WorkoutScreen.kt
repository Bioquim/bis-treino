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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import com.miqueias.bis.ui.components.InfoChip
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(vm: MainViewModel, dayId: String, onFinished: () -> Unit) {
    val active by vm.activeWorkout.collectAsState()
    val syncMessage by vm.lastSyncMessage.collectAsState()
    var note by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }
    var showWarmup by remember { mutableStateOf(false) }
    var showCooldown by remember { mutableStateOf(false) }

    val day = com.miqueias.bis.data.PlanData.workoutById(dayId)
    if (day == null) {
        Text("Treino não encontrado.", modifier = Modifier.padding(16.dp))
        return
    }
    if (active == null) {
        vm.startWorkout(day)
    }
    val current = active ?: return
    val activeRest = false

    if (finished) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )
            Text(
                if (activeRest) "Descanso ativo feito" else "Treino concluído",
                style = MaterialTheme.typography.headlineMedium
            )
            if (syncMessage.isNotBlank()) {
                Text(
                    syncMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onFinished,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Voltar") }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (activeRest) "Descanso ativo" else day.title,
                    style = MaterialTheme.typography.headlineMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    InfoChip(
                        icon = Icons.Filled.Place,
                        label = day.location.substringBefore(" ·")
                    )
                    InfoChip(icon = Icons.Filled.Schedule, label = day.durationLabel)
                    InfoChip(label = "${day.exercises.size} exercícios")
                    if (activeRest) InfoChip(label = "Sem carga")
                }
            }
        }

        // Aquecimento atrás de toque.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showWarmup = !showWarmup }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Aquecimento",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        InfoChip(label = "${day.warmup.size} itens")
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                                .rotate(if (showWarmup) 90f else 0f)
                        )
                    }
                    AnimatedVisibility(visible = showWarmup) {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            day.warmup.forEach {
                                Text(it, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        items(day.exercises, key = { it.exerciseId }) { planned ->
            val def = vm.exerciseDef(planned.exerciseId)
            val sets = current.sets[planned.exerciseId].orEmpty()
            var remaining by remember { mutableStateOf<Int?>(null) }
            var running by remember { mutableStateOf(false) }
            var showTip by remember { mutableStateOf(false) }
            LaunchedEffect(running) {
                while (running) {
                    delay(1000)
                    val next = (remaining ?: 0) - 1
                    if (next <= 0) {
                        remaining = 0
                        running = false
                    } else {
                        remaining = next
                    }
                }
            }
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(def.name, style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            InfoChip(label = "${planned.sets} × ${planned.reps}")
                            InfoChip(label = planned.rpe)
                            InfoChip(icon = Icons.Filled.Timer, label = "${planned.restSeconds} s")
                        }
                        vm.lastSetFor(planned.exerciseId)?.let { last ->
                            InfoChip(
                                label = "Última vez: ${last.weightKg} kg × ${last.repsDone ?: "--"}",
                                accent = true
                            )
                        }
                        if (planned.note.isNotBlank()) {
                            Text(
                                planned.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    sets.forEachIndexed { index, set ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = set.done,
                                onCheckedChange = {
                                    vm.updateSet(planned.exerciseId, set.setNumber, done = it)
                                }
                            )
                            Text("${set.setNumber}", modifier = Modifier.width(16.dp))
                            OutlinedTextField(
                                value = set.weightKg,
                                onValueChange = {
                                    vm.updateSet(planned.exerciseId, set.setNumber, weight = it)
                                },
                                label = { Text("Kg") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = set.repsDone,
                                onValueChange = {
                                    vm.updateSet(planned.exerciseId, set.setNumber, reps = it)
                                },
                                label = { Text("Reps") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "PSE ${set.rpe}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(56.dp)
                            )
                            Slider(
                                value = set.rpe.toFloat(),
                                onValueChange = {
                                    vm.updateSet(planned.exerciseId, set.setNumber, rpe = it.toInt())
                                },
                                valueRange = 1f..10f,
                                steps = 8,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (set.done) {
                            val suggestion = com.miqueias.bis.model.suggestNextSet(
                                planned = planned,
                                weightKg = set.weightKg.replace(",", ".").toDoubleOrNull(),
                                repsDone = set.repsDone.toIntOrNull(),
                                rpe = set.rpe
                            )
                            val nextSet = sets.getOrNull(index + 1)
                            if (suggestion != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            suggestion.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            suggestion.reason,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (nextSet != null && !nextSet.done) {
                                        OutlinedButton(
                                            onClick = {
                                                suggestion.weightKg?.let { kg ->
                                                    val text = if (kg % 1.0 == 0.0) {
                                                        kg.toInt().toString()
                                                    } else {
                                                        kg.toString().replace(".", ",")
                                                    }
                                                    vm.updateSet(
                                                        planned.exerciseId,
                                                        nextSet.setNumber,
                                                        weight = text
                                                    )
                                                }
                                                suggestion.reps?.let { reps ->
                                                    vm.updateSet(
                                                        planned.exerciseId,
                                                        nextSet.setNumber,
                                                        reps = reps.toString()
                                                    )
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) { Text("Aplicar") }
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                when {
                                    remaining == null -> {
                                        remaining = planned.restSeconds
                                        running = true
                                    }
                                    running -> running = false
                                    remaining == 0 -> {
                                        remaining = planned.restSeconds
                                        running = true
                                    }
                                    else -> running = true
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                Icons.Filled.Timer,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                when {
                                    remaining == null -> "Descanso ${planned.restSeconds} s"
                                    running -> formatSeconds(remaining!!)
                                    remaining == 0 -> "De novo"
                                    else -> "Continuar ${formatSeconds(remaining!!)}"
                                }
                            )
                        }
                        TextButton(onClick = { showTip = !showTip }) {
                            Text(if (showTip) "Fechar" else "Dica")
                        }
                    }
                    AnimatedVisibility(visible = showTip) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(def.tip, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Substituto: ${def.substitute}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Volta à calma atrás de toque.
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCooldown = !showCooldown }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Volta à calma",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Filled.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                                .rotate(if (showCooldown) 90f else 0f)
                        )
                    }
                    AnimatedVisibility(visible = showCooldown) {
                        Column(
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            day.cooldown.forEach {
                                Text(it, style = MaterialTheme.typography.bodyMedium)
                            }
                            day.finisher?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it; vm.updateSessionNote(it) },
                    label = { Text("Nota da sessão") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = { vm.finishWorkout { finished = true } },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) { Text("Concluir treino") }
                TextButton(
                    onClick = { vm.cancelWorkout(); onFinished() },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Cancelar") }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

private fun formatSeconds(total: Int): String = "%02d:%02d".format(total / 60, total % 60)
