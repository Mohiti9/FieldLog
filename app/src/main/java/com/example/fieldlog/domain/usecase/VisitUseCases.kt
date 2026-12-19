package com.example.fieldlog.domain.usecase

import com.example.fieldlog.domain.model.NewVisit
import com.example.fieldlog.domain.model.SyncStatus
import com.example.fieldlog.domain.repository.VisitRepository

class ObserveTodayVisits(private val repository: VisitRepository) {
    operator fun invoke(start: Long, end: Long) = repository.observeVisits(start, end)
}

class ObserveAllVisits(private val repository: VisitRepository) {
    operator fun invoke() = repository.observeAllVisits()
}

class SaveVisit(private val repository: VisitRepository) {
    suspend operator fun invoke(visit: NewVisit): Result<Unit> {
        if (visit.shopName.isBlank()) {
            return Result.failure(IllegalArgumentException("Shop name is required"))
        }
        return repository.save(
            visit.copy(
                shopName = visit.shopName.trim(),
                note = visit.note.trim()
            )
        )
    }
}

class GetPendingVisits(private val repository: VisitRepository) {
    suspend operator fun invoke() = repository.pendingVisits()
}

class UpdateVisitSyncStatus(private val repository: VisitRepository) {
    suspend operator fun invoke(id: String, status: SyncStatus) =
        repository.updateSyncStatus(id, status)
}
