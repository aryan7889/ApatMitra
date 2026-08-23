package com.example.aapatmitra.data.cloud

import android.util.Log
import com.example.aapatmitra.model.FirestoreListenerState
import com.example.aapatmitra.model.FirestoreLogEntry
import com.example.aapatmitra.model.FirestoreLogLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

/**
 * Robust Logging and Diagnostics Engine for Firestore / Realtime Connection.
 * Tracks listener lifecycle, snapshot emissions, query filters, and document mutations
 * specifically for the driver's 'active_requests' collection.
 */
object FirestoreLogger {

    private const val TAG_PREFIX = "FirestoreConn"
    private const val MAX_LOGS = 300
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    private val _logEntries = MutableStateFlow<List<FirestoreLogEntry>>(emptyList())
    val logEntries: StateFlow<List<FirestoreLogEntry>> = _logEntries.asStateFlow()

    private val _listenerState = MutableStateFlow(FirestoreListenerState())
    val listenerState: StateFlow<FirestoreListenerState> = _listenerState.asStateFlow()

    init {
        logInfo(
            tag = "INIT",
            message = "Firestore Connection Diagnostics System initialized. Target collection: /active_requests",
            collectionPath = "/active_requests"
        )
    }

    fun log(
        level: FirestoreLogLevel,
        tag: String,
        message: String,
        collectionPath: String = "/active_requests",
        payloadJson: String? = null,
        isIncoming: Boolean = false,
        durationMs: Long? = null
    ) {
        val entry = FirestoreLogEntry(
            level = level,
            tag = tag,
            message = message,
            collectionPath = collectionPath,
            payloadJson = payloadJson,
            isIncoming = isIncoming,
            durationMs = durationMs
        )

        // Native Android Logcat output
        val fullTag = "$TAG_PREFIX/$tag"
        val logMsg = "[$collectionPath] $message ${if (payloadJson != null) "| Payload: $payloadJson" else ""}"
        when (level) {
            FirestoreLogLevel.INFO -> Log.i(fullTag, logMsg)
            FirestoreLogLevel.SUCCESS -> Log.i(fullTag, "✓ $logMsg")
            FirestoreLogLevel.WARN -> Log.w(fullTag, "! $logMsg")
            FirestoreLogLevel.ERROR -> Log.e(fullTag, "✗ $logMsg")
            FirestoreLogLevel.DEBUG -> Log.d(fullTag, logMsg)
            FirestoreLogLevel.NETWORK -> Log.v(fullTag, "<-> $logMsg")
        }

        // In-memory rolling log buffer
        synchronized(this) {
            val current = _logEntries.value.toMutableList()
            current.add(0, entry) // newest first
            if (current.size > MAX_LOGS) {
                _logEntries.value = current.subList(0, MAX_LOGS)
            } else {
                _logEntries.value = current
            }
        }
    }

    fun logInfo(tag: String, message: String, collectionPath: String = "/active_requests", payload: String? = null) {
        log(FirestoreLogLevel.INFO, tag, message, collectionPath, payload)
    }

    fun logSuccess(tag: String, message: String, collectionPath: String = "/active_requests", payload: String? = null, durationMs: Long? = null) {
        log(FirestoreLogLevel.SUCCESS, tag, message, collectionPath, payload, durationMs = durationMs)
    }

    fun logWarn(tag: String, message: String, collectionPath: String = "/active_requests", payload: String? = null) {
        log(FirestoreLogLevel.WARN, tag, message, collectionPath, payload)
    }

    fun logError(tag: String, message: String, collectionPath: String = "/active_requests", payload: String? = null, exception: Throwable? = null) {
        val errorDetail = if (exception != null) "$message | Exception: ${exception.javaClass.simpleName}: ${exception.message}" else message
        log(FirestoreLogLevel.ERROR, tag, errorDetail, collectionPath, payload)
    }

    fun logNetwork(tag: String, message: String, collectionPath: String = "/active_requests", payload: String? = null, isIncoming: Boolean = false, durationMs: Long? = null) {
        log(FirestoreLogLevel.NETWORK, tag, message, collectionPath, payload, isIncoming, durationMs)
    }

    fun updateListenerState(transform: (FirestoreListenerState) -> FirestoreListenerState) {
        _listenerState.value = transform(_listenerState.value)
    }

    fun recordSnapshotReceived(requestId: String?, docCount: Int = 1, rawPayload: String? = null) {
        updateListenerState { state ->
            state.copy(
                lastSnapshotTimestamp = System.currentTimeMillis(),
                snapshotsReceivedCount = state.snapshotsReceivedCount + 1,
                activeRequestCount = docCount,
                lastReceivedRequestId = requestId ?: state.lastReceivedRequestId,
                status = "CONNECTED (SNAPSHOT_RECEIVED)"
            )
        }
        logSuccess(
            tag = "SNAPSHOT_EVENT",
            message = "Received snapshot for collection '/active_requests' [Doc count: $docCount, ReqId: ${requestId ?: "N/A"}]",
            collectionPath = "/active_requests",
            payload = rawPayload
        )
    }

    fun clearLogs() {
        _logEntries.value = emptyList()
        logInfo("LOG_CLEARED", "Diagnostic log history cleared by user.")
    }

    fun exportLogsAsText(): String {
        val sb = StringBuilder()
        val currentState = _listenerState.value
        sb.appendLine("==================================================")
        sb.appendLine("AAPATMITRA FIRESTORE CONNECTION DIAGNOSTIC REPORT")
        sb.appendLine("Exported At: ${timeFormat.format(Date())}")
        sb.appendLine("==================================================")
        sb.appendLine("Target Collection: ${currentState.collectionPath}")
        sb.appendLine("Document Path:     ${currentState.documentPathPattern}")
        sb.appendLine("Query Filter:      ${currentState.queryFilter}")
        sb.appendLine("Listener Status:   ${currentState.status}")
        sb.appendLine("Listener Active:   ${currentState.isListenerActive}")
        sb.appendLine("Channel/Topic:     ${currentState.channelCode}")
        sb.appendLine("Device Identifier: ${currentState.deviceId}")
        sb.appendLine("Total Snapshots:   ${currentState.snapshotsReceivedCount}")
        sb.appendLine("Last Received ID:  ${currentState.lastReceivedRequestId ?: "None"}")
        sb.appendLine("Verification Pass: ${currentState.isVerificationPassed}")
        sb.appendLine("Verification Info: ${currentState.verificationDetails}")
        sb.appendLine("--------------------------------------------------")
        sb.appendLine("EVENT TRACE LOGS (${_logEntries.value.size} entries):")
        sb.appendLine("--------------------------------------------------")

        for (entry in _logEntries.value) {
            val timeStr = timeFormat.format(Date(entry.timestamp))
            val dir = if (entry.isIncoming) "<- [IN]" else if (entry.level == FirestoreLogLevel.NETWORK) "-> [OUT]" else "   [--]"
            sb.appendLine("[$timeStr] [${entry.level.label}] $dir [${entry.tag}] ${entry.collectionPath}: ${entry.message}")
            if (entry.payloadJson != null) {
                sb.appendLine("    Payload: ${entry.payloadJson}")
            }
        }
        sb.appendLine("==================================================")
        return sb.toString()
    }
}
