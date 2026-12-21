package ir.tebdata.mobile.data.remote

import ir.tebdata.mobile.domain.model.DashboardSummaryDto
import ir.tebdata.mobile.domain.model.MedicalSummaryDto
import ir.tebdata.mobile.domain.model.ResponseDto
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
