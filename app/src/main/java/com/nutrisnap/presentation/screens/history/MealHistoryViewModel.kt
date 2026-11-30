package com.nutrisnap.presentation.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.model.DailyNutritionSummary
import com.nutrisnap.domain.repository.MealRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class HistoryUiState(
    val selectedDate: String,
    val displayDate: String,
    val summary: DailyNutritionSummary? = null,
    val weeklySummaries: List<DailyNutritionSummary> = emptyList()
)

@HiltViewModel
class MealHistoryViewModel @Inject constructor(
    private val mealRepository: MealRepository
) : ViewModel() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())

    private val _selectedCalendar = MutableStateFlow(Calendar.getInstance())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HistoryUiState> = _selectedCalendar.flatMapLatest { calendar ->
        val dateStr = dateFormat.format(calendar.time)
        val displayStr = displayFormat.format(calendar.time)

        mealRepository.getDailySummary(dateStr).flatMapLatest { summary ->
            // Calculate 7-day range for weekly adherence
            val endCal = Calendar.getInstance().apply { time = calendar.time }
            val startCal = Calendar.getInstance().apply {
                time = calendar.time
                add(Calendar.DAY_OF_YEAR, -6)
            }
            val startStr = dateFormat.format(startCal.time)
            val endStr = dateFormat.format(endCal.time)

            mealRepository.getWeeklySummaries(startStr, endStr).flatMapLatest { weekly ->
                MutableStateFlow(
                    HistoryUiState(
                        selectedDate = dateStr,
                        displayDate = displayStr,
                        summary = summary,
                        weeklySummaries = weekly
                    )
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState(
            selectedDate = dateFormat.format(Date()),
            displayDate = displayFormat.format(Date())
        )
    )

    fun selectDate(calendar: Calendar) {
        _selectedCalendar.value = calendar
    }

    fun previousDay() {
        val cal = Calendar.getInstance().apply { time = _selectedCalendar.value.time }
        cal.add(Calendar.DAY_OF_YEAR, -1)
        _selectedCalendar.value = cal
    }

    fun nextDay() {
        val cal = Calendar.getInstance().apply { time = _selectedCalendar.value.time }
        cal.add(Calendar.DAY_OF_YEAR, 1)
        _selectedCalendar.value = cal
    }

    fun deleteMealItem(itemId: Long) {
        viewModelScope.launch {
            mealRepository.deleteMealItem(itemId)
        }
    }
}
