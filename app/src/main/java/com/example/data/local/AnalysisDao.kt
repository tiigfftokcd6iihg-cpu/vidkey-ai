package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AnalysisDao {
    @Query("SELECT * FROM video_analyses ORDER BY analyzedAtMillis DESC")
    fun getAllAnalyses(): Flow<List<AnalysisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnalysis(entity: AnalysisEntity): Long

    @Query("DELETE FROM video_analyses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM video_analyses")
    suspend fun clearAll()
}
