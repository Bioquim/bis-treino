package com.miqueias.bis.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import com.miqueias.bis.ui.MainViewModel

@Composable
fun SettingsScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val available by vm.healthAvailable.collectAsState()
    val permsOk by vm.healthPermissionsOk.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(vm.health.permissions)) vm.refreshHealth() else vm.refreshHealth()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Ajustes e sincronização", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Health Connect", style = MaterialTheme.typography.titleMedium)
                    Text("Status: " + if (available) "disponível neste celular" else "não disponível / Health Connect não instalado")
                    Text("Permissões: " + if (permsOk) "concedidas" else "pendentes")
                    Text(
                        "O app pede leitura de frequência cardíaca, passos, sono e peso, " +
                            "e leitura/escrita de sessões de exercício. Ao concluir um treino, " +
                            "ele grava a sessão no Health Connect.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = { permissionLauncher.launch(vm.health.permissions) },
                        enabled = available
                    ) { Text("Conceder permissões do Health Connect") }
                    Button(onClick = { vm.refreshHealth() }) { Text("Verificar status novamente") }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Como ligar Samsung Health → Health Connect", style = MaterialTheme.typography.titleMedium)
                    Text("1. No celular, abra o Samsung Health → Configurações → Health Connect → ative a partilha de dados.")
                    Text("2. No Galaxy Watch 6, confirme que o Samsung Health está sincronizando com o celular.")
                    Text("3. Neste app, toque em “Conceder permissões do Health Connect” e aceite frequência cardíaca, passos, sono, peso e exercício.")
                    Text("4. Aguarde alguns minutos e volte em Progresso → “Atualizar dados do relógio”.")
                    Text("Não há SDK público do Samsung Health para escrita: por isso o sync usa o Health Connect como ponte. Se não houver dados, o app mostra “sem dados sincronizados” — ele nunca inventa valores.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://health.google.com/health-connect")))
                    }) { Text("Abrir página do Health Connect") }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Plano", style = MaterialTheme.typography.titleMedium)
                    Text("Semana atual: ${vm.currentWeek()} de 12. Início guardado no app.")
                    Text("Sábado não tem treino (dia de guarda). Domingo 9h–11h é Data Science.")
                    OutlinedButton(onClick = { vm.resetPlan() }) { Text("Reiniciar as 12 semanas a partir de hoje") }
                }
            }
        }
        item {
            Text(
                "Aviso: este app é uma ferramenta de organização de treino e bem-estar geral. " +
                    "Não diagnostica, não prescreve tratamento e não substitui um profissional de saúde " +
                    "ou de educação física. Se sentir dor no peito, tontura ou dor aguda, pare e procure atendimento.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
