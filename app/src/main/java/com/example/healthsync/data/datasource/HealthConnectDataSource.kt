package com.example.healthsync.data.datasource

import android.content.Context
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.BloodPressureRecord
import androidx.health.connect.client.records.DistanceRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.OxygenSaturationRecord
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.healthsync.domain.model.BloodOxygenSample
import com.example.healthsync.domain.model.BloodPressureSample
import com.example.healthsync.domain.model.HeartRateSample
import com.example.healthsync.domain.model.RestingHeartRateSample
import com.example.healthsync.domain.model.SleepSession
import com.example.healthsync.domain.model.SleepStage
import com.example.healthsync.domain.model.StepRecord
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Production-hardened Health Connect implementation of [HealthDataSource].
 * Communicates with [HealthConnectClient] and converts raw Google Health Connect records
 * to internal TebData domain models with comprehensive exception isolation.
 */
@Singleton
class HealthConnectDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) : HealthDataSource {

    override val sourceName: String = "HealthConnect"

    override val permissions: Set<String> = setOf(
        HealthPermission.getReadPermission(HeartRateRecord::class),
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(DistanceRecord::class),
        HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(BloodPressureRecord::class),
        HealthPermission.getReadPermission(OxygenSaturationRecord::class),
        HealthPermission.getReadPermission(RestingHeartRateRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
    )

    override fun checkAvailability(): HealthDataAvailability = runCatching {
        when (HealthConnectClient.getSdkStatus(context)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthDataAvailability.Available
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthDataAvailability.ProviderUpdateRequired
            else -> HealthDataAvailability.NotSupported
        }
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Error checking Health Connect SDK availability", e)
        HealthDataAvailability.NotSupported
    }

    private fun client(): HealthConnectClient? = runCatching {
        if (checkAvailability() == HealthDataAvailability.Available) {
            HealthConnectClient.getOrCreate(context)
        } else null
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Error creating HealthConnectClient instance", e)
        null
    }

    override suspend fun hasAllPermissions(): Boolean = runCatching {
        val c = client() ?: return false
        val granted = c.permissionController.getGrantedPermissions()
        granted.containsAll(permissions)
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Error checking permissions", e)
        false
    }

    override suspend fun hasAnyPermission(): Boolean = runCatching {
        val c = client() ?: return false
        val granted = c.permissionController.getGrantedPermissions()
        granted.any { permissions.contains(it) }
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Error checking any permissions", e)
        false
    }

    override suspend fun hasBackgroundPermission(): Boolean = runCatching {
        val c = client() ?: return false
        val granted = c.permissionController.getGrantedPermissions()
        granted.contains("androidx.health.connect.permission.HEALTH_CONNECT_BACKGROUND_READ")
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Error checking background permission", e)
        false
    }

    override suspend fun readHeartRate(from: Instant, to: Instant): List<HeartRateSample> = runCatching {
        val c = client() ?: return emptyList()
        val resp = c.readRecords(
            ReadRecordsRequest(
                recordType = HeartRateRecord::class,
                timeRangeFilter = TimeRangeFilter.between(from, to),
            )
        )
        resp.records.flatMap { rec ->
            rec.samples.map {
                val zone = ZoneId.systemDefault()
                HeartRateSample(
                    timestamp = it.time.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                    bpm = it.beatsPerMinute,
                )
            }
        }
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Failed to read heart rate records", e)
        emptyList()
    }

    override suspend fun readRestingHeartRate(from: Instant, to: Instant): List<RestingHeartRateSample> = runCatching {
        val c = client() ?: return emptyList()
        val resp = c.readRecords(
            ReadRecordsRequest(
                recordType = RestingHeartRateRecord::class,
                timeRangeFilter = TimeRangeFilter.between(from, to),
            )
        )
        resp.records.map {
            val zone = ZoneId.systemDefault()
            RestingHeartRateSample(
                timestamp = it.time.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                bpm = it.beatsPerMinute,
            )
        }
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Failed to read resting heart rate records", e)
        emptyList()
    }

    override suspend fun readDailySteps(from: Instant, to: Instant): List<StepRecord> = runCatching {
        val c = client() ?: return emptyList()
        val zone = ZoneId.systemDefault()
        val startDate = from.atZone(zone).toLocalDate()
        val endDate = to.atZone(zone).toLocalDate()
        val out = mutableListOf<StepRecord>()
        var d = startDate
        while (!d.isAfter(endDate)) {
            val dayStart = d.atStartOfDay(zone).toInstant()
            val dayEnd = d.plusDays(1).atStartOfDay(zone).toInstant()
            val agg = c.aggregate(
                AggregateRequest(
                    metrics = setOf(
                        StepsRecord.COUNT_TOTAL,
                        DistanceRecord.DISTANCE_TOTAL
                    ),
                    timeRangeFilter = TimeRangeFilter.between(dayStart, dayEnd),
                )
            )
            val steps = agg[StepsRecord.COUNT_TOTAL] ?: 0L
            val distance = agg[DistanceRecord.DISTANCE_TOTAL]?.inKilometers ?: 0.0

            var calories = 0.0
            var pageToken: String? = null
            do {
                val calorieResp = c.readRecords(
                    ReadRecordsRequest(
                        recordType = TotalCaloriesBurnedRecord::class,
                        timeRangeFilter = TimeRangeFilter.between(dayStart, dayEnd),
                        pageToken = pageToken
                    )
                )
                calories += calorieResp.records.sumOf { it.energy.inKilocalories }
                pageToken = calorieResp.pageToken
            } while (pageToken != null)

            if (steps > 0L || distance > 0.0 || calories > 0.0) {
                out += StepRecord(
                    date = d.toString(),
                    count = steps,
                    distanceKm = distance,
                    caloriesBurned = calories
                )
            }
            d = d.plusDays(1)
        }
        out
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Failed to read daily steps records", e)
        emptyList()
    }

    override suspend fun readBloodPressure(from: Instant, to: Instant): List<BloodPressureSample> = runCatching {
        val c = client() ?: return emptyList()
        val resp = c.readRecords(
            ReadRecordsRequest(
                recordType = BloodPressureRecord::class,
                timeRangeFilter = TimeRangeFilter.between(from, to),
            )
        )
        resp.records.map {
            val zone = ZoneId.systemDefault()
            BloodPressureSample(
                timestamp = it.time.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                systolic = it.systolic.inMillimetersOfMercury,
                diastolic = it.diastolic.inMillimetersOfMercury,
            )
        }
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Failed to read blood pressure records", e)
        emptyList()
    }

    override suspend fun readBloodOxygen(from: Instant, to: Instant): List<BloodOxygenSample> = runCatching {
        val c = client() ?: return emptyList()
        val resp = c.readRecords(
            ReadRecordsRequest(
                recordType = OxygenSaturationRecord::class,
                timeRangeFilter = TimeRangeFilter.between(from, to),
            )
        )
        resp.records.map {
            val zone = ZoneId.systemDefault()
            BloodOxygenSample(
                timestamp = it.time.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                percentage = it.percentage.value,
            )
        }
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Failed to read blood oxygen records", e)
        emptyList()
    }

    override suspend fun readSleepSessions(from: Instant, to: Instant): List<SleepSession> = runCatching {
        val c = client() ?: return emptyList()
        val resp = c.readRecords(
            ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(from, to),
            )
        )
        resp.records.map { session ->
            val totalDuration = Duration.between(session.startTime, session.endTime).toMinutes()

            var light = 0L
            var deep = 0L
            var rem = 0L
            var awake = 0L

            val stageList = session.stages.map { stage ->
                val zone = ZoneId.systemDefault()
                val duration = Duration.between(stage.startTime, stage.endTime).toMinutes()
                when (stage.stage) {
                    SleepSessionRecord.STAGE_TYPE_LIGHT -> light += duration
                    SleepSessionRecord.STAGE_TYPE_DEEP -> deep += duration
                    SleepSessionRecord.STAGE_TYPE_REM -> rem += duration
                    SleepSessionRecord.STAGE_TYPE_AWAKE -> awake += duration
                }
                SleepStage(
                    startTime = stage.startTime.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                    endTime = stage.endTime.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                    stage = stage.stage,
                    durationMinutes = duration
                )
            }

            val zone = ZoneId.systemDefault()
            SleepSession(
                startTime = session.startTime.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                endTime = session.endTime.atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                totalDurationMinutes = totalDuration,
                lightSleepMinutes = light,
                deepSleepMinutes = deep,
                remSleepMinutes = rem,
                awakeMinutes = awake,
                stages = stageList
            )
        }
    }.getOrElse { e ->
        Log.e("HealthConnectDS", "Failed to read sleep sessions records", e)
        emptyList()
    }
}
