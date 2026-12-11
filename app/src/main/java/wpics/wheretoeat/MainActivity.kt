package wpics.wheretoeat

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import wpics.wheretoeat.model.history.AppDatabase
import wpics.wheretoeat.model.history.RoomHistoryRepository
import wpics.wheretoeat.model.location.PlayServicesLocationRepository
import wpics.wheretoeat.model.restaurant.PlacesRestaurantRepository
import wpics.wheretoeat.model.sensor.ShakeDetector
import wpics.wheretoeat.model.settings.DataStoreSettingsRepository
import wpics.wheretoeat.ui.MainScreen
import wpics.wheretoeat.viewmodel.ShakeViewModel
import wpics.wheretoeat.ui.theme.WhereToEatTheme
import wpics.wheretoeat.viewmodel.HistoryViewModel
import wpics.wheretoeat.viewmodel.LocationViewModel
import wpics.wheretoeat.viewmodel.SettingsViewModel
import androidx.compose.runtime.getValue
import wpics.wheretoeat.model.reminder.WorkManagerReminderScheduler
import wpics.wheretoeat.model.settings.ThemeMode

private val LIGHT_SCRIM = android.graphics.Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val DARK_SCRIM = android.graphics.Color.argb(0x80, 0x1b, 0x1b, 0x1b)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val locationRepo = PlayServicesLocationRepository(
            applicationContext
        )
        val accelerometerRepo = ShakeDetector(
            applicationContext
        )
        val historyRepo = RoomHistoryRepository(
            AppDatabase.get(applicationContext).pickDao()
        )
        val restaurantRepo = PlacesRestaurantRepository(BuildConfig.PLACES_API_KEY)
        val settingsRepo = DataStoreSettingsRepository(applicationContext)
        val reminderScheduler = WorkManagerReminderScheduler(applicationContext)

        val appFactory = viewModelFactory {
            initializer {
                LocationViewModel(locationRepo)
            }
            initializer {
                ShakeViewModel(
                    accelerometerRepo,
                    locationRepo,
                    restaurantRepo,
                    historyRepo,
                    settingsRepo
                )
            }
            initializer {
                HistoryViewModel(historyRepo)
            }
            initializer {
                SettingsViewModel(settingsRepo, reminderScheduler)
            }

        }
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(factory = appFactory)
            val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()

            themeMode?.let { mode ->
                val darkTheme = when (mode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
                DisposableEffect(darkTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.auto(
                            Color.TRANSPARENT,
                            Color.TRANSPARENT
                        ) { darkTheme },
                        navigationBarStyle = SystemBarStyle.auto(
                            LIGHT_SCRIM,
                            DARK_SCRIM
                        ) { darkTheme }
                    )
                    onDispose {  }
                }

                WhereToEatTheme (
                    darkTheme = darkTheme
                ) {
                    val locViewModel: LocationViewModel =
                        viewModel(factory = appFactory)
                    val shakeViewModel: ShakeViewModel =
                        viewModel(factory = appFactory)
                    val historyViewModel: HistoryViewModel =
                        viewModel(factory = appFactory)

                    MainScreen(
                        locViewModel = locViewModel,
                        shakeViewModel = shakeViewModel,
                        historyViewModel = historyViewModel,
                        settingsViewModel = settingsViewModel
                    )
                }
            }
        }
    }
}