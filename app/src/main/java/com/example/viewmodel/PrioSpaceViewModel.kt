package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PrioSpaceRepository
import com.example.model.CounselingRequest
import com.example.model.CounselingStatus
import com.example.model.FocusMode
import com.example.model.FocusSession
import com.example.model.HabitAssessment
import com.example.model.MoodState
import com.example.model.PriorityQuadrant
import com.example.model.PriorityTask
import com.example.model.ProcrastinationRiskLevel
import com.example.model.ReflectionEntry
import com.example.model.TaskCategory
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class FocusTimerUiState(
    val selectedMode: FocusMode = FocusMode.KLASIK_25,
    val selectedTaskId: String = "",
    val remainingSeconds: Int = FocusMode.KLASIK_25.minutes * 60,
    val totalSeconds: Int = FocusMode.KLASIK_25.minutes * 60,
    val isRunning: Boolean = false,
    val lastCompletedMessage: String? = null
)

class PrioSpaceViewModel(
    private val repository: PrioSpaceRepository,
    private val currentUserId: String,
    initialDisplayName: String
) : ViewModel() {

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _timerState = MutableStateFlow(FocusTimerUiState())
    val timerState: StateFlow<FocusTimerUiState> = _timerState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(initialDisplayName).onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal menyiapkan profil."
            }
        }
    }

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId)
            .toUiStateFlow("observeProfile")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val tasksState: StateFlow<UiState<List<PriorityTask>>> =
        repository.observeTasks(currentUserId)
            .toUiStateFlow("observeTasks")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val assessmentsState: StateFlow<UiState<List<HabitAssessment>>> =
        repository.observeAssessments(currentUserId)
            .toUiStateFlow("observeAssessments")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val focusSessionsState: StateFlow<UiState<List<FocusSession>>> =
        repository.observeFocusSessions(currentUserId)
            .toUiStateFlow("observeFocusSessions")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val reflectionsState: StateFlow<UiState<List<ReflectionEntry>>> =
        repository.observeReflections(currentUserId)
            .toUiStateFlow("observeReflections")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val counselingState: StateFlow<UiState<List<CounselingRequest>>> =
        repository.observeCounselingRequests(currentUserId)
            .toUiStateFlow("observeCounseling")
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val todayDateKey: String get() = repository.todayDateKey()

    private fun <T> Flow<T>.toUiStateFlow(tagSuffix: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error in $tagSuffix", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Gagal memuat data."))
            }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun clearTimerCompletionMessage() {
        _timerState.update { it.copy(lastCompletedMessage = null) }
    }

    fun completeOnboarding(focusGoalMinutes: Int, taskGoal: Int) {
        val current = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            repository.updateProfile(
                displayName = current?.displayName ?: "Pelajar",
                dailyFocusGoalMinutes = focusGoalMinutes,
                dailyTaskGoal = taskGoal,
                onboardingDone = true,
                reminderEnabled = current?.reminderEnabled ?: true,
                reminderHour = current?.reminderHour?.toInt() ?: 19,
                reminderMinute = current?.reminderMinute?.toInt() ?: 30
            ).onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal menyimpan pengaturan awal."
            }
        }
    }

    fun updateProfileSettings(
        displayName: String,
        dailyFocusGoalMinutes: Int,
        dailyTaskGoal: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        val current = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            repository.updateProfile(
                displayName = displayName,
                dailyFocusGoalMinutes = dailyFocusGoalMinutes,
                dailyTaskGoal = dailyTaskGoal,
                onboardingDone = current?.onboardingDone ?: true,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            ).onSuccess {
                _actionMessage.value = "Target & pengingat tersimpan."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Gagal memperbarui profil."
            }
        }
    }

    fun addTask(
        title: String,
        category: TaskCategory,
        quadrant: PriorityQuadrant,
        dueLabel: String,
        estimatedPomodoros: Int
    ) {
        viewModelScope.launch {
            repository.addTask(title, category, quadrant, dueLabel, estimatedPomodoros)
                .onSuccess { _actionMessage.value = "Tugas ditambahkan ke ${quadrant.shortBadge}." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Gagal menambah tugas." }
        }
    }

    fun updateTask(
        task: PriorityTask,
        title: String,
        category: TaskCategory,
        quadrant: PriorityQuadrant,
        dueLabel: String,
        estimatedPomodoros: Int
    ) {
        viewModelScope.launch {
            repository.updateTask(
                taskId = task.id,
                title = title,
                category = category,
                quadrant = quadrant,
                dueLabel = dueLabel,
                estimatedPomodoros = estimatedPomodoros,
                completedPomodoros = task.completedPomodoros.toInt(),
                done = task.done
            ).onSuccess {
                _actionMessage.value = "Tugas diperbarui."
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Gagal memperbarui tugas."
            }
        }
    }

    fun toggleTaskDone(task: PriorityTask) {
        viewModelScope.launch {
            repository.toggleTaskDone(task)
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Gagal mengubah status tugas." }
        }
    }

    fun moveTaskQuadrant(task: PriorityTask, target: PriorityQuadrant) {
        viewModelScope.launch {
            repository.moveTaskQuadrant(task, target)
                .onSuccess { _actionMessage.value = "Dipindahkan ke ${target.shortBadge}." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Gagal memindahkan tugas." }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
                .onSuccess { _actionMessage.value = "Tugas dihapus." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Gagal menghapus tugas." }
        }
    }

    fun submitHabitAssessment(
        scoreStart: Int,
        scoreFocus: Int,
        scorePriority: Int,
        scoreRhythm: Int,
        mainDistraction: String
    ) {
        val avgGoodHabit = (scoreStart + scoreFocus + scorePriority + scoreRhythm) / 4
        val procrastinationScore = (100 - avgGoodHabit).coerceIn(0, 100)
        val riskLevel = when {
            procrastinationScore <= 35 -> ProcrastinationRiskLevel.TERSTRUKTUR
            procrastinationScore <= 65 -> ProcrastinationRiskLevel.SITUASIONAL
            else -> ProcrastinationRiskLevel.RAWAN_KEWALAHAN
        }
        val strategy = when (riskLevel) {
            ProcrastinationRiskLevel.TERSTRUKTUR ->
                "Pertahankan ritme 25-45 menit dan jaga waktu istirahat agar tetap seimbang."
            ProcrastinationRiskLevel.SITUASIONAL ->
                "Saat menunda muncul karena $mainDistraction, pecah tugas menjadi 1 blok Ringan 15 menit dan matikan notifikasi."
            ProcrastinationRiskLevel.RAWAN_KEWALAHAN ->
                "Fokus pada 1 tugas Q1 saja hari ini dengan mode Ringan 15 menit, lalu catat perasaan di Refleksi atau hubungi Guru BK."
        }
        viewModelScope.launch {
            repository.addAssessment(
                procrastinationScore = procrastinationScore,
                riskLevel = riskLevel,
                mainDistraction = mainDistraction,
                scoreStart = scoreStart,
                scoreFocus = scoreFocus,
                scorePriority = scorePriority,
                scoreRhythm = scoreRhythm,
                recommendedStrategy = strategy
            ).onSuccess {
                _actionMessage.value = "Hasil Radar Kebiasaan tersimpan."
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Gagal menyimpan asesmen."
            }
        }
    }

    // --- Adaptive Focus Timer ---
    fun selectFocusMode(mode: FocusMode) {
        timerJob?.cancel()
        val secs = mode.minutes * 60
        _timerState.update {
            it.copy(
                selectedMode = mode,
                totalSeconds = secs,
                remainingSeconds = secs,
                isRunning = false
            )
        }
    }

    fun selectFocusTask(taskId: String) {
        _timerState.update { it.copy(selectedTaskId = taskId) }
    }

    fun prepareFocusForTask(task: PriorityTask, recommendedMode: FocusMode? = null) {
        val mode = recommendedMode ?: _timerState.value.selectedMode
        timerJob?.cancel()
        val secs = mode.minutes * 60
        _timerState.update {
            it.copy(
                selectedMode = mode,
                selectedTaskId = task.id,
                totalSeconds = secs,
                remainingSeconds = secs,
                isRunning = false
            )
        }
    }

    fun toggleTimerRunning() {
        val current = _timerState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _timerState.update { it.copy(isRunning = false) }
        } else {
            if (current.remainingSeconds <= 0) {
                val secs = current.selectedMode.minutes * 60
                _timerState.update { it.copy(remainingSeconds = secs, totalSeconds = secs) }
            }
            _timerState.update { it.copy(isRunning = true, lastCompletedMessage = null) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_timerState.value.remainingSeconds > 0 && _timerState.value.isRunning) {
                    delay(1000L)
                    _timerState.update { state ->
                        if (state.remainingSeconds > 1) {
                            state.copy(remainingSeconds = state.remainingSeconds - 1)
                        } else {
                            state.copy(remainingSeconds = 0, isRunning = false)
                        }
                    }
                }
                if (_timerState.value.remainingSeconds == 0) {
                    completeFocusSessionInternal(_timerState.value.selectedMode.minutes)
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        val secs = _timerState.value.selectedMode.minutes * 60
        _timerState.update {
            it.copy(remainingSeconds = secs, totalSeconds = secs, isRunning = false)
        }
    }

    fun finishAndLogCurrentSession() {
        val state = _timerState.value
        val elapsedMinutes = ((state.totalSeconds - state.remainingSeconds) / 60).coerceAtLeast(1)
        timerJob?.cancel()
        viewModelScope.launch {
            completeFocusSessionInternal(elapsedMinutes)
        }
    }

    private suspend fun completeFocusSessionInternal(minutesLogged: Int) {
        val state = _timerState.value
        val tasks = (tasksState.value as? UiState.Success)?.data.orEmpty()
        val linkedTask = tasks.firstOrNull { it.id == state.selectedTaskId }
        val mode = state.selectedMode
        val resetSecs = mode.minutes * 60

        repository.logFocusSession(linkedTask, mode, minutesLogged)
            .onSuccess {
                _timerState.update {
                    it.copy(
                        isRunning = false,
                        remainingSeconds = resetSecs,
                        totalSeconds = resetSecs,
                        lastCompletedMessage = "Sesi ${mode.label} ($minutesLogged menit) tercatat!"
                    )
                }
            }
            .onFailure { err ->
                _timerState.update { it.copy(isRunning = false) }
                _actionMessage.value = err.localizedMessage ?: "Gagal mencatat sesi fokus."
            }
    }

    fun addReflection(
        moodBefore: MoodState,
        moodAfter: MoodState,
        obstacle: String,
        winNote: String
    ) {
        viewModelScope.launch {
            repository.addReflection(moodBefore, moodAfter, obstacle, winNote)
                .onSuccess { _actionMessage.value = "Refleksi hari ini tersimpan." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Gagal menyimpan refleksi." }
        }
    }

    fun deleteReflection(reflectionId: String) {
        viewModelScope.launch {
            repository.deleteReflection(reflectionId)
                .onSuccess { _actionMessage.value = "Refleksi dihapus." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Gagal menghapus refleksi." }
        }
    }

    fun submitCounselingRequest(
        topic: String,
        preferredSlot: String,
        notes: String,
        counselorName: String
    ) {
        viewModelScope.launch {
            repository.addCounselingRequest(topic, preferredSlot, notes, counselorName)
                .onSuccess { _actionMessage.value = "Permintaan konseling BK terkirim." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Gagal mengirim permintaan." }
        }
    }

    fun updateCounselingRequest(
        request: CounselingRequest,
        preferredSlot: String,
        notes: String,
        status: CounselingStatus
    ) {
        if (request.statusEnum == CounselingStatus.SELESAI) {
            _actionMessage.value = "Sesi yang sudah selesai tidak dapat diubah lagi."
            return
        }
        viewModelScope.launch {
            repository.updateCounselingRequest(request.id, preferredSlot, notes, status)
                .onSuccess { _actionMessage.value = "Status konseling diperbarui." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Gagal memperbarui konseling." }
        }
    }

    fun deleteCounselingRequest(requestId: String) {
        viewModelScope.launch {
            repository.deleteCounselingRequest(requestId)
                .onSuccess { _actionMessage.value = "Permintaan konseling dihapus." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Gagal menghapus permintaan." }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "PrioSpaceVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
