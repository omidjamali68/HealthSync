package com.example.healthsync

import android.content.Context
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
import com.example.healthsync.ui.NavGraph
import com.example.healthsync.ui.Routes
import com.example.healthsync.ui.theme.HealthSyncTheme
import com.example.healthsync.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        // Force Persian on first run if no preference is saved
        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        if (!prefs.contains("locale_set")) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fa"))
            prefs.edit().putBoolean("locale_set", true).apply()
        }

        super.onCreate(savedInstanceState)

        setContent {
            val isLoggedIn by sessionManager.isLoggedInFlow.collectAsState()

            val appLocales = AppCompatDelegate.getApplicationLocales()
            val currentLocale = if (!appLocales.isEmpty) {
                appLocales[0] ?: Locale.getDefault()
            } else {
                Locale.getDefault()
            }

            val isRtl = currentLocale.language == "fa"
            val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                HealthSyncTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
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
