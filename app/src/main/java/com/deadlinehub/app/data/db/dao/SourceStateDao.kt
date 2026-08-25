package com.deadlinehub.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.deadlinehub.app.data.db.entity.SourceStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SourceStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: SourceStateEntity)

    @Query("SELECT * FROM source_states WHERE sourceType = :sourceType LIMIT 1")
    fun getState(sourceType: String): Flow<SourceStateEntity?>

    @Query("SELECT * FROM source_states")
    fun getAllStates(): Flow<List<SourceStateEntity>>

    @Query("DELETE FROM source_states WHERE sourceType = :sourceType")
    suspend fun delete(sourceType: String): Int
}
