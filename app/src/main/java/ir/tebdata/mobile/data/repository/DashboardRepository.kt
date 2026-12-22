package ir.tebdata.mobile.data.repository

import android.util.Log
import ir.tebdata.mobile.data.local.SecureConfigStore
import ir.tebdata.mobile.data.remote.DashboardApi
import ir.tebdata.mobile.domain.model.DashboardAttentionItemDto
import ir.tebdata.mobile.domain.model.DashboardSummaryDto
import ir.tebdata.mobile.util.ApiConfig
import ir.tebdata.mobile.util.DateUtils
import java.time.ZonedDateTime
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
            val url = "$baseUrl/${ApiConfig.DASHBOARD_SUMMARY}?months=12"
            Log.d("DashboardRepo", "getDashboardSummary URL: $url")
            val response = api.getDashboardSummary(url)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.isSuccess && body.data != null) {
                    var summary = body.data
                    val filteredAttentionItems = summary.attentionItems?.filter { item ->
                        isWithinLast12Months(item.recordDate ?: item.updatedAtUtc)
                    }
                    if (filteredAttentionItems.isNullOrEmpty()) {
                        val attentionItems = loadAttentionItems()
                        summary = summary.copy(attentionItems = attentionItems.ifEmpty { null })
                    } else {
                        summary = summary.copy(attentionItems = filteredAttentionItems)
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
            val url = "$baseUrl/${ApiConfig.MEDICAL_SUMMARY}?months=12"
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
                    }.filter { (_, file, recordDate) ->
                        !file.attentionSeverity.isNullOrBlank() &&
                                !file.attentionSummary.isNullOrBlank() &&
                                isWithinLast12Months(recordDate ?: file.updatedAtUtc)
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

    private fun isWithinLast12Months(dateStr: String?): Boolean {
        if (dateStr.isNullOrBlank()) return true
        val zdt = DateUtils.parseIsoToZonedDateTime(dateStr) ?: return true
        val cutoff = ZonedDateTime.now().minusMonths(12)
        return zdt.isAfter(cutoff) || zdt.isEqual(cutoff)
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
