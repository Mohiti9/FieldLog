package com.example.fieldlog.ui.model

import com.example.fieldlog.domain.model.SyncWorkState

data class VisitsUiState(
    val visits: List<com.example.fieldlog.domain.model.Visit> = emptyList(),
    val isNetworkConnected: Boolean = false,
    val showAllVisits: Boolean = false,
    val syncWorkState: SyncWorkState = SyncWorkState.IDLE,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isLoading: Boolean = true
)