package com.example.healthsync.data.datasource

import com.example.healthsync.domain.model.BloodOxygenSample
import com.example.healthsync.domain.model.BloodPressureSample
import com.example.healthsync.domain.model.HealthDataBatch
import com.example.healthsync.domain.model.HeartRateSample
import com.example.healthsync.domain.model.RestingHeartRateSample
import com.example.healthsync.domain.model.SleepSession
import com.example.healthsync.domain.model.StepRecord
import java.time.Instant

enum class HealthDataAvailability {
    Available,
    ProviderUpdateRequired,
    NotSupported
}

/**
 * Abstraction contract for external health data sources (Health Connect, Google Fit, Smartwatches, etc.)
 * Isolates data reading and conversion to internal domain models from sync and network logic.
 */
interface HealthDataSource {
    val sourceName: String
    val permissions: Set<String>

    fun checkAvailability(): HealthDataAvailability
    suspend fun hasAllPermissions(): Boolean
    suspend fun hasAnyPermission(): Boolean
    suspend fun hasBackgroundPermission(): Boolean

    suspend fun readHeartRate(from: Instant, to: Instant): List<HeartRateSample>
    suspend fun readRestingHeartRate(from: Instant, to: Instant): List<RestingHeartRateSample>
    suspend fun readDailySteps(from: Instant, to: Instant): List<StepRecord>
    suspend fun readBloodPressure(from: Instant, to: Instant): List<BloodPressureSample>
    suspend fun readBloodOxygen(from: Instant, to: Instant): List<BloodOxygenSample>
    suspend fun readSleepSessions(from: Instant, to: Instant): List<SleepSession>

    /**
     * Reads all available health metrics in the given range and converts them to internal domain models.
     */
    suspend fun readHealthBatch(from: Instant, to: Instant): HealthDataBatch {
        return HealthDataBatch(
            heartRate = readHeartRate(from, to),
            restingHeartRate = readRestingHeartRate(from, to),
            steps = readDailySteps(from, to),
            bloodPressure = readBloodPressure(from, to),
            bloodOxygen = readBloodOxygen(from, to),
            sleep = readSleepSessions(from, to),
        )
    }
}
