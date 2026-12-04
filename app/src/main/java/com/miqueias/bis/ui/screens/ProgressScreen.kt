package com.miqueias.bis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.miqueias.bis.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(vm: MainViewModel) {
    val measures by vm.measures.collectAsState()
    val count by vm.workoutCount.collectAsState()
    val snapshot by vm.healthSnapshot.collectAsState()
    var weight by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }

    val maxWeight = (measures.mapNotNull { it.weightKg }.maxOrNull() ?: 1.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Progresso", style = MaterialTheme.typography.headlineMedium)
            Text("Treinos concluídos: $count de 48 (12 semanas × 4)", style = MaterialTheme.typography.bodyMedium)
            Text("Ponto de partida: 85 kg, 1,70 m, 34 anos (03/12/2026).", style = MaterialTheme.typography.bodyMedium)
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Registrar peso e cintura", style = MaterialTheme.typography.titleMedium)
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
                    Text("Meça sempre no mesmo horário e nas mesmas condições (ex.: de manhã, em jejum).", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Peso ao longo do tempo", style = MaterialTheme.typography.titleMedium)
                    if (measures.filter { it.weightKg != null }.isEmpty()) {
                        Text("Sem medidas registradas ainda. Registre a primeira acima.")
                    } else {
                        measures.filter { it.weightKg != null }.forEach { m ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    SimpleDateFormat("dd/MM", Locale("pt", "BR")).format(Date(m.dateEpochMs)),
                                    modifier = Modifier.width(56.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .height(16.dp)
                                        .width((120 * (m.weightKg!! / maxWeight)).dp)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Text("  ${m.weightKg} kg" + (m.waistCm?.let { "  •  $it cm" } ?: ""))
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Dados do relógio (Health Connect)", style = MaterialTheme.typography.titleMedium)
                    if (snapshot == null) {
                        Text("Sem dados sincronizados. Ligue em Ajustes → Health Connect.")
                    } else {
                        Text("Passos hoje: " + (snapshot?.stepsToday?.toString() ?: "sem dados sincronizados"))
                        Text("Sono da última noite: " + (snapshot?.sleepLastNightMinutes?.let { "$it min" } ?: "sem dados sincronizados"))
                        Text("Peso mais recente no Health Connect: " + (snapshot?.latestWeightKg?.let { "$it kg" } ?: "sem dados sincronizados"))
                        Text("FC média hoje: " + (snapshot?.avgHeartRateBpm?.let { "$it bpm" } ?: "sem dados sincronizados"))
                        Text("Estes números são informativos e não diagnosticam nada. Se um valor parecer estranho, confira se o relógio estava no pulso e se a sincronização está ativa.", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = { vm.refreshHealth() }) { Text("Atualizar dados do relógio") }
                }
            }
        }
        items(measures.reversed()) { m ->
            Text(
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(Date(m.dateEpochMs)) +
                    " — peso: ${m.weightKg ?: "—"} kg, cintura: ${m.waistCm ?: "—"} cm"
            )
        }
    }
}
