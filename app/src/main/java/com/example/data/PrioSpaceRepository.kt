package com.example.data

import android.content.Context
import com.example.R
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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrioSpaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    private fun <T> Flow<T>.wrapFirestoreListCatch(uid: String, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, OperationType.LIST, path)
            }
            throw error
        }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akses lintas pengguna ditolak." }
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTasks(userId: String): Flow<List<PriorityTask>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akses lintas pengguna ditolak." }
        val path = "users/$uid/tasks"
        emitAll(
            userDoc(uid).collection("tasks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PriorityTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .wrapFirestoreListCatch(uid, path)
        )
    }

    fun observeAssessments(userId: String): Flow<List<HabitAssessment>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akses lintas pengguna ditolak." }
        val path = "users/$uid/assessments"
        emitAll(
            userDoc(uid).collection("assessments")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HabitAssessment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .wrapFirestoreListCatch(uid, path)
        )
    }

    fun observeFocusSessions(userId: String): Flow<List<FocusSession>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akses lintas pengguna ditolak." }
        val path = "users/$uid/focusSessions"
        emitAll(
            userDoc(uid).collection("focusSessions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FocusSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .wrapFirestoreListCatch(uid, path)
        )
    }

    fun observeReflections(userId: String): Flow<List<ReflectionEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akses lintas pengguna ditolak." }
        val path = "users/$uid/reflections"
        emitAll(
            userDoc(uid).collection("reflections")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ReflectionEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .wrapFirestoreListCatch(uid, path)
        )
    }

    fun observeCounselingRequests(userId: String): Flow<List<CounselingRequest>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Akses lintas pengguna ditolak." }
        val path = "users/$uid/counselingRequests"
        emitAll(
            userDoc(uid).collection("counselingRequests")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CounselingRequest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .wrapFirestoreListCatch(uid, path)
        )
    }

    suspend fun ensureUserProfile(defaultDisplayName: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = defaultDisplayName.trim().ifBlank { "Pelajar" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "dailyFocusGoalMinutes" to 60,
                    "dailyTaskGoal" to 4,
                    "onboardingDone" to false,
                    "reminderEnabled" to true,
                    "reminderHour" to 19,
                    "reminderMinute" to 30,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String,
        dailyFocusGoalMinutes: Int,
        dailyTaskGoal: Int,
        onboardingDone: Boolean,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            path = ref.path
            val safeName = displayName.trim().ifBlank { "Pelajar" }.take(80)
            val safeFocusGoal = dailyFocusGoalMinutes.coerceIn(15, 360)
            val safeTaskGoal = dailyTaskGoal.coerceIn(1, 20)
            val safeHour = reminderHour.coerceIn(0, 23)
            val safeMinute = reminderMinute.coerceIn(0, 59)

            ref.update(
                mapOf(
                    "displayName" to safeName,
                    "dailyFocusGoalMinutes" to safeFocusGoal,
                    "dailyTaskGoal" to safeTaskGoal,
                    "onboardingDone" to onboardingDone,
                    "reminderEnabled" to reminderEnabled,
                    "reminderHour" to safeHour,
                    "reminderMinute" to safeMinute,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addTask(
        title: String,
        category: TaskCategory,
        quadrant: PriorityQuadrant,
        dueLabel: String,
        estimatedPomodoros: Int
    ): Result<Unit> {
        var path = "users/unknown/tasks"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty() && cleanTitle.length <= 120) {
                "Judul tugas wajib 1-120 karakter."
            }
            val cleanDue = dueLabel.trim().take(40)
            val safeEst = estimatedPomodoros.coerceIn(1, 12)
            val docRef = userDoc(uid).collection("tasks").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "category" to category.name,
                    "quadrant" to quadrant.name,
                    "dueLabel" to cleanDue,
                    "estimatedPomodoros" to safeEst,
                    "completedPomodoros" to 0,
                    "done" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTask(
        taskId: String,
        title: String,
        category: TaskCategory,
        quadrant: PriorityQuadrant,
        dueLabel: String,
        estimatedPomodoros: Int,
        completedPomodoros: Int,
        done: Boolean
    ): Result<Unit> {
        var path = "users/unknown/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank()) { "Task ID tidak boleh kosong." }
            val cleanTitle = title.trim()
            require(cleanTitle.isNotEmpty() && cleanTitle.length <= 120) {
                "Judul tugas wajib 1-120 karakter."
            }
            val docRef = userDoc(uid).collection("tasks").document(taskId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "title" to cleanTitle,
                    "category" to category.name,
                    "quadrant" to quadrant.name,
                    "dueLabel" to dueLabel.trim().take(40),
                    "estimatedPomodoros" to estimatedPomodoros.coerceIn(1, 12),
                    "completedPomodoros" to completedPomodoros.coerceIn(0, 50),
                    "done" to done,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskDone(task: PriorityTask): Result<Unit> {
        var path = "users/unknown/tasks/${task.id}"
        return try {
            val uid = requireUserId()
            require(task.id.isNotBlank()) { "Task ID tidak boleh kosong." }
            val docRef = userDoc(uid).collection("tasks").document(task.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "done" to !task.done,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun moveTaskQuadrant(task: PriorityTask, targetQuadrant: PriorityQuadrant): Result<Unit> {
        var path = "users/unknown/tasks/${task.id}"
        return try {
            val uid = requireUserId()
            require(task.id.isNotBlank()) { "Task ID tidak boleh kosong." }
            val docRef = userDoc(uid).collection("tasks").document(task.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "quadrant" to targetQuadrant.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(taskId: String): Result<Unit> {
        var path = "users/unknown/tasks/$taskId"
        return try {
            val uid = requireUserId()
            require(taskId.isNotBlank()) { "Task ID tidak boleh kosong." }
            val docRef = userDoc(uid).collection("tasks").document(taskId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addAssessment(
        procrastinationScore: Int,
        riskLevel: ProcrastinationRiskLevel,
        mainDistraction: String,
        scoreStart: Int,
        scoreFocus: Int,
        scorePriority: Int,
        scoreRhythm: Int,
        recommendedStrategy: String
    ): Result<Unit> {
        var path = "users/unknown/assessments"
        return try {
            val uid = requireUserId()
            val docRef = userDoc(uid).collection("assessments").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "procrastinationScore" to procrastinationScore.coerceIn(0, 100),
                    "riskLevel" to riskLevel.name,
                    "mainDistraction" to mainDistraction.trim().ifBlank { "Distraksi Gawai" }.take(80),
                    "scoreStart" to scoreStart.coerceIn(0, 100),
                    "scoreFocus" to scoreFocus.coerceIn(0, 100),
                    "scorePriority" to scorePriority.coerceIn(0, 100),
                    "scoreRhythm" to scoreRhythm.coerceIn(0, 100),
                    "recommendedStrategy" to recommendedStrategy.trim().ifBlank {
                        "Mulai dari mode Fokus Ringan 15 menit pada satu tugas Q1."
                    }.take(300),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun logFocusSession(
        task: PriorityTask?,
        mode: FocusMode,
        durationMinutes: Int
    ): Result<Unit> {
        var path = "users/unknown/focusSessions"
        return try {
            val uid = requireUserId()
            val safeDuration = durationMinutes.coerceIn(1, 120)
            val docRef = userDoc(uid).collection("focusSessions").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "taskId" to (task?.id ?: "").take(128),
                    "taskTitle" to (task?.title ?: "Belajar Mandiri").take(120),
                    "mode" to mode.name,
                    "durationMinutes" to safeDuration,
                    "dateKey" to todayDateKey(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (task != null && task.id.isNotBlank() && mode != FocusMode.ISTIRAHAT_5 && task.completedPomodoros < 50L) {
                val taskRef = userDoc(uid).collection("tasks").document(task.id)
                taskRef.update(
                    mapOf(
                        "completedPomodoros" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addReflection(
        moodBefore: MoodState,
        moodAfter: MoodState,
        obstacle: String,
        winNote: String
    ): Result<Unit> {
        var path = "users/unknown/reflections"
        return try {
            val uid = requireUserId()
            val cleanWin = winNote.trim()
            require(cleanWin.isNotEmpty() && cleanWin.length <= 400) {
                "Catatan pencapaian hari ini wajib diisi (1-400 karakter)."
            }
            val docRef = userDoc(uid).collection("reflections").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "moodBefore" to moodBefore.name,
                    "moodAfter" to moodAfter.name,
                    "obstacle" to obstacle.trim().take(400),
                    "winNote" to cleanWin,
                    "dateKey" to todayDateKey(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteReflection(reflectionId: String): Result<Unit> {
        var path = "users/unknown/reflections/$reflectionId"
        return try {
            val uid = requireUserId()
            require(reflectionId.isNotBlank()) { "ID refleksi kosong." }
            val docRef = userDoc(uid).collection("reflections").document(reflectionId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addCounselingRequest(
        topic: String,
        preferredSlot: String,
        notes: String,
        counselorName: String
    ): Result<Unit> {
        var path = "users/unknown/counselingRequests"
        return try {
            val uid = requireUserId()
            val cleanTopic = topic.trim()
            val cleanSlot = preferredSlot.trim()
            val cleanCounselor = counselorName.trim().ifBlank { "Guru BK" }
            require(cleanTopic.isNotEmpty() && cleanTopic.length <= 100) {
                "Topik konseling wajib diisi (maks 100 karakter)."
            }
            require(cleanSlot.isNotEmpty() && cleanSlot.length <= 80) {
                "Jadwal yang diinginkan wajib diisi (maks 80 karakter)."
            }
            val docRef = userDoc(uid).collection("counselingRequests").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "topic" to cleanTopic,
                    "preferredSlot" to cleanSlot,
                    "notes" to notes.trim().take(500),
                    "counselorName" to cleanCounselor.take(80),
                    "status" to CounselingStatus.MENUNGGU.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCounselingRequest(
        requestId: String,
        preferredSlot: String,
        notes: String,
        status: CounselingStatus
    ): Result<Unit> {
        var path = "users/unknown/counselingRequests/$requestId"
        return try {
            val uid = requireUserId()
            require(requestId.isNotBlank()) { "ID permintaan konseling kosong." }
            val cleanSlot = preferredSlot.trim()
            require(cleanSlot.isNotEmpty() && cleanSlot.length <= 80) {
                "Jadwal wajib diisi (maks 80 karakter)."
            }
            val docRef = userDoc(uid).collection("counselingRequests").document(requestId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "preferredSlot" to cleanSlot,
                    "notes" to notes.trim().take(500),
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCounselingRequest(requestId: String): Result<Unit> {
        var path = "users/unknown/counselingRequests/$requestId"
        return try {
            val uid = requireUserId()
            require(requestId.isNotBlank()) { "ID permintaan konseling kosong." }
            val docRef = userDoc(uid).collection("counselingRequests").document(requestId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
