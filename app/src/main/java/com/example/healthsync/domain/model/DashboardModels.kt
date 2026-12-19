package com.example.healthsync.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DashboardSummaryDto(
    @SerialName("healthMetrics")
    val healthMetrics: HealthMetricsSummaryDto? = null,
    @SerialName("latestMedicalRecords")
    val latestMedicalRecords: List<MedicalRecordSummaryDto>? = null,
    @SerialName("isHealthConnectConnected")
    val isHealthConnectConnected: Boolean = false,
    @SerialName("attentionItems")
    val attentionItems: List<DashboardAttentionItemDto>? = null
)

@Serializable
data class HealthMetricsSummaryDto(
    @SerialName("bloodOxygen")
    val bloodOxygen: MetricValueSummaryDto? = null,
    @SerialName("bloodSugar")
    val bloodSugar: MetricValueSummaryDto? = null,
    @SerialName("bloodPressure")
    val bloodPressure: MetricValueSummaryDto? = null
)

@Serializable
data class MetricValueSummaryDto(
    @SerialName("value")
    val value: Double? = null,
    @SerialName("secondaryValue")
    val secondaryValue: Double? = null,
    @SerialName("recordedAt")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val recordedAt: String? = null
)

@Serializable
data class MedicalRecordSummaryDto(
    @SerialName("id")
    @Serializable(with = FlexibleStringSerializer::class)
    val id: String = "",
    @SerialName("title")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val title: String? = null,
    @SerialName("recordDate")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val recordDate: String? = null
)

@Serializable
data class DashboardAttentionItemDto(
    @SerialName("recordId")
    @Serializable(with = FlexibleStringSerializer::class)
    val recordId: String = "",
    @SerialName("fileId")
    @Serializable(with = FlexibleStringSerializer::class)
    val fileId: String = "",
    @SerialName("fileName")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val fileName: String? = null,
    @SerialName("sourceLabel")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val sourceLabel: String? = null,
    @SerialName("summary")
    @Serializable(with = FlexibleStringSerializer::class)
    val summary: String = "",
    @SerialName("severity")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val severity: String? = null,
    @SerialName("updatedAtUtc")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val updatedAtUtc: String? = null,
    @SerialName("recordDate")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val recordDate: String? = null
)

@Serializable
data class MedicalSummaryDto(
    @SerialName("records")
    val records: List<MedicalSummaryRecordDto> = emptyList()
)

@Serializable
data class MedicalSummaryRecordDto(
    @SerialName("id")
    @Serializable(with = FlexibleStringSerializer::class)
    val id: String = "",
    @SerialName("title")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val title: String? = null,
    @SerialName("recordDate")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val recordDate: String? = null,
    @SerialName("fileInterpretations")
    val fileInterpretations: List<MedicalSummaryFileDto> = emptyList()
)

@Serializable
data class MedicalSummaryFileDto(
    @SerialName("fileId")
    @Serializable(with = FlexibleStringSerializer::class)
    val fileId: String = "",
    @SerialName("fileName")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val fileName: String? = null,
    @SerialName("extension")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val extension: String? = null,
    @SerialName("attentionSeverity")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val attentionSeverity: String? = null,
    @SerialName("attentionSummary")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val attentionSummary: String? = null,
    @SerialName("updatedAtUtc")
    @Serializable(with = FlexibleNullableStringSerializer::class)
    val updatedAtUtc: String? = null
)
