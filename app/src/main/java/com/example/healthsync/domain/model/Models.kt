package com.example.healthsync.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class HeartRateSample(
    val timestamp: String, // ISO-8601 UTC
    val bpm: Long,
)

@Serializable
data class RestingHeartRateSample(
    val timestamp: String,
    val bpm: Long,
)

@Serializable
data class StepRecord(
    val date: String, // yyyy-MM-dd
    val count: Long,
    val distanceKm: Double,
    val caloriesBurned: Double,
)

@Serializable
data class BloodPressureSample(
    val timestamp: String,
    val systolic: Double,
    val diastolic: Double,
)

@Serializable
data class BloodOxygenSample(
    val timestamp: String,
    val percentage: Double,
)

@Serializable
data class SleepStage(
    val startTime: String,
    val endTime: String,
    val stage: Int, // 1: Awake, 2: Sleeping, 3: Out-of-bed, 4: Light, 5: Deep, 6: REM
    val durationMinutes: Long,
)

@Serializable
data class SleepSession(
    val startTime: String,
    val endTime: String,
    val totalDurationMinutes: Long,
    val lightSleepMinutes: Long,
    val deepSleepMinutes: Long,
    val remSleepMinutes: Long,
    val awakeMinutes: Long,
    val stages: List<SleepStage>,
)

@Serializable
data class SyncWindow(val from: String, val to: String)

@Serializable
data class SyncPayload(
    val deviceId: String,
    val syncedAt: String,
    val window: SyncWindow,
    val steps: List<StepRecord>,
    val heartRate: List<HeartRateSample>,
    val restingHeartRate: List<RestingHeartRateSample>,
    val bloodPressure: List<BloodPressureSample>,
    val bloodOxygen: List<BloodOxygenSample>,
    val sleep: List<SleepSession>,
)

/** Internal domain container for health metrics before packaging into API SyncPayload */
data class HealthDataBatch(
    val steps: List<StepRecord> = emptyList(),
    val heartRate: List<HeartRateSample> = emptyList(),
    val restingHeartRate: List<RestingHeartRateSample> = emptyList(),
    val bloodPressure: List<BloodPressureSample> = emptyList(),
    val bloodOxygen: List<BloodOxygenSample> = emptyList(),
    val sleep: List<SleepSession> = emptyList(),
) {
    fun isEmpty(): Boolean =
        steps.isEmpty() && heartRate.isEmpty() && restingHeartRate.isEmpty() &&
                bloodPressure.isEmpty() && bloodOxygen.isEmpty() && sleep.isEmpty()

    fun isNotEmpty(): Boolean = !isEmpty()
}

@Serializable
data class IngestResponse(val accepted: Boolean = true, val message: String? = null)
