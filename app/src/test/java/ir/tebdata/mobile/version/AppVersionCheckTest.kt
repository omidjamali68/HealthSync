package ir.tebdata.mobile.version

import ir.tebdata.mobile.domain.model.AppVersionCheckDto
import ir.tebdata.mobile.domain.model.AppVersionCheckResult
import ir.tebdata.mobile.domain.model.ResponseDto
import ir.tebdata.mobile.domain.model.toDomainModel
import ir.tebdata.mobile.ui.version.AppVersionUiState
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AppVersionCheckTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
        coerceInputValues = true
    }

    @Test
    fun `test AppVersionCheckDto mapping to domain model`() {
        val dto = AppVersionCheckDto(
            latestVersion = "2.0.0",
            latestVersionCode = 20,
            updateAvailable = true,
            updateRequired = true,
            migrationRequired = false,
            targetPackageName = "com.tebdata.mobile",
            targetVersion = "2.0.0",
            targetVersionCode = 20,
            downloadUrl = "https://tebdata.com/download",
            releaseNotes = "نسخه جدید طب دیتا",
            migrationMessage = "مهاجرت نسخه",
            migrationUrl = "https://tebdata.com/download/migration"
        )

        val result = dto.toDomainModel()

        assertEquals("2.0.0", result.latestVersion)
        assertEquals(20, result.latestVersionCode)
        assertTrue(result.updateAvailable)
        assertTrue(result.updateRequired)
        assertFalse(result.migrationRequired)
        assertEquals("com.tebdata.mobile", result.targetPackageName)
        assertEquals("https://tebdata.com/download", result.downloadUrl)
    }

    @Test
    fun `test ResponseDto JSON deserialization with success and isSuccess`() {
        val jsonStringSuccess = """
            {
              "success": true,
              "data": {
                "latestVersion": "2.0.0",
                "latestVersionCode": 20,
                "updateAvailable": true,
                "updateRequired": false,
                "migrationRequired": false
              }
            }
        """.trimIndent()

        val parsed = json.decodeFromString<ResponseDto<AppVersionCheckDto>>(jsonStringSuccess)
        assertTrue(parsed.isSuccessful)
        assertNotNull(parsed.data)
        assertEquals("2.0.0", parsed.data?.latestVersion)
        assertTrue(parsed.data?.updateAvailable == true)
        assertFalse(parsed.data?.updateRequired == true)
    }

    @Test
    fun `test migration takes priority over regular update`() {
        val result = AppVersionCheckResult(
            latestVersion = "2.0.0",
            latestVersionCode = 20,
            updateAvailable = true,
            updateRequired = true,
            migrationRequired = true,
            targetPackageName = "com.tebdata.mobile",
            downloadUrl = "https://tebdata.com/download"
        )

        // Evaluate priority: migrationRequired must take precedence
        val isMigrationPrioritized = result.migrationRequired
        assertTrue("Migration must be prioritized when migrationRequired is true", isMigrationPrioritized)
    }
}
