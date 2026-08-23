package com.example.aapatmitra.model

enum class FirestoreLogLevel(val label: String, val badgeColorHex: Long) {
    INFO("INFO", 0xFF0284C7),
    SUCCESS("SUCCESS", 0xFF059669),
    WARN("WARN", 0xFFD97706),
    ERROR("ERROR", 0xFFDC2626),
    DEBUG("DEBUG", 0xFF64748B),
    NETWORK("NET_IO", 0xFF7C3AED)
}

data class FirestoreLogEntry(
    val id: String = "log_${System.currentTimeMillis()}_${(100..999).random()}",
    val timestamp: Long = System.currentTimeMillis(),
    val level: FirestoreLogLevel,
    val tag: String,
    val message: String,
    val collectionPath: String = "/active_requests",
    val payloadJson: String? = null,
    val isIncoming: Boolean = false,
    val durationMs: Long? = null
)

data class FirestoreListenerState(
    val collectionPath: String = "/active_requests",
    val documentPathPattern: String = "/active_requests/{requestId}",
    val queryFilter: String = "status == 'BROADCASTING' OR status == 'SEARCHING'",
    val isListenerActive: Boolean = true,
    val listenerType: String = "Real-Time Snapshot Stream & Polling Watchdog",
    val status: String = "CONNECTED",
    val lastSnapshotTimestamp: Long = System.currentTimeMillis(),
    val snapshotsReceivedCount: Int = 0,
    val activeRequestCount: Int = 0,
    val lastReceivedRequestId: String? = null,
    val lastError: String? = null,
    val latencyMs: Long = 0,
    val channelCode: String = "aapatmitra_dispatch_v2",
    val deviceId: String = "",
    val verifiedAt: Long? = null,
    val isVerificationPassed: Boolean = true,
    val verificationDetails: String = "Listener verified for collection '/active_requests'"
)
