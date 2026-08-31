package com.example.echoproof.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.echoproof.data.local.PreferencesManager
import com.google.firebase.auth.FirebaseAuth
import com.example.echoproof.ui.screens.detail.EventDetailScreen
import com.example.echoproof.ui.screens.detail.RealityTimelineScreen
import com.example.echoproof.ui.screens.emergency.EmergencyScreen
import com.example.echoproof.ui.screens.export.ExportSharingScreen
import com.example.echoproof.ui.screens.home.HomeScreen
import com.example.echoproof.ui.screens.location.LiveLocationScreen
import com.example.echoproof.ui.screens.onboarding.DeviceSetupScreen
import com.example.echoproof.ui.screens.onboarding.EmergencyContactSetupScreen
import com.example.echoproof.ui.screens.onboarding.PermissionSetupScreen
import com.example.echoproof.ui.screens.onboarding.PrivacyAgreementScreen
import com.example.echoproof.ui.screens.onboarding.SignInScreen
import com.example.echoproof.ui.screens.onboarding.SignUpScreen
import com.example.echoproof.ui.screens.onboarding.SplashScreen
import com.example.echoproof.ui.screens.onboarding.TermsScreen
import com.example.echoproof.ui.screens.onboarding.WelcomeScreen
import com.example.echoproof.ui.screens.privacy.PrivacyCenterScreen
import com.example.echoproof.ui.screens.settings.AccountScreen
import com.example.echoproof.ui.screens.settings.DeviceTrustScreen
import com.example.echoproof.ui.screens.settings.SettingsScreen
import com.example.echoproof.ui.screens.settings.SyncStatusScreen
import com.example.echoproof.ui.screens.vault.EvidenceVaultScreen
import com.example.echoproof.ui.screens.verify.VerificationScreen
import com.example.echoproof.ui.screens.witness.EventAnalysisScreen
import com.example.echoproof.ui.screens.witness.EventDetectionScreen
import com.example.echoproof.ui.screens.witness.WitnessModeScreen
import com.example.echoproof.ui.viewmodel.AuthViewModel
import com.example.echoproof.ui.viewmodel.DetailViewModel
import com.example.echoproof.ui.viewmodel.EmergencyViewModel
import com.example.echoproof.ui.viewmodel.HomeViewModel
import com.example.echoproof.ui.viewmodel.PrivacyViewModel
import com.example.echoproof.ui.viewmodel.SettingsViewModel
import com.example.echoproof.ui.viewmodel.VaultViewModel

@Composable
fun EchoProofNavGraph(
    navController: NavHostController,
    prefs: PreferencesManager,
    homeViewModel: HomeViewModel,
    vaultViewModel: VaultViewModel,
    detailViewModel: DetailViewModel,
    emergencyViewModel: EmergencyViewModel,
    privacyViewModel: PrivacyViewModel,
    settingsViewModel: SettingsViewModel,
    authViewModel: AuthViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                isOnboardingCompleted = prefs.isOnboardingCompleted
                        && FirebaseAuth.getInstance().currentUser != null,
                onNavigateNext = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onGetStarted = { navController.navigate(Screen.Terms.route) }
            )
        }

        composable(Screen.Terms.route) {
            TermsScreen(
                onAccept = { navController.navigate(Screen.PrivacyAgreement.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.PrivacyAgreement.route) {
            PrivacyAgreementScreen(
                onAccept = { navController.navigate(Screen.SignUp.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SignUp.route) {
            SignUpScreen(
                authViewModel = authViewModel,
                onNavigateToSignIn = { navController.navigate(Screen.SignIn.route) },
                onSignUpSuccess = { navController.navigate(Screen.DeviceSetup.route) }
            )
        }

        composable(Screen.SignIn.route) {
            SignInScreen(
                authViewModel = authViewModel,
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                onSignInSuccess = { navController.navigate(Screen.DeviceSetup.route) }
            )
        }

        composable(Screen.DeviceSetup.route) {
            DeviceSetupScreen(
                onContinue = { navController.navigate(Screen.PermissionSetup.route) }
            )
        }

        composable(Screen.PermissionSetup.route) {
            PermissionSetupScreen(
                onContinue = { navController.navigate(Screen.EmergencyContactsSetup.route) }
            )
        }

        composable(Screen.EmergencyContactsSetup.route) {
            EmergencyContactSetupScreen(
                settingsViewModel = settingsViewModel,
                onFinishOnboarding = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                }
            )
        }

        // Main Tab Destinations
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = homeViewModel,
                onNavigate = { route -> navController.navigate(route) },
                onOpenEvidenceDetail = { id -> navController.navigate(Screen.EventDetail.createRoute(id)) },
                onEmergencyTrigger = { navController.navigate(Screen.Emergency.route) }
            )
        }

        composable(Screen.Events.route) {
            EvidenceVaultScreen(
                viewModel = vaultViewModel,
                onNavigate = { route -> navController.navigate(route) },
                onOpenEvidenceDetail = { id -> navController.navigate(Screen.EventDetail.createRoute(id)) },
                onEmergencyTrigger = { navController.navigate(Screen.Emergency.route) }
            )
        }

        composable(Screen.Privacy.route) {
            PrivacyCenterScreen(
                viewModel = privacyViewModel,
                onNavigate = { route -> navController.navigate(route) },
                onEmergencyTrigger = { navController.navigate(Screen.Emergency.route) }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigate = { route -> navController.navigate(route) },
                onSimulateIncident = {
                    homeViewModel.simulateIncident()
                    navController.navigate(Screen.Emergency.route)
                },
                onEmergencyTrigger = { navController.navigate(Screen.Emergency.route) }
            )
        }

        // Detail, Verify & Emergency Screens
        composable(
            route = Screen.EventDetail.route,
            arguments = listOf(navArgument("evidenceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("evidenceId") ?: ""
            EventDetailScreen(
                evidenceId = id,
                viewModel = detailViewModel,
                onBack = { navController.popBackStack() },
                onVerifyClick = { evidenceId ->
                    navController.navigate(Screen.Verification.createRoute(evidenceId))
                }
            )
        }

        composable(
            route = Screen.Verification.route,
            arguments = listOf(navArgument("evidenceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("evidenceId") ?: ""
            VerificationScreen(
                evidenceId = id,
                viewModel = detailViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ExportSharing.route,
            arguments = listOf(navArgument("evidenceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("evidenceId") ?: ""
            ExportSharingScreen(
                evidenceId = id,
                viewModel = detailViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.RealityTimeline.route,
            arguments = listOf(navArgument("evidenceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("evidenceId") ?: ""
            RealityTimelineScreen(
                evidenceId = id,
                viewModel = detailViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Emergency.route) {
            EmergencyScreen(
                viewModel = emergencyViewModel,
                onBack = { navController.popBackStack() },
                onOpenLiveLocation = { navController.navigate(Screen.LiveLocation.route) }
            )
        }

        composable(Screen.LiveLocation.route) {
            LiveLocationScreen(
                viewModel = emergencyViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.WitnessMode.route) {
            WitnessModeScreen(
                viewModel = homeViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.EventDetection.route) {
            EventDetectionScreen(
                viewModel = homeViewModel,
                onBack = { navController.popBackStack() },
                onOpenAnalysis = { navController.navigate(Screen.EventAnalysis.route) }
            )
        }

        composable(Screen.EventAnalysis.route) {
            EventAnalysisScreen(
                viewModel = homeViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.DeviceTrust.route) {
            DeviceTrustScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SyncStatus.route) {
            SyncStatusScreen(
                viewModel = settingsViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Account.route) {
            AccountScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onSignOut = {
                    authViewModel.signOut {
                        navController.navigate(Screen.Welcome.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}
