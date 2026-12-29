package ir.tebdata.mobile

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.os.LocaleListCompat
import androidx.navigation.compose.rememberNavController
import ir.tebdata.mobile.data.local.SecureConfigStore
import ir.tebdata.mobile.ui.NavGraph
import ir.tebdata.mobile.ui.Routes
import ir.tebdata.mobile.ui.theme.HealthSyncTheme
import ir.tebdata.mobile.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    @Inject
    lateinit var configStore: SecureConfigStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!configStore.isLanguageInitialized) {
            configStore.appLanguage = "fa"
            configStore.isLanguageInitialized = true
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fa"))
        }

        setContent {
            val isLoggedIn by sessionManager.isLoggedInFlow.collectAsState()

            val appLocales = AppCompatDelegate.getApplicationLocales()
            val currentLocale = if (!appLocales.isEmpty) {
                appLocales[0] ?: Locale.forLanguageTag("fa")
            } else {
                Locale.forLanguageTag("fa")
            }

            val isRtl = currentLocale.language == "fa"
            val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                HealthSyncTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        val context = androidx.compose.ui.platform.LocalContext.current
                        val versionViewModel: ir.tebdata.mobile.ui.version.AppVersionViewModel = androidx.hilt.navigation.compose.hiltViewModel()
                        val versionState by versionViewModel.uiState.collectAsState()

                        LaunchedEffect(Unit) {
                            versionViewModel.checkVersion(context)
                        }

                        ir.tebdata.mobile.ui.version.AppVersionDialogHost(
                            state = versionState,
                            onDismiss = { versionViewModel.dismissDialog() },
                            onRetry = { versionViewModel.retry(context) }
                        )

                        val navController = rememberNavController()

                        LaunchedEffect(isLoggedIn) {
                            if (!isLoggedIn) {
                                navController.navigate(Routes.ONBOARDING) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }

                        val startDestination = if (isLoggedIn) {
                            Routes.DASHBOARD
                        } else {
                            Routes.ONBOARDING
                        }
                        NavGraph(navController = navController, startDestination = startDestination)
                    }
                }
            }
        }
    }
}
