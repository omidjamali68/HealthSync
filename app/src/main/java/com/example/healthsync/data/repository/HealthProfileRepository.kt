package com.example.healthsync.data.repository

import android.util.Log
import com.example.healthsync.data.local.SecureConfigStore
import com.example.healthsync.data.remote.HealthApi
import com.example.healthsync.domain.model.HealthProfileViewModel
import com.example.healthsync.domain.model.ResponseDto
import com.example.healthsync.domain.model.UpsertHealthProfileDto
import com.example.healthsync.util.ApiConfig
import kotlinx.serialization.json.JsonElement
import javax.inject.Inject
import javax.inject.Singleton

sealed class GetProfileResult {
    data class Success(val profile: HealthProfileViewModel?, val message: String? = null) : GetProfileResult()
    data class Unauthorized(val message: String = "جلسه شما منقضی شده است. لطفاً دوباره وارد شوید.") : GetProfileResult()
    data class Error(val message: String) : GetProfileResult()
}

class SessionExpiredException(message: String) : Exception(message)

@Singleton
class HealthProfileRepository @Inject constructor(
    private val api: HealthApi,
    private val config: SecureConfigStore
) {
    private val baseUrl: String
        get() = config.baseUrl.trimEnd('/')

    suspend fun getHealthProfile(): GetProfileResult {
        return try {
            val url = "$baseUrl/${ApiConfig.HEALTH_PROFILES_BY_USER}"
            Log.d("HealthProfileRepo", "getHealthProfile URL: $url")
            val response = api.getHealthProfileByUser(url)
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.isSuccess) {
                    GetProfileResult.Success(body.data, body.message)
                } else {
                    GetProfileResult.Success(null, body?.message)
                }
            } else if (response.code() == 401) {
                GetProfileResult.Unauthorized()
            } else if (response.code() == 400) {
                GetProfileResult.Success(null)
            } else {
                GetProfileResult.Error("خطا در دریافت اطلاعات.")
            }
        } catch (e: Exception) {
            Log.e("HealthProfileRepo", "getHealthProfile error", e)
            GetProfileResult.Error(e.message ?: "خطا در دریافت اطلاعات.")
        }
    }

    suspend fun upsertHealthProfile(dto: UpsertHealthProfileDto): Result<ResponseDto<JsonElement>> {
        return try {
            val url = "$baseUrl/${ApiConfig.HEALTH_PROFILES}"
            Log.d("HealthProfileRepo", "upsertHealthProfile URL: $url, dto: $dto")
            val response = api.upsertHealthProfile(url, dto)
            if (response.isSuccessful) {
                val body = response.body() ?: throw Exception("ذخیره انجام نشد.")
                if (body.isSuccess) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(body.message ?: "ذخیره انجام نشد."))
                }
            } else if (response.code() == 401) {
                Result.failure(SessionExpiredException("جلسه شما منقضی شده است. لطفاً دوباره وارد شوید."))
            } else {
                Result.failure(Exception("ذخیره انجام نشد."))
            }
        } catch (e: Exception) {
            Log.e("HealthProfileRepo", "upsertHealthProfile error", e)
            Result.failure(e)
        }
    }
}
