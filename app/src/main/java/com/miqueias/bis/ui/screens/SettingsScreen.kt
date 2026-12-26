package com.miqueias.bis.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import com.miqueias.bis.ui.components.BisCard

/**
 * Conteúdo de ajustes (antes era uma aba própria). Hoje vive no fim da tela
 * Plano, sem perder nenhuma função: Health Connect, instruções do Samsung
 * Health, reiniciar o plano e o aviso de saúde.
 */
@Composable
fun SettingsContent(vm: MainViewModel) {
    val context = LocalContext.current
    val available by vm.healthAvailable.collectAsState()
    val permsOk by vm.healthPermissionsOk.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(vm.health.permissions)) vm.refreshHealth() else vm.refreshHealth()
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BisCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Health Connect", style = MaterialTheme.typography.titleMedium)
                Text("Status: " + if (available) "disponível neste celular" else "não disponível / Health Connect não instalado")
                Text("Permissões: " + if (permsOk) "concedidas" else "pendentes")
                Text(
                    "O Anilha pede leitura de frequência cardíaca, passos, sono, peso e " +
                        "sessões de exercício, e escrita de sessões e peso. Ao concluir um " +
                        "treino ou corrida, ele grava a sessão no Health Connect; o peso " +
                        "registrado aqui também volta para lá.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "O plano Premium do Google Health não libera API nem escores para " +
                        "terceiros: a ponte oficial é o Health Connect. Frequência em tempo " +
                        "real e escores Premium não aparecem aqui.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = { permissionLauncher.launch(vm.health.permissions) },
                    enabled = available
                ) { Text("Conceder permissões do Health Connect") }
                Button(onClick = { vm.refreshHealth() }) { Text("Verificar status novamente") }
            }
        }
        BisCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Como ligar o relógio → Health Connect", style = MaterialTheme.typography.titleMedium)
                Text("1. Samsung Health → Configurações → Health Connect → ative a partilha de dados. No Google Health, ative a sincronização com o Health Connect nas configurações do app.")
                Text("2. No Galaxy Watch 6, confirme que o Samsung Health está sincronizando com o celular.")
                Text("3. Neste app, toque em “Conceder permissões do Health Connect” e aceite frequência cardíaca, passos, sono, peso e exercício (leitura e escrita).")
                Text("4. Aguarde alguns minutos e volte em Progresso → “Atualizar dados do relógio”.")
                Text(
                    "Se não houver dados, o app mostra “sem dados sincronizados” — ele nunca inventa valores.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://health.google.com/health-connect")))
                }) { Text("Abrir página do Health Connect") }
            }
        }
        BisCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Plano", style = MaterialTheme.typography.titleMedium)
                Text("Semana atual: ${vm.currentWeek()} de 12. Ciclo de 28/12/2026 a 21/03/2027, inaugural em 27/12.")
                Text("Sábado não tem treino. Domingo de manhã é Data Science; a corrida longa é no fim da tarde, na beira-rio.")
                OutlinedButton(onClick = { vm.resetPlan() }) { Text("Voltar ao início do ciclo (28/12/2026)") }
            }
        }
        Text(
            "Aviso: este app é uma ferramenta de organização de treino e bem-estar geral. " +
                "Não diagnostica, não prescreve tratamento e não substitui um profissional de saúde " +
                "ou de educação física. Se sentir dor no peito, tontura ou dor aguda, pare e procure atendimento.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
