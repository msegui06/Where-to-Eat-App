package wpics.wheretoeat.viewmodel

import wpics.wheretoeat.model.history.PickRestaurant

data class HistoryUIState(
    val items: List<PickRestaurant> = emptyList(),
    val totalCount: Int = 0,
    val favoritesOnly: Boolean = false
)