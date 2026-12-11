package wpics.wheretoeat.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PrivacyScreen() {
    Column(
        Modifier.padding(16.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Privacy by Design", style = MaterialTheme.typography.headlineSmall)
        Card(
            Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Permissions", style = MaterialTheme.typography.titleMedium)
                Text("- The accelerometer is used only to detect a shake gesture")
                Text("- Motion data is processed on the device and is never stored or sent anywhere")
                Text("- Movement activity (walking, running, etc.) is never tracked")
                Text("- Location is requested only when permission is granted, and is used to find nearby restaurants.")
                Text("- Internet is only used to contact the Google Places API when you shake")
                Text("- Notifications only when permissions are granted")
            }
        }

        Card(
            Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Data Usage and Storage", style = MaterialTheme.typography.titleMedium)
                Text("- History: each shake pick (restaurant, cuisine, meal window, time) is saved in a database " +
                        "on this device only. You can favorite entries or delete everything from the Content tab at any time.")
                Text("- On each shake, device's current coordinates and search text (your craving or meal time window) are sent to Google Places API to find nearby restaurants. Nothing else is shared.")
                Text("- Light/dark mode choice is saved on this device only in settings")
                Text("- Meal time windows can be edited by you and are only saved to this device")
                Text("- last background run log are saved on this device only")
            }
        }
    }
}