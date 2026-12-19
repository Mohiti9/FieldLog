package com.example.fieldlog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(visit: VisitEntity)

    @Query("SELECT * FROM visits WHERE createdAt >= :start AND createdAt < :end ORDER BY createdAt DESC")
    fun observeBetween(start: Long, end: Long): Flow<List<VisitEntity>>

    @Query("SELECT * FROM visits ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<VisitEntity>>

    @Query("SELECT * FROM visits WHERE syncStatus IN ('PENDING','FAILED') ORDER BY createdAt")
    suspend fun getPending(): List<VisitEntity>

    @Query("UPDATE visits SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: String)
}
