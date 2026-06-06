package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.intent.IntentParserImpl
import com.example.data.local.SettingsRepositoryImpl
import com.example.data.reminder.ReminderSchedulerImpl
import com.example.data.remote.BackendClientImpl
import com.example.data.speech.SpeechControllerImpl
import com.example.domain.intent.IntentParser
import com.example.domain.reminder.ReminderScheduler
import com.example.domain.remote.BackendClient
import com.example.domain.repository.SettingsRepository
import com.example.domain.speech.SpeechController
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize core system modules (Simple Service Locator)
        val settingsRepository: SettingsRepository = SettingsRepositoryImpl(applicationContext)
        val backendClient: BackendClient = BackendClientImpl(settingsRepository)
        val speechController: SpeechController = SpeechControllerImpl(applicationContext)
        val intentParser: IntentParser = IntentParserImpl()
        val reminderScheduler: ReminderScheduler = ReminderSchedulerImpl(applicationContext)

        // 2. Define Factory for view model injections
        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                    return HomeViewModel(
                        settingsRepository,
                        backendClient,
                        speechController,
                        intentParser,
                        reminderScheduler
                    ) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.ui.graphics.Color.Transparent
                ) {
                    // 3. Coordinate screen routes using Navigation Compose
                    SevaNavGraph(viewModelFactory = viewModelFactory)
                }
            }
        }
    }
}

@Composable
fun SevaNavGraph(
    viewModelFactory: ViewModelProvider.Factory,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val homeViewModel: HomeViewModel = viewModel(factory = viewModelFactory)

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateSettings = {
                    navController.navigate("settings")
                }
            )
        }
        composable("settings") {
            SettingsScreen(
                viewModel = homeViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
