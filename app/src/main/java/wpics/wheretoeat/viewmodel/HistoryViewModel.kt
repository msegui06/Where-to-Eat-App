package wpics.wheretoeat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import wpics.wheretoeat.model.history.HistoryRepository
import wpics.wheretoeat.model.history.PickRestaurant

class HistoryViewModel(
    private val repository: HistoryRepository
) : ViewModel() {
    private val favoritesOnly = MutableStateFlow(false)

    val uiState: StateFlow<HistoryUIState> =
        combine(repository.picks(), favoritesOnly) { all, onlyFavs ->
            HistoryUIState(
                items = if (onlyFavs) all.filter { it.isFavorite } else all,
                totalCount = all.size,
                favoritesOnly = onlyFavs
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            HistoryUIState()
        )

    fun setFavoritesOnly(value: Boolean) = favoritesOnly.update { value }

    fun toggleFavorite(entry: PickRestaurant) {
        viewModelScope.launch { repository.setFavorite(entry.id, !entry.isFavorite) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clear() }
    }
}