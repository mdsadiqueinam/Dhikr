package io.github.mdsadiqueinam.dhikr.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.mdsadiqueinam.dhikr.repository.DhikrRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailedStats(
    val totalCount: Int = 0,
    val totalGoal: Int = 0,
    val averageCount: Float = 0f,
    val completionRate: Float = 0f, // percentage of days goal was met
    val bestDayCount: Int = 0,
    val bestDayDate: String = ""
)

class DashboardViewModel(private val repository: DhikrRepository) : ViewModel() {
    val lastSevenDaysEntries = repository.getLastSevenDaysEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val detailedStats = lastSevenDaysEntries.map { entries ->
        if (entries.isEmpty()) return@map DetailedStats()

        val totalCount = entries.sumOf { it.count }
        val totalGoal = entries.sumOf { it.goal }
        val averageCount = totalCount.toFloat() / entries.size
        val daysGoalMet = entries.count { it.count >= it.goal && it.goal > 0 }
        val completionRate = (daysGoalMet.toFloat() / entries.size) * 100
        val bestEntry = entries.maxByOrNull { it.count }

        DetailedStats(
            totalCount = totalCount,
            totalGoal = totalGoal,
            averageCount = averageCount,
            completionRate = completionRate,
            bestDayCount = bestEntry?.count ?: 0,
            bestDayDate = bestEntry?.date ?: ""
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailedStats())

    val goal = repository.goalFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100)

    fun updateGoal(newGoal: Int) {
        viewModelScope.launch {
            repository.saveGoal(newGoal)
        }
    }
}
