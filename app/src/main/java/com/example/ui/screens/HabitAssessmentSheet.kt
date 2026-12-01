package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HabitRadarChart(
    scoreStart: Int,
    scoreFocus: Int,
    scorePriority: Int,
    scoreRhythm: Int,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(168.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.40f
            val angles = listOf(-90.0, 0.0, 90.0, 180.0).map { Math.toRadians(it) }
            val values = listOf(
                scoreStart.coerceIn(0, 100) / 100f,
                scoreFocus.coerceIn(0, 100) / 100f,
                scorePriority.coerceIn(0, 100) / 100f,
                scoreRhythm.coerceIn(0, 100) / 100f
            )

            // Concentric diamonds
            listOf(0.33f, 0.66f, 1.0f).forEach { factor ->
                val ringPath = Path()
                angles.forEachIndexed { idx, angle ->
                    val pt = Offset(
                        x = center.x + (radius * factor * cos(angle)).toFloat(),
                        y = center.y + (radius * factor * sin(angle)).toFloat()
                    )
                    if (idx == 0) ringPath.moveTo(pt.x, pt.y) else ringPath.lineTo(pt.x, pt.y)
                }
                ringPath.close()
                drawPath(path = ringPath, color = outlineColor, style = Stroke(width = 2f))
            }

            // Axes
            angles.forEach { angle ->
                val end = Offset(
                    x = center.x + (radius * cos(angle)).toFloat(),
                    y = center.y + (radius * sin(angle)).toFloat()
                )
                drawLine(color = outlineColor, start = center, end = end, strokeWidth = 2f)
            }

            // Data polygon
            val dataPath = Path()
            val points = angles.mapIndexed { idx, angle ->
                val v = values[idx].coerceAtLeast(0.1f)
                Offset(
                    x = center.x + (radius * v * cos(angle)).toFloat(),
                    y = center.y + (radius * v * sin(angle)).toFloat()
                )
            }
            points.forEachIndexed { idx, pt ->
                if (idx == 0) dataPath.moveTo(pt.x, pt.y) else dataPath.lineTo(pt.x, pt.y)
            }
            dataPath.close()
            drawPath(path = dataPath, color = secondaryColor.copy(alpha = 0.28f))
            drawPath(path = dataPath, color = primaryColor, style = Stroke(width = 4f))

            points.forEach { pt ->
                drawCircle(color = primaryColor, radius = 6f, center = pt)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitAssessmentSheet(
    onDismiss: () -> Unit,
    onSubmit: (
        scoreStart: Int,
        scoreFocus: Int,
        scorePriority: Int,
        scoreRhythm: Int,
        mainDistraction: String
    ) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var scoreStart by remember { mutableFloatStateOf(60f) }
    var scoreFocus by remember { mutableFloatStateOf(55f) }
    var scorePriority by remember { mutableFloatStateOf(65f) }
    var scoreRhythm by remember { mutableFloatStateOf(55f) }

    val distractionOptions = listOf(
        "Gawai & Media Sosial",
        "Tugas Terasa Terlalu Berat",
        "Lingkungan Berisik",
        "Lelah / Mengantuk",
        "Bingung Mulai Dari Mana"
    )
    var selectedDistraction by remember { mutableStateOf(distractionOptions.first()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Radar Kebiasaan Belajar",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "Nilai kondisimu minggu ini (0 = sangat sulit, 100 = sangat terjaga).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_assessment_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup asesmen")
                }
            }

            AssessmentSliderItem(
                title = "1. Memulai Tugas Tanpa Menunda",
                value = scoreStart,
                onValueChange = { scoreStart = it },
                tag = "slider_start"
            )
            AssessmentSliderItem(
                title = "2. Menahan Diri dari Distraksi Gawai",
                value = scoreFocus,
                onValueChange = { scoreFocus = it },
                tag = "slider_focus"
            )
            AssessmentSliderItem(
                title = "3. Memilah Tugas Penting vs Mendesak",
                value = scorePriority,
                onValueChange = { scorePriority = it },
                tag = "slider_priority"
            )
            AssessmentSliderItem(
                title = "4. Konsistensi Jam Belajar Harian",
                value = scoreRhythm,
                onValueChange = { scoreRhythm = it },
                tag = "slider_rhythm"
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Pemicu Menunda Terbesar Saat Ini",
                    style = MaterialTheme.typography.titleMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    distractionOptions.forEach { option ->
                        FilterChip(
                            selected = selectedDistraction == option,
                            onClick = { selectedDistraction = option },
                            label = { Text(option) },
                            modifier = Modifier.testTag("distraction_chip_${option.take(8).lowercase()}")
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    onSubmit(
                        scoreStart.roundToInt(),
                        scoreFocus.roundToInt(),
                        scorePriority.roundToInt(),
                        scoreRhythm.roundToInt(),
                        selectedDistraction
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_assessment_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Simpan & Lihat Rekomendasi")
            }
        }
    }
}

@Composable
private fun AssessmentSliderItem(
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    tag: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(
                text = "${value.roundToInt()}/100",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 10f..100f,
            steps = 8,
            modifier = Modifier.testTag(tag)
        )
    }
}
