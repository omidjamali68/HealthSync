package com.example.healthsync.sync

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.healthsync.data.local.SecureConfigStore
import com.example.healthsync.data.repository.HealthRepository
import com.example.healthsync.data.repository.SyncRepository
import com.example.healthsync.domain.usecase.FetchHealthDataUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Instant
import java.time.temporal.ChronoUnit

/**
 * Production-ready periodic background sync worker.
 * Pipeline:
 * 1. Reads raw data from Health Connect via [FetchHealthDataUseCase].
 * 2. Transforms records into internal domain models ([SyncPayload]).
 * 3. Enqueues payload and transmits it to the TebData REST API endpoint via [SyncRepository].
 */
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val healthRepository: HealthRepository,
    private val fetchHealthDataUseCase: FetchHealthDataUseCase,
    private val syncRepository: SyncRepository,
    private val config: SecureConfigStore,
    private val scheduler: SyncScheduler,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = runCatching {
        Log.d("SyncWorker", "Starting sync work...")

        if (tags.contains("DAILY_SYNC")) {
            scheduler.scheduleDailySync()
        }

        if (!config.isConfigured()) {
            Log.w("SyncWorker", "Sync skipped: App not configured. " +
                    "BaseURL: ${config.baseUrl.isNotBlank()}, " +
                    "AuthToken: ${config.authToken.isNotBlank()}, " +
                    "DeviceId: ${config.deviceId.isNotBlank()}")
            return Result.success()
        }

        if (!healthRepository.hasAnyPermission()) {
            Log.w("SyncWorker", "Sync skipped: No health permissions granted by user")
            return Result.success()
        }

        if (!healthRepository.hasBackgroundPermission()) {
            Log.w("SyncWorker", "Sync warning: Missing Background Read permission. Sync might be restricted when app is closed.")
        }

        val isRetry = runAttemptCount > 0
        if (!isRetry) {
            val now = Instant.now()
            val lastSync = config.lastSyncTimestamp
            val from = if (lastSync > 0) {
                Instant.ofEpochMilli(lastSync)
            } else {
                now.minus(24, ChronoUnit.HOURS)
            }

            Log.d("SyncWorker", "Reading health data from $from to $now")

            // Pipeline Step 1 & 2: Read from Health Connect & Map to internal domain model SyncPayload
            val payload = fetchHealthDataUseCase(from, now)

            if (payload != null) {
                Log.d("SyncWorker", "Health data transformed into internal domain model. Enqueuing batch...")
                // Pipeline Step 3: Enqueue payload for API transmission
                syncRepository.enqueue(payload)
                Log.d("SyncWorker", "Payload enqueued successfully")
            } else {
                Log.d("SyncWorker", "No new health records found to enqueue")
            }

            config.lastSyncTimestamp = now.toEpochMilli()
        } else {
            Log.d("SyncWorker", "Retry attempt $runAttemptCount: skipping data collection to avoid duplicates")
        }

        Log.d("SyncWorker", "Draining queue to TebData API...")
        val allOk = syncRepository.drainQueue()
        Log.d("SyncWorker", "Sync work finished. All OK: $allOk")
        if (allOk) Result.success() else Result.retry()
    }.getOrElse { e ->
        Log.e("SyncWorker", "Sync work failed with exception", e)
        Result.retry()
    }

    companion object {
        const val UNIQUE_NAME = "healthsync_periodic"
        const val ONE_SHOT = "healthsync_oneshot"
        const val DAILY_SYNC_NAME = "healthsync_daily"
    }
}
