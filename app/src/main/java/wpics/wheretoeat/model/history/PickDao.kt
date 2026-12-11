package wpics.wheretoeat.model.history

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PickDao  {
    @Insert
    suspend fun insert(entry: PickRestaurant)

    @Query("SELECT * FROM pick_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<PickRestaurant>>

    @Query("UPDATE pick_history SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("DELETE FROM pick_history")
    suspend fun clear()
}