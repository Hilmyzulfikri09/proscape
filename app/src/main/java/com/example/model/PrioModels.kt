package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TaskCategory(val label: String) {
    BELAJAR("Belajar"),
    TUGAS("Tugas"),
    EKSKUL("Ekskul"),
    PRIBADI("Pribadi");

    companion object {
        fun fromRaw(raw: String): TaskCategory =
            entries.firstOrNull { it.name == raw } ?: BELAJAR
    }
}

enum class PriorityQuadrant(val title: String, val subtitle: String, val shortBadge: String) {
    Q1_DO_NOW("Kerjakan Sekarang", "Penting & Mendesak", "Q1"),
    Q2_SCHEDULE("Jadwalkan", "Penting & Tidak Mendesak", "Q2"),
    Q3_DELEGATE("Delegasikan / Ringkas", "Tidak Penting & Mendesak", "Q3"),
    Q4_LIMIT("Batasi / Tunda", "Tidak Penting & Tidak Mendesak", "Q4");

    companion object {
        fun fromRaw(raw: String): PriorityQuadrant =
            entries.firstOrNull { it.name == raw } ?: Q1_DO_NOW
    }
}

enum class ProcrastinationRiskLevel(val label: String, val summary: String) {
    TERSTRUKTUR("Terstruktur", "Kebiasaan belajarmu sudah cukup terarah dan konsisten."),
    SITUASIONAL("Situasional", "Kadang menunda saat tugas terasa berat atau distraksi muncul."),
    RAWAN_KEWALAHAN("Rawan Kewalahan", "Mudah kewalahan dan menunda. Mulai dari langkah kecil 15 menit.");

    companion object {
        fun fromRaw(raw: String): ProcrastinationRiskLevel =
            entries.firstOrNull { it.name == raw } ?: SITUASIONAL
    }
}

enum class FocusMode(val label: String, val minutes: Int, val description: String) {
    RINGAN_15("Ringan 15m", 15, "Cocok saat mulai terasa berat atau menunda"),
    KLASIK_25("Klasik 25m", 25, "Ritme fokus Pomodoro seimbang"),
    MENDALAM_45("Mendalam 45m", 45, "Fokus panjang untuk materi kompleks"),
    ISTIRAHAT_5("Istirahat 5m", 5, "Jeda napas & peregangan singkat");

    companion object {
        fun fromRaw(raw: String): FocusMode =
            entries.firstOrNull { it.name == raw } ?: KLASIK_25
    }
}

enum class MoodState(val label: String, val emoji: String) {
    TENANG("Tenang", "😌"),
    SEMANGAT("Semangat", "✨"),
    CEMAS("Cemas", "😟"),
    LELAH("Lelah", "😴"),
    KEWALAHAN("Kewalahan", "😵‍💫");

    companion object {
        fun fromRaw(raw: String): MoodState =
            entries.firstOrNull { it.name == raw } ?: TENANG
    }
}

enum class CounselingStatus(val label: String) {
    MENUNGGU("Menunggu"),
    TERJADWAL("Terjadwal"),
    SELESAI("Selesai");

    companion object {
        fun fromRaw(raw: String): CounselingStatus =
            entries.firstOrNull { it.name == raw } ?: MENUNGGU
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val displayName: String = "Pelajar",
    val dailyFocusGoalMinutes: Long = 60L,
    val dailyTaskGoal: Long = 4L,
    val onboardingDone: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderHour: Long = 19L,
    val reminderMinute: Long = 30L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PriorityTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = TaskCategory.BELAJAR.name,
    val quadrant: String = PriorityQuadrant.Q1_DO_NOW.name,
    val dueLabel: String = "",
    val estimatedPomodoros: Long = 2L,
    val completedPomodoros: Long = 0L,
    val done: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: TaskCategory get() = TaskCategory.fromRaw(category)
    val quadrantEnum: PriorityQuadrant get() = PriorityQuadrant.fromRaw(quadrant)
}

@Keep
@IgnoreExtraProperties
data class HabitAssessment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val procrastinationScore: Long = 50L,
    val riskLevel: String = ProcrastinationRiskLevel.SITUASIONAL.name,
    val mainDistraction: String = "",
    val scoreStart: Long = 50L,
    val scoreFocus: Long = 50L,
    val scorePriority: Long = 50L,
    val scoreRhythm: Long = 50L,
    val recommendedStrategy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val riskLevelEnum: ProcrastinationRiskLevel get() = ProcrastinationRiskLevel.fromRaw(riskLevel)
}

@Keep
@IgnoreExtraProperties
data class FocusSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val taskId: String = "",
    val taskTitle: String = "",
    val mode: String = FocusMode.KLASIK_25.name,
    val durationMinutes: Long = 25L,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val modeEnum: FocusMode get() = FocusMode.fromRaw(mode)
}

@Keep
@IgnoreExtraProperties
data class ReflectionEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val moodBefore: String = MoodState.CEMAS.name,
    val moodAfter: String = MoodState.TENANG.name,
    val obstacle: String = "",
    val winNote: String = "",
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val moodBeforeEnum: MoodState get() = MoodState.fromRaw(moodBefore)
    val moodAfterEnum: MoodState get() = MoodState.fromRaw(moodAfter)
}

@Keep
@IgnoreExtraProperties
data class CounselingRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topic: String = "",
    val preferredSlot: String = "",
    val notes: String = "",
    val counselorName: String = "Guru BK",
    val status: String = CounselingStatus.MENUNGGU.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: CounselingStatus get() = CounselingStatus.fromRaw(status)
}
