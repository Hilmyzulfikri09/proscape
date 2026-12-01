package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.MoodState
import com.example.model.ReflectionEntry
import com.example.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReflectionScreen(
    reflectionsState: UiState<List<ReflectionEntry>>,
    onSaveReflection: (MoodState, MoodState, String, String) -> Unit,
    onDeleteReflection: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var moodBefore by remember { mutableStateOf(MoodState.CEMAS) }
    var moodAfter by remember { mutableStateOf(MoodState.TENANG) }
    var obstacle by remember { mutableStateOf("") }
    var winNote by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Jurnal Refleksi & Emosi",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Amati perubahan perasaanmu sebelum dan sesudah belajar, tanpa menghakimi diri sendiri.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Reflection Composer Card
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.SelfImprovement,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Check-In Hari Ini", style = MaterialTheme.typography.titleLarge)
                    }

                    Text("Perasaan Sebelum Mulai", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MoodState.entries.forEach { mood ->
                            FilterChip(
                                selected = moodBefore == mood,
                                onClick = { moodBefore = mood },
                                label = { Text("${mood.emoji} ${mood.label}") },
                                modifier = Modifier.testTag("mood_before_${mood.name.lowercase()}")
                            )
                        }
                    }

                    Text("Perasaan Sesudah Sesi", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MoodState.entries.forEach { mood ->
                            FilterChip(
                                selected = moodAfter == mood,
                                onClick = { moodAfter = mood },
                                label = { Text("${mood.emoji} ${mood.label}") },
                                modifier = Modifier.testTag("mood_after_${mood.name.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = obstacle,
                        onValueChange = { if (it.length <= 400) obstacle = it },
                        label = { Text("Hambatan / Distraksi (opsional)") },
                        placeholder = { Text("Misal: Tergoda buka chat grup saat istirahat") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reflection_obstacle_input")
                    )

                    OutlinedTextField(
                        value = winNote,
                        onValueChange = { if (it.length <= 400) winNote = it },
                        label = { Text("Kemenangan Kecil / Hal Positif Hari Ini") },
                        placeholder = { Text("Misal: Berhasil mulai belajar 15 menit meski awalnya malas") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reflection_win_input")
                    )

                    Button(
                        onClick = {
                            onSaveReflection(moodBefore, moodAfter, obstacle, winNote)
                            obstacle = ""
                            winNote = ""
                        },
                        enabled = winNote.trim().isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_reflection_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Simpan Refleksi")
                    }
                }
            }
        }

        item {
            Text(
                text = "Catatan Refleksi Sebelumnya",
                style = MaterialTheme.typography.titleLarge
            )
        }

        when (reflectionsState) {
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
                        text = reflectionsState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            is UiState.Success -> {
                val entries = reflectionsState.data
                if (entries.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Belum ada catatan refleksi. Mulailah menulis satu hal kecil yang berhasil kamu lakukan hari ini.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(entries, key = { it.id }) { entry ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "${entry.moodBeforeEnum.emoji} ${entry.moodBeforeEnum.label} → ${entry.moodAfterEnum.emoji} ${entry.moodAfterEnum.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = entry.dateKey,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        IconButton(
                                            onClick = { onDeleteReflection(entry.id) },
                                            modifier = Modifier.testTag("delete_reflection_${entry.id}")
                                        ) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Hapus refleksi",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = entry.winNote,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }

                                if (entry.obstacle.isNotBlank()) {
                                    Text(
                                        text = "Hambatan: ${entry.obstacle}",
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
    }
}
