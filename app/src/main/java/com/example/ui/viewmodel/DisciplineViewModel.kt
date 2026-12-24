package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DailyReviewEntity
import com.example.data.local.FocusSessionEntity
import com.example.data.local.HabitDefinitionEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.PrayerRecordEntity
import com.example.data.local.TaskDefinitionEntity
import com.example.data.local.TaskOccurrenceEntity
import com.example.data.local.WeeklyReportEntity
import com.example.data.repository.DisciplineRepository
import com.example.data.model.DisplayTaskState
import com.example.data.model.EditScope
import com.example.data.model.PrayerCalcMethod
import com.example.data.model.PrayerType
import com.example.data.model.RoutineMode
import com.example.data.model.TaskStatus
import com.example.data.model.UserSettings
import com.example.domain.AnalyticsEngine
import com.example.domain.BackupManager
import com.example.domain.BackupParseResult
import com.example.domain.BackupPayload
import com.example.domain.BackupPreview
import com.example.domain.DateUtil
import com.example.domain.DisciplineObservation
import com.example.domain.HabitSummary
import com.example.domain.PeriodStats
import com.example.domain.PrayerCalculator
import com.example.domain.TaskStatusEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UndoEvent(
    val message: String,
    val undoAction: suspend () -> Unit
)

data class TodayFilterState(
    val searchQuery: String = "",
    val statusFilter: DisplayTaskState? = null,
    val categoryFilter: String? = null,
    val priorityFilter: String? = null,
    val mandatoryOnly: Boolean = false
)

enum class AnalyticsPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

@OptIn(ExperimentalCoroutinesApi::class)
class DisciplineViewModel(
    private val repository: DisciplineRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    private val _selectedDate = MutableStateFlow(DateUtil.todayIso())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _nowTickMinutes = MutableStateFlow(DateUtil.currentMinutesOfDay())
    val nowTickMinutes: StateFlow<Int> = _nowTickMinutes.asStateFlow()

    private val _nowTickMillis = MutableStateFlow(System.currentTimeMillis())
    val nowTickMillis: StateFlow<Long> = _nowTickMillis.asStateFlow()

    private val _filter = MutableStateFlow(TodayFilterState())
    val filter: StateFlow<TodayFilterState> = _filter.asStateFlow()

    private val _analyticsPeriod = MutableStateFlow(AnalyticsPeriod.WEEKLY)
    val analyticsPeriod: StateFlow<AnalyticsPeriod> = _analyticsPeriod.asStateFlow()

    private val _calendarMonth = MutableStateFlow(currentYearMonth())
    val calendarMonth: StateFlow<Pair<Int, Int>> = _calendarMonth.asStateFlow()

    private val _undoEvents = MutableSharedFlow<UndoEvent>(extraBufferCapacity = 4)
    val undoEvents: SharedFlow<UndoEvent> = _undoEvents.asSharedFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _backupPreview = MutableStateFlow<BackupPreview?>(null)
    val backupPreview: StateFlow<BackupPreview?> = _backupPreview.asStateFlow()

    private val _backupError = MutableStateFlow<String?>(null)
    val backupError: StateFlow<String?> = _backupError.asStateFlow()

    val allDefinitions: StateFlow<List<TaskDefinitionEntity>> = repository.allDefinitionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val occurrencesForSelectedDate: StateFlow<List<TaskOccurrenceEntity>> = _selectedDate
        .flatMapLatest { date -> repository.observeOccurrencesForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tomorrowOccurrences: StateFlow<List<TaskOccurrenceEntity>> = repository.observeOccurrencesForDate(
        DateUtil.addDays(DateUtil.todayIso(), 1)
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val modeForSelectedDate: StateFlow<RoutineMode> = _selectedDate
        .flatMapLatest { date -> repository.observeModeForDate(date) }
        .combine(_selectedDate) { override, _ ->
            runCatching { RoutineMode.valueOf(override?.mode ?: "NORMAL") }.getOrDefault(RoutineMode.NORMAL)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RoutineMode.NORMAL)

    val prayersForSelectedDate: StateFlow<List<PrayerRecordEntity>> = _selectedDate
        .flatMapLatest { date -> repository.observePrayersForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayPrayers: StateFlow<List<PrayerRecordEntity>> = repository.observePrayersForDate(DateUtil.todayIso())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reviewForSelectedDate: StateFlow<DailyReviewEntity?> = _selectedDate
        .flatMapLatest { date -> repository.observeReview(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allReviews: StateFlow<List<DailyReviewEntity>> = repository.allReviewsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<HabitDefinitionEntity>> = repository.activeHabitsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allHabitLogs: StateFlow<List<HabitLogEntity>> = repository.allHabitLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habitSummaries: StateFlow<List<HabitSummary>> = combine(habits, allHabitLogs, settings) { list, logs, s ->
        val today = DateUtil.todayIso()
        list.map { h -> AnalyticsEngine.computeHabitSummary(h, logs, today, s.streakBreakOnSkipped) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyReports: StateFlow<List<WeeklyReportEntity>> = repository.allWeeklyReportsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFocusSessions: StateFlow<List<FocusSessionEntity>> = repository.allFocusSessionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val analyticsRangeFlow = _analyticsPeriod.combine(_selectedDate) { period, _ ->
        val today = DateUtil.todayIso()
        when (period) {
            AnalyticsPeriod.DAILY -> Triple(period.label, today, today)
            AnalyticsPeriod.WEEKLY -> Triple(period.label, DateUtil.addDays(today, -6), today)
            AnalyticsPeriod.MONTHLY -> Triple(period.label, DateUtil.addDays(today, -29), today)
        }
    }

    val periodOccurrences = analyticsRangeFlow.flatMapLatest { (_, start, end) ->
        repository.observeOccurrencesBetween(start, end)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val periodPrayers = analyticsRangeFlow.flatMapLatest { (_, start, end) ->
        repository.observePrayersBetween(start, end)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val periodStats: StateFlow<PeriodStats> = combine(
        analyticsRangeFlow, periodOccurrences, periodPrayers, allFocusSessions, habitSummaries
    ) { (label, start, end), occs, prayers, focus, habitsSum ->
        val filteredFocus = focus.filter { it.scheduledDate in start..end }
        val range = DateUtil.dateRange(start, end)
        AnalyticsEngine.computePeriodStats(label, occs, prayers, filteredFocus, habitsSum, range)
    }.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000),
        PeriodStats("Weekly", 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, emptyList(), emptyList(), emptyList())
    )

    val observations: StateFlow<List<DisciplineObservation>> = combine(
        periodStats, habitSummaries, repository.allSessionsFlow
    ) { stats, habitsSum, sessions ->
        AnalyticsEngine.generateObservations(stats, habitsSum, sessions)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calendarMonthOccurrences: StateFlow<List<TaskOccurrenceEntity>> = _calendarMonth
        .flatMapLatest { (y, m) ->
            val start = DateUtil.formatIso(y, m, 1)
            val end = DateUtil.formatIso(y, m, DateUtil.daysInMonth(y, m))
            repository.observeOccurrencesBetween(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calendarMonthPrayers: StateFlow<List<PrayerRecordEntity>> = _calendarMonth
        .flatMapLatest { (y, m) ->
            val start = DateUtil.formatIso(y, m, 1)
            val end = DateUtil.formatIso(y, m, DateUtil.daysInMonth(y, m))
            repository.observePrayersBetween(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val today = DateUtil.todayIso()
            repository.ensureDateInitialized(today)
            repository.ensureDateInitialized(DateUtil.addDays(today, 1))
            repository.runOverdueSweep()
            repository.rescheduleAllNotifications()
            repository.refreshWidget()
        }
        // Live clock tick for countdowns & Due Now / Overdue updates
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val now = System.currentTimeMillis()
                _nowTickMillis.value = now
                val curMin = DateUtil.currentMinutesOfDay(now)
                if (curMin != _nowTickMinutes.value) {
                    _nowTickMinutes.value = curMin
                }
            }
        }
    }

    fun selectDate(dateIso: String) {
        _selectedDate.value = dateIso
        viewModelScope.launch {
            repository.ensureDateInitialized(dateIso)
        }
    }

    fun shiftDate(days: Int) {
        selectDate(DateUtil.addDays(_selectedDate.value, days))
    }

    fun jumpToToday() {
        selectDate(DateUtil.todayIso())
    }

    fun updateFilter(transform: (TodayFilterState) -> TodayFilterState) {
        _filter.value = transform(_filter.value)
    }

    fun setAnalyticsPeriod(period: AnalyticsPeriod) {
        _analyticsPeriod.value = period
    }

    fun shiftCalendarMonth(delta: Int) {
        val (y, m) = _calendarMonth.value
        _calendarMonth.value = DateUtil.addMonths(y, m, delta)
    }

    fun setRoutineMode(mode: RoutineMode, date: String = _selectedDate.value) {
        viewModelScope.launch {
            repository.setRoutineMode(date, mode)
            _toastMessage.tryEmit("Switched to ${mode.displayName}")
        }
    }

    fun completeOnboarding(userName: String, dayEndMin: Int, waterMl: Int, proteinG: Int) {
        viewModelScope.launch {
            repository.updateSettings {
                it.copy(
                    userName = userName.trim(),
                    onboardingCompleted = true,
                    dayEndMinutes = dayEndMin,
                    waterTargetMl = waterMl,
                    proteinTargetGrams = proteinG
                )
            }
            repository.ensureDateInitialized(DateUtil.todayIso())
        }
    }

    fun setOccurrenceStatus(occ: TaskOccurrenceEntity, status: TaskStatus, missedReason: String? = null) {
        val prevStatus = runCatching { TaskStatus.valueOf(occ.status) }.getOrDefault(TaskStatus.PENDING)
        val prevReason = occ.missedReason
        viewModelScope.launch {
            repository.setOccurrenceStatus(occ.occurrenceId, status, missedReason)
            _undoEvents.tryEmit(
                UndoEvent("\"${occ.titleSnapshot}\" marked ${status.displayName}") {
                    repository.setOccurrenceStatus(occ.occurrenceId, prevStatus, prevReason)
                }
            )
        }
    }

    fun rescheduleOccurrence(occId: Long, newStartMinutes: Int?, newDeadlineMinutes: Int?, notes: String? = null) {
        viewModelScope.launch {
            repository.rescheduleOccurrence(occId, newStartMinutes, newDeadlineMinutes, notes)
            _toastMessage.tryEmit("Occurrence rescheduled")
        }
    }

    fun saveTaskEdit(
        occurrence: TaskOccurrenceEntity,
        scope: EditScope,
        reminderLeadMinutes: Int,
        repeatType: String,
        repeatDaysMask: Int,
        isActive: Boolean
    ) {
        viewModelScope.launch {
            repository.updateOccurrenceDetails(occurrence, scope, reminderLeadMinutes, repeatType, repeatDaysMask, isActive)
            _toastMessage.tryEmit("Task saved (${scope.displayName})")
        }
    }

    fun createTask(def: TaskDefinitionEntity, targetDate: String = _selectedDate.value) {
        viewModelScope.launch {
            repository.createTask(def, targetDate)
            _toastMessage.tryEmit("Added \"${def.title}\"")
        }
    }

    fun removeOccurrenceOnly(occ: TaskOccurrenceEntity) {
        viewModelScope.launch {
            repository.removeOccurrenceOnly(occ.occurrenceId)
            _undoEvents.tryEmit(
                UndoEvent("Removed \"${occ.titleSnapshot}\" for this date") {
                    repository.restoreOccurrence(occ.occurrenceId)
                }
            )
        }
    }

    fun deleteTaskDefinition(occ: TaskOccurrenceEntity) {
        viewModelScope.launch {
            repository.deleteTaskDefinition(occ.taskId, occ.scheduledDate)
            _toastMessage.tryEmit("Deleted recurring task \"${occ.titleSnapshot}\"")
        }
    }

    fun reorderSection(reordered: List<TaskOccurrenceEntity>) {
        viewModelScope.launch {
            repository.reorderOccurrences(reordered)
        }
    }

    fun toggleTaskDefinitionActive(taskId: Long, active: Boolean) {
        viewModelScope.launch {
            repository.setTaskDefinitionActive(taskId, active)
        }
    }

    // ---- Prayers ----
    fun setPrayerStatus(prayer: PrayerType, status: TaskStatus, date: String = _selectedDate.value) {
        viewModelScope.launch {
            repository.setPrayerStatus(date, prayer, status)
        }
    }

    fun setPrayerTime(prayer: PrayerType, minutes: Int?) {
        viewModelScope.launch {
            repository.updatePrayerTime(prayer, minutes)
            _toastMessage.tryEmit("${prayer.displayName} time updated")
        }
    }

    fun applyOfflinePrayerCalculation(lat: Double, lng: Double, method: PrayerCalcMethod) {
        viewModelScope.launch {
            val times = PrayerCalculator.calculate(DateUtil.todayIso(), lat, lng, method)
            repository.updateSettings {
                it.copy(
                    prayerCalcEnabled = true,
                    prayerLatitude = lat,
                    prayerLongitude = lng,
                    prayerCalcMethod = method
                )
            }
            repository.applyCalculatedPrayerTimes(times)
            _toastMessage.tryEmit("Applied ${method.displayName} prayer times")
        }
    }

    // ---- Habits ----
    fun toggleHabitToday(summary: HabitSummary) {
        val next = if (summary.todayCompleted) "PENDING" else "COMPLETED"
        viewModelScope.launch {
            repository.setHabitStatus(summary.habit.id, DateUtil.todayIso(), next)
        }
    }

    fun setHabitStatus(habitId: Long, date: String, status: String) {
        viewModelScope.launch {
            repository.setHabitStatus(habitId, date, status)
        }
    }

    fun addCustomHabit(name: String, repeatDaysMask: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCustomHabit(name, repeatDaysMask)
            _toastMessage.tryEmit("Habit \"$name\" added")
        }
    }

    fun deleteHabit(habit: HabitDefinitionEntity) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }

    // ---- Reviews & Weekly Reports ----
    fun saveDailyReview(date: String, rating: Int, wentWell: String, improve: String, notes: String) {
        viewModelScope.launch {
            val occs = occurrencesForSelectedDate.value.filter { !it.isDisabledForDate }
            repository.saveReview(
                DailyReviewEntity(
                    date = date,
                    rating = rating.coerceIn(1, 5),
                    wentWell = wentWell.trim(),
                    improveTomorrow = improve.trim(),
                    personalNotes = notes.trim(),
                    completedCountSnapshot = occs.count { it.status == TaskStatus.COMPLETED.name },
                    totalCountSnapshot = occs.size
                )
            )
            _toastMessage.tryEmit("Reflection saved for ${DateUtil.formatDisplayDate(date)}")
        }
    }

    fun generateWeeklyReport() {
        viewModelScope.launch {
            val today = DateUtil.todayIso()
            val start = DateUtil.weekStartIso(today)
            val end = DateUtil.addDays(start, 6)
            val stats = periodStats.value
            val bestDay = stats.dailySeries.filter { it.total > 0 }.maxByOrNull { it.percent }
            val worstDay = stats.dailySeries.filter { it.total > 0 }.minByOrNull { it.percent }
            val bestHabit = habitSummaries.value.maxByOrNull { it.monthlyPercent }
            val topMissed = stats.mostMissedTasks.firstOrNull()
            val suggestions = observations.value.map { it.message }
            val report = WeeklyReportEntity(
                weekStartDate = start,
                weekEndDate = end,
                overallPercent = stats.completionPercent,
                strongestDay = bestDay?.let { "${it.label} (${it.percent}%)" } ?: "—",
                weakestDay = worstDay?.let { "${it.label} (${it.percent}%)" } ?: "—",
                mostConsistentHabit = bestHabit?.let { "${it.habit.name} (${it.monthlyPercent}%)" } ?: "—",
                mostMissedTask = topMissed?.title ?: "None",
                prayerPercent = stats.prayerPercent,
                workoutCount = 0,
                suggestionsText = suggestions.joinToString("\n• ", prefix = if (suggestions.isNotEmpty()) "• " else "")
            )
            repository.saveWeeklyReport(report)
            _toastMessage.tryEmit("Weekly Discipline Report saved")
        }
    }

    // ---- Settings & Backup ----
    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch { repository.updateSettings(transform) }
    }

    fun resetRoutineToDefaults(deleteHistory: Boolean) {
        viewModelScope.launch {
            repository.resetRoutineToDefaults(deleteHistory)
            _toastMessage.tryEmit("Default 31-task routine restored")
        }
    }

    suspend fun exportBackupJson(): String = repository.buildBackupJson()

    fun previewBackupJson(json: String) {
        viewModelScope.launch {
            val existing = repository.getExistingTaskTitles()
            when (val result = BackupManager.validateAndPreview(json, existing)) {
                is BackupParseResult.Valid -> {
                    _backupError.value = null
                    _backupPreview.value = result.preview
                }
                is BackupParseResult.Invalid -> {
                    _backupPreview.value = null
                    _backupError.value = result.error
                }
            }
        }
    }

    fun clearBackupPreview() {
        _backupPreview.value = null
        _backupError.value = null
    }

    fun commitBackupRestore(payload: BackupPayload, replaceExisting: Boolean) {
        viewModelScope.launch {
            repository.restoreFromBackup(payload, replaceExisting)
            _backupPreview.value = null
            _toastMessage.tryEmit(if (replaceExisting) "Backup restored (replaced)" else "Backup merged safely")
        }
    }

    companion object {
        private fun currentYearMonth(): Pair<Int, Int> {
            val iso = DateUtil.todayIso().split("-")
            return (iso.getOrNull(0)?.toIntOrNull() ?: 2026) to (iso.getOrNull(1)?.toIntOrNull() ?: 12)
        }

        fun factory(repository: DisciplineRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DisciplineViewModel(repository) as T
                }
            }
    }
}
