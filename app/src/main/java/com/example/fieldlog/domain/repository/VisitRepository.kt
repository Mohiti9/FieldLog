package com.example.fieldlog.domain.repository

import com.example.fieldlog.domain.model.NewVisit
import com.example.fieldlog.domain.model.SyncStatus
import com.example.fieldlog.domain.model.Visit
import kotlinx.coroutines.flow.Flow

interface VisitRepository {
    fun observeVisits(startInclusive: Long, endExclusive: Long): Flow<List<Visit>>
    fun observeAllVisits(): Flow<List<Visit>>
    suspend fun save(visit: NewVisit): Result<Unit>
    suspend fun pendingVisits(): List<Visit>
    suspend fun updateSyncStatus(id: String, status: SyncStatus)
}
