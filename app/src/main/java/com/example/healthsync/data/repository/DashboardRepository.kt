package com.example.healthsync.data.repository

import android.util.Log
import com.example.healthsync.data.local.SecureConfigStore
import com.example.healthsync.data.remote.DashboardApi
import com.example.healthsync.domain.model.DashboardAttentionItemDto
import com.example.healthsync.domain.model.DashboardSummaryDto
import com.example.healthsync.util.ApiConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardRepository @Inject constructor(
    private val api: DashboardApi,
    private val config: SecureConfigStore
) {
    private val baseUrl: String
        get() = config.baseUrl.trimEnd('/')

    suspend fun getDashboardSummary(): Result<DashboardSummaryDto> {
        return try {
            val url = "$baseUrl/${ApiConfig.DASHBOARD_SUMMARY}"
            Log.d("DashboardRepo", "getDashboardSummary URL: $url")
            val response = api.getDashboardSummary(url)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.isSuccess && body.data != null) {
                    var summary = body.data
                    if (summary.attentionItems.isNullOrEmpty()) {
                        val attentionItems = loadAttentionItems()
                        if (attentionItems.isNotEmpty()) {
                            summary = summary.copy(attentionItems = attentionItems)
                        }
                    }
                    Result.success(summary)
                } else {
                    val attentionItems = loadAttentionItems()
                    Result.success(DashboardSummaryDto(attentionItems = attentionItems.ifEmpty { null }))
                }
            } else {
                val attentionItems = loadAttentionItems()
                Result.success(DashboardSummaryDto(attentionItems = attentionItems.ifEmpty { null }))
            }
        } catch (e: Exception) {
            Log.e("DashboardRepo", "getDashboardSummary error", e)
            try {
                val attentionItems = loadAttentionItems()
                Result.success(DashboardSummaryDto(attentionItems = attentionItems.ifEmpty { null }))
            } catch (ex: Exception) {
                Result.failure(e)
            }
        }
    }

    private suspend fun loadAttentionItems(): List<DashboardAttentionItemDto> {
        return try {
            val url = "$baseUrl/${ApiConfig.MEDICAL_SUMMARY}"
            Log.d("DashboardRepo", "loadAttentionItems URL: $url")
            val response = api.getMedicalSummary(url)
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.isSuccess == true && body.data != null) {
                    val medicalSummary = body.data
                    val items = medicalSummary.records.flatMap { record ->
                        record.fileInterpretations.map { file ->
                            Triple(record, file, record.recordDate)
                        }
                    }.filter { (_, file, _) ->
                        !file.attentionSeverity.isNullOrBlank() &&
                                !file.attentionSummary.isNullOrBlank()
                    }.groupBy { (record, file, _) ->
                        val fileNameExt = "${file.fileName ?: ""}${file.extension ?: ""}".trim().lowercase()
                        record.id to fileNameExt
                    }.mapValues { entry ->
                        entry.value.sortedByDescending { it.second.updatedAtUtc ?: "" }.first()
                    }.values.map { (record, file, recordDate) ->
                        DashboardAttentionItemDto(
                            recordId = record.id,
                            fileId = file.fileId,
                            fileName = "${file.fileName ?: ""}${file.extension ?: ""}",
                            sourceLabel = if (record.title.isNullOrBlank()) "سوابق پزشکی" else record.title,
                            summary = (file.attentionSummary ?: "").trim(),
                            severity = file.attentionSeverity ?: "Low",
                            updatedAtUtc = file.updatedAtUtc,
                            recordDate = recordDate
                        )
                    }.sortedWith(
                        compareByDescending<DashboardAttentionItemDto> { getSeverityRank(it.severity) }
                            .thenByDescending { it.updatedAtUtc ?: "" }
                    ).take(5)

                    return items
                }
            }
            emptyList()
        } catch (e: Exception) {
            Log.e("DashboardRepo", "loadAttentionItems error", e)
            emptyList()
        }
    }

    private fun getSeverityRank(severity: String?): Int {
        return when (severity?.trim()?.lowercase()) {
            "emergency" -> 4
            "high" -> 3
            "medium" -> 2
            else -> 1
        }
    }
}
