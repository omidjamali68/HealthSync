package com.example.healthsync.data.remote

import com.example.healthsync.domain.model.DashboardSummaryDto
import com.example.healthsync.domain.model.MedicalSummaryDto
import com.example.healthsync.domain.model.ResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Url

interface DashboardApi {
    @GET
    suspend fun getDashboardSummary(
        @Url url: String
    ): Response<ResponseDto<DashboardSummaryDto>>

    @GET
    suspend fun getMedicalSummary(
        @Url url: String
    ): Response<ResponseDto<MedicalSummaryDto>>
}
