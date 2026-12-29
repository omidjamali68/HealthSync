package ir.tebdata.mobile.data.remote

import ir.tebdata.mobile.domain.model.AppVersionCheckDto
import ir.tebdata.mobile.domain.model.ResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface AppVersionApi {
    @GET
    suspend fun checkAppVersion(
        @Url url: String,
        @Query("packageName") packageName: String,
        @Query("platform") platform: String,
        @Query("versionCode") versionCode: Int
    ): Response<ResponseDto<AppVersionCheckDto>>
}
