package ir.tebdata.mobile.util

/**
 * Central configuration for API endpoints and base URL.
 * Developers can modify these values to point to their own server.
 */
object ApiConfig {
    // Change this to your server's base URL
    const val DEFAULT_BASE_URL = "https://api.tebdata.ir"

    // Ingest endpoint path
    const val DEFAULT_INGEST_PATH = "api/health-syncs"

    // App Version Check endpoint
    const val APP_VERSION_CHECK = "api/app-versions/check"

    // Auth endpoints (prefixed with the API path)
    const val AUTH_SEND_CODE = "api/auth/send-verification-code"
    const val AUTH_LOGIN = "api/auth/register-or-login"
    const val AUTH_USER_INFO = "api/auth/user-info"
    const val AUTH_COMPLETE_USER_INFO = "api/auth/complete-user-info"

    // Health record endpoints
    const val HEALTH_RECORDS = "api/health-records"
    const val HEALTH_RECORDS_METRIC_TYPES = "api/health-records/metric-types"
    const val HEALTH_RECORDS_METRIC_COMPONENTS = "api/health-records/metric-components"
    const val HEALTH_RECORDS_BY_USER = "api/health-records/by-user"
    const val HEALTH_INSIGHTS_LAST = "api/health-insights/last"

    // Health profile endpoints
    const val HEALTH_PROFILES = "api/health-profiles"
    const val HEALTH_PROFILES_BY_USER = "api/health-profiles/by-user"

    // Medical record endpoints
    const val MEDICAL_RECORDS = "api/medical-records"
    const val MEDICAL_RECORDS_BY_USER = "api/medical-records/by-user"
    const val FILES_INTERPRET_UPLOAD = "api/files/interpret-upload"
    const val FILES_INTERPRETATION = "api/files"
    const val FILES_ENTITY_ID = "api/files/entity-id"
    const val FILES = "api/files"

    // Dashboard endpoints
    const val DASHBOARD_SUMMARY = "api/dashboards/summary"
    const val MEDICAL_SUMMARY = "api/medical-summary"
}
