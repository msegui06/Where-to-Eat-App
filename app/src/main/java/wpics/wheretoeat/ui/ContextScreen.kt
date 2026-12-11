package wpics.wheretoeat.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import wpics.wheretoeat.model.context.ContextEngine
import wpics.wheretoeat.model.context.MealSchedule
import wpics.wheretoeat.model.history.PickRestaurant
import wpics.wheretoeat.viewmodel.HistoryViewModel
import java.text.DateFormat
import java.util.Date

@Composable
fun ContextScreen(
    historyViewModel: HistoryViewModel,
    schedule: MealSchedule,
    modifier: Modifier = Modifier
) {
    val state by historyViewModel.uiState.collectAsStateWithLifecycle()
    var confirmClear by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Context Logic", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            Card(
                Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Active Rules", style = MaterialTheme.typography.titleMedium)
                    Text("- Shake ? ${ContextEngine.SHAKE_THRESHOLD_G} g, debounced ${ContextEngine.DEBOUNCE_MS} ms -> random pick from candidates")
                    Text(
                        "- Meal windows (these can be changed in Settings): " +
                                "Breakfast ${formatRange(schedule.breakfast)}, " +
                                "Lunch ${formatRange(schedule.lunch)}, " +
                                "Dinner ${formatRange(schedule.dinner)}"
                    )
                    Text("- Location: fetched on request, only after permission is granted")
                    Text("- Background Task: app will check the clock every 15 minutes (even when the app is closed). If reminders are on and it is inside a meal time window, a quiet notification will be sent per meal per day")
                }
            }
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pick history (${state.totalCount})", style = MaterialTheme.typography.titleMedium)
                    TextButton(
                        onClick = { confirmClear = true },
                        enabled = state.totalCount > 0
                    ) {
                        Text("Clear all")
                    }
                }
                FilterChip(
                    selected = state.favoritesOnly,
                    onClick = { historyViewModel.setFavoritesOnly(!state.favoritesOnly) },
                    label = { Text("Favorites only") }
                )
            }
        }

        if (state.items.isEmpty()) {
            item {
                Text(
                    if (state.favoritesOnly) "No favorites yet. Tap the heart to favorite a pick."
                    else "No picks yet. Shake your phone on the Dashboard",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.items, key = { it.id }) { entry ->
                PickRow(entry, onToggleFavorite = { historyViewModel.toggleFavorite(entry)})
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear history?") },
            text = { Text("This deletes all saved picks, including favorites.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        historyViewModel.clearHistory()
                        confirmClear = false
                    }
                ) {
                    Text("Clear")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun PickRow(
    entry: PickRestaurant,
    onToggleFavorite: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(
                start = 16.dp,
                top = 8.dp,
                bottom = 8.dp,
                end = 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                Modifier.weight(1f)
            ) {
                Text(entry.restaurantName, style = MaterialTheme.typography.titleMedium)
                Text("${entry.cuisine} - ${entry.mealWindow.lowercase()}")
                Text(
                    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                        .format(Date(entry.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onToggleFavorite
            ) {
                Icon(
                    imageVector = if (entry.isFavorite) Icons.Default.Favorite
                    else Icons.Default.FavoriteBorder,
                    contentDescription = if (entry.isFavorite) "Remove favorite" else "Add favorite",
                    tint = if (entry.isFavorite) MaterialTheme.colorScheme.primary
                    else LocalContentColor.current
                )
            }
        }
    }
}