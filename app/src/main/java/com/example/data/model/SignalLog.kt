package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "signal_logs")
data class SignalLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val carrierName: String,
    val networkType: String,
    val signalStrengthDbm: Int,
    val signalQuality: String, // "Excellent", "Good", "Fair", "Poor"
    val isCarrierAggregationActive: Boolean,
    val primaryBand: String, // "Band 3 (1800 MHz)"
    val cellId: String,
    val lacTac: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val towerLatitude: Double = 0.0,
    val towerLongitude: Double = 0.0
)
