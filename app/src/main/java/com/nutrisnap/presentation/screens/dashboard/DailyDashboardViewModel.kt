package com.nutrisnap.presentation.screens.dashboard

import androidx.lifecycle.SavedStateHandle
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class DashboardUiState(
    val selectedDate: String,
    val summary: DailyNutritionSummary? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class DailyDashboardViewModel @Inject constructor(
    private val mealRepository: MealRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val initialDate: String = savedStateHandle["date"]
        ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    private val _dateFlow = MutableStateFlow(initialDate)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DashboardUiState> = _dateFlow.flatMapLatest { date ->
        mealRepository.getDailySummary(date).flatMapLatest { summary ->
            MutableStateFlow(
                DashboardUiState(
                    selectedDate = date,
                    summary = summary
                )
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(selectedDate = initialDate)
    )
}
