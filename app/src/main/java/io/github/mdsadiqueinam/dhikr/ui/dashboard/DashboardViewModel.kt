package io.github.mdsadiqueinam.dhikr.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.mdsadiqueinam.dhikr.repository.DhikrRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: DhikrRepository) : ViewModel() {
    val lastSevenDaysEntries = repository.getLastSevenDaysEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goal = repository.goalFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100)

    fun updateGoal(newGoal: Int) {
        viewModelScope.launch {
            repository.saveGoal(newGoal)
        }
    }
}
