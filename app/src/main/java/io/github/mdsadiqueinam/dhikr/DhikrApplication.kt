package io.github.mdsadiqueinam.dhikr

import android.app.Application
import androidx.room.Room
import io.github.mdsadiqueinam.dhikr.data.local.DhikrDatabase
import io.github.mdsadiqueinam.dhikr.data.local.GoalDataStore
import io.github.mdsadiqueinam.dhikr.repository.DhikrRepository

class DhikrApplication : Application() {
    private val database by lazy {
        Room.databaseBuilder(this, DhikrDatabase::class.java, "dhikr_db").build()
    }
    private val goalDataStore by lazy { GoalDataStore(this) }
    val repository by lazy { DhikrRepository(database.dhikrDao(), goalDataStore) }
}
