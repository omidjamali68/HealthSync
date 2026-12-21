package com.example.healthsync.data.repository

import com.example.healthsync.data.datasource.HealthDataAvailability
import com.example.healthsync.data.datasource.HealthDataSource
import com.example.healthsync.domain.model.BloodOxygenSample
import com.example.healthsync.domain.model.BloodPressureSample
import com.example.healthsync.domain.model.HeartRateSample
import com.example.healthsync.domain.model.RestingHeartRateSample
import com.example.healthsync.domain.model.SleepSession
import com.example.healthsync.domain.model.StepRecord
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository layer acting as a clean facade for health data management and querying.
 * Delegates actual data collection and permissions to [HealthDataSource].
 */
@Singleton
class HealthRepository @Inject constructor(
    private val dataSource: HealthDataSource,
) {
    val permissions: Set<String> get() = dataSource.permissions

    enum class Availability { Available, ProviderUpdateRequired, NotSupported }

    fun availability(): Availability = when (dataSource.checkAvailability()) {
        HealthDataAvailability.Available -> Availability.Available
        HealthDataAvailability.ProviderUpdateRequired -> Availability.ProviderUpdateRequired
        HealthDataAvailability.NotSupported -> Availability.NotSupported
    }

    suspend fun hasAllPermissions(): Boolean = dataSource.hasAllPermissions()
    suspend fun hasAnyPermission(): Boolean = dataSource.hasAnyPermission()
    suspend fun hasBackgroundPermission(): Boolean = dataSource.hasBackgroundPermission()

    suspend fun readHeartRate(from: Instant, to: Instant): List<HeartRateSample> =
        dataSource.readHeartRate(from, to)

    suspend fun readRestingHeartRate(from: Instant, to: Instant): List<RestingHeartRateSample> =
        dataSource.readRestingHeartRate(from, to)

    suspend fun readDailySteps(from: Instant, to: Instant): List<StepRecord> =
        dataSource.readDailySteps(from, to)

    suspend fun readBloodPressure(from: Instant, to: Instant): List<BloodPressureSample> =
        dataSource.readBloodPressure(from, to)

    suspend fun readBloodOxygen(from: Instant, to: Instant): List<BloodOxygenSample> =
        dataSource.readBloodOxygen(from, to)

    suspend fun readSleepSessions(from: Instant, to: Instant): List<SleepSession> =
        dataSource.readSleepSessions(from, to)
}
