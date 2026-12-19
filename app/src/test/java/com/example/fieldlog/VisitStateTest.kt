package com.example.fieldlog

import com.example.fieldlog.domain.model.NewVisit
import com.example.fieldlog.domain.model.SyncStatus
import com.example.fieldlog.domain.model.VisitOutcome
import com.example.fieldlog.domain.repository.VisitRepository
import com.example.fieldlog.domain.usecase.SaveVisit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class VisitStateTest {

    @Test
    fun validVisitIsTrimmedAndPersistedThroughRepository() = runBlocking {
        val repository = FakeVisitRepository()
        val result = SaveVisit(repository)(
            NewVisit(
                shopName = "  Northside Grocery ",
                outcome = VisitOutcome.ORDER_PLACED,
                note = "  Restock Friday  "
            )
        )

        assertTrue(result.isSuccess)
        assertEquals("Northside Grocery", repository.saved?.shopName)
        assertEquals("Restock Friday", repository.saved?.note)
        assertEquals(SyncStatus.PENDING, repository.savedStatus)
    }

    @Test
    fun blankShopNameIsRejectedWithoutRepositoryWrite() = runBlocking {
        val repository = FakeVisitRepository()
        val result = SaveVisit(repository)(
            NewVisit(
                shopName = "  ",
                outcome = VisitOutcome.FOLLOW_UP,
                note = "note"
            )
        )

        assertTrue(result.isFailure)
        assertNull(repository.saved)
    }

    @Test
    fun syncStatusTransitionsAndOutcomesAreExplicit() {
        assertEquals(
            listOf("PENDING", "SYNCING", "SYNCED", "FAILED"),
            SyncStatus.entries.map { it.name }
        )
        assertEquals(4, VisitOutcome.entries.map { it.label }.distinct().size)
    }

    private class FakeVisitRepository : VisitRepository {
        var saved: NewVisit? = null
        var savedStatus: SyncStatus? = null

        override fun observeVisits(startInclusive: Long, endExclusive: Long): Flow<List<com.example.fieldlog.domain.model.Visit>> = emptyFlow()

        override fun observeAllVisits(): Flow<List<com.example.fieldlog.domain.model.Visit>> = emptyFlow()

        override suspend fun save(visit: NewVisit): Result<Unit> {
            saved = visit
            savedStatus = SyncStatus.PENDING
            return Result.success(Unit)
        }

        override suspend fun pendingVisits() = emptyList<com.example.fieldlog.domain.model.Visit>()

        override suspend fun updateSyncStatus(id: String, status: SyncStatus) { }
    }
}
