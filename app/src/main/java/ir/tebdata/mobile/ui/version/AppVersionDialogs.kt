package ir.tebdata.mobile.ui.version

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import ir.tebdata.mobile.R
import ir.tebdata.mobile.domain.model.AppVersionCheckResult

@Composable
fun AppVersionDialogHost(
    state: AppVersionUiState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {
    val context = LocalContext.current

    when (state) {
        is AppVersionUiState.OptionalUpdate -> {
            OptionalUpdateDialog(
                result = state.result,
                onDownload = {
                    openDownloadUrl(context, state.result.downloadUrl)
                },
                onDismiss = onDismiss
            )
        }
        is AppVersionUiState.RequiredUpdate -> {
            RequiredUpdateDialog(
                result = state.result,
                onDownload = {
                    openDownloadUrl(context, state.result.downloadUrl)
                }
            )
        }
        is AppVersionUiState.MigrationRequired -> {
            MigrationDialog(
                result = state.result,
                isMandatory = state.isMandatory,
                onInstallNew = {
                    val urlToOpen = state.result.migrationUrl.takeUnless { it.isNullOrBlank() }
                        ?: state.result.downloadUrl
                    openDownloadUrl(context, urlToOpen)
                },
                onDismiss = onDismiss
            )
        }
        is AppVersionUiState.NetworkError -> {
            NetworkErrorDialog(
                message = state.message,
                onRetry = onRetry,
                onDismiss = onDismiss
            )
        }
        AppVersionUiState.Checking -> {
            // Non-blocking background check - optional subtle indicator can be shown if needed
        }
        AppVersionUiState.Idle,
        AppVersionUiState.UpToDate -> {
            // Nothing to display
        }
    }
}

@Composable
private fun OptionalUpdateDialog(
    result: AppVersionCheckResult,
    onDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Default.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.version_new_available_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.version_optional_update_message),
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp
                )
                if (!result.releaseNotes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = result.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (result.latestVersion.isNotBlank()) {
                    Text(
                        text = "${stringResource(R.string.version_label)}: ${result.latestVersion}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDownload,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = stringResource(R.string.version_download_button))
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = stringResource(R.string.version_later_button))
            }
        }
    )
}

@Composable
private fun RequiredUpdateDialog(
    result: AppVersionCheckResult,
    onDownload: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { /* Non-dismissible */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.version_required_update_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.error
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.version_required_update_message),
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp
                )
                if (!result.releaseNotes.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = result.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (result.latestVersion.isNotBlank()) {
                    Text(
                        text = "${stringResource(R.string.version_label)}: ${result.latestVersion}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDownload,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(text = stringResource(R.string.version_download_button))
            }
        }
    )
}

@Composable
private fun MigrationDialog(
    result: AppVersionCheckResult,
    isMandatory: Boolean,
    onInstallNew: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (!isMandatory) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isMandatory,
            dismissOnClickOutside = !isMandatory
        ),
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.version_migration_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val messageText = result.migrationMessage.takeUnless { it.isNullOrBlank() }
                    ?: stringResource(R.string.version_migration_default_message)
                Text(
                    text = messageText,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp
                )
                if (!result.targetVersion.isNullOrBlank()) {
                    Text(
                        text = "${stringResource(R.string.version_target_label)}: ${result.targetVersion}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onInstallNew,
                modifier = if (isMandatory) Modifier.fillMaxWidth() else Modifier,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = stringResource(R.string.version_install_new_button))
            }
        },
        dismissButton = {
            if (!isMandatory) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = stringResource(R.string.version_later_button))
                }
            }
        }
    )
}

@Composable
private fun NetworkErrorDialog(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = stringResource(R.string.version_network_error_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = stringResource(R.string.version_retry_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.version_close_button))
            }
        }
    )
}

fun openDownloadUrl(context: Context, url: String?): Boolean {
    val targetUrl = url?.trim()
    if (targetUrl.isNullOrBlank()) {
        Toast.makeText(context, R.string.invalid_download_url, Toast.LENGTH_SHORT).show()
        return false
    }

    val validUrl = if (!targetUrl.startsWith("http://", ignoreCase = true) &&
        !targetUrl.startsWith("https://", ignoreCase = true)
    ) {
        "https://$targetUrl"
    } else {
        targetUrl
    }

    return try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(validUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (e: Exception) {
        Toast.makeText(context, R.string.error_opening_browser, Toast.LENGTH_SHORT).show()
        false
    }
}
