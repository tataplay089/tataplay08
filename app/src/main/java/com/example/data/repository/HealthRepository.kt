package com.example.data.repository

import com.example.data.database.RecoveryDao
import com.example.data.database.FavoriteDao
import com.example.data.model.RecoveryLog
import com.example.data.model.FavoriteKnowledge
import kotlinx.coroutines.flow.Flow

class HealthRepository(
    private val recoveryDao: RecoveryDao,
    private val favoriteDao: FavoriteDao
) {
    val allLogs: Flow<List<RecoveryLog>> = recoveryDao.getAllLogs()
    val allFavorites: Flow<List<FavoriteKnowledge>> = favoriteDao.getAllFavorites()

    suspend fun insertLog(log: RecoveryLog) = recoveryDao.insertLog(log)
    suspend fun deleteLogById(id: Int) = recoveryDao.deleteLogById(id)
    suspend fun getLogByDate(dateString: String) = recoveryDao.getLogByDate(dateString)

    suspend fun insertFavorite(favorite: FavoriteKnowledge) = favoriteDao.insertFavorite(favorite)
    suspend fun deleteFavoriteById(articleId: String) = favoriteDao.deleteFavoriteById(articleId)
    fun isFavorite(articleId: String): Flow<Boolean> = favoriteDao.isFavorite(articleId)
}
