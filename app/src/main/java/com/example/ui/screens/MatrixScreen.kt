package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PriorityQuadrant
import com.example.model.PriorityTask
import com.example.model.TaskCategory
import com.example.ui.theme.QuadrantQ1Accent
import com.example.ui.theme.QuadrantQ1Bg
import com.example.ui.theme.QuadrantQ2Accent
import com.example.ui.theme.QuadrantQ2Bg
import com.example.ui.theme.QuadrantQ3Accent
import com.example.ui.theme.QuadrantQ3Bg
import com.example.ui.theme.QuadrantQ4Accent
import com.example.ui.theme.QuadrantQ4Bg
import com.example.viewmodel.UiState
import kotlin.math.roundToInt

@Composable
fun MatrixScreen(
    tasksState: UiState<List<PriorityTask>>,
    onAddTask: (String, TaskCategory, PriorityQuadrant, String, Int) -> Unit,
    onUpdateTask: (PriorityTask, String, TaskCategory, PriorityQuadrant, String, Int) -> Unit,
    onToggleDone: (PriorityTask) -> Unit,
    onMoveQuadrant: (PriorityTask, PriorityQuadrant) -> Unit,
    onDeleteTask: (String) -> Unit,
    onFocusTask: (PriorityTask) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedQuadrant by remember { mutableStateOf<PriorityQuadrant?>(null) }
    var selectedCategory by remember { mutableStateOf<TaskCategory?>(null) }
    var showTaskSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<PriorityTask?>(null) }

    val tasks = (tasksState as? UiState.Success)?.data.orEmpty()
    val filteredTasks = tasks.filter { task ->
        (selectedQuadrant == null || task.quadrantEnum == selectedQuadrant) &&
            (selectedCategory == null || task.categoryEnum == selectedCategory)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTask = null
                    showTaskSheet = true
                },
                modifier = Modifier.testTag("add_task_fab"),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah tugas baru")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Matriks Prioritas",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Kelompokkan tugas berdasarkan tingkat penting & mendesak.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2x2 Quadrant Selector Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuadrantFilterCard(
                            quadrant = PriorityQuadrant.Q1_DO_NOW,
                            count = tasks.count { !it.done && it.quadrantEnum == PriorityQuadrant.Q1_DO_NOW },
                            selected = selectedQuadrant == PriorityQuadrant.Q1_DO_NOW,
                            onClick = {
                                selectedQuadrant = if (selectedQuadrant == PriorityQuadrant.Q1_DO_NOW) null else PriorityQuadrant.Q1_DO_NOW
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuadrantFilterCard(
                            quadrant = PriorityQuadrant.Q2_SCHEDULE,
                            count = tasks.count { !it.done && it.quadrantEnum == PriorityQuadrant.Q2_SCHEDULE },
                            selected = selectedQuadrant == PriorityQuadrant.Q2_SCHEDULE,
                            onClick = {
                                selectedQuadrant = if (selectedQuadrant == PriorityQuadrant.Q2_SCHEDULE) null else PriorityQuadrant.Q2_SCHEDULE
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuadrantFilterCard(
                            quadrant = PriorityQuadrant.Q3_DELEGATE,
                            count = tasks.count { !it.done && it.quadrantEnum == PriorityQuadrant.Q3_DELEGATE },
                            selected = selectedQuadrant == PriorityQuadrant.Q3_DELEGATE,
                            onClick = {
                                selectedQuadrant = if (selectedQuadrant == PriorityQuadrant.Q3_DELEGATE) null else PriorityQuadrant.Q3_DELEGATE
                            },
                            modifier = Modifier.weight(1f)
                        )
                        QuadrantFilterCard(
                            quadrant = PriorityQuadrant.Q4_LIMIT,
                            count = tasks.count { !it.done && it.quadrantEnum == PriorityQuadrant.Q4_LIMIT },
                            selected = selectedQuadrant == PriorityQuadrant.Q4_LIMIT,
                            onClick = {
                                selectedQuadrant = if (selectedQuadrant == PriorityQuadrant.Q4_LIMIT) null else PriorityQuadrant.Q4_LIMIT
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("Semua") },
                            modifier = Modifier.testTag("filter_category_all")
                        )
                    }
                    items(TaskCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.label) },
                            modifier = Modifier.testTag("filter_category_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            when (tasksState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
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
                    if (filteredTasks.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TaskAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "Belum ada tugas pada filter ini",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Tekan tombol + di kanan bawah untuk mencatat tugas atau rencana belajarmu.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredTasks, key = { it.id }) { task ->
                            TaskMatrixCard(
                                task = task,
                                onToggleDone = { onToggleDone(task) },
                                onMoveQuadrant = { target -> onMoveQuadrant(task, target) },
                                onEdit = {
                                    editingTask = task
                                    showTaskSheet = true
                                },
                                onDelete = { onDeleteTask(task.id) },
                                onFocus = { onFocusTask(task) }
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(64.dp)) }
        }
    }

    if (showTaskSheet) {
        TaskEditorSheet(
            initialTask = editingTask,
            defaultQuadrant = selectedQuadrant ?: PriorityQuadrant.Q1_DO_NOW,
            onDismiss = { showTaskSheet = false },
            onSave = { title, cat, quad, due, est ->
                val existing = editingTask
                if (existing == null) {
                    onAddTask(title, cat, quad, due, est)
                } else {
                    onUpdateTask(existing, title, cat, quad, due, est)
                }
                showTaskSheet = false
            }
        )
    }
}

@Composable
private fun QuadrantFilterCard(
    quadrant: PriorityQuadrant,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (accent, bg) = quadrantColors(quadrant)
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("quadrant_card_${quadrant.shortBadge.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent else bg,
        tonalElevation = if (selected) 4.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = quadrant.shortBadge,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else accent
                )
                Text(
                    text = "$count aktif",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = quadrant.title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = quadrant.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TaskMatrixCard(
    task: PriorityTask,
    onToggleDone: () -> Unit,
    onMoveQuadrant: (PriorityQuadrant) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onFocus: () -> Unit
) {
    var moveMenuExpanded by remember { mutableStateOf(false) }
    val (accent, _) = quadrantColors(task.quadrantEnum)

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.done,
                onCheckedChange = { onToggleDone() },
                modifier = Modifier.testTag("task_checkbox_${task.id}")
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = accent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = task.quadrantEnum.shortBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = task.categoryEnum.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.done) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )

                val dueInfo = if (task.dueLabel.isNotBlank()) "Tenggat: ${task.dueLabel} · " else ""
                Text(
                    text = "${dueInfo}Sesi fokus: ${task.completedPomodoros}/${task.estimatedPomodoros}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Row {
                    if (!task.done) {
                        IconButton(
                            onClick = onFocus,
                            modifier = Modifier.testTag("task_focus_button_${task.id}")
                        ) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = "Fokus pada tugas ini",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Box {
                        IconButton(
                            onClick = { moveMenuExpanded = true },
                            modifier = Modifier.testTag("task_move_button_${task.id}")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.DriveFileMove,
                                contentDescription = "Pindahkan kuadran"
                            )
                        }
                        DropdownMenu(
                            expanded = moveMenuExpanded,
                            onDismissRequest = { moveMenuExpanded = false }
                        ) {
                            PriorityQuadrant.entries.forEach { target ->
                                DropdownMenuItem(
                                    text = { Text("${target.shortBadge} · ${target.title}") },
                                    onClick = {
                                        moveMenuExpanded = false
                                        onMoveQuadrant(target)
                                    }
                                )
                            }
                        }
                    }
                }
                Row {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("task_edit_button_${task.id}")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Ubah tugas")
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("task_delete_button_${task.id}")
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus tugas",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TaskEditorSheet(
    initialTask: PriorityTask?,
    defaultQuadrant: PriorityQuadrant,
    onDismiss: () -> Unit,
    onSave: (String, TaskCategory, PriorityQuadrant, String, Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(initialTask) { mutableStateOf(initialTask?.title ?: "") }
    var category by remember(initialTask) {
        mutableStateOf(initialTask?.categoryEnum ?: TaskCategory.BELAJAR)
    }
    var quadrant by remember(initialTask) {
        mutableStateOf(initialTask?.quadrantEnum ?: defaultQuadrant)
    }
    var dueLabel by remember(initialTask) { mutableStateOf(initialTask?.dueLabel ?: "") }
    var estimatedPomodoros by remember(initialTask) {
        mutableFloatStateOf((initialTask?.estimatedPomodoros ?: 2L).toFloat())
    }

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
            Text(
                text = if (initialTask == null) "Tambah Tugas Prioritas" else "Ubah Tugas",
                style = MaterialTheme.typography.headlineMedium
            )

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 120) title = it },
                label = { Text("Judul Tugas / Materi") },
                placeholder = { Text("Misal: Ringkas Bab 3 Biologi") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            OutlinedTextField(
                value = dueLabel,
                onValueChange = { if (it.length <= 40) dueLabel = it },
                label = { Text("Tenggat (opsional)") },
                placeholder = { Text("Misal: Besok 07.00") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_due_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Kategori", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) },
                            modifier = Modifier.testTag("task_cat_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Kuadran Eisenhower", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PriorityQuadrant.entries.forEach { quad ->
                        FilterChip(
                            selected = quadrant == quad,
                            onClick = { quadrant = quad },
                            label = { Text("${quad.shortBadge} · ${quad.title}") },
                            modifier = Modifier.testTag("task_quad_${quad.shortBadge.lowercase()}")
                        )
                    }
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Estimasi Blok Fokus", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${estimatedPomodoros.roundToInt()} sesi",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = estimatedPomodoros,
                    onValueChange = { estimatedPomodoros = it },
                    valueRange = 1f..8f,
                    steps = 6,
                    modifier = Modifier.testTag("task_pomodoro_slider")
                )
            }

            Button(
                onClick = {
                    onSave(
                        title.trim(),
                        category,
                        quadrant,
                        dueLabel.trim(),
                        estimatedPomodoros.roundToInt()
                    )
                },
                enabled = title.trim().isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_task_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (initialTask == null) "Simpan Tugas" else "Perbarui Tugas")
            }
        }
    }
}

private fun quadrantColors(quadrant: PriorityQuadrant): Pair<Color, Color> = when (quadrant) {
    PriorityQuadrant.Q1_DO_NOW -> QuadrantQ1Accent to QuadrantQ1Bg
    PriorityQuadrant.Q2_SCHEDULE -> QuadrantQ2Accent to QuadrantQ2Bg
    PriorityQuadrant.Q3_DELEGATE -> QuadrantQ3Accent to QuadrantQ3Bg
    PriorityQuadrant.Q4_LIMIT -> QuadrantQ4Accent to QuadrantQ4Bg
}
