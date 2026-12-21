package com.example.healthsync.di

import com.example.healthsync.data.datasource.HealthConnectDataSource
import com.example.healthsync.data.datasource.HealthDataSource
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
