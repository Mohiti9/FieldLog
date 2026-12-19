package com.example.fieldlog.domain.model

enum class VisitOutcome(val label: String) {
    ORDER_PLACED("Order placed"),
    FOLLOW_UP("Follow-up needed"),
    NOT_INTERESTED("Not interested"),
    SHOP_CLOSED("Shop closed")
}

enum class SyncStatus {
    PENDING,
    SYNCING,
    SYNCED,
    FAILED
}

enum class SyncWorkState {
    IDLE,
    QUEUED,
    RUNNING
}

data class Visit(
    val id: String,
    val shopName: String,
    val outcome: VisitOutcome,
    val note: String,
    val createdAt: Long,
    val syncStatus: SyncStatus,
    val photoPath: String? = null
)

data class NewVisit(
    val shopName: String,
    val outcome: VisitOutcome,
    val note: String,
    val photoPath: String? = null
)
