package ir.tebdata.mobile.di

import ir.tebdata.mobile.data.datasource.HealthConnectDataSource
import ir.tebdata.mobile.data.datasource.HealthDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HealthModule {

    @Binds
    @Singleton
    abstract fun bindHealthDataSource(
        healthConnectDataSource: HealthConnectDataSource
    ): HealthDataSource
}
