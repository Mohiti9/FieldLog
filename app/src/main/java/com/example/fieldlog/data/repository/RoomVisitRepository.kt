package com.example.fieldlog.data.repository

import androidx.room.withTransaction
import com.example.fieldlog.data.local.VisitDatabase
import com.example.fieldlog.data.local.VisitEntity
import com.example.fieldlog.domain.model.*
import com.example.fieldlog.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.CancellationException
import java.util.UUID

class RoomVisitRepository(private val database: VisitDatabase) : VisitRepository {
    private val dao = database.visitDao()

    override fun observeVisits(startInclusive: Long, endExclusive: Long): Flow<List<Visit>> =
        dao.observeBetween(startInclusive, endExclusive).map { rows ->
            rows.map(VisitEntity::toDomain)
        }

    override fun observeAllVisits(): Flow<List<Visit>> =
        dao.observeAll().map { rows ->
            rows.map(VisitEntity::toDomain)
        }

    override suspend fun save(visit: NewVisit): Result<Unit> {
        return try {
            database.withTransaction {
                dao.insert(
                    VisitEntity(
                        id = UUID.randomUUID().toString(),
                        shopName = visit.shopName,
                        outcome = visit.outcome.name,
                        note = visit.note,
                        createdAt = System.currentTimeMillis(),
                        syncStatus = SyncStatus.PENDING.name,
                        photoPath = visit.photoPath
                    )
                )
            }
            Result.success(Unit)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Result.failure(error)
        }
    }

    override suspend fun pendingVisits(): List<Visit> =
        dao.getPending().map(VisitEntity::toDomain)

    override suspend fun updateSyncStatus(id: String, status: SyncStatus) {
        dao.updateSyncStatus(id, status.name)
    }
}

private fun VisitEntity.toDomain() = Visit(
    id = id,
    shopName = shopName,
    outcome = VisitOutcome.entries.firstOrNull { it.name == outcome } ?: VisitOutcome.FOLLOW_UP,
    note = note,
    createdAt = createdAt,
    syncStatus = SyncStatus.entries.firstOrNull { it.name == syncStatus } ?: SyncStatus.PENDING,
    photoPath = photoPath
)
