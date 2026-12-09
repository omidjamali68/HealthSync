package com.example.healthsync.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthsync.R
import com.example.healthsync.data.repository.AuthRepository
import com.example.healthsync.domain.model.CompleteUserInfoViewModel
import com.example.healthsync.util.JwtUtils
import com.example.healthsync.util.SessionManager
import com.example.healthsync.util.UiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AlertType {
    SUCCESS, DANGER, WARNING
}

data class ProfileUiState(
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val nationalCode: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isLoggedIn: Boolean = true,
    val alertMessage: UiText? = null,
    val alertType: AlertType = AlertType.WARNING
) {
    companion object {
        val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    }

    val isFullNameCompleted: Boolean
        get() = fullName.trim().isNotEmpty()

    val isEmailCompleted: Boolean
        get() = email.trim().isNotEmpty() && EMAIL_REGEX.matches(email.trim())

    val isPasswordSectionValid: Boolean
        get() {
            val pass = password.trim()
            val confirm = confirmPassword.trim()
            return pass.length >= 8 && confirm.length >= 8 && pass == confirm
        }

    val isPasswordCompleted: Boolean
        get() = isPasswordSectionValid

    val isConfirmPasswordCompleted: Boolean
        get() = isPasswordSectionValid
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(isLoggedIn = sessionManager.isLoggedIn()))
    val uiState = _uiState.asStateFlow()

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        val loggedIn = sessionManager.isLoggedIn()
        _uiState.update { it.copy(isLoggedIn = loggedIn) }
        if (!loggedIn) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, alertMessage = null) }
            repository.getUserInfo()
                .onSuccess { response ->
                    if (response.isSuccess && response.data != null) {
                        val info = response.data
                        if (!info.fullName.isNullOrBlank()) {
                            sessionManager.saveFullName(info.fullName)
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                userId = info.userId ?: "",
                                fullName = info.fullName ?: "",
                                email = info.email ?: "",
                                nationalCode = info.nationalCode ?: "",
                                password = info.password ?: "",
                                confirmPassword = info.confirmPassword ?: ""
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                alertMessage = response.message?.let { msg -> UiText.DynamicString(msg) }
                                    ?: UiText.StringResource(R.string.server_connection_error),
                                alertType = AlertType.DANGER
                            )
                        }
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            alertMessage = e.message?.let { msg -> UiText.DynamicString(msg) }
                                ?: UiText.StringResource(R.string.server_connection_error),
                            alertType = AlertType.DANGER
                        )
                    }
                }
        }
    }

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, alertMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, alertMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, alertMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, alertMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun saveProfile() {
        val state = _uiState.value

        val fullNameNorm = state.fullName.trim().ifEmpty { null }
        val emailNorm = state.email.trim().ifEmpty { null }
        val nationalCodeNorm = state.nationalCode.trim().ifEmpty { null }
        val passwordNorm = state.password.trim().ifEmpty { null }
        val confirmPasswordNorm = state.confirmPassword.trim().ifEmpty { null }

        if (nationalCodeNorm != null && !nationalCodeNorm.matches(Regex("^\\d{10}$"))) {
            _uiState.update {
                it.copy(
                    alertMessage = UiText.StringResource(R.string.invalid_national_code),
                    alertType = AlertType.WARNING
                )
            }
            return
        }

        if (emailNorm != null && !ProfileUiState.EMAIL_REGEX.matches(emailNorm)) {
            _uiState.update {
                it.copy(
                    alertMessage = UiText.StringResource(R.string.invalid_email_format),
                    alertType = AlertType.WARNING
                )
            }
            return
        }

        if (passwordNorm != null && passwordNorm.length < 8) {
            _uiState.update {
                it.copy(
                    alertMessage = UiText.StringResource(R.string.invalid_password_length),
                    alertType = AlertType.WARNING
                )
            }
            return
        }

        if ((passwordNorm != null || confirmPasswordNorm != null) && passwordNorm != confirmPasswordNorm) {
            _uiState.update {
                it.copy(
                    alertMessage = UiText.StringResource(R.string.password_mismatch),
                    alertType = AlertType.WARNING
                )
            }
            return
        }

        val token = sessionManager.getToken()
        val userIdFromToken = JwtUtils.getUserId(token)
        val finalUserId = state.userId.ifBlank { userIdFromToken ?: "" }

        val dto = CompleteUserInfoViewModel(
            userId = finalUserId,
            fullName = fullNameNorm,
            email = emailNorm,
            nationalCode = nationalCodeNorm,
            password = passwordNorm,
            confirmPassword = confirmPasswordNorm
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, alertMessage = null) }
            repository.completeUserInfo(dto)
                .onSuccess { response ->
                    if (response.isSuccess) {
                        if (fullNameNorm != null) {
                            sessionManager.saveFullName(fullNameNorm)
                        }
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                alertMessage = response.message?.let { msg -> UiText.DynamicString(msg) }
                                    ?: UiText.StringResource(R.string.profile_saved_success),
                                alertType = AlertType.SUCCESS
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                alertMessage = response.message?.let { msg -> UiText.DynamicString(msg) }
                                    ?: UiText.StringResource(R.string.profile_save_failed),
                                alertType = AlertType.DANGER
                            )
                        }
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            alertMessage = e.message?.let { msg -> UiText.DynamicString(msg) }
                                ?: UiText.StringResource(R.string.profile_save_failed),
                            alertType = AlertType.DANGER
                        )
                    }
                }
        }
    }
}
