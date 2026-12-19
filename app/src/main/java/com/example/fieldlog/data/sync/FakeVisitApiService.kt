package com.example.fieldlog.data.sync

import android.content.Context
import com.example.fieldlog.domain.model.Visit
import kotlinx.coroutines.delay

class FakeVisitApiService(context: Context) {
    private val connectivityManager = context.getSystemService(android.net.ConnectivityManager::class.java)

    suspend fun upload(visit: Visit) {
        delay(800)
        val activeNetwork = connectivityManager.activeNetwork
        val hasInternet = activeNetwork?.let { network ->
            connectivityManager.getNetworkCapabilities(network)
                ?.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        } ?: false
        check(hasInternet) { "No validated network connection" }
        // A real API would send visit.id as its idempotency key.
        check(visit.id.isNotBlank())
    }
}
