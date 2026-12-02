package de.inspectius.move.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface RemoteKeysDao {
    @Query("SELECT * FROM remote_keys WHERE label = :label")
    suspend fun get(label: String): RemoteKeys?
    @Upsert
    suspend fun upsert(keys: RemoteKeys)
}