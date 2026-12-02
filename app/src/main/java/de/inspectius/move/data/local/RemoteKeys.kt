package de.inspectius.move.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "remote_keys")
data class RemoteKeys(@PrimaryKey val label: String, val nextPage: Int?)

