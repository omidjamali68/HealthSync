package com.example.healthsync.data.repository

import android.util.Log
import com.example.healthsync.data.local.SecureConfigStore
import com.example.healthsync.data.remote.AuthApi
import com.example.healthsync.domain.model.CompleteUserInfoViewModel
import com.example.healthsync.domain.model.LoginResponseDto
import com.example.healthsync.domain.model.RegisterOrLoginDto
import com.example.healthsync.domain.model.ResponseDto
import com.example.healthsync.domain.model.SendCodeResponse
import com.example.healthsync.util.ApiConfig
import kotlinx.serialization.json.JsonElement
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val config: SecureConfigStore
) {
    suspend fun sendVerificationCode(mobile: String): Result<ResponseDto<SendCodeResponse>> {
        return try {
            val base = config.baseUrl.trimEnd('/')
            val url = "$base/${ApiConfig.AUTH_SEND_CODE}/$mobile"
            Log.d("HealthSync", "Request URL (SendCode): $url")
            val response = authApi.sendVerificationCode(url)
            if (response.isSuccessful) {
                val body = response.body() ?: throw Exception("Empty response body")
                Result.success(body)
            } else {
                val errorMsg = parseErrorResponse(response, "خطا در ارسال کد تایید")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerOrLogin(userName: String, code: Long): Result<ResponseDto<LoginResponseDto>> {
        return try {
            val base = config.baseUrl.trimEnd('/')
            val url = "$base/${ApiConfig.AUTH_LOGIN}"
            Log.d("HealthSync", "Request URL (Login): $url")
            val response = authApi.registerOrLogin(url, RegisterOrLoginDto(userName, code))
            if (response.isSuccessful) {
                Result.success(response.body() ?: throw Exception("Empty response"))
            } else {
                val errorMsg = parseErrorResponse(response, "خطا در ورود به حساب")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserInfo(): Result<ResponseDto<CompleteUserInfoViewModel>> {
        return try {
            val base = config.baseUrl.trimEnd('/')
            val url = "$base/${ApiConfig.AUTH_USER_INFO}"
            Log.d("HealthSync", "Request URL (GetUserInfo): $url")
            val response = authApi.getUserInfo(url)
            if (response.isSuccessful) {
                val body = response.body() ?: throw Exception("Empty response body")
                Result.success(body)
            } else {
                val errorMsg = parseErrorResponse(response, "خطا در دریافت اطلاعات کاربری")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun completeUserInfo(dto: CompleteUserInfoViewModel): Result<ResponseDto<JsonElement>> {
        return try {
            val base = config.baseUrl.trimEnd('/')
            val url = "$base/${ApiConfig.AUTH_COMPLETE_USER_INFO}"
            Log.d("HealthSync", "Request URL (CompleteUserInfo): $url")
            val response = authApi.completeUserInfo(url, dto)
            if (response.isSuccessful) {
                val body = response.body() ?: throw Exception("Empty response body")
                Result.success(body)
            } else {
                val errorMsg = parseErrorResponse(response, "خطا در ذخیره پروفایل")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun <T> parseErrorResponse(response: retrofit2.Response<T>, defaultMsg: String): String {
        return try {
            val errorBodyStr = response.errorBody()?.string()
            if (!errorBodyStr.isNullOrBlank()) {
                val json = JSONObject(errorBodyStr)
                if (json.has("message") && !json.isNull("message")) {
                    val msg = json.optString("message")
                    if (msg.isNotBlank()) return msg
                }
                if (json.has("error") && !json.isNull("error")) {
                    val err = json.optString("error")
                    if (err.isNotBlank()) return err
                }
                if (json.has("title") && !json.isNull("title")) {
                    val title = json.optString("title")
                    if (title.isNotBlank()) return title
                }
                if (json.has("errors") && !json.isNull("errors")) {
                    val errorsObj = json.optJSONObject("errors")
                    if (errorsObj != null) {
                        val firstKey = errorsObj.keys().asSequence().firstOrNull()
                        if (firstKey != null) {
                            val arr = errorsObj.optJSONArray(firstKey)
                            if (arr != null && arr.length() > 0) {
                                val firstErr = arr.optString(0)
                                if (firstErr.isNotBlank()) return firstErr
                            }
                        }
                    }
                }
            }
            "$defaultMsg (${response.code()})"
        } catch (e: Exception) {
            "$defaultMsg (${response.code()})"
        }
    }
}
