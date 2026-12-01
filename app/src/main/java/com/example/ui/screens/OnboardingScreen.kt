package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PriorityQuadrant
import com.example.ui.theme.QuadrantQ1Accent
import com.example.ui.theme.QuadrantQ1Bg
import com.example.ui.theme.QuadrantQ2Accent
import com.example.ui.theme.QuadrantQ2Bg
import com.example.ui.theme.QuadrantQ3Accent
import com.example.ui.theme.QuadrantQ3Bg
import com.example.ui.theme.QuadrantQ4Accent
import com.example.ui.theme.QuadrantQ4Bg
import kotlin.math.roundToInt

@Composable
fun OnboardingScreen(
    initialFocusGoalMinutes: Int,
    initialTaskGoal: Int,
    canDismiss: Boolean,
    onDismiss: () -> Unit,
    onComplete: (focusGoalMinutes: Int, taskGoal: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (canDismiss) {
        BackHandler(onBack = onDismiss)
    }

    var focusMinutes by remember { mutableFloatStateOf(initialFocusGoalMinutes.toFloat()) }
    var taskGoal by remember { mutableFloatStateOf(initialTaskGoal.toFloat()) }
    var selectedAnswer by remember { mutableStateOf<PriorityQuadrant?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kenali Skala Prioritas",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Bedakan tugas yang benar-benar penting vs sekadar mendesak.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (canDismiss) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_onboarding_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup panduan")
                    }
                }
            }

            // 2x2 Interactive Quadrant Guide
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuadrantGuideCard(
                        badge = "Q1",
                        title = "Kerjakan Sekarang",
                        desc = "Penting & Mendesak\nContoh: Ujian besok, tugas dikumpulkan hari ini",
                        accent = QuadrantQ1Accent,
                        bg = QuadrantQ1Bg,
                        modifier = Modifier.weight(1f)
                    )
                    QuadrantGuideCard(
                        badge = "Q2",
                        title = "Jadwalkan",
                        desc = "Penting & Tidak Mendesak\nContoh: Cicil rangkuman, latihan soal rutin",
                        accent = QuadrantQ2Accent,
                        bg = QuadrantQ2Bg,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuadrantGuideCard(
                        badge = "Q3",
                        title = "Ringkas / Delegasi",
                        desc = "Kurang Penting & Mendesak\nContoh: Chat grup mendadak, titipan non-inti",
                        accent = QuadrantQ3Accent,
                        bg = QuadrantQ3Bg,
                        modifier = Modifier.weight(1f)
                    )
                    QuadrantGuideCard(
                        badge = "Q4",
                        title = "Batasi / Tunda",
                        desc = "Tidak Penting & Tidak Mendesak\nContoh: Scrolling medsos tanpa tujuan",
                        accent = QuadrantQ4Accent,
                        bg = QuadrantQ4Bg,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Interactive Practice
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = "Cek Pemahaman Cepat",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "\"Mempersiapkan materi ulangan minggu depan agar tidak sistem kebut semalam\" masuk kuadran mana?",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            PriorityQuadrant.Q1_DO_NOW to "Q1",
                            PriorityQuadrant.Q2_SCHEDULE to "Q2",
                            PriorityQuadrant.Q4_LIMIT to "Q4"
                        ).forEach { (quadrant, label) ->
                            val selected = selectedAnswer == quadrant
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedAnswer = quadrant }
                                    .testTag("onboarding_quiz_${label.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ) {
                                Text(
                                    text = "$label · ${quadrant.title.substringBefore(" ")}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                                )
                            }
                        }
                    }
                    AnimatedVisibility(visible = selectedAnswer != null) {
                        val isCorrect = selectedAnswer == PriorityQuadrant.Q2_SCHEDULE
                        Text(
                            text = if (isCorrect) {
                                "Tepat! Menyiapkan materi jauh hari adalah Q2 (Penting & Tidak Mendesak) yang paling ampuh mencegah panik."
                            } else {
                                "Hampir! Karena ulangannya masih minggu depan (belum mendesak, tapi penting), ini masuk Q2 (Jadwalkan)."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCorrect) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            }
                        )
                    }
                }
            }

            // Initial Goals
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Tetapkan Target Harianmu",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Target Waktu Fokus", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${focusMinutes.roundToInt()} menit/hari",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = focusMinutes,
                            onValueChange = { focusMinutes = it },
                            valueRange = 15f..180f,
                            steps = 10,
                            modifier = Modifier.testTag("onboarding_focus_slider")
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Target Tugas Selesai", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${taskGoal.roundToInt()} tugas/hari",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Slider(
                            value = taskGoal,
                            onValueChange = { taskGoal = it },
                            valueRange = 1f..10f,
                            steps = 8,
                            modifier = Modifier.testTag("onboarding_task_slider")
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onComplete(focusMinutes.roundToInt(), taskGoal.roundToInt())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("complete_onboarding_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "Mulai Gunakan PrioSpace",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun QuadrantGuideCard(
    badge: String,
    title: String,
    desc: String,
    accent: androidx.compose.ui.graphics.Color,
    bg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = accent,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = accent
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
