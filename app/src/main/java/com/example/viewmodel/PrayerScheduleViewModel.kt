package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalendarErrorKind
import com.example.data.CalendarResult
import com.example.data.PrayerRepository
import com.example.model.PrayerDay
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface PrayerUiState {
    data object Loading : PrayerUiState
    data class Success(val days: List<PrayerDay>) : PrayerUiState
    data object Empty : PrayerUiState
    data class Error(val errorKind: CalendarErrorKind) : PrayerUiState
}

/**
 * Shared ViewModel fetching the January 2027 Multan prayer schedule once
 * and supplying both the monthly almanac and daily detail screens.
 */
class PrayerScheduleViewModel(
    private val repository: PrayerRepository = PrayerRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<PrayerUiState>(PrayerUiState.Loading)
    val uiState: StateFlow<PrayerUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        loadSchedule()
    }

    fun loadSchedule() {
        fetchJob?.cancel()
        _uiState.value = PrayerUiState.Loading
        fetchJob = viewModelScope.launch {
            _uiState.value = when (val result = repository.fetchJanuary2027Multan()) {
                is CalendarResult.Success -> PrayerUiState.Success(result.days)
                CalendarResult.Empty -> PrayerUiState.Empty
                is CalendarResult.Error -> PrayerUiState.Error(result.errorKind)
            }
        }
    }

    fun findDay(dayNumber: String): PrayerDay? {
        val current = _uiState.value
        if (current !is PrayerUiState.Success) return null
        return current.days.firstOrNull { it.dayNumber == dayNumber }
    }
}
