package com.example.echoproof

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.example.echoproof.ui.navigation.EchoProofNavGraph
import com.example.echoproof.ui.theme.EchoProofTheme
import com.example.echoproof.ui.viewmodel.AuthViewModel
import com.example.echoproof.ui.viewmodel.DetailViewModel
import com.example.echoproof.ui.viewmodel.EmergencyViewModel
import com.example.echoproof.ui.viewmodel.HomeViewModel
import com.example.echoproof.ui.viewmodel.PrivacyViewModel
import com.example.echoproof.ui.viewmodel.SettingsViewModel
import com.example.echoproof.ui.viewmodel.VaultViewModel
    
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as EchoProofApplication
        app.cameraEvidenceManager.bindCamera(this)

        val homeViewModel = HomeViewModel(
            context = this,
            sensorEngine = app.sensorEngine,
            audioDetector = app.audioDetector,
            cameraEvidenceManager = app.cameraEvidenceManager,
            locationTracker = app.locationTracker,
            evidenceRepository = app.evidenceRepository,
            emergencyRepository = app.emergencyRepository,
            syncRepository = app.syncRepository,
            prefs = app.preferencesManager
        )

        val vaultViewModel = VaultViewModel(
            evidenceRepository = app.evidenceRepository
        )

        val detailViewModel = DetailViewModel(
            evidenceRepository = app.evidenceRepository
        )

        val emergencyViewModel = EmergencyViewModel(
            emergencyRepository = app.emergencyRepository,
            contactRepository = app.contactRepository,
            locationTracker = app.locationTracker
        )

        val privacyViewModel = PrivacyViewModel(
            prefs = app.preferencesManager,
            locationTracker = app.locationTracker,
            audioDetector = app.audioDetector,
            sensorEngine = app.sensorEngine
        )

        val settingsViewModel = SettingsViewModel(
            prefs = app.preferencesManager,
            contactRepository = app.contactRepository,
            evidenceRepository = app.evidenceRepository,
            syncRepository = app.syncRepository
        )

        val authViewModel = AuthViewModel(
            authRepository = app.authRepository,
            prefs = app.preferencesManager
        )

        setContent {
            EchoProofTheme {
                val navController = rememberNavController()
                EchoProofNavGraph(
                    navController = navController,
                    prefs = app.preferencesManager,
                    homeViewModel = homeViewModel,
                    vaultViewModel = vaultViewModel,
                    detailViewModel = detailViewModel,
                    emergencyViewModel = emergencyViewModel,
                    privacyViewModel = privacyViewModel,
                    settingsViewModel = settingsViewModel,
                    authViewModel = authViewModel
                )
            }
        }
    }
}
