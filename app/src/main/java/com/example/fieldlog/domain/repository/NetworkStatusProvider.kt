package com.example.fieldlog.domain.repository

import kotlinx.coroutines.flow.Flow

interface NetworkStatusProvider {
    val isConnected: Flow<Boolean>
}
