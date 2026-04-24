package io.github.mdsadiqueinam.dhikr.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "dhikr_entries")
data class DhikrEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val count: Int,
    val date: String, // Storing date as string (ISO-8601) for simplicity
    val goal: Int
)
