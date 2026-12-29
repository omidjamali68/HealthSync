package ir.tebdata.mobile.di

import android.content.Context
import androidx.room.Room
import ir.tebdata.mobile.data.remote.AuthApi
import ir.tebdata.mobile.data.remote.AuthInterceptor
import ir.tebdata.mobile.data.local.AppDatabase
import ir.tebdata.mobile.data.local.SyncLogDao
import ir.tebdata.mobile.data.local.SyncQueueDao
import ir.tebdata.mobile.data.remote.DashboardApi
import ir.tebdata.mobile.data.remote.HealthApi
import ir.tebdata.mobile.data.remote.MedicalRecordApi
import ir.tebdata.mobile.util.ApiConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
        coerceInputValues = true
    }

    @Provides @Singleton
    fun provideOkHttp(authInterceptor: AuthInterceptor): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .retryOnConnectionFailure(true)
        .build()

    @Provides @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(ApiConfig.DEFAULT_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)

    @Provides @Singleton
    fun provideHealthApi(retrofit: Retrofit): HealthApi = retrofit.create(HealthApi::class.java)

    @Provides @Singleton
    fun provideMedicalRecordApi(retrofit: Retrofit): MedicalRecordApi = retrofit.create(MedicalRecordApi::class.java)

    @Provides @Singleton
    fun provideDashboardApi(retrofit: Retrofit): DashboardApi = retrofit.create(DashboardApi::class.java)

    @Provides @Singleton
    fun provideAppVersionApi(retrofit: Retrofit): ir.tebdata.mobile.data.remote.AppVersionApi = retrofit.create(ir.tebdata.mobile.data.remote.AppVersionApi::class.java)

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "healthsync.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideQueueDao(db: AppDatabase): SyncQueueDao = db.syncQueueDao()
    @Provides fun provideLogDao(db: AppDatabase): SyncLogDao = db.syncLogDao()
}
