package com.example.healthsync.data.repository

import android.util.Log
import com.example.healthsync.data.local.SecureConfigStore
import com.example.healthsync.data.remote.HealthApi
import com.example.healthsync.domain.model.HealthProfileViewModel
import com.example.healthsync.domain.model.ResponseDto
import com.example.healthsync.domain.model.UpsertHealthProfileDto
import com.example.healthsync.util.ApiConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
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
                val errBody = response.errorBody()?.string()
                val msg = parseErrorMessage(errBody, "خطا در دریافت اطلاعات. (کد: ${response.code()})")
                GetProfileResult.Error(msg)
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
            Log.d("HealthProfileRepo", "upsertHealthProfile HTTP code: ${response.code()}")
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.isSuccess) {
                    Result.success(body)
                } else {
                    val msg = body?.message ?: "ذخیره انجام نشد."
                    Result.failure(Exception(msg))
                }
            } else if (response.code() == 401) {
                Result.failure(SessionExpiredException("جلسه شما منقضی شده است. لطفاً دوباره وارد شوید."))
            } else {
                val errBody = response.errorBody()?.string()
                Log.e("HealthProfileRepo", "upsertHealthProfile errorBody: $errBody")
                val msg = parseErrorMessage(errBody, "ذخیره انجام نشد. (کد: ${response.code()})")
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Log.e("HealthProfileRepo", "upsertHealthProfile exception", e)
            Result.failure(e)
        }
    }

    private fun parseErrorMessage(errorBodyString: String?, defaultMessage: String): String {
        if (errorBodyString.isNullOrBlank()) return defaultMessage
        return try {
            val json = Json { ignoreUnknownKeys = true }.parseToJsonElement(errorBodyString)
            if (json is JsonObject) {
                val msg = json["message"]?.jsonPrimitive?.contentOrNull
                val title = json["title"]?.jsonPrimitive?.contentOrNull
                val errorsObj = json["errors"] as? JsonObject
                val details = errorsObj?.entries?.joinToString(" | ") { (k, v) ->
                    val firstErr = if (v is kotlinx.serialization.json.JsonArray) v.firstOrNull()?.jsonPrimitive?.contentOrNull else v.jsonPrimitive.contentOrNull
                    if (firstErr != null) "$k: $firstErr" else k
                }
                details ?: msg ?: title ?: defaultMessage
            } else {
                defaultMessage
            }
        } catch (e: Exception) {
            defaultMessage
        }
    }
}
