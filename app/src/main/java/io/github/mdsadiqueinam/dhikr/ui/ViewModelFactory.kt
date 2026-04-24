package io.github.mdsadiqueinam.dhikr.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.github.mdsadiqueinam.dhikr.repository.DhikrRepository
import io.github.mdsadiqueinam.dhikr.ui.counter.CounterViewModel
import io.github.mdsadiqueinam.dhikr.ui.dashboard.DashboardViewModel

class ViewModelFactory(private val repository: DhikrRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CounterViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CounterViewModel(repository) as T
        }
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
