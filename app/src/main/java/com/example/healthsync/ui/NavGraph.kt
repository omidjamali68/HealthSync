package com.example.healthsync.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.healthsync.ui.about.AboutScreen
import com.example.healthsync.ui.auth.AuthScreen
import com.example.healthsync.ui.dashboard.DashboardScreen
import com.example.healthsync.ui.healthprofile.HealthProfileScreen
import com.example.healthsync.ui.healthrecord.HealthRecordScreen
import com.example.healthsync.ui.medicalrecord.MedicalRecordScreen
import com.example.healthsync.ui.onboarding.OnboardingScreen
import com.example.healthsync.ui.permissions.PermissionsScreen
import com.example.healthsync.ui.profile.ProfileScreen
import com.example.healthsync.ui.settings.SettingsScreen
import com.example.healthsync.ui.sync.SyncScreen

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
