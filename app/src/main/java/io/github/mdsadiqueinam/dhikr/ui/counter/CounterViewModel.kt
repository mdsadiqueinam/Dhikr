package io.github.mdsadiqueinam.dhikr.ui.counter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.mdsadiqueinam.dhikr.repository.DhikrRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class CounterViewModel(private val repository: DhikrRepository) : ViewModel() {
    val todayDate = LocalDate.now().toString()
    
    val todayEntry = repository.getTodayEntry(todayDate)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val goal = repository.goalFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100)

    fun incrementCount() {
        viewModelScope.launch {
            val currentGoal = repository.goalFlow.first()
            repository.incrementCount(todayDate, currentGoal)
        }
    }
}
