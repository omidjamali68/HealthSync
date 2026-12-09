package com.example.healthsync.ui.healthprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthsync.R
import com.example.healthsync.data.repository.GetProfileResult
import com.example.healthsync.data.repository.HealthProfileRepository
import com.example.healthsync.data.repository.SessionExpiredException
import com.example.healthsync.domain.model.UpsertHealthProfileDto
import com.example.healthsync.ui.profile.AlertType
import com.example.healthsync.util.DateUtils
import com.example.healthsync.util.SessionManager
import com.example.healthsync.util.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HealthProfileUiState(
    val gender: Int? = null,
    val birthDate: String = "",
    val heightCm: String = "",
    val weightKg: String = "",
    val healthStatusDescription: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isLoggedIn: Boolean = true,
    val alertMessage: UiText? = null,
    val alertType: AlertType = AlertType.WARNING,
    val isSessionExpired: Boolean = false
)

@HiltViewModel
class HealthProfileViewModel @Inject constructor(
    private val repository: HealthProfileRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HealthProfileUiState(isLoggedIn = sessionManager.isLoggedIn()))
    val uiState = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        val loggedIn = sessionManager.isLoggedIn()
        _uiState.update { it.copy(isLoggedIn = loggedIn) }
        if (!loggedIn) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, alertMessage = null, isSessionExpired = false) }
            when (val result = repository.getHealthProfile()) {
                is GetProfileResult.Success -> {
                    val profile = result.profile
                    if (profile != null) {
                        val formattedBirthDate = profile.birthDate?.let { isoDate ->
                            val zdt = DateUtils.parseIsoToZonedDateTime(isoDate)
                            if (zdt != null) {
                                DateUtils.formatZonedDateTime(zdt, isPersian = true, includeTime = false)
                            } else {
                                DateUtils.formatIsoDateTime(isoDate, isPersian = true).substringBefore(" ")
                            }
                        } ?: ""

                        fun formatNumber(value: Double?): String {
                            if (value == null) return ""
                            return if (value % 1.0 == 0.0) {
                                value.toLong().toString()
                            } else {
                                value.toString()
                            }
                        }

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                gender = profile.gender,
                                birthDate = formattedBirthDate,
                                heightCm = formatNumber(profile.heightCm),
                                weightKg = formatNumber(profile.weightKg),
                                healthStatusDescription = profile.healthStatusDescription ?: ""
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                }

                is GetProfileResult.Unauthorized -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            alertMessage = UiText.StringResource(R.string.session_expired_warning),
                            alertType = AlertType.WARNING,
                            isSessionExpired = true
                        )
                    }
                }

                is GetProfileResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            alertMessage = UiText.StringResource(R.string.error_loading_data),
                            alertType = AlertType.DANGER
                        )
                    }
                }
            }
        }
    }

    fun onGenderChange(value: Int?) {
        _uiState.update { it.copy(gender = value, alertMessage = null) }
    }

    fun onBirthDateChange(value: String) {
        _uiState.update { it.copy(birthDate = value, alertMessage = null) }
    }

    fun onHeightCmChange(value: String) {
        _uiState.update { it.copy(heightCm = value, alertMessage = null) }
    }

    fun onWeightKgChange(value: String) {
        _uiState.update { it.copy(weightKg = value, alertMessage = null) }
    }

    fun onHealthStatusDescriptionChange(value: String) {
        _uiState.update { it.copy(healthStatusDescription = value, alertMessage = null) }
    }

    fun saveProfile() {
        val state = _uiState.value

        if (state.birthDate.isBlank()) {
            _uiState.update {
                it.copy(
                    alertMessage = UiText.StringResource(R.string.birth_date_required_error),
                    alertType = AlertType.WARNING
                )
            }
            return
        }

        val rawBirthDate = state.birthDate.trim()
        val convertedBirthDate = DateUtils.convertJalaliStringToGregorian(rawBirthDate)
        val isoBirthDate = if (convertedBirthDate.isNotBlank() && !convertedBirthDate.contains("T")) {
            "${convertedBirthDate}T00:00:00"
        } else convertedBirthDate

        val heightVal = state.heightCm.trim().toDoubleOrNull()
        val weightVal = state.weightKg.trim().toDoubleOrNull()
        val descNorm = state.healthStatusDescription.trim().ifEmpty { null }

        val dto = UpsertHealthProfileDto(
            gender = state.gender,
            birthDate = isoBirthDate.ifBlank { null },
            heightCm = heightVal,
            weightKg = weightVal,
            healthStatusDescription = descNorm
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, alertMessage = null) }
            repository.upsertHealthProfile(dto)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            alertMessage = response.message?.let { msg -> UiText.DynamicString(msg) }
                                ?: UiText.StringResource(R.string.health_profile_saved_success),
                            alertType = AlertType.SUCCESS
                        )
                    }
                }
                .onFailure { e ->
                    if (e is SessionExpiredException) {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                alertMessage = UiText.StringResource(R.string.session_expired_warning),
                                alertType = AlertType.WARNING,
                                isSessionExpired = true
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                alertMessage = e.message?.let { msg -> UiText.DynamicString(msg) }
                                    ?: UiText.StringResource(R.string.health_profile_save_failed),
                                alertType = AlertType.DANGER
                            )
                        }
                    }
                }
        }
    }
}
