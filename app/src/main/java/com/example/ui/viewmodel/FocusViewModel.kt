package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.FocusSessionEntity
import com.example.data.local.TaskOccurrenceEntity
import com.example.data.model.TaskStatus
import com.example.data.repository.DisciplineRepository
import com.example.domain.DateUtil
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FocusModeType(val label: String) {
    CUSTOM("Custom"),
    POMODORO("Pomodoro 25/5")
}

data class FocusUiState(
    val selectedTaskId: Long? = null,
    val selectedTaskTitle: String = "Deep Focus Session",
    val selectedOccurrenceId: Long? = null,
    val mode: FocusModeType = FocusModeType.POMODORO,
    val plannedMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val elapsedSeconds: Int = 0,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val sessionFinished: Boolean = false
)

class FocusViewModel(
    private val repository: DisciplineRepository
) : ViewModel() {

    val history: StateFlow<List<FocusSessionEntity>> = repository.allFocusSessionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _state = MutableStateFlow(FocusUiState())
    val state: StateFlow<FocusUiState> = _state.asStateFlow()

    private var timerJob: Job? = null

    fun selectTask(occ: TaskOccurrenceEntity?) {
        _state.value = _state.value.copy(
            selectedTaskId = occ?.taskId,
            selectedOccurrenceId = occ?.occurrenceId,
            selectedTaskTitle = occ?.titleSnapshot ?: "Deep Focus Session"
        )
    }

    fun selectMode(mode: FocusModeType) {
        if (_state.value.isRunning) return
        val mins = if (mode == FocusModeType.POMODORO) 25 else _state.value.plannedMinutes
        _state.value = _state.value.copy(
            mode = mode,
            plannedMinutes = mins,
            remainingSeconds = mins * 60,
            elapsedSeconds = 0,
            sessionFinished = false
        )
    }

    fun setPlannedMinutes(minutes: Int) {
        if (_state.value.isRunning) return
        val clamped = minutes.coerceIn(1, 180)
        _state.value = _state.value.copy(
            plannedMinutes = clamped,
            remainingSeconds = clamped * 60,
            elapsedSeconds = 0,
            sessionFinished = false
        )
    }

    fun start() {
        if (_state.value.isRunning && !_state.value.isPaused) return
        _state.value = _state.value.copy(isRunning = true, isPaused = false, sessionFinished = false)
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_state.value.isRunning && _state.value.remainingSeconds > 0) {
                delay(1000L)
                val cur = _state.value
                if (!cur.isPaused) {
                    val nextRem = (cur.remainingSeconds - 1).coerceAtLeast(0)
                    val nextElapsed = cur.elapsedSeconds + 1
                    if (nextRem == 0) {
                        _state.value = cur.copy(
                            remainingSeconds = 0,
                            elapsedSeconds = nextElapsed,
                            isRunning = false,
                            isPaused = false,
                            sessionFinished = true
                        )
                        saveSessionRecord(cur.copy(elapsedSeconds = nextElapsed))
                    } else {
                        _state.value = cur.copy(remainingSeconds = nextRem, elapsedSeconds = nextElapsed)
                    }
                }
            }
        }
    }

    fun pauseOrResume() {
        val cur = _state.value
        if (!cur.isRunning) return
        _state.value = cur.copy(isPaused = !cur.isPaused)
    }

    fun endSession() {
        timerJob?.cancel()
        val cur = _state.value
        if (cur.elapsedSeconds >= 10) {
            saveSessionRecord(cur)
        }
        _state.value = cur.copy(
            isRunning = false,
            isPaused = false,
            remainingSeconds = cur.plannedMinutes * 60,
            elapsedSeconds = 0,
            sessionFinished = cur.elapsedSeconds >= 10
        )
    }

    /** Only marks task completed when user explicitly confirms completion. */
    fun confirmTaskCompleted() {
        val occId = _state.value.selectedOccurrenceId ?: return
        viewModelScope.launch {
            repository.setOccurrenceStatus(occId, TaskStatus.COMPLETED)
        }
        _state.value = _state.value.copy(sessionFinished = false)
    }

    fun dismissFinishedPrompt() {
        _state.value = _state.value.copy(sessionFinished = false)
    }

    private fun saveSessionRecord(snapshot: FocusUiState) {
        viewModelScope.launch {
            repository.saveFocusSession(
                FocusSessionEntity(
                    taskId = snapshot.selectedTaskId,
                    taskTitleSnapshot = snapshot.selectedTaskTitle,
                    scheduledDate = DateUtil.todayIso(),
                    mode = snapshot.mode.name,
                    plannedMinutes = snapshot.plannedMinutes,
                    actualSeconds = snapshot.elapsedSeconds
                )
            )
        }
    }

    companion object {
        fun factory(repository: DisciplineRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FocusViewModel(repository) as T
                }
            }
    }
}
