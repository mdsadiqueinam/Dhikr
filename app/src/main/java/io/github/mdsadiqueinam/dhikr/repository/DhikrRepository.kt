package io.github.mdsadiqueinam.dhikr.repository

import io.github.mdsadiqueinam.dhikr.data.local.DhikrDao
import io.github.mdsadiqueinam.dhikr.data.local.GoalDataStore
import io.github.mdsadiqueinam.dhikr.data.model.DhikrEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class DhikrRepository(
    private val dhikrDao: DhikrDao,
    private val goalDataStore: GoalDataStore
) {
    val goalFlow: Flow<Int> = goalDataStore.goalFlow

    suspend fun saveGoal(goal: Int) {
        goalDataStore.saveGoal(goal)
        // Also update today's goal if entry exists
        val today = LocalDate.now().toString()
        val entry = dhikrDao.getEntryByDate(today)
        if (entry != null) {
            dhikrDao.updateEntry(entry.copy(goal = goal))
        }
    }

    fun getTodayEntry(date: String): Flow<DhikrEntry?> = dhikrDao.getEntryByDateFlow(date)

    suspend fun incrementCount(date: String, currentGoal: Int) {
        val entry = dhikrDao.getEntryByDate(date)
        if (entry == null) {
            dhikrDao.insertEntry(DhikrEntry(count = 1, date = date, goal = currentGoal))
        } else {
            dhikrDao.updateEntry(entry.copy(count = entry.count + 1))
        }
    }

    fun getLastSevenDaysEntries(): Flow<List<DhikrEntry>> = dhikrDao.getLastSevenDaysEntries()
}
