package com.example.fieldlog.data.sync

import android.content.Context
import androidx.work.*
import com.example.fieldlog.VisitSyncApplication
import com.example.fieldlog.domain.model.SyncWorkState
import com.example.fieldlog.domain.model.SyncStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class VisitSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as VisitSyncApplication).container
        val visits = runCatching {
            container.getPendingVisits()
        }.getOrElse {
            return Result.retry()
        }

        var hasFailure = false
        visits.forEach { visit ->
            try {
                container.updateVisitSyncStatus(visit.id, SyncStatus.SYNCING)
                container.fakeVisitApi.upload(visit)
                container.updateVisitSyncStatus(visit.id, SyncStatus.SYNCED)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                container.updateVisitSyncStatus(visit.id, SyncStatus.FAILED)
                hasFailure = true
            }
        }

        return if (hasFailure && runAttemptCount < MAX_ATTEMPTS - 1) {
            Result.retry()
        } else {
            Result.success()
        }
    }

    companion object {
        private const val MAX_ATTEMPTS = 3
    }
}

class VisitSyncScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun enqueue() {
        val request = OneTimeWorkRequestBuilder<VisitSyncWorker>()
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 20, TimeUnit.SECONDS)
            .build()

        workManager.enqueueUniqueWork(SYNC_WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }

    fun observeWorkState(): Flow<SyncWorkState> = workManager.getWorkInfosForUniqueWorkFlow(SYNC_WORK_NAME).map { workInfos ->
        when {
            workInfos.any { it.state == WorkInfo.State.RUNNING } -> SyncWorkState.RUNNING
            workInfos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED } -> SyncWorkState.QUEUED
            else -> SyncWorkState.IDLE
        }
    }

    companion object {
        const val SYNC_WORK_NAME = "visit-sync"
    }
}
