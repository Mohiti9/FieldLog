package com.example.fieldlog.data.sync

import com.example.fieldlog.domain.repository.VisitSyncControl
import com.example.fieldlog.domain.model.SyncWorkState
import kotlinx.coroutines.flow.Flow

class DefaultVisitSyncControl(
    private val scheduler: VisitSyncScheduler
) : VisitSyncControl {
    override val workState: Flow<SyncWorkState> = scheduler.observeWorkState()
    override fun requestSync() = scheduler.enqueue()
}
