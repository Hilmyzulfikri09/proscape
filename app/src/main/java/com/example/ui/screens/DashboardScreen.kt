package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.FocusMode
import com.example.model.FocusSession
import com.example.model.HabitAssessment
import com.example.model.PriorityQuadrant
import com.example.model.PriorityTask
import com.example.model.ProcrastinationRiskLevel
import com.example.model.ReflectionEntry
import com.example.model.UserProfile
import com.example.ui.theme.QuadrantQ1Accent
import com.example.ui.theme.QuadrantQ1Bg
import com.example.ui.theme.QuadrantQ2Accent
import com.example.ui.theme.QuadrantQ2Bg
import com.example.viewmodel.UiState

@Composable
fun DashboardScreen(
    profileState: UiState<UserProfile?>,
    tasksState: UiState<List<PriorityTask>>,
    assessmentsState: UiState<List<HabitAssessment>>,
    sessionsState: UiState<List<FocusSession>>,
    reflectionsState: UiState<List<ReflectionEntry>>,
    todayDateKey: String,
    onOpenProfileDialog: () -> Unit,
    onOpenAssessmentSheet: () -> Unit,
    onOpenMatrixTab: () -> Unit,
    onStartFocusForTask: (PriorityTask, FocusMode) -> Unit,
    onOpenReflectionTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = (profileState as? UiState.Success)?.data
    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val assessments = (assessmentsState as? UiState.Success)?.data.orEmpty()
    val sessions = (sessionsState as? UiState.Success)?.data.orEmpty()
    val reflections = (reflectionsState as? UiState.Success)?.data.orEmpty()

    val todaySessions = sessions.filter { it.dateKey == todayDateKey }
    val focusMinutesToday = todaySessions
        .filter { it.modeEnum != FocusMode.ISTIRAHAT_5 }
        .sumOf { it.durationMinutes.toInt() }
    val completedTasksCount = tasks.count { it.done }
    val focusGoal = (profile?.dailyFocusGoalMinutes ?: 60L).toInt().coerceAtLeast(15)
    val taskGoal = (profile?.dailyTaskGoal ?: 4L).toInt().coerceAtLeast(1)

    val latestAssessment = assessments.firstOrNull()
    val priorityTasks = tasks
        .filter { !it.done && (it.quadrantEnum == PriorityQuadrant.Q1_DO_NOW || it.quadrantEnum == PriorityQuadrant.Q2_SCHEDULE) }
        .sortedBy { if (it.quadrantEnum == PriorityQuadrant.Q1_DO_NOW) 0 else 1 }
        .take(4)

    val hasReflectionToday = reflections.any { it.dateKey == todayDateKey }
    val recommendedMode = if (latestAssessment?.riskLevelEnum == ProcrastinationRiskLevel.RAWAN_KEWALAHAN) {
        FocusMode.RINGAN_15
    } else {
        FocusMode.KLASIK_25
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, ${profile?.displayName ?: "Pelajar"}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Fokus langkah kecil hari ini, satu blok pada satu waktu.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    IconButton(
                        onClick = onOpenProfileDialog,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("profile_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Profil dan target belajar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Daily Reflection Reminder Banner
        if (profile?.reminderEnabled == true && !hasReflectionToday) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Refleksi Harian Menunggu",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = String.format(
                                    "Pengingat aktif pukul %02d.%02d WIB. Sempatkan cek emosi & kemajuanmu.",
                                    profile.reminderHour.toInt(),
                                    profile.reminderMinute.toInt()
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        FilledTonalButton(
                            onClick = onOpenReflectionTab,
                            modifier = Modifier.testTag("reminder_open_reflection_button")
                        ) {
                            Text("Isi")
                        }
                    }
                }
            }
        }

        // Daily Goals Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Progres Harian",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GoalProgressMiniCard(
                            icon = Icons.Rounded.Timer,
                            label = "Menit Fokus",
                            valueText = "$focusMinutesToday / $focusGoal mnt",
                            progress = (focusMinutesToday.toFloat() / focusGoal).coerceIn(0f, 1f),
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        GoalProgressMiniCard(
                            icon = Icons.Rounded.TaskAlt,
                            label = "Tugas Selesai",
                            valueText = "$completedTasksCount / $taskGoal tugas",
                            progress = (completedTasksCount.toFloat() / taskGoal).coerceIn(0f, 1f),
                            accentColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Radar Kebiasaan Prokrastinasi Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoGraph,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Radar Kebiasaan",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenAssessmentSheet,
                            modifier = Modifier.testTag("open_habit_assessment_button")
                        ) {
                            Text(if (latestAssessment == null) "Mulai Cek" else "Cek Ulang")
                        }
                    }

                    when {
                        assessmentsState is UiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        assessmentsState is UiState.Error -> {
                            Text(
                                text = assessmentsState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        latestAssessment == null -> {
                            Text(
                                text = "Ikuti mini-asesmen 1 menit untuk melihat pola menunda dan strategi fokus yang paling pas untukmu.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onOpenAssessmentSheet,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("start_first_assessment_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Jalankan Mini-Asesmen Sekarang")
                            }
                        }
                        else -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                HabitRadarChart(
                                    scoreStart = latestAssessment.scoreStart.toInt(),
                                    scoreFocus = latestAssessment.scoreFocus.toInt(),
                                    scorePriority = latestAssessment.scorePriority.toInt(),
                                    scoreRhythm = latestAssessment.scoreRhythm.toInt()
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${latestAssessment.riskLevelEnum.label} · Skor ${latestAssessment.procrastinationScore}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = "Pemicu: ${latestAssessment.mainDistraction}",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        text = latestAssessment.recommendedStrategy,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Top Priorities Today
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Prioritas Utama (Q1 & Q2)",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedButton(
                    onClick = onOpenMatrixTab,
                    modifier = Modifier.testTag("dashboard_view_matrix_button")
                ) {
                    Text("Lihat Matriks")
                }
            }
        }

        when (tasksState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(
                        text = tasksState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            is UiState.Success -> {
                if (priorityTasks.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircleOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Belum ada tugas Q1/Q2 aktif",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Tambahkan tugas di tab Matriks untuk menyusun prioritas belajarmu.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(priorityTasks, key = { it.id }) { task ->
                        val isQ1 = task.quadrantEnum == PriorityQuadrant.Q1_DO_NOW
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isQ1) QuadrantQ1Bg else QuadrantQ2Bg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = if (isQ1) QuadrantQ1Accent else QuadrantQ2Accent,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = task.quadrantEnum.shortBadge,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val dueText = if (task.dueLabel.isNotBlank()) " · ${task.dueLabel}" else ""
                                    Text(
                                        text = "${task.categoryEnum.label}$dueText",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { onStartFocusForTask(task, recommendedMode) },
                                    modifier = Modifier.testTag("dashboard_focus_task_${task.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Fokus")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalProgressMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    valueText: String,
    progress: Float,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        }
    }
}
