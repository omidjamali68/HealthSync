package com.example.healthsync.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthsync.data.local.SecureConfigStore
import com.example.healthsync.data.local.SyncLogEntity
import com.example.healthsync.data.repository.AuthRepository
import com.example.healthsync.data.repository.HealthRepository
import com.example.healthsync.data.repository.SyncRepository
import com.example.healthsync.domain.model.*
import com.example.healthsync.sync.SyncScheduler
import com.example.healthsync.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val deviceId: String = "",
    val intervalMinutes: Long = 15,
    val queueSize: Int = 0,
    val lastSuccessAt: Long? = null,
    val logs: List<SyncLogEntity> = emptyList(),
    val selectedLog: SyncLogEntity? = null,
    val isAdmin: Boolean = false,
    val userFullName: String = "",
    val userMobile: String = "",
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val sync: SyncRepository,
    private val scheduler: SyncScheduler,
    private val config: SecureConfigStore,
    private val sessionManager: SessionManager,
    private val authRepository: AuthRepository,
    private val healthRepository: HealthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        DashboardUiState(
            deviceId = config.deviceId,
            intervalMinutes = config.syncIntervalMinutes,
            isAdmin = sessionManager.isAdmin(),
            userFullName = sessionManager.getFullName() ?: "",
            userMobile = sessionManager.getMobile() ?: "",
        )
    )
    val state = _state.asStateFlow()

    init {
        loadUserInfoIfNeeded()
        viewModelScope.launch {
            combine(
                sync.queueSize,
                sync.lastSuccess,
                sync.recentLogs,
                sessionManager.isAdminFlow
            ) { qs, last, logs, isAdmin ->
                _state.value.copy(
                    queueSize = qs,
                    lastSuccessAt = last?.timestamp,
                    logs = logs,
                    deviceId = config.deviceId,
                    intervalMinutes = config.syncIntervalMinutes,
                    isAdmin = isAdmin,
                    userFullName = sessionManager.getFullName() ?: "",
                    userMobile = sessionManager.getMobile() ?: "",
                )
            }.collect { _state.value = it }
        }

        viewModelScope.launch {
            sessionManager.userFullNameFlow.collect { name ->
                _state.value = _state.value.copy(userFullName = name)
            }
        }

        viewModelScope.launch {
            sessionManager.userMobileFlow.collect { mobile ->
                _state.value = _state.value.copy(userMobile = mobile)
            }
        }
    }

    private fun loadUserInfoIfNeeded() {
        if (sessionManager.isLoggedIn() && sessionManager.getFullName().isNullOrBlank()) {
            viewModelScope.launch {
                authRepository.getUserInfo().onSuccess { response ->
                    if (response.isSuccess && response.data != null) {
                        response.data.fullName?.let { name ->
                            if (name.isNotBlank()) {
                                sessionManager.saveFullName(name)
                            }
                        }
                    }
                }
            }
        }
    }

    fun syncNow(onNavigateToPermissions: () -> Unit) {
        viewModelScope.launch {
            val avail = healthRepository.availability()
            val hasPermissions = if (avail == HealthRepository.Availability.Available) {
                healthRepository.hasAllPermissions()
            } else {
                false
            }
            if (hasPermissions) {
                scheduler.runNow()
            } else {
                onNavigateToPermissions()
            }
        }
    }

    fun selectLog(log: SyncLogEntity?) {
        _state.value = _state.value.copy(selectedLog = log)
    }

    fun clearQueue() {
        viewModelScope.launch {
            sync.clearQueue()
        }
    }

    fun sendTestData() {
        if (!sessionManager.isAdmin()) return
    }

    fun logout() {
        viewModelScope.launch {
            sync.clearAllData()
        }
        sessionManager.clear()
        config.authToken = ""
        config.lastSyncTimestamp = 0L
        config.onboardingComplete = false
        scheduler.cancel()
    }
}
