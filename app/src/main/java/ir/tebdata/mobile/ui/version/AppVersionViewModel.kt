package ir.tebdata.mobile.ui.version

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.tebdata.mobile.BuildConfig
import ir.tebdata.mobile.data.repository.AppVersionRepository
import ir.tebdata.mobile.domain.model.AppVersionCheckResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AppVersionUiState {
    object Idle : AppVersionUiState
    object Checking : AppVersionUiState
    object UpToDate : AppVersionUiState
    data class OptionalUpdate(val result: AppVersionCheckResult) : AppVersionUiState
    data class RequiredUpdate(val result: AppVersionCheckResult) : AppVersionUiState
    data class MigrationRequired(val result: AppVersionCheckResult, val isMandatory: Boolean) : AppVersionUiState
    data class NetworkError(val message: String) : AppVersionUiState
}

@HiltViewModel
class AppVersionViewModel @Inject constructor(
    private val repository: AppVersionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AppVersionUiState>(AppVersionUiState.Idle)
    val uiState: StateFlow<AppVersionUiState> = _uiState.asStateFlow()

    private var hasCheckedThisSession = false

    fun checkVersion(context: Context, force: Boolean = false) {
        if (!force && hasCheckedThisSession && _uiState.value !is AppVersionUiState.Idle) {
            Log.d("AppVersionViewModel", "Version check already executed in this session.")
            return
        }

        hasCheckedThisSession = true
        _uiState.value = AppVersionUiState.Checking

        viewModelScope.launch {
            val packageName = BuildConfig.APPLICATION_ID.ifBlank { context.packageName }
            val platform = "Android"
            val versionCode = BuildConfig.VERSION_CODE

            Log.d("AppVersionViewModel", "Checking version for $packageName, versionCode=$versionCode")
            val result = repository.checkAppVersion(packageName, platform, versionCode)

            result.fold(
                onSuccess = { checkResult ->
                    Log.d("AppVersionViewModel", "Version check result: $checkResult")
                    _uiState.value = evaluateVersionState(checkResult)
                },
                onFailure = { throwable ->
                    Log.e("AppVersionViewModel", "Version check failed: ${throwable.message}")
                    _uiState.value = AppVersionUiState.NetworkError(
                        message = throwable.localizedMessage ?: "خطا در برقراری ارتباط با سرور"
                    )
                }
            )
        }
    }

    private fun evaluateVersionState(result: AppVersionCheckResult): AppVersionUiState {
        return when {
            // Priority 1: Migration required
            result.migrationRequired -> {
                AppVersionUiState.MigrationRequired(
                    result = result,
                    isMandatory = result.updateRequired
                )
            }
            // Priority 2: Mandatory Update required
            result.updateAvailable && result.updateRequired -> {
                AppVersionUiState.RequiredUpdate(result = result)
            }
            // Priority 3: Optional Update available
            result.updateAvailable -> {
                AppVersionUiState.OptionalUpdate(result = result)
            }
            // Default: Up to date
            else -> {
                AppVersionUiState.UpToDate
            }
        }
    }

    fun dismissDialog() {
        if (_uiState.value is AppVersionUiState.OptionalUpdate ||
            _uiState.value is AppVersionUiState.NetworkError ||
            (_uiState.value is AppVersionUiState.MigrationRequired && !(_uiState.value as AppVersionUiState.MigrationRequired).isMandatory)
        ) {
            _uiState.value = AppVersionUiState.UpToDate
        }
    }

    fun retry(context: Context) {
        checkVersion(context, force = true)
    }
}
