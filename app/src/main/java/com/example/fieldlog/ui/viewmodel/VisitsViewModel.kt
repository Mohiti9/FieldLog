package com.example.fieldlog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fieldlog.domain.model.NewVisit
import com.example.fieldlog.domain.model.VisitOutcome
import com.example.fieldlog.domain.model.SyncWorkState
import com.example.fieldlog.domain.repository.VisitSyncControl
import com.example.fieldlog.domain.repository.VisitPhotoStorage
import com.example.fieldlog.domain.repository.NetworkStatusProvider
import com.example.fieldlog.domain.usecase.ObserveTodayVisits
import com.example.fieldlog.domain.usecase.ObserveAllVisits
import com.example.fieldlog.domain.usecase.SaveVisit
import com.example.fieldlog.ui.model.VisitsUiState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Calendar

class VisitsViewModel(
    private val observeTodayVisits: ObserveTodayVisits,
    private val observeAllVisits: ObserveAllVisits,
    private val saveVisit: SaveVisit,
    private val syncControl: VisitSyncControl,
    private val networkStatus: NetworkStatusProvider,
    private val photoStorage: VisitPhotoStorage
) : ViewModel() {

    private val uiState = MutableStateFlow(VisitsUiState())
    private val allVisits = MutableStateFlow(false)
    val state: StateFlow<VisitsUiState> = uiState.asStateFlow()

    init {
        networkStatus.isConnected
            .onEach { connected ->
                uiState.update { it.copy(isNetworkConnected = connected) }
            }
            .catch {
                uiState.update { it.copy(isNetworkConnected = false) }
            }
            .launchIn(viewModelScope)

        syncControl.workState
            .onEach { workState ->
                uiState.update { it.copy(syncWorkState = workState) }
            }
            .catch {
                uiState.update { it.copy(syncWorkState = SyncWorkState.IDLE) }
            }
            .launchIn(viewModelScope)

        allVisits
            .flatMapLatest { showAll ->
                if (showAll) {
                    observeAllVisits()
                } else {
                    val (start, end) = todayRange()
                    observeTodayVisits(start, end)
                }
            }
            .onEach { visits ->
                uiState.update { old ->
                    old.copy(
                        visits = visits,
                        isLoading = false,
                        showAllVisits = allVisits.value
                    )
                }
            }
            .catch {
                uiState.update { it.copy(isLoading = false, errorMessage = "Couldn’t load today’s visits.") }
            }
            .launchIn(viewModelScope)
    }

    fun save(name: String, outcome: VisitOutcome, note: String, imageUri: String?, onSaved: () -> Unit) {
        viewModelScope.launch {
            uiState.update { it.copy(isSaving = true, errorMessage = null) }
            var photoPath: String? = null

            try {
                if (imageUri != null) {
                    val storedPhoto = photoStorage.storeCompressedPhoto(imageUri)
                    if (storedPhoto.isFailure) {
                        uiState.update {
                            it.copy(
                                isSaving = false,
                                errorMessage = "Couldn’t process that photo. Choose another image or continue without one."
                            )
                        }
                        return@launch
                    }
                    photoPath = storedPhoto.getOrThrow()
                }

                val result = saveVisit(NewVisit(name, outcome, note, photoPath))
                if (result.isSuccess) {
                    uiState.update { it.copy(isSaving = false, errorMessage = null) }
                    syncControl.requestSync()
                    onSaved()
                } else {
                    photoPath?.let { photoStorage.deletePhoto(it) }
                    uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = result.exceptionOrNull()?.message ?: "Couldn’t save this visit. Try again."
                        )
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                photoPath?.let { photoStorage.deletePhoto(it) }
                uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "Couldn’t save this visit. Please try again."
                    )
                }
            }
        }
    }

    fun retrySync() {
        syncControl.requestSync()
    }

    fun showAllVisits(showAll: Boolean) {
        allVisits.value = showAll
        uiState.update { it.copy(showAllVisits = showAll, isLoading = true) }
    }

    fun dismissError() {
        uiState.update { it.copy(errorMessage = null) }
    }

    private fun todayRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        return start to calendar.timeInMillis
    }
}
