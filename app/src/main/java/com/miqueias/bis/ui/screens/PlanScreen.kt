package com.miqueias.bis.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.miqueias.bis.ui.MainViewModel

@Composable
fun PlanScreen(vm: MainViewModel) {
    val currentWeek = vm.currentWeek()
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Plano de 12 semanas", style = MaterialTheme.typography.headlineMedium)
            Text(
                "4 treinos por semana: seg (A), ter (B), qui (C) e sex (D). Sem treino no sábado. " +
                    "Blocos: 1–4 base, 5–8 progressão, 9–11 intensidade, 12 deload.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        items(vm.plan) { week ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Semana ${week.week} — ${week.blockName}" +
                            if (week.week == currentWeek) "  •  semana atual" else "",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(week.goal, style = MaterialTheme.typography.bodyMedium)
                    week.days.forEach { day ->
                        Text(
                            "${day.weekdayLabel} · Treino ${day.code}: ${day.focus} — " +
                                day.exercises.joinToString(", ") { vm.exerciseDef(it.exerciseId).name },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
