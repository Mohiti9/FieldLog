package com.example.fieldlog.di

import android.content.Context
import com.example.fieldlog.data.local.VisitDatabase
import com.example.fieldlog.data.repository.RoomVisitRepository
import com.example.fieldlog.data.repository.InternalVisitPhotoStorage
import com.example.fieldlog.data.sync.FakeVisitApiService
import com.example.fieldlog.data.sync.DefaultVisitSyncControl
import com.example.fieldlog.data.sync.AndroidNetworkStatusProvider
import com.example.fieldlog.data.sync.VisitSyncScheduler
import com.example.fieldlog.domain.repository.VisitRepository
import com.example.fieldlog.domain.repository.VisitSyncControl
import com.example.fieldlog.domain.repository.VisitPhotoStorage
import com.example.fieldlog.domain.repository.NetworkStatusProvider
import com.example.fieldlog.domain.usecase.*

class AppContainer(context: Context) {
    private val database = VisitDatabase.get(context)
    val visitRepository: VisitRepository = RoomVisitRepository(database)
    val fakeVisitApi = FakeVisitApiService(context)
    val syncControl: VisitSyncControl = DefaultVisitSyncControl(VisitSyncScheduler(context))
    val networkStatus: NetworkStatusProvider = AndroidNetworkStatusProvider(context)
    val photoStorage: VisitPhotoStorage = InternalVisitPhotoStorage(context)
    val observeTodayVisits = ObserveTodayVisits(visitRepository)
    val observeAllVisits = ObserveAllVisits(visitRepository)
    val saveVisit = SaveVisit(visitRepository)
    val getPendingVisits = GetPendingVisits(visitRepository)
    val updateVisitSyncStatus = UpdateVisitSyncStatus(visitRepository)
}
