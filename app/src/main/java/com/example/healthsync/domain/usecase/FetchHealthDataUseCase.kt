package com.example.healthsync.domain.usecase

import com.example.healthsync.data.datasource.HealthDataSource
import com.example.healthsync.data.local.SecureConfigStore
import com.example.healthsync.domain.model.SyncPayload
import com.example.healthsync.domain.model.SyncWindow
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * UseCase to handle pipeline phase 1 & 2:
 * 1. Reads raw data from the configured [HealthDataSource] (e.g., Health Connect).
 * 2. Converts health metrics to internal TebData domain model [SyncPayload].
 */
@Singleton
class FetchHealthDataUseCase @Inject constructor(
    private val healthDataSource: HealthDataSource,
    private val config: SecureConfigStore,
) {
    suspend operator fun invoke(from: Instant, to: Instant): SyncPayload? {
        val batch = healthDataSource.readHealthBatch(from, to)
        if (batch.isEmpty()) return null

        val zone = ZoneId.systemDefault()
        return SyncPayload(
            deviceId = config.deviceId,
            syncedAt = to.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            window = SyncWindow(
                from = from.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                to = to.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
            ),
            steps = batch.steps,
            heartRate = batch.heartRate,
            restingHeartRate = batch.restingHeartRate,
            bloodPressure = batch.bloodPressure,
            bloodOxygen = batch.bloodOxygen,
            sleep = batch.sleep,
        )
    }
}
