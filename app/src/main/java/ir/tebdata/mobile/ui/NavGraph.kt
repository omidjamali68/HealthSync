package ir.tebdata.mobile.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import ir.tebdata.mobile.ui.about.AboutScreen
import ir.tebdata.mobile.ui.auth.AuthScreen
import ir.tebdata.mobile.ui.dashboard.DashboardScreen
import ir.tebdata.mobile.ui.healthprofile.HealthProfileScreen
import ir.tebdata.mobile.ui.healthrecord.HealthRecordScreen
import ir.tebdata.mobile.ui.medicalrecord.MedicalRecordScreen
import ir.tebdata.mobile.ui.onboarding.OnboardingScreen
import ir.tebdata.mobile.ui.permissions.PermissionsScreen
import ir.tebdata.mobile.ui.profile.ProfileScreen
import ir.tebdata.mobile.ui.settings.SettingsScreen
import ir.tebdata.mobile.ui.sync.SyncScreen

object Routes {
    const val AUTH = "auth"
    const val ONBOARDING = "onboarding"
    const val PERMISSIONS = "permissions"
    const val SETTINGS = "settings"
    const val DASHBOARD = "dashboard"
    const val SYNC = "sync"
    const val HEALTH_RECORD = "health_record"
    const val MEDICAL_RECORD = "medical_record"
    const val PROFILE = "profile"
    const val HEALTH_PROFILE = "health_profile"
    const val ABOUT = "about"
}

@Composable
fun NavGraph(navController: NavHostController, startDestination: String = Routes.ONBOARDING) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onNavigateToAuth = {
                    navController.navigate(Routes.AUTH)
                }
            )
        }
        composable(Routes.AUTH) {
            AuthScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.PERMISSIONS) {
            PermissionsScreen(
                onContinue = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Routes.SETTINGS)
                    }
                },
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Routes.DASHBOARD)
                    }
                }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onContinue = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.SETTINGS) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenHealthProfile = { navController.navigate(Routes.HEALTH_PROFILE) },
                onNavigateToRoute = { targetRoute ->
                    if (targetRoute != Routes.DASHBOARD) {
                        navController.navigate(targetRoute) {
                            popUpTo(Routes.DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onLogout = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.SYNC) {
            SyncScreen(
                onBack = { navController.popBackStack() },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenHealthProfile = { navController.navigate(Routes.HEALTH_PROFILE) },
                onNavigateToRoute = { targetRoute ->
                    if (targetRoute != Routes.SYNC) {
                        navController.navigate(targetRoute) {
                            popUpTo(Routes.DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onLogout = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.HEALTH_RECORD) {
            HealthRecordScreen(
                onBack = { navController.popBackStack() },
                onNavigateToRoute = { targetRoute ->
                    if (targetRoute != Routes.HEALTH_RECORD) {
                        navController.navigate(targetRoute) {
                            popUpTo(Routes.DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
        composable(Routes.MEDICAL_RECORD) {
            MedicalRecordScreen(
                onBack = { navController.popBackStack() },
                onNavigateToRoute = { targetRoute ->
                    if (targetRoute != Routes.MEDICAL_RECORD) {
                        navController.navigate(targetRoute) {
                            popUpTo(Routes.DASHBOARD) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onBack = { navController.popBackStack() },
                onNavigateToLogin = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onOpenHealthProfile = {
                    navController.navigate(Routes.HEALTH_PROFILE)
                }
            )
        }
        composable(Routes.HEALTH_PROFILE) {
            HealthProfileScreen(
                onBack = { navController.popBackStack() },
                onNavigateToLogin = {
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.ABOUT) {
            AboutScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
