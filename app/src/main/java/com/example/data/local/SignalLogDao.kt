package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.SignalLog
import kotlinx.coroutines.flow.Flow

@Dao
interface SignalLogDao {
    @Query("SELECT * FROM signal_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<SignalLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SignalLog)

    @Query("DELETE FROM signal_logs")
    suspend fun clearLogs()

    @Query("DELETE FROM signal_logs WHERE id NOT IN (SELECT id FROM signal_logs ORDER BY timestamp DESC LIMIT 60)")
    suspend fun pruneOldLogs() // Keep last 60 telemetry samples to conserve storage and speed
}
