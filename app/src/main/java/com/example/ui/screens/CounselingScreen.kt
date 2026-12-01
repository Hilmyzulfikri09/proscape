package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CounselingRequest
import com.example.model.CounselingStatus
import com.example.model.HabitAssessment
import com.example.viewmodel.UiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CounselingScreen(
    counselingState: UiState<List<CounselingRequest>>,
    assessmentsState: UiState<List<HabitAssessment>>,
    onSubmitRequest: (topic: String, preferredSlot: String, notes: String, counselorName: String) -> Unit,
    onUpdateStatus: (CounselingRequest, String, String, CounselingStatus) -> Unit,
    onDeleteRequest: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val topicOptions = listOf(
        "Prokrastinasi Akademik",
        "Mengatur Waktu & Ekskul",
        "Kecemasan Ujian",
        "Motivasi & Fokus Belajar"
    )
    var selectedTopic by remember { mutableStateOf(topicOptions.first()) }
    var counselorName by remember { mutableStateOf("Guru BK") }
    var preferredSlot by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val latestAssessment = (assessmentsState as? UiState.Success)?.data?.firstOrNull()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Akses Konseling Guru BK",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Ruang aman & rahasia untuk berdiskusi saat beban belajar terasa berat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Image(
                painter = painterResource(id = R.drawable.img_counseling_banner),
                contentDescription = "Ilustrasi ruang aman konseling Guru BK",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp)
                    .clip(RoundedCornerShape(22.dp)),
                contentScale = ContentScale.Crop
            )
        }

        // Request Form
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
                            Icons.Rounded.SupportAgent,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Ajukan Jadwal Konseling", style = MaterialTheme.typography.titleLarge)
                    }

                    Text("Topik Diskusi", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        topicOptions.forEach { topic ->
                            FilterChip(
                                selected = selectedTopic == topic,
                                onClick = { selectedTopic = topic },
                                label = { Text(topic) },
                                modifier = Modifier.testTag("counseling_topic_${topic.take(6).lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = counselorName,
                        onValueChange = { if (it.length <= 80) counselorName = it },
                        label = { Text("Nama Guru BK") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("counselor_name_input")
                    )

                    OutlinedTextField(
                        value = preferredSlot,
                        onValueChange = { if (it.length <= 80) preferredSlot = it },
                        label = { Text("Jadwal yang Diinginkan") },
                        placeholder = { Text("Misal: Rabu, 10.00 WIB (Jam Istirahat)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("counseling_slot_input")
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { if (it.length <= 500) notes = it },
                        label = { Text("Cerita Singkat / Konteks (opsional)") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("counseling_notes_input")
                    )

                    if (latestAssessment != null) {
                        TextButton(
                            onClick = {
                                val summary = "Hasil Radar Kebiasaan: ${latestAssessment.riskLevelEnum.label} " +
                                    "(Skor ${latestAssessment.procrastinationScore}/100, Pemicu: ${latestAssessment.mainDistraction})."
                                notes = if (notes.isBlank()) summary else "$notes\n$summary".take(500)
                            },
                            modifier = Modifier.testTag("attach_radar_summary_button")
                        ) {
                            Text("+ Lampirkan Ringkasan Radar Kebiasaan")
                        }
                    }

                    Button(
                        onClick = {
                            onSubmitRequest(selectedTopic, preferredSlot, notes, counselorName)
                            preferredSlot = ""
                            notes = ""
                        },
                        enabled = preferredSlot.trim().isNotEmpty() && counselorName.trim().isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_counseling_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Kirim Permintaan Konseling")
                    }
                }
            }
        }

        item {
            Text(
                text = "Riwayat Pengajuan Konseling",
                style = MaterialTheme.typography.titleLarge
            )
        }

        when (counselingState) {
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
                        text = counselingState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            is UiState.Success -> {
                val requests = counselingState.data
                if (requests.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Belum ada pengajuan konseling. Kamu bisa menjadwalkan sesi kapan saja saat butuh pendampingan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(requests, key = { it.id }) { req ->
                        val statusColor = when (req.statusEnum) {
                            CounselingStatus.MENUNGGU -> MaterialTheme.colorScheme.tertiaryContainer
                            CounselingStatus.TERJADWAL -> MaterialTheme.colorScheme.primaryContainer
                            CounselingStatus.SELESAI -> MaterialTheme.colorScheme.secondaryContainer
                        }
                        val onStatusColor = when (req.statusEnum) {
                            CounselingStatus.MENUNGGU -> MaterialTheme.colorScheme.onTertiaryContainer
                            CounselingStatus.TERJADWAL -> MaterialTheme.colorScheme.onPrimaryContainer
                            CounselingStatus.SELESAI -> MaterialTheme.colorScheme.onSecondaryContainer
                        }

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
                                        color = statusColor,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = req.statusEnum.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = onStatusColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteRequest(req.id) },
                                        modifier = Modifier.testTag("delete_counseling_${req.id}")
                                    ) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Hapus pengajuan",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                Text(
                                    text = req.topic,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${req.counselorName} · ${req.preferredSlot}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (req.notes.isNotBlank()) {
                                    Text(
                                        text = req.notes,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (req.statusEnum != CounselingStatus.SELESAI) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (req.statusEnum == CounselingStatus.MENUNGGU) {
                                            OutlinedButton(
                                                onClick = {
                                                    onUpdateStatus(
                                                        req,
                                                        req.preferredSlot,
                                                        req.notes,
                                                        CounselingStatus.TERJADWAL
                                                    )
                                                },
                                                modifier = Modifier.testTag("mark_scheduled_${req.id}")
                                            ) {
                                                Text("Tandai Terjadwal")
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                onUpdateStatus(
                                                    req,
                                                    req.preferredSlot,
                                                    req.notes,
                                                    CounselingStatus.SELESAI
                                                )
                                            },
                                            modifier = Modifier.testTag("mark_done_counseling_${req.id}")
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Selesai")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
