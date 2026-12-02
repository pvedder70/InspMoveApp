package de.inspectius.move.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val description: String,
    val sortIndex: Int, // Reihenfolge wie vom Server geliefert
)
