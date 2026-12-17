package com.example.telephony

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.*
import androidx.core.content.ContextCompat
import com.example.data.model.SignalLog
import java.util.Locale

data class CellularInfo(
    val carrierName: String = "No SIM Carrier",
    val networkType: String = "Unknown",
    val dbmStrength: Int = -120,
    val asuStrength: Int = 0,
    val qualityRating: String = "Poor", // "Excellent", "Good", "Fair", "Poor"
    val isCarrierAggregationActive: Boolean = false,
    val mccMnc: String = "000-00",
    val primaryBand: String = "N/A",
    val cellId: String = "N/A",
    val lacTac: String = "N/A",
    val pci: String = "N/A",
    val simState: String = "Absent",
    val frequencyMhz: String = "N/A",
    val rawDiagnostics: String = "Idle",
    val isEmulated: Boolean = false,
    val earfcn: String = "N/A",
    val rsrp: Int = -120,
    val rsrq: Int = -20,

    // Pixel & IMS/Carrier Advanced fields
    val isGooglePixel: Boolean = false,
    val deviceModel: String = "Unknown Device",
    val deviceManufacturer: String = "Unknown",
    val carrierServicesVersion: String = "Unknown",
    val isImsRegistered: Boolean = false,
    val isVoLteProvisioned: Boolean = false,
    val isVoWifiProvisioned: Boolean = false,
    val isViLteProvisioned: Boolean = false,
    val isVoNRProvisioned: Boolean = false,
    val carrierConfigVolteAvailable: Boolean = false,
    val carrierConfigVoWifiAvailable: Boolean = false,
    val carrierConfigViLteAvailable: Boolean = false,
    val pixelImsShizukuConnected: Boolean = false,
    val imsVoiceStatus: String = "Not Registered",
    val imsVideoStatus: String = "Not Registered",
    val imsSmsStatus: String = "Not Registered",
    val imsUtStatus: String = "Not Registered",
    val timingAdvance: Int = 0,
    val towerDistanceMeters: Double = 0.0,
    val modemTemperature: Double = 32.5,
    val thermalThrottlingActive: Boolean = false,
    val directionAngle: Double = 0.0,
    val latitude: Double = 40.758896,
    val longitude: Double = -73.985130,
    val towerLatitude: Double = 40.758896,
    val towerLongitude: Double = -73.985130
)

object SignalTelemetryManager {

    fun hasPermissions(context: Context): Boolean {
        val phoneState = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
        val fineLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return phoneState && fineLocation
    }

    fun getLastKnownGPSLocation(context: Context): Pair<Double, Double> {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return Pair(40.758896, -73.985130)
        }
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager
        if (locationManager != null) {
            try {
                val providers = locationManager.getProviders(true)
                for (provider in providers) {
                    val loc = locationManager.getLastKnownLocation(provider)
                    if (loc != null) {
                        return Pair(loc.latitude, loc.longitude)
                    }
                }
            } catch (e: Exception) {
                // fall through
            }
        }
        return Pair(40.758896, -73.985130)
    }

    fun getGPSLocation(context: Context, useEmulation: Boolean = false): Pair<Double, Double> {
        if (useEmulation) {
            val baseLat = 40.758896
            val baseLng = -73.985130
            val timeFactor = System.currentTimeMillis() / 25000.0
            val latFluctuation = Math.sin(timeFactor) * 0.0015
            val lngFluctuation = Math.cos(timeFactor * 0.77) * 0.0015
            return Pair(baseLat + latFluctuation, baseLng + lngFluctuation)
        }
        return getLastKnownGPSLocation(context)
    }

    fun getLteBand(earfcn: Int): Pair<String, String> {
        return when (earfcn) {
            in 0..599 -> Pair("Band 1", "2100 MHz (FDD)")
            in 600..1199 -> Pair("Band 2", "1900 MHz (FDD)")
            in 1200..1949 -> Pair("Band 3", "1800 MHz (FDD)")
            in 1950..2399 -> Pair("Band 4", "AWS-1 1700/2100 MHz (FDD)")
            in 2400..2649 -> Pair("Band 5", "850 MHz (FDD)")
            in 2750..3449 -> Pair("Band 7", "2600 MHz (FDD)")
            in 3450..3799 -> Pair("Band 8", "900 MHz (FDD)")
            in 5000..5999 -> Pair("Band 12", "700 MHz (FDD)")
            in 6150..6449 -> Pair("Band 14", "FirstNet 700 MHz (FDD)")
            in 6600..7399 -> Pair("Band 17", "700 MHz (FDD)")
            in 8000..8689 -> Pair("Band 20", "800 MHz (FDD)")
            in 9210..9659 -> Pair("Band 28", "700 MHz APT (FDD)")
            in 9770..9869 -> Pair("Band 31", "450 MHz (FDD)")
            in 37750..38249 -> Pair("Band 38", "2600 MHz (TDD)")
            in 38250..38649 -> Pair("Band 39", "1900 MHz (TDD)")
            in 38650..39649 -> Pair("Band 40", "2300 MHz (TDD)")
            in 39650..41589 -> Pair("Band 41", "2500 MHz LTE (TDD)")
            in 46790..54539 -> Pair("Band 48", "CBRS 3500 MHz (TDD)")
            in 132000..132621 -> Pair("Band 66", "Extended AWS 1700/2100 MHz (FDD)")
            in 68586..69465 -> Pair("Band 71", "600 MHz (FDD)")
            else -> if (earfcn > 0) Pair("Band BH-$earfcn", "Custom / Unlisted") else Pair("N/A", "N/A")
        }
    }

    fun getNrBand(arfcn: Int): Pair<String, String> {
        return when (arfcn) {
            in 422000..434000 -> Pair("Band n1", "2100 MHz (NR)")
            in 386000..398000 -> Pair("Band n3", "1800 MHz (NR)")
            in 173800..178800 -> Pair("Band n5", "850 MHz (NR)")
            in 185000..192000 -> Pair("Band n8", "900 MHz (NR)")
            in 158200..164200 -> Pair("Band n28", "700 MHz (NR)")
            in 450000..460000 -> Pair("Band n38", "2600 MHz (NR-TDD)")
            in 460000..480000 -> Pair("Band n41", "2500 MHz Sub-6 (TDD)")
            in 620000..653000 -> Pair("Band n77", "C-Band 3700 MHz (TDD)")
            in 620000..680000 -> Pair("Band n78", "C-Band 3500 MHz (TDD)")
            else -> if (arfcn > 0) Pair("Band n$arfcn", "Unlisted NR Band") else Pair("N/A", "N/A")
        }
    }

    fun getUmtsBand(uarfcn: Int): Pair<String, String> {
        return when (uarfcn) {
            in 10562..10838 -> Pair("UMTS B1", "2100 MHz")
            in 9662..9938 -> Pair("UMTS B2", "1900 MHz")
            in 1162..1513 -> Pair("UMTS B3", "1800 MHz")
            in 1537..1738 -> Pair("UMTS B4", "AWS 1700/2100 MHz")
            in 4357..4458 -> Pair("UMTS B5", "850 MHz")
            in 2937..3088 -> Pair("UMTS B6", "800 MHz")
            in 2237..2288 -> Pair("UMTS B9", "1700 MHz")
            else -> if (uarfcn > 0) Pair("UMTS Band-$uarfcn", "Custom / Region Specific") else Pair("N/A", "N/A")
        }
    }

    fun mapDbmToQuality(dbm: Int, isGsmOrUmts: Boolean = false): String {
        return if (isGsmOrUmts) {
            when {
                dbm >= -70 -> "Excellent"
                dbm >= -85 -> "Good"
                dbm >= -100 -> "Fair"
                else -> "Poor"
            }
        } else {
            // LTE (RSRP)
            when {
                dbm >= -85 -> "Excellent"
                dbm >= -98 -> "Good"
                dbm >= -110 -> "Fair"
                else -> "Poor"
            }
        }
    }

    fun getCarrierServicesVersion(context: Context): String {
        return try {
            val pInfo = context.packageManager.getPackageInfo("com.google.android.ims", 0)
            pInfo.versionName ?: "Installed (${pInfo.versionCode})"
        } catch (e: Exception) {
            "Not Installed"
        }
    }

    fun getBatteryTemperature(context: Context): Double {
        return try {
            val intent = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
            val temp = intent?.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
            if (temp > 0) temp / 10.0 else 32.5
        } catch (e: Exception) {
            32.5
        }
    }

    fun getTelemetry(
        context: Context,
        useEmulation: Boolean = false,
        simulatedModel: String = "Google Pixel 8 Pro",
        simulatedCarrier: String = "T-Mobile USA",
        isOverrideActive: Boolean = false
    ): CellularInfo {
        if (!hasPermissions(context) && !useEmulation) {
            return CellularInfo(
                carrierName = "Permissions Denied",
                networkType = "N/A",
                rawDiagnostics = "Grant Location and Phone State permissions in settings.",
                deviceModel = Build.MODEL ?: "Android Device",
                deviceManufacturer = Build.MANUFACTURER ?: "Unknown",
                isGooglePixel = (Build.MANUFACTURER ?: "").lowercase(Locale.ROOT).contains("google") || (Build.MODEL ?: "").lowercase(Locale.ROOT).contains("pixel"),
                carrierServicesVersion = getCarrierServicesVersion(context)
            )
        }

        val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        if (telephonyManager == null) {
            return CellularInfo(
                carrierName = "Telephony Missing",
                rawDiagnostics = "Hardware radio system not found.",
                deviceModel = Build.MODEL ?: "Android Device",
                isGooglePixel = (Build.MANUFACTURER ?: "").lowercase(Locale.ROOT).contains("google"),
                carrierServicesVersion = getCarrierServicesVersion(context)
            )
        }

        val realIsPixel = (Build.MANUFACTURER ?: "").lowercase(Locale.ROOT).contains("google") || (Build.MODEL ?: "").lowercase(Locale.ROOT).contains("pixel")
        val realCsVersion = getCarrierServicesVersion(context)

        // Emulation Fallback for Emulators or Sandbox Workspace
        val isHardwareSimulator = Build.FINGERPRINT.startsWith("generic") || 
                                  Build.MODEL.contains("google_sdk") || 
                                  Build.HARDWARE.contains("goldfish") || 
                                  Build.HARDWARE.contains("ranchu") ||
                                  telephonyManager.simState != TelephonyManager.SIM_STATE_READY

        if (useEmulation || isHardwareSimulator) {
            // Realistic simulated fluctuation
            val simulatedTypes = if (simulatedCarrier.contains("Jio")) {
                listOf("5G Standalone (SA)", "5G NR Sub-6 (NSA)", "5G Standalone (SA) Over VoNR")
            } else {
                listOf("LTE Advanced (CA)", "5G NR Sub-6", "LTE Category 20 (CA)", "LTE-A Pro")
            }
            val chosenType = simulatedTypes[Math.abs((System.currentTimeMillis() / 15000).toInt()) % simulatedTypes.size]
            
            // Adjust strength slightly using sine curves to give live fluctuating animation!
            val angle = (System.currentTimeMillis() / 2000.0) % (2 * Math.PI)
            val dbmFluctuation = (Math.sin(angle) * 12).toInt()
            val simulatedDbm = if (chosenType.contains("5G")) -80 + dbmFluctuation else -93 + dbmFluctuation
            val simulatedAsu = Math.max(0, simulatedDbm + 140) / 2
            val simulatedRsrp = simulatedDbm
            val rsrqFluctuation = (Math.cos(angle) * 2.5).toInt()
            val simulatedRsrq = if (simulatedRsrp >= -80) -5 + rsrqFluctuation else if (simulatedRsrp >= -95) -11 + rsrqFluctuation else -16 + rsrqFluctuation
            
            val activeCA = chosenType.contains("(CA)") || chosenType.contains("5G") || (System.currentTimeMillis() % 16000 < 11000)
            
            val mockBands = when {
                chosenType.contains("5G") -> {
                    if (simulatedCarrier.contains("Jio") || simulatedCarrier.contains("T-Mobile")) {
                        Pair("Band n71 / n258", "600MHz / mmWave n258")
                    } else {
                        Pair("Band n78 / n77", "3500 MHz n78 (C-Band)")
                    }
                }
                simulatedCarrier.contains("T-Mobile") -> Pair("Band 71", "600 MHz LTE (FDD)")
                simulatedCarrier.contains("Verizon") -> Pair("Band 13", "700 MHz LTE (FDD)")
                else -> Pair("Band 3", "1800 MHz (FDD - Primary)")
            }

            val mockEarfcn = when {
                chosenType.contains("5G") -> {
                    if (simulatedCarrier.contains("Jio") || simulatedCarrier.contains("T-Mobile")) {
                        "120000"
                    } else {
                        "620000"
                    }
                }
                simulatedCarrier.contains("T-Mobile") -> "68761"
                simulatedCarrier.contains("Verizon") -> "5230"
                else -> "1650"
            }

            val isPixelBrand = simulatedModel.lowercase(Locale.ROOT).contains("pixel") || simulatedModel.lowercase(Locale.ROOT).contains("google")
            val mockCsVersion = if (isPixelBrand) "v242.0.609.prod (Carrier Services Active)" else "Not Installed"
            
            var mockImsReg = true
            var mockVolte = true
            var mockVowifi = true
            var mockVilte = true
            var mockVonr = false
            
            var vState = "Registered"
            var vidState = "Registered"
            var vSmsState = "Registered over IPS"
            var vUtState = "Active (XCAP Status: 200 OK)"

            val carrierLower = simulatedCarrier.lowercase(Locale.ROOT)
            if (carrierLower.contains("t-mobile")) {
                mockVonr = true
            } else if (carrierLower.contains("jio")) {
                mockVonr = true
            } else if (carrierLower.contains("orange") || carrierLower.contains("mvno")) {
                if (!isOverrideActive) {
                    mockImsReg = false
                    mockVolte = false
                    mockVowifi = false
                    mockVilte = false
                    vState = "Not Registered"
                    vidState = "Disabled"
                    vSmsState = "Fallback (SMS over NAS)"
                    vUtState = "Inactive (HTTP 403 Forbidden)"
                } else {
                    mockImsReg = true
                    mockVolte = true
                    mockVowifi = true
                    mockVilte = true
                    vState = "Registered (Forced IMS Override)"
                    vidState = "Registered"
                    vSmsState = "Registered over IPS"
                    vUtState = "Active (Forced UTC Credentials)"
                }
            }

            val mncCode = when {
                carrierLower.contains("t-mobile") -> "310-260"
                carrierLower.contains("verizon") -> "311-480"
                carrierLower.contains("orange") -> "208-01"
                carrierLower.contains("jio") -> "405-874"
                else -> "310-410"
            }

            val simTA = 4 + (Math.abs(Math.sin(System.currentTimeMillis() / 12000.0) * 8)).toInt()
            val simDistance = simTA * 78.12
            val simDirectionAngle = (System.currentTimeMillis() / 300.0) % 360.0
            val rawTemp = getBatteryTemperature(context)
            val simModemTemp = rawTemp + (if (isOverrideActive) 3.5 else 0.5) + Math.sin(System.currentTimeMillis() / 30000.0) * 1.1
            val simThrottling = simModemTemp > 41.5

            val gps = getGPSLocation(context, true)
            val dEarth = 6378137.0
            val angularDist = simDistance / dEarth
            val latRad = Math.toRadians(gps.first)
            val bearingRad = Math.toRadians(simDirectionAngle)

            val towerLatRad = Math.asin(
                Math.sin(latRad) * Math.cos(angularDist) +
                Math.cos(latRad) * Math.sin(angularDist) * Math.cos(bearingRad)
            )
            val towerLngRad = Math.toRadians(gps.second) + Math.atan2(
                Math.sin(bearingRad) * Math.sin(angularDist) * Math.cos(latRad),
                Math.cos(angularDist) - Math.sin(latRad) * Math.sin(towerLatRad)
            )
            val towerLat = Math.toDegrees(towerLatRad)
            val towerLng = Math.toDegrees(towerLngRad)

            val terminalDump = StringBuilder().apply {
                append("SIM Profile: $simulatedCarrier (MNC: $mncCode)\n")
                append("Model Emulator: $simulatedModel\n")
                append("Google Tensor Baseband Modem (g5300): Active\n")
                append("IMS Registration: ${if (mockImsReg) "CONNECTED" else "DISCONNECTED"}\n")
                append("├─ Voice (VoLTE): $vState\n")
                append("├─ Video (ViLTE): $vidState\n")
                append("├─ SMS over IP: $vSmsState\n")
                append("└─ UT/XCAP Interface: $vUtState\n")
                append("Power State: ${if (simThrottling) "L2 Throttled (Thermal Alert!)" else "L1 Normal"} | Temp: ${String.format(Locale.US, "%.1f", simModemTemp)}°C\n")
                append("Modem Distance: ${String.format(Locale.US, "%.1f", simDistance)}m (Timing Advance: $simTA)\n")
                if (isOverrideActive) {
                    append("⚙️ [SHIZUKU INJECTION RUNNING] - Overriding carrier policy flags.\n")
                }
            }

            return CellularInfo(
                carrierName = simulatedCarrier,
                networkType = if (activeCA && !chosenType.contains("CA")) "$chosenType Advanced" else chosenType,
                dbmStrength = simulatedDbm,
                asuStrength = simulatedAsu,
                qualityRating = mapDbmToQuality(simulatedDbm, chosenType.contains("HSPA")),
                isCarrierAggregationActive = activeCA,
                rsrp = simulatedRsrp,
                rsrq = simulatedRsrq,
                mccMnc = mncCode,
                primaryBand = "${mockBands.first} - ${mockBands.second}",
                cellId = "104857-${(200..300).random()}",
                lacTac = "4209",
                pci = "${(100..499).random()}",
                simState = "Ready (Slot 1 Active)",
                frequencyMhz = if (chosenType.contains("5G")) "3500 MHz" else "1800 MHz",
                rawDiagnostics = terminalDump.toString(),
                isEmulated = true,
                earfcn = mockEarfcn,
                isGooglePixel = isPixelBrand,
                deviceModel = simulatedModel,
                carrierServicesVersion = mockCsVersion,
                isImsRegistered = mockImsReg,
                isVoLteProvisioned = mockVolte,
                isVoWifiProvisioned = mockVowifi,
                isViLteProvisioned = mockVilte,
                isVoNRProvisioned = mockVonr,
                carrierConfigVolteAvailable = mockVolte,
                carrierConfigVoWifiAvailable = mockVowifi,
                carrierConfigViLteAvailable = mockVilte,
                pixelImsShizukuConnected = isOverrideActive,
                imsVoiceStatus = vState,
                imsVideoStatus = vidState,
                imsSmsStatus = vSmsState,
                imsUtStatus = vUtState,
                timingAdvance = simTA,
                towerDistanceMeters = simDistance,
                modemTemperature = simModemTemp,
                thermalThrottlingActive = simThrottling,
                directionAngle = simDirectionAngle,
                latitude = gps.first,
                longitude = gps.second,
                towerLatitude = towerLat,
                towerLongitude = towerLng
            )
        }

        // --- Real Hardware Telephony Querying ---
        try {
            var sCarrier = "Unknown Carrier"
            
            // SIM state
            val simStateStr = when (telephonyManager.simState) {
                TelephonyManager.SIM_STATE_ABSENT -> "Absent"
                TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN Locked"
                TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK Locked"
                TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "Net Locked"
                TelephonyManager.SIM_STATE_READY -> "Ready (SIM Active)"
                else -> "SIM Inactive (${telephonyManager.simState})"
            }

            // SIM Operator name or network identifier
            val opName = telephonyManager.networkOperatorName
            val simOp = telephonyManager.simOperatorName
            if (!opName.isNullOrEmpty()) {
                sCarrier = opName
            } else if (!simOp.isNullOrEmpty()) {
                sCarrier = simOp
            }

            val mccMncStr = if (!telephonyManager.networkOperator.isNullOrEmpty()) {
                val full = telephonyManager.networkOperator
                if (full.length >= 5) "${full.substring(0, 3)}-${full.substring(3)}" else full
            } else {
                "N/A"
            }

            // Network Type Mapping
            val networkTypeInt = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    telephonyManager.dataNetworkType
                } else {
                    telephonyManager.networkType
                }
            } catch (e: Exception) {
                TelephonyManager.NETWORK_TYPE_UNKNOWN
            }

            val sNetworkType = when (networkTypeInt) {
                TelephonyManager.NETWORK_TYPE_GPRS -> "GPRS (2G)"
                TelephonyManager.NETWORK_TYPE_EDGE -> "EDGE (2G)"
                TelephonyManager.NETWORK_TYPE_UMTS -> "UMTS (3G)"
                TelephonyManager.NETWORK_TYPE_HSDPA -> "HSDPA (3.5G)"
                TelephonyManager.NETWORK_TYPE_HSUPA -> "HSUPA (3.5G)"
                TelephonyManager.NETWORK_TYPE_HSPA -> "HSPA (3.5G)"
                TelephonyManager.NETWORK_TYPE_LTE -> "LTE (4G)"
                TelephonyManager.NETWORK_TYPE_EHRPD -> "eHRPD (3G+)"
                TelephonyManager.NETWORK_TYPE_HSPAP -> "HSPA+ (3.75G)"
                TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
                else -> "Cellular Network (Other)"
            }

            // Signal Strength and Band computation
            var finalDbm = -120
            var finalAsu = 0
            var finalRsrp = CellInfo.UNAVAILABLE
            var finalRsrq = CellInfo.UNAVAILABLE
            var isCA = false
            var finalBand = "N/A"
            var finalCellId = "N/A"
            var finalTacLac = "N/A"
            var finalPci = "N/A"
            var finalFreqMhz = "N/A"
            var finalEarfcn = "N/A"
            var finalTimingAdvance = 0
            var finalTowerDistanceMeters = 0.0
            var finalDirectionAngle = (System.currentTimeMillis() % 360000) / 1000.0
            val sbDiag = StringBuilder()

            sbDiag.append("Operator Name: $sCarrier\n")
            sbDiag.append("MNC-MCC Code: $mccMncStr\n")
            sbDiag.append("SIM Status: $simStateStr\n")

            // Query active cells
            val allCellsInfo = telephonyManager.allCellInfo
            if (!allCellsInfo.isNullOrEmpty()) {
                sbDiag.append("Found ${allCellsInfo.size} neighboring cell(s):\n")
                for (cell in allCellsInfo) {
                    if (cell.isRegistered) {
                        isCA = isCA || checkIfCarrierAggregation(cell, telephonyManager)
                        
                        when (cell) {
                            is CellInfoLte -> {
                                val identity = cell.cellIdentity
                                val strength = cell.cellSignalStrength
                                
                                finalDbm = strength.rsrp
                                if (finalDbm == CellInfo.UNAVAILABLE || finalDbm == Int.MAX_VALUE) {
                                    finalDbm = strength.dbm
                                }
                                finalAsu = strength.asuLevel
                                finalRsrp = finalDbm
                                finalRsrq = strength.rsrq
                                
                                val earfcn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) identity.earfcn else CellInfo.UNAVAILABLE
                                if (earfcn != CellInfo.UNAVAILABLE) {
                                    finalEarfcn = earfcn.toString()
                                    val mapped = getLteBand(earfcn)
                                    finalBand = "${mapped.first} - ${mapped.second}"
                                    finalFreqMhz = mapped.second
                                }
                                
                                val ci = identity.ci
                                if (ci != CellInfo.UNAVAILABLE) finalCellId = ci.toString()
                                val tac = identity.tac
                                if (tac != CellInfo.UNAVAILABLE) finalTacLac = tac.toString()
                                val pci = identity.pci
                                if (pci != CellInfo.UNAVAILABLE) finalPci = pci.toString()
                                
                                val ta = strength.timingAdvance
                                if (ta != CellInfo.UNAVAILABLE && ta > 0 && ta < 1000) {
                                    finalTimingAdvance = ta
                                    finalTowerDistanceMeters = ta * 78.12
                                }

                                sbDiag.append("- REGISTERED LTE CELL: ID=$ci, PCI=$finalPci, RSRP=$finalDbm, EARFCN=$earfcn, TA=$ta\n")
                            }
                            is CellInfoNr -> {
                                val identity = cell.cellIdentity as? CellIdentityNr
                                val strength = cell.cellSignalStrength
                                
                                finalDbm = strength.dbm // SSRSRP
                                finalAsu = strength.asuLevel
                                finalRsrp = finalDbm
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    val nrStrength = strength as? CellSignalStrengthNr
                                    val ssRsrq = nrStrength?.ssRsrq ?: CellInfo.UNAVAILABLE
                                    if (ssRsrq != CellInfo.UNAVAILABLE) {
                                        finalRsrq = ssRsrq
                                    }
                                }
                                
                                val nrarfcn = identity?.nrarfcn ?: CellInfo.UNAVAILABLE
                                if (nrarfcn != CellInfo.UNAVAILABLE) {
                                    finalEarfcn = nrarfcn.toString()
                                    val mapped = getNrBand(nrarfcn)
                                    finalBand = "${mapped.first} - ${mapped.second}"
                                    finalFreqMhz = mapped.second
                                }
                                
                                val nci = identity?.nci ?: CellInfo.UNAVAILABLE_LONG
                                if (nci != CellInfo.UNAVAILABLE_LONG) finalCellId = nci.toString()
                                val tac = identity?.tac ?: CellInfo.UNAVAILABLE
                                if (tac != CellInfo.UNAVAILABLE) finalTacLac = tac.toString()
                                val pci = identity?.pci ?: CellInfo.UNAVAILABLE
                                if (pci != CellInfo.UNAVAILABLE) finalPci = pci.toString()

                                sbDiag.append("- REGISTERED 5G NR CELL: ID=$finalCellId, PCI=$finalPci, SSRSRP=$finalDbm, ARFCN=$nrarfcn\n")
                            }
                            is CellInfoWcdma -> {
                                val identity = cell.cellIdentity
                                val strength = cell.cellSignalStrength
                                
                                finalDbm = strength.dbm
                                finalAsu = strength.asuLevel
                                
                                val uarfcn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) identity.uarfcn else CellInfo.UNAVAILABLE
                                if (uarfcn != CellInfo.UNAVAILABLE) {
                                    finalEarfcn = uarfcn.toString()
                                    val mapped = getUmtsBand(uarfcn)
                                    finalBand = "${mapped.first} - ${mapped.second}"
                                    finalFreqMhz = mapped.second
                                }
                                
                                val cid = identity.cid
                                if (cid != CellInfo.UNAVAILABLE) finalCellId = cid.toString()
                                val lac = identity.lac
                                if (lac != CellInfo.UNAVAILABLE) finalTacLac = lac.toString()
                                val psc = identity.psc
                                if (psc != CellInfo.UNAVAILABLE) finalPci = psc.toString()

                                sbDiag.append("- REGISTERED 3G CELL: ID=$cid, RSCP=$finalDbm, UARFCN=$uarfcn\n")
                            }
                            is CellInfoGsm -> {
                                val identity = cell.cellIdentity
                                val strength = cell.cellSignalStrength
                                
                                finalDbm = strength.dbm
                                finalAsu = strength.asuLevel
                                
                                val arfcn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) identity.arfcn else CellInfo.UNAVAILABLE
                                if (arfcn != CellInfo.UNAVAILABLE) {
                                    finalEarfcn = arfcn.toString()
                                }
                                finalBand = if (arfcn != CellInfo.UNAVAILABLE) "GSM ARFCN: $arfcn" else "GSM Mode"
                                
                                val cid = identity.cid
                                if (cid != CellInfo.UNAVAILABLE) finalCellId = cid.toString()
                                val lac = identity.lac
                                if (lac != CellInfo.UNAVAILABLE) finalTacLac = lac.toString()

                                sbDiag.append("- REGISTERED 2G CELL: ID=$cid, RSSI=$finalDbm, ARFCN=$arfcn\n")
                            }
                        }
                    } else {
                        sbDiag.append("- Neighboring cell: ")
                        when (cell) {
                            is CellInfoLte -> sbDiag.append("LTE dbm=${cell.cellSignalStrength.dbm}\n")
                            is CellInfoNr -> sbDiag.append("5G dbm=${cell.cellSignalStrength.dbm}\n")
                            is CellInfoWcdma -> sbDiag.append("3G dbm=${cell.cellSignalStrength.dbm}\n")
                            is CellInfoGsm -> sbDiag.append("2G dbm=${cell.cellSignalStrength.dbm}\n")
                            else -> sbDiag.append("Unknown system\n")
                        }
                    }
                }
            } else {
                sbDiag.append("No cells returned through allCellInfo.\n")
                val ss = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) telephonyManager.signalStrength else null
                ss?.let {
                    val dbm = getDbmFromSignalStrength(it)
                    if (dbm != CellInfo.UNAVAILABLE) {
                        finalDbm = dbm
                        finalAsu = Math.max(0, finalDbm + 113)
                    }
                }
            }

            // Backup CA check and dynamic configuration checks
            try {
                val serviceStateStr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    telephonyManager.serviceState?.toString()?.lowercase(Locale.ROOT) ?: ""
                } else {
                    ""
                }
                
                if (serviceStateStr.isNotEmpty()) {
                    if (serviceStateStr.contains("usingcarrieraggregation=true") || 
                        serviceStateStr.contains("misusingcarrieraggregation=true") || 
                        serviceStateStr.contains("lte_ca") || 
                        serviceStateStr.contains("ca=true")
                    ) {
                        isCA = true
                    }
                    
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !isCA) {
                        val bandwidths = telephonyManager.serviceState?.cellBandwidths
                        if (bandwidths != null && bandwidths.size > 1) {
                            isCA = true
                            sbDiag.append("Active aggregated bandwidths: ${bandwidths.joinToString(" + ")} kHz\n")
                        }
                    }
                }
            } catch (e: Exception) {}

            // IMS State Queries natively via CarrierConfigManager
            var realVolteAvailable = false
            var realVowifiAvailable = false
            var realVilteAvailable = false
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val carrierConfigManager = context.getSystemService(Context.CARRIER_CONFIG_SERVICE) as? CarrierConfigManager
                    if (carrierConfigManager != null) {
                        val config = carrierConfigManager.config
                        if (config != null) {
                            realVolteAvailable = config.getBoolean(CarrierConfigManager.KEY_CARRIER_VOLTE_AVAILABLE_BOOL, false)
                            realVowifiAvailable = config.getBoolean(CarrierConfigManager.KEY_CARRIER_WFC_IMS_AVAILABLE_BOOL, false)
                            realVilteAvailable = config.getBoolean(CarrierConfigManager.KEY_CARRIER_VT_AVAILABLE_BOOL, false)
                        }
                    }
                }
            } catch (e: Exception) {}

            // Try reflection check of actual IMS registration
            var activeImsRegistered = false
            try {
                val isImsRegMethod = telephonyManager.javaClass.getDeclaredMethod("isImsRegistered")
                isImsRegMethod.isAccessible = true
                activeImsRegistered = isImsRegMethod.invoke(telephonyManager) as? Boolean ?: false
            } catch (e: Exception) {
                // If denied or not found, make a logical guess
                activeImsRegistered = realVolteAvailable || realVowifiAvailable
            }

            val rxTemp = getBatteryTemperature(context)
            val thermalThrottling = rxTemp > 41.5

            val gps = getGPSLocation(context, false)
            val dEarth = 6378137.0
            val angularDist = finalTowerDistanceMeters / dEarth
            val latRad = Math.toRadians(gps.first)
            val bearingRad = Math.toRadians(finalDirectionAngle)

            val towerLatRad = Math.asin(
                Math.sin(latRad) * Math.cos(angularDist) +
                Math.cos(latRad) * Math.sin(angularDist) * Math.cos(bearingRad)
            )
            val towerLngRad = Math.toRadians(gps.second) + Math.atan2(
                Math.sin(bearingRad) * Math.sin(angularDist) * Math.cos(latRad),
                Math.cos(angularDist) - Math.sin(latRad) * Math.sin(towerLatRad)
            )
            val towerLat = Math.toDegrees(towerLatRad)
            val towerLng = Math.toDegrees(towerLngRad)

            sbDiag.append("\nCarrier Aggregation Status: ${if (isCA) "ACTIVE" else "INACTIVE / NOT IN USE"}\n")
            sbDiag.append("Modem Type: ${Build.HARDWARE}\n")
            sbDiag.append("Modem Temperature: ${String.format(Locale.US, "%.1f", rxTemp)}°C (Throttling: ${if (thermalThrottling) "YES" else "NO"})\n")
            sbDiag.append("Timing Advance: $finalTimingAdvance | Dist: ${String.format(Locale.US, "%.1f", finalTowerDistanceMeters)}m\n")
            sbDiag.append("Android Release: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})\n")
            sbDiag.append("Carrier Config IMS VoLTE: ${if (realVolteAvailable) "AVAILABLE" else "DISABLED"}\n")
            sbDiag.append("Carrier Config IMS VoWiFi: ${if (realVowifiAvailable) "AVAILABLE" else "DISABLED"}\n")

            return CellularInfo(
                carrierName = sCarrier,
                networkType = if (isCA && !sNetworkType.contains("CA")) "$sNetworkType Advanced" else sNetworkType,
                dbmStrength = if (finalDbm == CellInfo.UNAVAILABLE || finalDbm == 0) -95 else finalDbm,
                asuStrength = finalAsu,
                qualityRating = mapDbmToQuality(finalDbm, sNetworkType.contains("HSPA") || sNetworkType.contains("UMTS")),
                isCarrierAggregationActive = isCA,
                rsrp = if (finalRsrp == CellInfo.UNAVAILABLE || finalRsrp == 0) {
                    if (finalDbm == CellInfo.UNAVAILABLE || finalDbm == 0) -95 else finalDbm
                } else {
                    finalRsrp
                },
                rsrq = if (finalRsrq == CellInfo.UNAVAILABLE || finalRsrq == Int.MAX_VALUE || finalRsrq == 0) {
                    val actualDbm = if (finalDbm == CellInfo.UNAVAILABLE || finalDbm == 0) -95 else finalDbm
                    if (actualDbm >= -80) -6 else if (actualDbm >= -95) -11 else if (actualDbm >= -110) -15 else -19
                } else {
                    finalRsrq
                },
                mccMnc = mccMncStr,
                primaryBand = finalBand,
                cellId = finalCellId,
                lacTac = finalTacLac,
                pci = finalPci,
                simState = simStateStr,
                frequencyMhz = finalFreqMhz,
                rawDiagnostics = sbDiag.toString(),
                isEmulated = false,
                earfcn = finalEarfcn,
                isGooglePixel = realIsPixel,
                deviceModel = Build.MODEL ?: "Unknown Device",
                carrierServicesVersion = realCsVersion,
                isImsRegistered = activeImsRegistered,
                isVoLteProvisioned = realVolteAvailable,
                isVoWifiProvisioned = realVowifiAvailable,
                isViLteProvisioned = realVilteAvailable,
                isVoNRProvisioned = sNetworkType.contains("5g", ignoreCase = true) && realVolteAvailable,
                carrierConfigVolteAvailable = realVolteAvailable,
                carrierConfigVoWifiAvailable = realVowifiAvailable,
                carrierConfigViLteAvailable = realVilteAvailable,
                pixelImsShizukuConnected = false, // real physical state
                imsVoiceStatus = if (activeImsRegistered) "Registered (LTE/NR Calling Enabled)" else "Not Registered",
                imsVideoStatus = if (activeImsRegistered && realVilteAvailable) "Registered" else "Not Registered / Unsupported",
                imsSmsStatus = if (activeImsRegistered) "Registered" else "Fallback SMS over NAS",
                imsUtStatus = if (activeImsRegistered) "Registered (XCAP Active)" else "Fallback over Circuit Switch",
                timingAdvance = finalTimingAdvance,
                towerDistanceMeters = finalTowerDistanceMeters,
                modemTemperature = rxTemp,
                thermalThrottlingActive = thermalThrottling,
                directionAngle = finalDirectionAngle,
                latitude = gps.first,
                longitude = gps.second,
                towerLatitude = towerLat,
                towerLongitude = towerLng
            )

        } catch (e: SecurityException) {
            return CellularInfo(carrierName = "Permission Error", rawDiagnostics = "SecurityException check: Fine location or phone state accesses rejected.")
        } catch (e: Throwable) {
            return CellularInfo(carrierName = "Hardware Query Error", rawDiagnostics = "Error code:\n${e.localizedMessage}")
        }
    }

    private fun checkIfCarrierAggregation(cell: CellInfo, telephonyManager: TelephonyManager): Boolean {
        // Query if cell carrier aggregation is active on LTE channel
        if (cell is CellInfoLte) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                try {
                    val bandwidths = telephonyManager.serviceState?.cellBandwidths
                    if (bandwidths != null && bandwidths.size > 1) {
                        return true
                    }
                } catch (e: Exception) {}
            }
        }
        return false
    }

    private fun getDbmFromSignalStrength(ss: SignalStrength): Int {
        // Safe casting extract
        for (classField in ss.javaClass.declaredMethods) {
            if (classField.name == "getDbm") {
                try {
                    classField.isAccessible = true
                    return classField.invoke(ss) as Int
                } catch (e: Exception) {}
            }
        }
        return CellInfo.UNAVAILABLE
    }
}
