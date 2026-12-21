package ir.tebdata.mobile.data.remote

import ir.tebdata.mobile.data.local.AppDatabase
import ir.tebdata.mobile.util.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager,
    private val db: AppDatabase
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = sessionManager.getToken()

        val requestBuilder = originalRequest.newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        val response = chain.proceed(requestBuilder.build())
        
        if (response.code == 401) {
            sessionManager.clear()
            runCatching { db.clearAllTables() }
        }

        return response
    }
}
