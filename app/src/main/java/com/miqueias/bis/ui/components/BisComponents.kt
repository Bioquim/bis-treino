package com.miqueias.bis.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Card padrão do app: superfície branca, cantos grandes, sem borda cinza chapada. */
@Composable
fun BisCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        content = { content() }
    )
}

data class SegmentedOption(val label: String, val icon: ImageVector? = null)

/**
 * Controle segmentado estilo o do alvo (fundo cinza arredondado, opção
 * selecionada em pílula branca). Usado nas abas de Progresso e em Aparência.
 */
@Composable
fun SegmentedControl(
    options: List<SegmentedOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onSelect(index) },
                    shape = RoundedCornerShape(24.dp),
                    color = if (selected) MaterialTheme.colorScheme.surface
                    else Color.Transparent,
                    shadowElevation = if (selected) 2.dp else 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        option.icon?.let {
                            Icon(
                                it,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            option.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

data class MuscleStyle(val icon: ImageVector, val tint: Color)

/** Ícone e cor do grupo muscular — o quadrado colorido da lista de exercícios. */
fun muscleStyle(muscle: String): MuscleStyle = when {
    muscle.contains("Costas") -> MuscleStyle(Icons.Filled.DirectionsRun, Color(0xFF2E5AAC))
    muscle.contains("Peito") -> MuscleStyle(Icons.Filled.FitnessCenter, Color(0xFFB3261E))
    muscle.contains("Ombros") -> MuscleStyle(Icons.Filled.FitnessCenter, Color(0xFF8A6D1B))
    muscle.contains("Bíceps") -> MuscleStyle(Icons.Filled.FitnessCenter, Color(0xFF6A4FA3))
    muscle.contains("Tríceps") -> MuscleStyle(Icons.Filled.FitnessCenter, Color(0xFF0F6B5C))
    muscle.contains("Pernas") || muscle.contains("Glúteos") ->
        MuscleStyle(Icons.Filled.DirectionsRun, Color(0xFF3E7A2E))
    muscle.contains("Core") -> MuscleStyle(Icons.Filled.SelfImprovement, Color(0xFF9A5B0B))
    muscle.contains("Resistência") -> MuscleStyle(Icons.Filled.Bolt, Color(0xFFB25A00))
    else -> MuscleStyle(Icons.Filled.FitnessCenter, Color(0xFF6E675F))
}

/** Quadrado arredondado com o ícone do grupo muscular. */
@Composable
fun MuscleTile(muscle: String, modifier: Modifier = Modifier) {
    val style = muscleStyle(muscle)
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(style.tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(style.icon, contentDescription = muscle, tint = style.tint, modifier = Modifier.size(28.dp))
    }
}

/**
 * Gráfico de barras das 12 semanas (Progresso): valores por semana, com a
 * semana atual destacada. Sem valor registrado, a barra fica só um traço.
 */
@Composable
fun WeekBarChartCard(
    title: String,
    values: List<Float>,
    currentWeek: Int,
    barColor: Color,
    highlightColor: Color,
    modifier: Modifier = Modifier
) {
    val max = values.maxOrNull() ?: 0f
    BisCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                values.forEachIndexed { index, value ->
                    val isCurrent = index + 1 == currentWeek
                    val heightFraction = if (max > 0f) value / max else 0f
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height((8 + heightFraction * 96).dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        value > 0f && isCurrent -> highlightColor
                                        value > 0f -> barColor
                                        isCurrent -> highlightColor.copy(alpha = 0.45f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "${index + 1}",
                            fontSize = 11.sp,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/** Bolinha com a cor do grupo muscular (usada nos chips de filtro). */
@Composable
fun MuscleDot(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(color)
    )
}
