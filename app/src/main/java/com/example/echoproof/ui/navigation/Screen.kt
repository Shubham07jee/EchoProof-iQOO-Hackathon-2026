package com.example.echoproof.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object Terms : Screen("terms")
    object PrivacyAgreement : Screen("privacy_agreement")
    object SignUp : Screen("sign_up")
    object SignIn : Screen("sign_in")
    object DeviceSetup : Screen("device_setup")
    object PermissionSetup : Screen("permission_setup")
    object EmergencyContactsSetup : Screen("emergency_contacts_setup")

    object Home : Screen("home")
    object Events : Screen("events")
    object Privacy : Screen("privacy")
    object Settings : Screen("settings")

    object Emergency : Screen("emergency")
    object LiveLocation : Screen("live_location")
    object EventDetail : Screen("event_detail/{evidenceId}") {
        fun createRoute(evidenceId: String) = "event_detail/$evidenceId"
    }
    object Verification : Screen("verification/{evidenceId}") {
        fun createRoute(evidenceId: String) = "verification/$evidenceId"
    }
    object ExportSharing : Screen("export_sharing/{evidenceId}") {
        fun createRoute(evidenceId: String) = "export_sharing/$evidenceId"
    }
    object RealityTimeline : Screen("reality_timeline/{evidenceId}") {
        fun createRoute(evidenceId: String) = "reality_timeline/$evidenceId"
    }

    object WitnessMode : Screen("witness_mode")
    object EventDetection : Screen("event_detection")
    object EventAnalysis : Screen("event_analysis")
    object DeviceTrust : Screen("device_trust")
    object SyncStatus : Screen("sync_status")
    object Account : Screen("account")
}
