package wpics.wheretoeat.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import wpics.wheretoeat.viewmodel.ShakeUIState

@Composable
fun ShakeSection(
    state: ShakeUIState,
    craving: String,
    onCravingChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!state.sensorAvailable) {
            Text("No accelerometer on this device.")
        }

        Card(
            Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.padding(16.dp)
            ) {
                Text("Context")
                Text("Meal window: ${state.mealWindow}")
                Spacer(Modifier.height(8.dp))
                Text(state.message)
            }
        }

        OutlinedTextField(
            value = craving,
            onValueChange = onCravingChanged,
            label = { Text("Craving (optional), e.g., ramen") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        state.pick?.let { pick ->
            Card(
                Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(16.dp)
                ) {
                    Text("Last pick")
                    Text(pick.name)
                    Text(pick.cuisine)
                    pick.distanceMeters?.let { Text(formatDistance(it)) }
                    pick.address?.let { Text(it) }
                }
            }
        }
    }
}

private fun formatDistance(
    meters: Int
): String =
    if (meters < 1000) "$meters m away" else "%.1f km away".format(meters / 1000.0 )