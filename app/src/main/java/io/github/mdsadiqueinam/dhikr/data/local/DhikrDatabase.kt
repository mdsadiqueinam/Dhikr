package io.github.mdsadiqueinam.dhikr.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import io.github.mdsadiqueinam.dhikr.data.model.DhikrEntry

@Database(entities = [DhikrEntry::class], version = 1, exportSchema = false)
abstract class DhikrDatabase : RoomDatabase() {
    abstract fun dhikrDao(): DhikrDao
}
