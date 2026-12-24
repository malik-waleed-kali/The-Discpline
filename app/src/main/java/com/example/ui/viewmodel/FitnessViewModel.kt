package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BodyWeightLogEntity
import com.example.data.local.ExerciseDefinitionEntity
import com.example.data.local.ProteinLogEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WorkoutDayPlanEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.local.WorkoutSetLogEntity
import com.example.data.model.UserSettings
import com.example.data.repository.DisciplineRepository
import com.example.domain.AnalyticsEngine
import com.example.domain.DateUtil
import com.example.domain.OverloadSuggestion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RestTimerState(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val remainingSeconds: Int = 90,
    val totalSeconds: Int = 90,
    val exerciseName: String = "",
    val completedAlert: Boolean = false
)

data class ActiveSetEntry(
    val exerciseId: Long,
    val exerciseName: String,
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val isCompleted: Boolean = false,
    val restSeconds: Int = 90
)

class FitnessViewModel(
    private val repository: DisciplineRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val dayPlans: StateFlow<List<WorkoutDayPlanEntity>> = repository.allDayPlansFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExercises: StateFlow<List<ExerciseDefinitionEntity>> = repository.allExercisesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSessions: StateFlow<List<WorkoutSessionEntity>> = repository.allSessionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSetLogs: StateFlow<List<WorkoutSetLogEntity>> = repository.allSetLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val today = DateUtil.todayIso()
    val todayWaterLogs: StateFlow<List<WaterLogEntity>> = repository.observeWaterForDate(today)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weekWaterLogs: StateFlow<List<WaterLogEntity>> = repository.observeWaterBetween(
        DateUtil.addDays(today, -6), today
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayProteinLogs: StateFlow<List<ProteinLogEntity>> = repository.observeProteinForDate(today)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentProteinLogs: StateFlow<List<ProteinLogEntity>> = repository.recentProteinFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bodyWeightLogs: StateFlow<List<BodyWeightLogEntity>> = repository.allWeightsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedCycleDay = MutableStateFlow(1)
    val selectedCycleDay: StateFlow<Int> = _selectedCycleDay.asStateFlow()

    private val _activeSets = MutableStateFlow<List<ActiveSetEntry>>(emptyList())
    val activeSets: StateFlow<List<ActiveSetEntry>> = _activeSets.asStateFlow()

    private val _checkedRecoveryItems = MutableStateFlow<Set<String>>(emptySet())
    val checkedRecoveryItems: StateFlow<Set<String>> = _checkedRecoveryItems.asStateFlow()

    private val _sessionStartMs = MutableStateFlow<Long?>(null)
    val sessionStartMs: StateFlow<Long?> = _sessionStartMs.asStateFlow()

    private val _restTimer = MutableStateFlow(RestTimerState())
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()

    private val _overloadHints = MutableStateFlow<Map<Long, OverloadSuggestion>>(emptyMap())
    val overloadHints: StateFlow<Map<Long, OverloadSuggestion>> = _overloadHints.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            settings.collect { s ->
                if (_sessionStartMs.value == null) {
                    val computed = DateUtil.computeWorkoutCycleDay(
                        targetDateIso = DateUtil.todayIso(),
                        startDateIso = s.workoutScheduleStartDate,
                        startDayOfWeek = s.workoutScheduleStartDayOfWeek
                    )
                    _selectedCycleDay.value = (computed ?: s.activeWorkoutCycleDay).coerceIn(1, 7)
                }
            }
        }
    }

    fun setWorkoutStartDayOfWeek(dayIndex0MonTo6Sun: Int) {
        val safeDow = dayIndex0MonTo6Sun.coerceIn(0, 6)
        val todayCycleDay = DateUtil.computeWorkoutCycleDay(
            targetDateIso = DateUtil.todayIso(),
            startDateIso = null,
            startDayOfWeek = safeDow
        ) ?: 1
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    workoutScheduleStartDate = null,
                    workoutScheduleStartDayOfWeek = safeDow,
                    activeWorkoutCycleDay = todayCycleDay
                )
            }
            _activeSets.value = emptyList()
            _checkedRecoveryItems.value = emptySet()
            _sessionStartMs.value = null
            _selectedCycleDay.value = todayCycleDay
        }
    }

    fun setWorkoutStartDate(startDateIso: String) {
        val todayCycleDay = DateUtil.computeWorkoutCycleDay(
            targetDateIso = DateUtil.todayIso(),
            startDateIso = startDateIso,
            startDayOfWeek = null
        ) ?: 1
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    workoutScheduleStartDate = startDateIso,
                    workoutScheduleStartDayOfWeek = null,
                    activeWorkoutCycleDay = todayCycleDay
                )
            }
            _activeSets.value = emptyList()
            _checkedRecoveryItems.value = emptySet()
            _sessionStartMs.value = null
            _selectedCycleDay.value = todayCycleDay
        }
    }

    fun clearWorkoutStartSchedule() {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    workoutScheduleStartDate = null,
                    workoutScheduleStartDayOfWeek = null
                )
            }
        }
    }

    fun selectCycleDay(day: Int) {
        _selectedCycleDay.value = day.coerceIn(1, 7)
        _activeSets.value = emptyList()
        _checkedRecoveryItems.value = emptySet()
        _sessionStartMs.value = null
        loadOverloadHintsForDay(day)
    }

    fun loadOverloadHintsForDay(day: Int) {
        viewModelScope.launch {
            val exercises = allExercises.value.filter { it.cycleDay == day }
            val unitLabel = settings.value.weightUnit.label
            val map = mutableMapOf<Long, OverloadSuggestion>()
            exercises.forEach { ex ->
                val recent = repository.getRecentSetsForExercise(ex.id)
                AnalyticsEngine.suggestOverload(ex, recent, unitLabel)?.let { map[ex.id] = it }
            }
            _overloadHints.value = map
        }
    }

    fun ensureActiveSetsForExercises(exercises: List<ExerciseDefinitionEntity>) {
        if (_activeSets.value.isNotEmpty() || exercises.isEmpty()) return
        if (_sessionStartMs.value == null) _sessionStartMs.value = System.currentTimeMillis()
        val sessions = allSessions.value
        val logs = allSetLogs.value
        val built = exercises.flatMap { ex ->
            val lastSummary = AnalyticsEngine.getLastSessionSummary(ex, sessions, logs)
            val fallbackWeight = lastSummary?.bestSet?.weightKg ?: 0.0
            val fallbackReps = lastSummary?.bestSet?.reps ?: ex.targetRepsMin
            (1..ex.targetSets).map { setNum ->
                val matchingLastSet = lastSummary?.sets?.find { it.setNumber == setNum }
                ActiveSetEntry(
                    exerciseId = ex.id,
                    exerciseName = ex.name,
                    setNumber = setNum,
                    weightKg = matchingLastSet?.weightKg ?: fallbackWeight,
                    reps = matchingLastSet?.reps ?: fallbackReps,
                    isCompleted = false,
                    restSeconds = ex.restSeconds
                )
            }
        }
        _activeSets.value = built
    }

    fun updateSetWeight(exerciseId: Long, setNumber: Int, weightKg: Double) {
        _activeSets.value = _activeSets.value.map {
            if (it.exerciseId == exerciseId && it.setNumber == setNumber) {
                it.copy(weightKg = weightKg.coerceAtLeast(0.0))
            } else it
        }
    }

    fun updateSetReps(exerciseId: Long, setNumber: Int, reps: Int) {
        _activeSets.value = _activeSets.value.map {
            if (it.exerciseId == exerciseId && it.setNumber == setNumber) {
                it.copy(reps = reps.coerceAtLeast(0))
            } else it
        }
    }

    fun toggleSetCompleted(exerciseId: Long, setNumber: Int) {
        if (_sessionStartMs.value == null) _sessionStartMs.value = System.currentTimeMillis()
        var triggeredEntry: ActiveSetEntry? = null
        _activeSets.value = _activeSets.value.map {
            if (it.exerciseId == exerciseId && it.setNumber == setNumber) {
                val next = it.copy(isCompleted = !it.isCompleted)
                if (next.isCompleted) triggeredEntry = next
                next
            } else it
        }
        triggeredEntry?.let { entry ->
            startRestTimer(entry.restSeconds, entry.exerciseName)
        }
    }

    fun toggleRecoveryItem(item: String) {
        val current = _checkedRecoveryItems.value.toMutableSet()
        if (!current.add(item)) current.remove(item)
        _checkedRecoveryItems.value = current
    }

    fun startRestTimer(seconds: Int, exerciseName: String) {
        timerJob?.cancel()
        _restTimer.value = RestTimerState(
            isActive = true,
            isPaused = false,
            remainingSeconds = seconds.coerceAtLeast(15),
            totalSeconds = seconds.coerceAtLeast(15),
            exerciseName = exerciseName,
            completedAlert = false
        )
        runTimerLoop()
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val cur = _restTimer.value
        val next = (cur.remainingSeconds + deltaSeconds).coerceAtLeast(0)
        _restTimer.value = cur.copy(remainingSeconds = next, totalSeconds = maxOf(cur.totalSeconds, next))
    }

    fun togglePauseRestTimer() {
        val cur = _restTimer.value
        _restTimer.value = cur.copy(isPaused = !cur.isPaused)
    }

    fun dismissRestTimer() {
        timerJob?.cancel()
        _restTimer.value = RestTimerState()
    }

    private fun runTimerLoop() {
        timerJob = viewModelScope.launch {
            while (_restTimer.value.isActive && _restTimer.value.remainingSeconds > 0) {
                delay(1000L)
                val cur = _restTimer.value
                if (cur.isActive && !cur.isPaused) {
                    val next = (cur.remainingSeconds - 1).coerceAtLeast(0)
                    _restTimer.value = cur.copy(
                        remainingSeconds = next,
                        completedAlert = next == 0
                    )
                }
            }
        }
    }

    fun addExercise(exercise: ExerciseDefinitionEntity) {
        viewModelScope.launch {
            repository.addExercise(exercise)
            _activeSets.value = emptyList()
        }
    }

    fun updateExercise(exercise: ExerciseDefinitionEntity) {
        viewModelScope.launch {
            repository.updateExercise(exercise)
            _activeSets.value = emptyList()
        }
    }

    fun deleteExercise(exercise: ExerciseDefinitionEntity) {
        viewModelScope.launch {
            repository.deleteExercise(exercise)
            _activeSets.value = emptyList()
        }
    }

    fun saveRecoveryChecklist(plan: WorkoutDayPlanEntity, itemsText: String) {
        viewModelScope.launch {
            repository.saveWorkoutDayPlan(
                plan.copy(
                    recoveryChecklistText = itemsText.trim(),
                    isConfiguredByUser = itemsText.isNotBlank()
                )
            )
        }
    }

    /**
     * Parses simple line-based workout import format:
     * Name | Muscle Group | Sets | MinReps-MaxReps | RestSeconds
     */
    fun importExercisesFromText(cycleDay: Int, rawText: String): Int {
        val parsed = rawText.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexedNotNull { idx, line ->
                val parts = line.split("|").map { it.trim() }
                if (parts.isEmpty() || parts[0].isBlank()) return@mapIndexedNotNull null
                val name = parts[0]
                val muscle = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: "General"
                val sets = parts.getOrNull(2)?.toIntOrNull()?.coerceIn(1, 15) ?: 3
                val repRange = parts.getOrNull(3) ?: "8-12"
                val repNums = repRange.split("-", "–").mapNotNull { it.trim().toIntOrNull() }
                val minRep = repNums.getOrNull(0)?.coerceAtLeast(1) ?: 8
                val maxRep = repNums.getOrNull(1)?.coerceAtLeast(minRep) ?: minRep
                val rest = parts.getOrNull(4)?.toIntOrNull()?.coerceIn(15, 600) ?: 90
                ExerciseDefinitionEntity(
                    cycleDay = cycleDay,
                    name = name,
                    muscleGroup = muscle,
                    targetSets = sets,
                    targetRepsMin = minRep,
                    targetRepsMax = maxRep,
                    restSeconds = rest,
                    sortOrder = idx + 1
                )
            }
        if (parsed.isNotEmpty()) {
            viewModelScope.launch {
                repository.replaceExercisesForDay(cycleDay, parsed)
                _activeSets.value = emptyList()
            }
        }
        return parsed.size
    }

    fun finishWorkout(plan: WorkoutDayPlanEntity, notes: String) {
        val startMs = _sessionStartMs.value ?: (System.currentTimeMillis() - 60_000L)
        val durationMin = ((System.currentTimeMillis() - startMs) / 60_000L).toInt().coerceAtLeast(1)
        val logs = _activeSets.value.map {
            WorkoutSetLogEntity(
                sessionId = 0,
                exerciseId = it.exerciseId,
                exerciseNameSnapshot = it.exerciseName,
                setNumber = it.setNumber,
                weightKg = it.weightKg,
                reps = it.reps,
                isCompleted = it.isCompleted
            )
        }
        viewModelScope.launch {
            repository.completeWorkoutSession(
                cycleDay = plan.cycleDay,
                dayTitle = "${plan.label}: ${plan.title}",
                scheduledDate = DateUtil.todayIso(),
                startTimestamp = startMs,
                durationMinutes = durationMin,
                notes = notes.trim(),
                isRestDay = plan.isRestDay,
                completedRecoveryItems = _checkedRecoveryItems.value.toList(),
                sets = logs
            )
            _activeSets.value = emptyList()
            _checkedRecoveryItems.value = emptySet()
            _sessionStartMs.value = null
            dismissRestTimer()
        }
    }

    // ---- Nutrition & Body Weight ----
    fun addWater(amountMl: Int) {
        viewModelScope.launch { repository.addWater(DateUtil.todayIso(), amountMl) }
    }

    fun deleteWater(log: WaterLogEntity) {
        viewModelScope.launch { repository.deleteWater(log) }
    }

    fun addProtein(foodName: String, grams: Int) {
        viewModelScope.launch { repository.addProtein(DateUtil.todayIso(), foodName, grams) }
    }

    fun deleteProtein(log: ProteinLogEntity) {
        viewModelScope.launch { repository.deleteProtein(log) }
    }

    fun addBodyWeight(weightKg: Double, note: String) {
        viewModelScope.launch { repository.addBodyWeight(DateUtil.todayIso(), weightKg, note) }
    }

    fun deleteBodyWeight(log: BodyWeightLogEntity) {
        viewModelScope.launch { repository.deleteBodyWeight(log) }
    }

    companion object {
        fun factory(repository: DisciplineRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FitnessViewModel(repository) as T
                }
            }
    }
}
