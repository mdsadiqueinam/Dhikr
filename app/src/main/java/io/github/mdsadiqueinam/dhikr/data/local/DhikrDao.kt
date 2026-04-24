package io.github.mdsadiqueinam.dhikr.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.github.mdsadiqueinam.dhikr.data.model.DhikrEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface DhikrDao {
    @Query("SELECT * FROM dhikr_entries WHERE date = :date LIMIT 1")
    suspend fun getEntryByDate(date: String): DhikrEntry?

    @Query("SELECT * FROM dhikr_entries ORDER BY date DESC LIMIT 7")
    fun getLastSevenDaysEntries(): Flow<List<DhikrEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: DhikrEntry)

    @Update
    suspend fun updateEntry(entry: DhikrEntry)

    @Query("SELECT * FROM dhikr_entries WHERE date = :date")
    fun getEntryByDateFlow(date: String): Flow<DhikrEntry?>
}
