package ir.tebdata.mobile.data.repository

import android.util.Log
import ir.tebdata.mobile.data.local.SecureConfigStore
import ir.tebdata.mobile.data.remote.AppVersionApi
import ir.tebdata.mobile.domain.model.AppVersionCheckResult
import ir.tebdata.mobile.domain.model.toDomainModel
import ir.tebdata.mobile.util.ApiConfig
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppVersionRepository @Inject constructor(
    private val appVersionApi: AppVersionApi,
    private val config: SecureConfigStore
) {
    suspend fun checkAppVersion(
        packageName: String,
        platform: String,
        versionCode: Int
    ): Result<AppVersionCheckResult> {
        return try {
            val base = config.baseUrl.trimEnd('/')
            val url = "$base/${ApiConfig.APP_VERSION_CHECK}"
            Log.d("AppVersionRepository", "Requesting version check: $url?packageName=$packageName&platform=$platform&versionCode=$versionCode")

            val response = appVersionApi.checkAppVersion(
                url = url,
                packageName = packageName,
                platform = platform,
                versionCode = versionCode
            )

            if (response.isSuccessful) {
                val body = response.body()
                val isOk = body != null && body.isSuccessful
                if (isOk && body?.data != null) {
                    Result.success(body.data.toDomainModel())
                } else {
                    val msg = body?.message ?: "پاسخ معتبری از سرور دریافت نشد"
                    Result.failure(Exception(msg))
                }
            } else {
                val errorMsg = parseErrorResponse(response, "خطا در بررسی نسخه اپلیکیشن")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e("AppVersionRepository", "Network or server error during version check", e)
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
            }
            "$defaultMsg (${response.code()})"
        } catch (e: Exception) {
            "$defaultMsg (${response.code()})"
        }
    }
}
