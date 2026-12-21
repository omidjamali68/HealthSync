package ir.tebdata.mobile.data.remote

import ir.tebdata.mobile.domain.model.CompleteUserInfoViewModel
import ir.tebdata.mobile.domain.model.LoginResponseDto
import ir.tebdata.mobile.domain.model.RegisterOrLoginDto
import ir.tebdata.mobile.domain.model.ResponseDto
import ir.tebdata.mobile.domain.model.SendCodeResponse
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Url

interface AuthApi {
    @POST
    suspend fun sendVerificationCode(
        @Url url: String
    ): Response<ResponseDto<SendCodeResponse>>

    @POST
    suspend fun registerOrLogin(
        @Url url: String,
        @Body dto: RegisterOrLoginDto
    ): Response<ResponseDto<LoginResponseDto>>

    @GET
    suspend fun getUserInfo(
        @Url url: String
    ): Response<ResponseDto<CompleteUserInfoViewModel>>

    @PUT
    suspend fun completeUserInfo(
        @Url url: String,
        @Body dto: CompleteUserInfoViewModel
    ): Response<ResponseDto<JsonElement>>
}
