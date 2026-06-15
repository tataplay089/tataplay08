package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.RecoveryLog
import kotlinx.coroutines.flow.Flow

@Dao
interface RecoveryDao {
    @Query("SELECT * FROM recovery_logs ORDER BY dateString DESC")
    fun getAllLogs(): Flow<List<RecoveryLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: RecoveryLog)

    @Query("DELETE FROM recovery_logs WHERE id = :id")
    suspend fun deleteLogById(id: Int)

    @Query("SELECT * FROM recovery_logs WHERE dateString = :dateString LIMIT 1")
    suspend fun getLogByDate(dateString: String): RecoveryLog?
}
