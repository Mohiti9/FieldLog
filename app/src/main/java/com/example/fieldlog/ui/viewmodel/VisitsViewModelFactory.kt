package com.example.fieldlog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.fieldlog.di.AppContainer

class VisitsViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(VisitsViewModel::class.java))
        return VisitsViewModel(
            observeTodayVisits = container.observeTodayVisits,
            observeAllVisits = container.observeAllVisits,
            saveVisit = container.saveVisit,
            syncControl = container.syncControl,
            networkStatus = container.networkStatus,
            photoStorage = container.photoStorage
        ) as T
    }
}
