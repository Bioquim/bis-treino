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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.miqueias.bis.ui.MainViewModel
import com.miqueias.bis.ui.components.BisCard
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(vm: MainViewModel, dayId: String, onFinished: () -> Unit) {
    val active by vm.activeWorkout.collectAsState()
    val syncMessage by vm.lastSyncMessage.collectAsState()
    var note by remember { mutableStateOf("") }
    var finished by remember { mutableStateOf(false) }

    val day = com.miqueias.bis.data.PlanData.workoutById(dayId)
    if (day == null) {
        Text("Treino não encontrado.", modifier = Modifier.padding(16.dp))
        return
    }
    if (active == null) {
        vm.startWorkout(day)
    }
    val current = active ?: return

    if (finished) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Treino concluído!", style = MaterialTheme.typography.headlineLarge)
            Text(syncMessage, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onFinished, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Voltar para Hoje") }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item {
            Text(day.title, style = MaterialTheme.typography.headlineMedium)
            Text(
                "${day.location} · ${day.durationLabel}. Anote a carga real em cada série. " +
                    "Progressão dupla: bateu o topo da faixa em todas as séries, " +
                    "sobe a carga 2,5–5% na próxima vez.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Aquecimento", style = MaterialTheme.typography.titleMedium)
                    day.warmup.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
        items(day.exercises, key = { it.exerciseId }) { planned ->
            val def = vm.exerciseDef(planned.exerciseId)
            val sets = current.sets[planned.exerciseId].orEmpty()
            // Timer de descanso do exercício (só estado local da tela).
            var remaining by remember { mutableStateOf<Int?>(null) }
            var running by remember { mutableStateOf(false) }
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(def.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Planejado: ${planned.sets} séries • ${planned.reps} reps • ${planned.rpe} • descanso ${planned.restSeconds}s",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("Dica: ${def.tip}", style = MaterialTheme.typography.bodySmall)
                    vm.lastSetFor(planned.exerciseId)?.let { last ->
                        Text(
                            "Última vez: ${last.weightKg} kg × ${last.repsDone ?: "—"} reps. " +
                                "Se bateu o topo da faixa, tente +2,5–5% hoje.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (planned.note.isNotBlank()) {
                        Text(planned.note, style = MaterialTheme.typography.bodySmall)
                    }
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
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            when {
                                remaining == null -> "Descanso: ${planned.restSeconds} s"
                                running -> "Pausar • ${formatSeconds(remaining!!)}"
                                remaining == 0 -> "Descanso concluído — reiniciar"
                                else -> "Continuar • ${formatSeconds(remaining!!)}"
                            }
                        )
                    }
                    sets.forEach { set ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Checkbox(
                                checked = set.done,
                                onCheckedChange = { vm.updateSet(planned.exerciseId, set.setNumber, done = it) }
                            )
                            Text("Série ${set.setNumber}", modifier = Modifier.width(64.dp))
                            OutlinedTextField(
                                value = set.weightKg,
                                onValueChange = { vm.updateSet(planned.exerciseId, set.setNumber, weight = it) },
                                label = { Text("Carga (kg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = set.repsDone,
                                onValueChange = { vm.updateSet(planned.exerciseId, set.setNumber, reps = it) },
                                label = { Text("Reps") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("PSE série ${set.setNumber}: ${set.rpe}", modifier = Modifier.weight(1f))
                            Slider(
                                value = set.rpe.toFloat(),
                                onValueChange = { vm.updateSet(planned.exerciseId, set.setNumber, rpe = it.toInt()) },
                                valueRange = 1f..10f,
                                steps = 8,
                                modifier = Modifier.weight(2f)
                            )
                        }
                    }
                    Text(
                        "Substituto, se precisar: ${def.substitute}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            BisCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Volta à calma", style = MaterialTheme.typography.titleMedium)
                    day.cooldown.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                    day.finisher?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it; vm.updateSessionNote(it) },
                label = { Text("Anotação da sessão (como você se sentiu, sono, dor, etc.)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { vm.finishWorkout { finished = true } },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Concluir treino e gravar no Health Connect") }
            OutlinedButton(
                onClick = { vm.cancelWorkout(); onFinished() },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Cancelar (não salvar)") }
            Text(
                "Ao concluir, o app salva o treino no celular e tenta gravar a sessão no Health Connect.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun formatSeconds(total: Int): String = "%02d:%02d".format(total / 60, total % 60)
