package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.UserProfile
import kotlin.math.roundToInt

@Composable
fun ProfileGoalDialog(
    profile: UserProfile?,
    onDismiss: () -> Unit,
    onSave: (
        displayName: String,
        focusGoalMinutes: Int,
        taskGoal: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) -> Unit,
    onReopenOnboarding: () -> Unit,
    onSignOut: () -> Unit
) {
    var displayName by remember(profile) { mutableStateOf(profile?.displayName ?: "Pelajar") }
    var focusGoal by remember(profile) { mutableFloatStateOf((profile?.dailyFocusGoalMinutes ?: 60L).toFloat()) }
    var taskGoal by remember(profile) { mutableFloatStateOf((profile?.dailyTaskGoal ?: 4L).toFloat()) }
    var reminderEnabled by remember(profile) { mutableStateOf(profile?.reminderEnabled ?: true) }
    var reminderHour by remember(profile) { mutableIntStateOf((profile?.reminderHour ?: 19L).toInt()) }
    val reminderMinute = (profile?.reminderMinute ?: 30L).toInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Profil & Target Belajar", style = MaterialTheme.typography.headlineMedium)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { if (it.length <= 80) displayName = it },
                    label = { Text("Nama Panggilan") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Target Fokus Harian", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${focusGoal.roundToInt()} menit",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = focusGoal,
                        onValueChange = { focusGoal = it },
                        valueRange = 15f..240f,
                        steps = 14,
                        modifier = Modifier.testTag("profile_focus_slider")
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Target Tugas Harian", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${taskGoal.roundToInt()} tugas",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Slider(
                        value = taskGoal,
                        onValueChange = { taskGoal = it },
                        valueRange = 1f..12f,
                        steps = 10,
                        modifier = Modifier.testTag("profile_task_slider")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pengingat Refleksi Harian", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = if (reminderEnabled) {
                                String.format("Aktif pukul %02d.%02d WIB", reminderHour, reminderMinute)
                            } else {
                                "Nonaktif"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { reminderEnabled = it },
                        modifier = Modifier.testTag("reminder_switch")
                    )
                }

                if (reminderEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(18, 19, 20, 21).forEach { hr ->
                            OutlinedButton(
                                onClick = { reminderHour = hr },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = if (reminderHour == hr) {
                                    ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                } else {
                                    ButtonDefaults.outlinedButtonColors()
                                }
                            ) {
                                Text("$hr:30", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                HorizontalDivider()

                OutlinedButton(
                    onClick = onReopenOnboarding,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reopen_onboarding_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.School, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Buka Panduan Skala Prioritas")
                }

                Button(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Keluar Akun Google")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        displayName.ifBlank { "Pelajar" },
                        focusGoal.roundToInt(),
                        taskGoal.roundToInt(),
                        reminderEnabled,
                        reminderHour,
                        reminderMinute
                    )
                },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_profile_button")
            ) {
                Text("Batal")
            }
        }
    )
}
