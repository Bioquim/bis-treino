package com.miqueias.bis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.miqueias.bis.ui.MainViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(vm: MainViewModel, onStartWorkout: (String) -> Unit) {
    val week = vm.currentWeek()
    val today = vm.todayWorkout()
    val next = vm.nextWorkout()
    val count by vm.workoutCount.collectAsState()
    val dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", Locale("pt", "BR")))

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Hoje", style = MaterialTheme.typography.headlineMedium)
            Text(dateLabel, style = MaterialTheme.typography.bodyMedium)
            Text("Semana $week de 12  •  Treinos concluídos: $count", style = MaterialTheme.typography.bodyMedium)
        }
        if (today != null) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(today.title, style = MaterialTheme.typography.titleLarge)
                        Text("Foco: ${today.focus}", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Aquecimento", style = MaterialTheme.typography.titleMedium)
                        today.warmup.forEach { Text("• $it") }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Volta à calma", style = MaterialTheme.typography.titleMedium)
                        today.cooldown.forEach { Text("• $it") }
                        today.finisher?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Finalizador: $it", style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { onStartWorkout(today.id) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Começar treino")
                        }
                    }
                }
            }
            items(today.exercises) { ex ->
                val def = vm.exerciseDef(ex.exerciseId)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(def.name, style = MaterialTheme.typography.titleMedium)
                        Text("${ex.sets} séries  •  ${ex.reps} reps  •  ${ex.rpe}  •  descanso ${ex.restSeconds}s")
                        Text("Músculo: ${def.muscle}", style = MaterialTheme.typography.bodySmall)
                        Text("Dica: ${def.tip}", style = MaterialTheme.typography.bodySmall)
                        Text("Se faltar tempo/espaço: ${def.substitute}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Hoje é dia de descanso", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Quarta é descanso entre os treinos, sábado é o dia de guarda e domingo " +
                                "você tem Data Science das 9h às 11h. Aproveite para recuperar — " +
                                "a recuperação faz parte do plano.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        next?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Próximo treino: ${it.weekdayLabel} — ${it.title}")
                        }
                    }
                }
            }
        }
        item {
            Text(
                "Regra de progressão: quando fizer todas as séries e repetições com 1–2 de reserva, " +
                    "aumente um pouco a carga no próximo treino e anote a carga real que usou. " +
                    "Nunca treine o mesmo grupo com intensidade sem 48 h de intervalo.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
