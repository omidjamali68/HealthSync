package com.example.healthsync.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthsync.data.local.SecureConfigStore
import com.example.healthsync.data.repository.AuthRepository
import com.example.healthsync.data.repository.DashboardRepository
import com.example.healthsync.data.repository.HealthRepository
import com.example.healthsync.data.repository.SyncRepository
import com.example.healthsync.domain.model.DashboardSummaryDto
import com.example.healthsync.sync.SyncScheduler
import com.example.healthsync.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = false,
    val summary: DashboardSummaryDto? = null,
    val isHealthConnectConnected: Boolean = false,
    val userFullName: String = "",
    val userMobile: String = "",
    val errorMessage: String? = null,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val dashboardRepository: DashboardRepository,
    private val healthRepository: HealthRepository,
    private val syncRepository: SyncRepository,
    private val scheduler: SyncScheduler,
    private val config: SecureConfigStore,
    private val sessionManager: SessionManager,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        DashboardUiState(
            userFullName = sessionManager.getFullName() ?: "",
            userMobile = sessionManager.getMobile() ?: "",
        )
    )
    val state = _state.asStateFlow()

    init {
        loadUserInfoIfNeeded()
        loadDashboardData()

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

    fun loadDashboardData() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            val hasPermissions = runCatching { healthRepository.hasAllPermissions() }.getOrDefault(false)

            dashboardRepository.getDashboardSummary()
                .onSuccess { summaryDto ->
                    val isConnected = summaryDto.isHealthConnectConnected || hasPermissions
                    _state.value = _state.value.copy(
                        isLoading = false,
                        summary = summaryDto.copy(isHealthConnectConnected = isConnected),
                        isHealthConnectConnected = isConnected
                    )
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isHealthConnectConnected = hasPermissions,
                        errorMessage = error.message
                    )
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

    fun logout() {
        viewModelScope.launch {
            syncRepository.clearAllData()
        }
        sessionManager.clear()
        config.authToken = ""
        config.lastSyncTimestamp = 0L
        config.onboardingComplete = false
        scheduler.cancel()
    }
}
