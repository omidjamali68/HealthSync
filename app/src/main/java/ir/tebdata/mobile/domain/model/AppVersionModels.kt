package ir.tebdata.mobile.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AppVersionCheckDto(
    @SerialName("latestVersion")
    val latestVersion: String? = null,
    @SerialName("latestVersionCode")
    val latestVersionCode: Int? = null,
    @SerialName("updateAvailable")
    val updateAvailable: Boolean = false,
    @SerialName("updateRequired")
    val updateRequired: Boolean = false,
    @SerialName("migrationRequired")
    val migrationRequired: Boolean = false,
    @SerialName("targetPackageName")
    val targetPackageName: String? = null,
    @SerialName("targetVersion")
    val targetVersion: String? = null,
    @SerialName("targetVersionCode")
    val targetVersionCode: Int? = null,
    @SerialName("downloadUrl")
    val downloadUrl: String? = null,
    @SerialName("releaseNotes")
    val releaseNotes: String? = null,
    @SerialName("migrationMessage")
    val migrationMessage: String? = null,
    @SerialName("migrationUrl")
    val migrationUrl: String? = null
)

data class AppVersionCheckResult(
    val latestVersion: String = "",
    val latestVersionCode: Int = 0,
    val updateAvailable: Boolean = false,
    val updateRequired: Boolean = false,
    val migrationRequired: Boolean = false,
    val targetPackageName: String? = null,
    val targetVersion: String? = null,
    val targetVersionCode: Int? = null,
    val downloadUrl: String? = null,
    val releaseNotes: String? = null,
    val migrationMessage: String? = null,
    val migrationUrl: String? = null
)

fun AppVersionCheckDto.toDomainModel(): AppVersionCheckResult {
    return AppVersionCheckResult(
        latestVersion = latestVersion.orEmpty(),
        latestVersionCode = latestVersionCode ?: 0,
        updateAvailable = updateAvailable,
        updateRequired = updateRequired,
        migrationRequired = migrationRequired,
        targetPackageName = targetPackageName,
        targetVersion = targetVersion,
        targetVersionCode = targetVersionCode,
        downloadUrl = downloadUrl,
        releaseNotes = releaseNotes,
        migrationMessage = migrationMessage,
        migrationUrl = migrationUrl
    )
}
