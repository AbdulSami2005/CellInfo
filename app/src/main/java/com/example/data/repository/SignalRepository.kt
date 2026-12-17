package com.example.data.repository

import com.example.data.local.SignalLogDao
import com.example.data.model.SignalLog
import kotlinx.coroutines.flow.Flow

class SignalRepository(private val signalLogDao: SignalLogDao) {
    val allLogs: Flow<List<SignalLog>> = signalLogDao.getAllLogs()

    suspend fun insertLog(log: SignalLog) {
        signalLogDao.insertLog(log)
        signalLogDao.pruneOldLogs()
    }

    suspend fun clearLogs() {
        signalLogDao.clearLogs()
    }
}
