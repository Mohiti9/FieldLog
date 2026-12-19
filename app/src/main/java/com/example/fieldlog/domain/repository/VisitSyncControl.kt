package com.example.fieldlog.domain.repository

import com.example.fieldlog.domain.model.SyncWorkState
import kotlinx.coroutines.flow.Flow

interface VisitSyncControl {
    val workState: Flow<SyncWorkState>
    fun requestSync()
}
