package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.FavoriteKnowledge
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_knowledge ORDER BY bookmarkedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteKnowledge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteKnowledge)

    @Query("DELETE FROM favorite_knowledge WHERE articleId = :articleId")
    suspend fun deleteFavoriteById(articleId: String)

    @Query("SELECT COUNT(*) > 0 FROM favorite_knowledge WHERE articleId = :articleId")
    fun isFavorite(articleId: String): Flow<Boolean>
}
