package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppScreen
import com.example.ui.MessengerViewModel
import com.example.ui.components.*
import com.example.ui.theme.LocalThemeIsDark
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MessengerViewModel = viewModel()
            val themeIsDark = viewModel.isDarkTheme

            CompositionLocalProvider(LocalThemeIsDark provides themeIsDark) {
                MyApplicationTheme(darkTheme = themeIsDark.value) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            val currentScreen by viewModel.currentScreen.collectAsState()

                            when (val screen = currentScreen) {
                                is AppScreen.Welcome -> WelcomeScreen(viewModel)
                                is AppScreen.PhoneInput -> PhoneInputScreen(viewModel)
                                is AppScreen.OtpVerify -> OtpVerifyScreen(viewModel)
                                is AppScreen.TwoFactorVerify -> TwoFactorVerifyScreen(viewModel)
                                is AppScreen.BusinessSetup -> BusinessSetupScreen(viewModel)
                                is AppScreen.Main -> MainAppLayout(viewModel)
                                is AppScreen.ChatDetail -> ChatDetailLayout(viewModel, screen.chatId)
                                is AppScreen.ProfileSettings -> ProfileLayout(viewModel)
                            }

                            // --- Absolute Overlay Simulators ---
                            SimulatedSmsNotification(viewModel)
                            SimulatedVoiceCallOverlay(viewModel)

                            // Full screen active voice/video call panel
                            if (viewModel.activeCallSession.value != null) {
                                CallSimulatorLayout(viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
