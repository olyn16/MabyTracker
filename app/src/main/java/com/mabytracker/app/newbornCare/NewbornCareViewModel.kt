package com.mabytracker.app.newbornCare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mabytracker.app.auth.UserSessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class NewbornCareViewModel(
    private val repository: NewbornCareRepository,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    private val currentUserId: String
        get() = sessionManager.currentUserId

    private val _uiState = MutableStateFlow(NewbornCareUiState())
    val uiState: StateFlow<NewbornCareUiState> = _uiState.asStateFlow()

    private var sleepTimerJob: Job? = null
    private var breastfeedTimerJob: Job? = null

    init {
        loadRecords()
    }

    private fun loadRecords() {
        viewModelScope.launch {
            sessionManager.activeUserId.flatMapLatest { userId ->
                sleepTimerJob?.cancel()
                breastfeedTimerJob?.cancel()
                _uiState.value = _uiState.value.copy(
                    isSleepTimerRunning = false,
                    sleepTimerSeconds = 0L,
                    isBreastfeedTimerRunning = false,
                    breastfeedTimerSeconds = 0L
                )
                if (userId.isBlank()) flowOf(emptyList())
                else repository.getRecords(userId)
            }.collect { records ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    records = records
                )
            }
        }
    }

    fun logActivity(
        activityType: String,
        details: String,
        startTimeMillis: Long = System.currentTimeMillis(),
        endTimeMillis: Long? = null,
        onCreated: ((String) -> Unit)? = null
    ) {
        val userId = currentUserId
        if (userId.isBlank()) return
        val recordId = UUID.randomUUID().toString()
        viewModelScope.launch {
            val newRecord = NewbornCareEntity(
                recordId = recordId,
                motherId = userId,
                activityType = activityType,
                startTime = startTimeMillis,
                endTime = endTimeMillis,
                activityDetails = details
            )
            repository.saveRecord(newRecord)
            onCreated?.invoke(recordId)
        }
    }

    fun toggleSleepTimer(onSaved: (recordId: String, details: String) -> Unit = { _, _ -> }) {
        if (_uiState.value.isSleepTimerRunning) {
            sleepTimerJob?.cancel()
            val seconds = _uiState.value.sleepTimerSeconds
            val now = System.currentTimeMillis()
            val startTime = now - (seconds * 1000L)
            _uiState.value = _uiState.value.copy(
                isSleepTimerRunning = false,
                sleepTimerSeconds = 0L
            )

            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val sleepType = if (hour >= 19 || hour < 6) "Night Sleep" else "Nap"
            val details = if (seconds >= 3600L) {
                val hoursVal = String.format(Locale.US, "%.1f", seconds / 3600.0)
                "$hoursVal Hours - $sleepType"
            } else {
                val mins = (seconds / 60L).coerceAtLeast(1L)
                "$mins Minutes - $sleepType"
            }
            logActivity(
                activityType = "Sleep",
                details = details,
                startTimeMillis = startTime,
                endTimeMillis = now
            ) { id -> onSaved(id, details) }
        } else {
            _uiState.value = _uiState.value.copy(
                isSleepTimerRunning = true,
                sleepTimerSeconds = 0L
            )
            sleepTimerJob = viewModelScope.launch {
                while (true) {
                    delay(1000)
                    _uiState.value = _uiState.value.copy(
                        sleepTimerSeconds = _uiState.value.sleepTimerSeconds + 1
                    )
                }
            }
        }
    }

    fun toggleBreastfeedTimer(
        side: String,
        onSaved: (recordId: String, details: String) -> Unit = { _, _ -> }
    ) {
        if (_uiState.value.isBreastfeedTimerRunning) {
            breastfeedTimerJob?.cancel()
            val seconds = _uiState.value.breastfeedTimerSeconds
            val activeSide = _uiState.value.breastfeedSide.ifBlank { side.ifBlank { "Left" } }
            val now = System.currentTimeMillis()
            val startTime = now - (seconds * 1000L)
            _uiState.value = _uiState.value.copy(
                isBreastfeedTimerRunning = false,
                breastfeedTimerSeconds = 0L
            )

            val mins = (seconds / 60L).coerceAtLeast(1L)
            val details = "Direct Breastfeeding - $activeSide ($mins mins)"
            logActivity(
                activityType = "Feeding",
                details = details,
                startTimeMillis = startTime,
                endTimeMillis = now
            ) { id -> onSaved(id, details) }
        } else {
            val chosenSide = side.ifBlank { "Left" }
            _uiState.value = _uiState.value.copy(
                isBreastfeedTimerRunning = true,
                breastfeedSide = chosenSide,
                breastfeedTimerSeconds = 0L
            )
            breastfeedTimerJob = viewModelScope.launch {
                while (true) {
                    delay(1000)
                    _uiState.value = _uiState.value.copy(
                        breastfeedTimerSeconds = _uiState.value.breastfeedTimerSeconds + 1
                    )
                }
            }
        }
    }

    fun updateRecord(record: NewbornCareEntity, updatedDetails: String) {
        viewModelScope.launch {
            val updatedRecord = record.copy(activityDetails = updatedDetails)
            repository.saveRecord(updatedRecord)
        }
    }

    fun deleteRecord(recordId: String) {
        viewModelScope.launch {
            repository.deleteRecord(recordId)
        }
    }
}

data class NewbornCareUiState(
    val isLoading: Boolean = true,
    val records: List<NewbornCareEntity> = emptyList(),
    val isSleepTimerRunning: Boolean = false,
    val sleepTimerSeconds: Long = 0L,
    val isBreastfeedTimerRunning: Boolean = false,
    val breastfeedSide: String = "Left",
    val breastfeedTimerSeconds: Long = 0L
)