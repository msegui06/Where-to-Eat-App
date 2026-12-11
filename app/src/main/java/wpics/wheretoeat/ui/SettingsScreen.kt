package wpics.wheretoeat.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import wpics.wheretoeat.model.settings.ThemeMode
import wpics.wheretoeat.viewmodel.SettingsViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import wpics.wheretoeat.model.context.HourRange
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import wpics.wheretoeat.model.context.MealTimeWindow
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt

private enum class PendingAction { ENABLE_REMINDERS, RUN_NOW }
@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val themeMode by settingsViewModel.themeMode.collectAsStateWithLifecycle()
    val schedule by settingsViewModel.mealSchedule.collectAsStateWithLifecycle()
    val remindersOn by settingsViewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val lastRun by settingsViewModel.lastBackgroundRun.collectAsStateWithLifecycle()
    val selected = themeMode ?: ThemeMode.SYSTEM

    val context = LocalContext.current
    var pending by remember { mutableStateOf<PendingAction?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }

    fun hasNotificationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionDenied = !granted
        when (pending) {
            PendingAction.ENABLE_REMINDERS -> if (granted) settingsViewModel.setNotificationsEnabled(true)
            // run even when denied
            PendingAction.RUN_NOW -> settingsViewModel.runReminderNow()
            null -> Unit
        }
        pending = null
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall)

        // --------- Appearance ---------
        Card(
            Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier
                    .padding(16.dp)
                    .selectableGroup()
            ) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium)
                ThemeMode.entries.forEach { mode ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = mode == selected,
                                onClick = { settingsViewModel.setThemeMode(mode) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = mode == selected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(mode.label(), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
        // --------- Meal Time Windows ---------
        Card(
            Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Meal Times", style = MaterialTheme.typography.titleMedium)
                Text("Drag the ends of each bar to set when your meals are. Your shake picks and suggestions use these windows. Times outside every window are considered off-peak",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // meal time sliders
                MealWindowEditor(
                    label = "Breakfast",
                    range = schedule.breakfast,
                    minHour = 0,
                    maxHour = schedule.lunch.start,
                    onCommit = { settingsViewModel.setMealRange(MealTimeWindow.BREAKFAST, it)}
                )
                MealWindowEditor(
                    label = "Lunch",
                    range = schedule.lunch,
                    minHour = schedule.breakfast.end,
                    maxHour = schedule.dinner.start,
                    onCommit = { settingsViewModel.setMealRange(MealTimeWindow.LUNCH, it)}
                )
                MealWindowEditor(
                    label = "Breakfast",
                    range = schedule.dinner,
                    minHour = schedule.lunch.end,
                    maxHour = 24,
                    onCommit = { settingsViewModel.setMealRange(MealTimeWindow.DINNER, it)}
                )

                // reset button
                OutlinedButton(
                    onClick = { settingsViewModel.resetMealRange() },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Reset to default times")
                }
            }
        }
        // ------- background reminders --------
        Card(
            Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Meal Time Reminders", style = MaterialTheme.typography.titleMedium)

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Remind me at meal times",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = remindersOn,
                        onCheckedChange = { turnOn ->
                            when {
                                !turnOn -> settingsViewModel.setNotificationsEnabled(false)
                                hasNotificationPermission() -> {
                                    permissionDenied = false
                                    settingsViewModel.setNotificationsEnabled(true)
                                }
                                else -> {
                                    pending = PendingAction.ENABLE_REMINDERS
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                        }
                    )
                }
                Text(
                    "A background task checks about every 15 minutes, even when the app is closed." +
                            " At the start of each meal window, a silent notification will be sent, " +
                            "at most once per meal per day.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (permissionDenied) {
                    Text("Notifications are blocked. Allow notifications in phone's settings to get reminders",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        if (hasNotificationPermission()) {
                            settingsViewModel.runReminderNow()
                        } else {
                            pending = PendingAction.RUN_NOW
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text("Run background task now")
                }

                // entry log
                Text("Last background run", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(8.dp))
                val run = lastRun
                if (run == null) {
                    Text("Nothing yet. Tap the button above", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text(
                        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.MEDIUM)
                            .format(Date(run.timeMillis)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(run.result)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MealWindowEditor(
    label: String,
    range: HourRange,
    minHour: Int,
    maxHour: Int,
    onCommit: (HourRange) -> Unit
) {
    var draft by remember (range, minHour, maxHour) { mutableStateOf(range) }

    Column(
        Modifier.padding(top = 8.dp)
    ) {
        Text("$label: ${formatRange(draft)}", style = MaterialTheme.typography.bodyLarge)

        RangeSlider(
            value = draft.start.toFloat()..draft.end.toFloat(),
            onValueChange = { r ->
                val start = r.start.roundToInt()
                val end = r.endInclusive.roundToInt()
                // each window must be at least one hour
                if (end - start >= 1) draft = HourRange(start, end)
            },
            onValueChangeFinished = { if (draft != range) onCommit(draft) },
            valueRange = minHour.toFloat()..maxHour.toFloat(),
            steps = (maxHour - minHour - 1).coerceAtLeast(0)
        )
    }
}
private fun ThemeMode.label(): String = when (this) {
    ThemeMode.SYSTEM -> "System default"
    ThemeMode.LIGHT -> "Light"
    ThemeMode.DARK -> "Dark"
}