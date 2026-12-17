package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SignalLog
import com.example.telephony.CellularInfo
import com.example.telephony.SignalTelemetryManager
import com.example.ui.SignalViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.animation.core.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun cardBackgroundColor(): Color = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) SlateDarkSurface else Color.White

@Composable
fun cardSecondaryBgColor(): Color = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) SlateDarkCard else Color(0xFFF1F5F8)

@Composable
fun cardBorderColor(alpha: Float = 0.2f): Color = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) TechBlue.copy(alpha = alpha) else MaterialTheme.colorScheme.primary.copy(alpha = alpha * 0.4f)

@Composable
fun cardTextWhite(): Color = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) Color.White else MaterialTheme.colorScheme.onSurface

@Composable
fun cardDividerColor(): Color = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) Color.White.copy(alpha = 0.1f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

@Composable
fun techBlueColor(): Color = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) TechBlue else MaterialTheme.colorScheme.primary

@Composable
fun techGreenColor(): Color = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) TechGreen else Color(0xFF006E2B)

@Composable
fun techOrangeColor(): Color = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) TechOrange else Color(0xFFB05000)

@Composable
fun techRedColor(): Color = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) TechRed else Color(0xFFC00021)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: SignalViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val cellularState by viewModel.cellularState.collectAsStateWithLifecycle()
    val allLogs by viewModel.allLogs.collectAsStateWithLifecycle()
    val useEmulation by viewModel.useEmulation.collectAsStateWithLifecycle()
    val simulatedModel by viewModel.simulatedModel.collectAsStateWithLifecycle()
    val simulatedCarrier by viewModel.simulatedCarrier.collectAsStateWithLifecycle()
    val isOverrideActive by viewModel.isOverrideActive.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) }
    var showLockedInfoDialog by remember { mutableStateOf(false) }
    var selectedTestBand by remember { mutableStateOf<BandDetail?>(null) }
    var hasLocationPermissionState by remember { mutableStateOf(SignalTelemetryManager.hasPermissions(context)) }

    // Request permissions launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasLocationPermissionState = results.values.all { it }
        viewModel.startTelemetryUpdates(context)
    }

    LaunchedEffect(Unit) {
        viewModel.startTelemetryUpdates(context)
    }

    // Main layout
    Scaffold(
        modifier = modifier.testTag("dashboard_scaffold"),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CustomTowerIcon(
                                imageName = "ic_tower",
                                modifier = Modifier.size(24.dp),
                                contentDescription = "Tower"
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "CARRIER PROBE",
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    actions = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            // Dark mode option toggle (highly legible, adaptive style)
                            TextButton(
                                onClick = { viewModel.toggleDarkTheme() },
                                modifier = Modifier.testTag("theme_toggle_btn")
                            ) {
                                Text(
                                    text = if (isDark) "🌙 DARK" else "☀️ LIGHT",
                                    color = if (isDark) TechBlue else MaterialTheme.colorScheme.primary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Text(
                                text = "EMULATION",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (useEmulation) TechGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Switch(
                                checked = useEmulation,
                                onCheckedChange = { viewModel.toggleEmulation(context) },
                                modifier = Modifier.scale(0.8f).testTag("emulation_toggle"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TechGreen,
                                    checkedTrackColor = TechGreen.copy(alpha = 0.3f)
                                )
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
                Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), thickness = 1.dp)
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = if (isDark) SlateDarkSurface else MaterialTheme.colorScheme.surface,
                modifier = Modifier.navigationBarsPadding().testTag("navigation_bar")
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Live") },
                    label = { Text("Live Monitor") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = techBlueColor(),
                        selectedTextColor = techBlueColor(),
                        indicatorColor = techBlueColor().copy(alpha = 0.15f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.Info, contentDescription = "History") },
                    label = { Text("Telemetry History") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = techBlueColor(),
                        selectedTextColor = techBlueColor(),
                        indicatorColor = techBlueColor().copy(alpha = 0.15f)
                    )
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Advanced") },
                    label = { Text("Advanced Tweak") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = techBlueColor(),
                        selectedTextColor = techBlueColor(),
                        indicatorColor = techBlueColor().copy(alpha = 0.15f)
                    )
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (!hasLocationPermissionState && !useEmulation) {
            // Unlocked state permission prompt
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("permission_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
                    border = BorderStroke(1.dp, cardBorderColor(0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(TechBlue.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = "Permission Needed",
                                tint = TechBlue,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Hardware Permissions Needed",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "To monitor baseband carrier strength bands, active frequencies, and carrier aggregation, Google Android constraints require Location GPS & Phone State access.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.READ_PHONE_STATE,
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().testTag("grant_permission_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = TechBlue)
                        ) {
                            Text("Grant Access Permissions", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        TextButton(
                            onClick = { viewModel.toggleEmulation(context) }
                        ) {
                            Text("Use Sandbox Emulator (No Perms Required)", color = TechGreen)
                        }
                    }
                }
            }
        } else {
            // Actual active views
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                when (activeTab) {
                    0 -> LiveTelemetryTab(cellularState, viewModel)
                    1 -> TelemetryHistoryTab(allLogs, viewModel)
                    2 -> {
                        AdvancedTweaksTab(
                            cellularState = cellularState,
                            selectedBand = selectedTestBand,
                            onSelectBand = { selectedTestBand = it },
                            onShowLockDialog = { showLockedInfoDialog = true },
                            viewModel = viewModel,
                            useEmulation = useEmulation,
                            simulatedModel = simulatedModel,
                            simulatedCarrier = simulatedCarrier,
                            isOverrideActive = isOverrideActive
                        )
                    }
                }
            }
        }
    }

    if (showLockedInfoDialog) {
        AlertDialog(
            onDismissRequest = { showLockedInfoDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = "Constraint", tint = TechOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Android Band Locking Control")
                }
            },
            text = {
                Text(
                    "On non-rooted Android devices, direct hardware modem band locking is strictly restricted by Google security sandboxes. Modems only accept locked configurations via:\n" +
                    "1. Direct Root access commands Su.\n" +
                    "2. Hidden Qualcomm/MediaTek OEM system parameters.\n\n" +
                    "However, clicking 'Access Cellular Settings' or using our dialer deep links will access hidden operator diagnostic activities where you can select network bands manually without root!"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLockedInfoDialog = false
                        launchHiddenSettings(context)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TechBlue)
                ) {
                    Text("Launch Dialer Code Menu", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLockedInfoDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            },
            containerColor = cardBackgroundColor(),
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}

// ======================= TAB 1: LIVE MONITOR =======================
@Composable
fun LiveTelemetryTab(cellularState: CellularInfo, viewModel: SignalViewModel) {
    // Current Signal Gauge
    SignalStrengthGauge(cellularState)

    Spacer(modifier = Modifier.height(16.dp))

    // LTE/5G RF Spectrum & Carrier Aggregation Dashboard Component
    Lte5gSpectrumDashboardCard(state = cellularState)

    Spacer(modifier = Modifier.height(16.dp))

    // Cell Tower Range & Azimuth Radar
    CellTowerRadarCard(state = cellularState)

    Spacer(modifier = Modifier.height(16.dp))

    // Geographic Cell Site Map
    CellTowerMapCard(state = cellularState, viewModel = viewModel)

    Spacer(modifier = Modifier.height(16.dp))

    // Modem Thermals & Throttling
    ModemThermalsCard(state = cellularState)

    Spacer(modifier = Modifier.height(16.dp))

    // Real-Time Carrier Details
    CarrierDetailsCard(cellularState)

    Spacer(modifier = Modifier.height(16.dp))

    // Baseband Diagnostics Dumps
    BasebandDumpCard(cellularState, viewModel)
}

@Composable
fun SignalStrengthGauge(state: CellularInfo) {
    // 1. Dynamic rating and color configurations for RSRP
    val rsrpColor = when {
        state.rsrp >= -80 -> techGreenColor()
        state.rsrp >= -90 -> techBlueColor()
        state.rsrp >= -100 -> techOrangeColor()
        else -> techRedColor()
    }
    
    val rsrpRating = when {
        state.rsrp >= -80 -> "Excellent"
        state.rsrp >= -90 -> "Good"
        state.rsrp >= -100 -> "Fair"
        else -> "Poor"
    }

    // 2. Dynamic rating and color configurations for RSRQ
    val rsrqColor = when {
        state.rsrq >= -10 -> techGreenColor()
        state.rsrq >= -15 -> techBlueColor()
        state.rsrq >= -18 -> techOrangeColor()
        else -> techRedColor()
    }
    
    val rsrqRating = when {
        state.rsrq >= -10 -> "Excellent"
        state.rsrq >= -15 -> "Good"
        state.rsrq >= -18 -> "Fair"
        else -> "Poor"
    }

    // Normalize progress for drawing gauges (RSRP: -140 to -44 dbm)
    val rsrpProgress = ((state.rsrp.toFloat() - (-140f)) / (-44f - (-140f))).coerceIn(0f, 1f)
    // Normalize progress for RSRQ (-20 to -3 dB)
    val rsrqProgress = ((state.rsrq.toFloat() - (-20f)) / (-3f - (-20f))).coerceIn(0f, 1f)

    // Animated sweeps using spring for responsive, smooth movement!
    val animatedRsrpProgress by animateFloatAsState(
        targetValue = rsrpProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "RSRP Gauge Spring"
    )

    val animatedRsrqProgress by animateFloatAsState(
        targetValue = rsrqProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "RSRQ Gauge Spring"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("signal_gauge_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, cardBorderColor(0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "REAL-TIME CELLULAR TELEMETRY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "ANIMATED SIGNAL MONITOR",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = techBlueColor()
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = techBlueColor().copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, techBlueColor().copy(alpha = 0.25f))
                ) {
                    Text(
                        text = state.networkType,
                        style = MaterialTheme.typography.labelSmall,
                        color = techBlueColor(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Gauge Layout: Row with both meters side-by-side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // RSRP GAUGE
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(135.dp)
                    ) {
                        val strokeWidth = 10.dp
                        val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
                        val trackColor = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Track
                            drawArc(
                                color = trackColor,
                                startAngle = 135f,
                                sweepAngle = 270f,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            // Progress
                            drawArc(
                                color = rsrpColor,
                                startAngle = 135f,
                                sweepAngle = 270f * animatedRsrpProgress,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${state.rsrp}",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                color = cardTextWhite(),
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.testTag("rsrp_gauge_text")
                            )
                            Text(
                                text = "dBm",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${state.asuStrength} ASU",
                                fontSize = 11.sp,
                                color = rsrpColor,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "RSRP POWER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    
                    Text(
                        text = rsrpRating.uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = rsrpColor
                    )
                }

                // RSRQ GAUGE
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(135.dp)
                    ) {
                        val strokeWidth = 10.dp
                        val strokePx = with(LocalDensity.current) { strokeWidth.toPx() }
                        val trackColor = if (MaterialTheme.colorScheme.surface == SlateDarkSurface) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Track
                            drawArc(
                                color = trackColor,
                                startAngle = 135f,
                                sweepAngle = 270f,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            // Progress
                            drawArc(
                                color = rsrqColor,
                                startAngle = 135f,
                                sweepAngle = 270f * animatedRsrqProgress,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${state.rsrq}",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                color = cardTextWhite(),
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.testTag("rsrq_gauge_text")
                            )
                            Text(
                                text = "dB",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "QUALITY",
                                fontSize = 10.sp,
                                color = rsrqColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "RSRQ QUALITY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    
                    Text(
                        text = rsrqRating.uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = rsrqColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Subtitle Diagnostics Legend Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardSecondaryBgColor(), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Diagnostics Key",
                    tint = techBlueColor(),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "RSRP tells you overall carrier connection power; RSRQ measures reference signal purity & ambient radio noise.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
fun CarrierDetailsCard(state: CellularInfo) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("carrier_details_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor())
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "CARRIER PROFILE & SPECTRUM INFO",
                style = MaterialTheme.typography.titleSmall,
                color = TechBlue,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            DetailItem("Active Operator", state.carrierName, Icons.Default.Share)
            DetailItem("Network Access Type", state.networkType, Icons.Default.PlayArrow)
            DetailItem("MNC/MCC Code", state.mccMnc, Icons.Default.Info)
            DetailItem("Primary Freq Band", state.primaryBand, Icons.Default.PlayArrow)
            DetailItem("Active Frequency", state.frequencyMhz, Icons.Default.Home)
            DetailItem("Sim Slot State", state.simState, Icons.Default.Check)
        }
    }
}

@Composable
fun BasebandDumpCard(state: CellularInfo, viewModel: SignalViewModel) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("baseband_dump_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor())
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "MODEM RAW DIAGNOSTIC PORT",
                    style = MaterialTheme.typography.titleSmall,
                    color = TechBlue,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    IconButton(onClick = { viewModel.forceLogSample() }) {
                        Icon(Icons.Default.Add, contentDescription = "Manual Log", tint = TechGreen)
                    }
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.Clear else Icons.Default.PlayArrow,
                            contentDescription = "Expand",
                            tint = cardTextWhite()
                        )
                    }
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = state.rawDiagnostics,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        lineHeight = 16.sp
                    )
                }
            } else {
                Text(
                    "Tap to expand raw diagnostic terminal outputs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}

// ======================= TAB 2: HISTORY LOGS =======================
@Composable
fun TelemetryHistoryTab(logs: List<SignalLog>, viewModel: SignalViewModel) {
    SignalHistoryChart(logs = logs, modifier = Modifier.fillMaxWidth())

    Spacer(modifier = Modifier.height(16.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "TELEMETRY HISTORY (${logs.size} SAMPLES)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = TechBlue
        )
        TextButton(
            onClick = { viewModel.clearSignalLogs() },
            colors = ButtonDefaults.textButtonColors(contentColor = TechRed)
        ) {
            Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Clear Database")
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    if (logs.isEmpty()) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = cardBackgroundColor())
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Info, contentDescription = "Empty", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("No historical signals registered.", fontWeight = FontWeight.Bold)
                Text(
                    "Signal telemetry samples are written continuously onto your Room database helper.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            logs.take(30).forEach { log ->
                HistoryRow(log)
            }
        }
    }
}

@Composable
fun SignalHistoryChart(logs: List<SignalLog>, modifier: Modifier = Modifier) {
    if (logs.isEmpty()) {
        Box(
            modifier = modifier
                .height(150.dp)
                .background(cardBackgroundColor(), shape = RoundedCornerShape(16.dp))
                .border(BorderStroke(1.dp, TechBlue.copy(alpha = 0.1f)), shape = RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Telemetry graph initializes once you capture signal metrics.",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                style = MaterialTheme.typography.bodySmall
            )
        }
        return
    }

    val chartLogs = logs.take(15).reversed()
    val maxDbm = -60f
    val minDbm = -125f
    val rangeDbm = maxDbm - minDbm

    val strokeColor = TechBlue
    val gridLineColor = Color.White.copy(alpha = 0.1f)

    Card(
        modifier = modifier.testTag("signal_chart_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor())
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "SIGNAL FLUCTUATION TRACKER",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val width = size.width
                val height = size.height

                // Draw horizontal coordinate thresholds
                val lines = 3
                for (i in 0..lines) {
                    val y = (height / lines) * i
                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                }

                // Smooth coordinate mapping
                if (chartLogs.size > 1) {
                    val stepOffset = width / (chartLogs.size - 1)
                    val plottedPositions = chartLogs.mapIndexed { i, log ->
                        val strengthFloat = log.signalStrengthDbm.toFloat().coerceIn(minDbm, maxDbm)
                        val ratio = (strengthFloat - minDbm) / rangeDbm
                        val py = height - (ratio * height)
                        val px = i * stepOffset
                        Offset(px, py)
                    }

                    // Draw connecting curves
                    for (i in 0 until plottedPositions.size - 1) {
                        drawLine(
                            color = strokeColor,
                            start = plottedPositions[i],
                            end = plottedPositions[i + 1],
                            strokeWidth = 3f
                        )
                    }

                    // Draw point markers
                    plottedPositions.forEach { pt ->
                        drawCircle(
                            color = strokeColor,
                            radius = 4f,
                            center = pt
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Older entries", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                Text("Live", style = MaterialTheme.typography.labelSmall, color = TechGreen, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun HistoryRow(log: SignalLog) {
    val dateStr = remember(log.timestamp) {
        val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        formatter.format(Date(log.timestamp))
    }

    val ratColor = when (log.signalQuality) {
        "Excellent" -> TechGreen
        "Good" -> TechBlue
        "Fair" -> TechOrange
        else -> TechRed
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor().copy(alpha = 0.6f)),
        border = BorderStroke(0.5.dp, cardBorderColor(0.05f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = log.carrierName, fontWeight = FontWeight.Bold, color = cardTextWhite(), fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(TechBlue.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(log.networkType, fontSize = 10.sp, color = TechBlue, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Cell:${log.cellId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    if (log.isCarrierAggregationActive) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "• CA Active", style = MaterialTheme.typography.bodySmall, color = TechGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${log.signalStrengthDbm} dBm",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = ratColor,
                    fontSize = 15.sp
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        }
    }
}

// ======================= TAB 3: ADVANCED CONFIGS & DIAL CODES =======================
@Composable
fun AdvancedTweaksTab(
    cellularState: CellularInfo,
    selectedBand: BandDetail?,
    onSelectBand: (BandDetail?) -> Unit,
    onShowLockDialog: () -> Unit,
    viewModel: SignalViewModel,
    useEmulation: Boolean,
    simulatedModel: String,
    simulatedCarrier: String,
    isOverrideActive: Boolean
) {
    val context = LocalContext.current
    var isInjecting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // 1. Pixel Device Info Dashboard
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, cardBorderColor(0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "PIXEL MODEM & IMS PROFILES",
                style = MaterialTheme.typography.titleSmall,
                color = TechBlue,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            // Detector Badge
            if (cellularState.isGooglePixel) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TechGreen.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                        .border(BorderStroke(1.dp, TechGreen.copy(alpha = 0.3f)), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(TechGreen, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("GOOGLE PIXEL DISCOVERED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TechGreen)
                        Text("Active hardware Profile: ${cellularState.deviceModel}", fontSize = 12.sp, color = cardTextWhite())
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TechOrange.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                        .border(BorderStroke(1.dp, TechOrange.copy(alpha = 0.2f)), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(TechOrange, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("GENERIC HARDWARE PROFILED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TechOrange)
                        Text("Device: ${cellularState.deviceModel} (${android.os.Build.MANUFACTURER})", fontSize = 12.sp, color = cardTextWhite())
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Carrier Services Status
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardSecondaryBgColor(), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Carrier Services Pack", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                    Text(cellularState.carrierServicesVersion, fontSize = 12.sp, color = cardTextWhite(), fontWeight = FontWeight.SemiBold)
                }
                
                TextButton(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.google.android.ims"))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.ims"))
                                context.startActivity(intent)
                            } catch (ex: Exception) {}
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = TechBlue)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Store", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Check PlayStore", fontSize = 11.sp)
                }
            }
        }
    }

    // 2. Simulated Carrier Lab (If emulation/sandbox is active)
    if (useEmulation) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
            border = BorderStroke(1.dp, cardBorderColor(0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "PIXEL CARRIER SIMULATION LAB",
                        style = MaterialTheme.typography.titleSmall,
                        color = TechGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .background(TechGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("SIMULATOR", fontSize = 9.sp, color = TechGreen, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                
                // Select Pixel Model Row
                Text("Select Simulated Google Pixel Model:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val models = listOf("Google Pixel 9 Pro Fold", "Google Pixel 8 Pro", "Google Pixel 7a", "Google Pixel 6 Pro", "Samsung S24 Ultra")
                    models.forEach { model ->
                        val selected = model == simulatedModel
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) TechBlue.copy(alpha = 0.15f) else cardSecondaryBgColor())
                                .border(BorderStroke(1.dp, if (selected) TechBlue else cardDividerColor()), RoundedCornerShape(8.dp))
                                .clickable { viewModel.setSimulatedModel(model, context) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(model, fontSize = 12.sp, color = if (selected) TechBlue else cardTextWhite(), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Select SIM Operator profile Row
                Text("Select SIM Carrier Network Profile Scenario:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val carriers = listOf("T-Mobile USA", "Verizon Wireless", "Orange (France)", "Reliance Jio (India)", "Generic MVNO (Locked)")
                    carriers.forEach { carrier ->
                        val selected = carrier == simulatedCarrier
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) TechBlue.copy(alpha = 0.15f) else cardSecondaryBgColor())
                                .border(BorderStroke(1.dp, if (selected) TechBlue else cardDividerColor()), RoundedCornerShape(8.dp))
                                .clickable { viewModel.setSimulatedCarrier(carrier, context) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(carrier, fontSize = 12.sp, color = if (selected) TechBlue else cardTextWhite(), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Interactive Injection control
                val needsInjection = simulatedCarrier.contains("Orange") || simulatedCarrier.contains("MVNO")
                if (needsInjection) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text("⚠️ IMS CARRIER BLOCK DETECTED", fontSize = 12.sp, color = TechOrange, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Google Pixels contain restricted regional carriers. Standard VoLTE/VoWiFi is blocked on $simulatedCarrier. Run Shizuku baseband override injection to unlock native IMS calling profiles!",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                lineHeight = 15.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                Button(
                    onClick = {
                        if (isOverrideActive) {
                            viewModel.setOverrideActive(false, context)
                        } else {
                            scope.launch {
                                isInjecting = true
                                kotlinx.coroutines.delay(1800)
                                isInjecting = false
                                viewModel.setOverrideActive(true, context)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("shizuku_injection_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOverrideActive) TechRed else (if (needsInjection) TechOrange else TechBlue)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !isInjecting
                ) {
                    if (isInjecting) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Injecting Carrier Profiler Policies...", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    } else if (isOverrideActive) {
                        Text("CANCEL IMS BASEBAND OVERRIDE FORCE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    } else if (needsInjection) {
                        Text("FORCE PIXEL-IMS SHIZUKU INJECTION", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    } else {
                        Text("PROVISION/OPTIMIZE MODEM POLICIES", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Interactive rootless ADB guide
    ShizukuAdbSetupCard()

    // 3. IMS Diagnostics Radar (glowing registry status check)
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, cardBorderColor(0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "IMS SERVICE REGISTRATION RADAR",
                style = MaterialTheme.typography.titleSmall,
                color = TechBlue,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            val imsServices = listOf(
                Pair("Voice calling over LTE (VoLTE)", if (cellularState.isVoLteProvisioned) "Active / Registered" else "Not Registered"),
                Pair("Wi-Fi network Calling (VoWiFi)", if (cellularState.isVoWifiProvisioned) "Active / Registered" else "Disabled / Inactive"),
                Pair("Carrier Video Over LTE (ViLTE)", if (cellularState.isViLteProvisioned) "Active (H.264 profile)" else "Disabled / Unregistered"),
                Pair("Voice over 5G Standalone (VoNR)", if (cellularState.isVoNRProvisioned) "Active (Stereo Wideband)" else "Disabled / Inactive")
            )
            
            imsServices.forEach { (srv, stateText) ->
                val active = stateText.contains("Active") || stateText.contains("Registered")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(srv, fontSize = 13.sp, color = cardTextWhite(), fontWeight = FontWeight.Bold)
                        Text("IMS State: $stateText", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(if (active) TechGreen else TechRed, CircleShape)
                            .border(BorderStroke(2.dp, if (active) TechGreen.copy(alpha = 0.4f) else TechRed.copy(alpha = 0.4f)), CircleShape)
                    )
                }
            }
        }
    }

    // 2.5 IMS Core Link Latency Probe Utility
    LatencyPingCard(viewModel = viewModel)

    // 4. Manual Dialer Controls & Shortcuts
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, cardBorderColor(0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "VOLTE & BASEBAND SERVICE CONFIGS",
                style = MaterialTheme.typography.titleSmall,
                color = TechBlue,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Non-rooted devices require manual selection within secret operator testing panels. Use the system actions below to verify and unlock VoLTE, IMS configurations, and network settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Dual deep link configuration action items
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onShowLockDialog,
                    modifier = Modifier.weight(1f).testTag("action_dialer_menu"),
                    colors = ButtonDefaults.buttonColors(containerColor = TechBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Call, contentDescription = "Code", tint = Color.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Radio Info Menu", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = {
                        val intent = Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS)
                        context.startActivity(intent)
                    },
                    modifier = Modifier.weight(1f).testTag("action_operator_menu"),
                    colors = ButtonDefaults.buttonColors(containerColor = cardSecondaryBgColor()),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, cardBorderColor(0.2f))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Settings, contentDescription = "Operator", tint = TechBlue)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Carrier Settings", color = TechBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Help instruction block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardSecondaryBgColor(), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column {
                    Text("💡 MANUALLY TOGGLING VOLTE ON ACTIVE SIMS:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TechGreen)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "1. Launch 'Radio Info Menu' above.\n" +
                        "2. Locate the parameter labeled 'VoLTE Provisioned'.\n" +
                        "3. Standard Android blocks this toggle until IMS credentials are saved, toggle them ON is enabled. Otherwise, toggle inside 'Carrier Settings' above.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Manual/Simulated Network Band locking config tools
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateDarkSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "ROOTLESS BAND LOCK SELECTION INTERACTION",
                style = MaterialTheme.typography.titleSmall,
                color = TechBlue,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Click a network band below to profile exact carrier frequency configurations, uplink limits, and penetration scores. Use deep links above to manually force these preferred lock parameters.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Bands Selection grid/list
            val sampleBands = listOf(
                BandDetail("LTE B1", "2100 MHz", "Excellent Speed, Poor penetration", "T-Mobile, AT&T", true),
                BandDetail("LTE B3", "1800 MHz", "High Speed international Standard", "Global Operators", true),
                BandDetail("LTE B12", "700 MHz", "Max Range, Low throughput", "T-Mobile, Verizon", false),
                BandDetail("LTE B41", "2500 MHz", "TDD ultra high-capacity", "Sprint, T-Mobile", true),
                BandDetail("5G n78", "3500 MHz", "Sub-6 C-Band ultra speeds", "AT&T, Verizon, T-Mobile", false),
                BandDetail("5G n28", "700 MHz", "Low-band wide scale coverage", "Global Carriers", false)
            )

            Text("AVAILABLE BASEBAND BANDS PROFILER:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            sampleBands.forEach { band ->
                val isCurrent = cellularState.primaryBand.contains(band.name)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCurrent) TechBlue.copy(alpha = 0.1f) else cardSecondaryBgColor())
                        .clickable { onSelectBand(band) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(if (band.isTdd) TechOrange else TechBlue, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(band.name, fontWeight = FontWeight.Bold, color = cardTextWhite(), fontSize = 14.sp)
                            Text(band.frequency, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        }
                    }

                    if (isCurrent) {
                        Box(
                            modifier = Modifier
                                .background(TechGreen.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("ACTIVE CURRENT", fontSize = 9.sp, color = TechGreen, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        val labelText = if (band.isTdd) "TDD Spectrum" else "FDD Spectrum"
                        Text(labelText, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            selectedBand?.let { band ->
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = cardDividerColor())
                Spacer(modifier = Modifier.height(12.dp))
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cardSecondaryBgColor(), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "BAND DETAIL: ${band.name}", fontWeight = FontWeight.ExtraBold, color = TechBlue)
                        IconButton(modifier = Modifier.size(24.dp), onClick = { onSelectBand(null) }) {
                            Icon(Icons.Default.Clear, contentDescription = "Close", tint = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Characteristics: ${band.characteristics}", style = MaterialTheme.typography.bodySmall, color = cardTextWhite())
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Typical Carrier Allotments: ${band.carriers}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Button(
                        onClick = {
                            val intent = Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS)
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = TechBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Lock Prefer ${band.name} parameter", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // 5. APN Optimizations & Baseband Protocol Tuning
    ApnTunerCard(viewModel = viewModel)
}

// Helper methods & classes
data class BandDetail(
    val name: String,
    val frequency: String,
    val characteristics: String,
    val carriers: String,
    val isTdd: Boolean
)

@Composable
fun DetailItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = value,
            fontSize = 14.sp,
            color = cardTextWhite(),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            fontFamily = FontFamily.Monospace
        )
    }
}

// Inline Custom Tower Icon to assure compilation succeeds without importing external files
@Composable
fun CustomTowerIcon(
    imageName: String,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        // Let's draw a beautiful stylized signal tower
        // Left tower leg
        drawLine(color = tint, start = Offset(w * 0.35f, h * 0.9f), end = Offset(w * 0.5f, h * 0.2f), strokeWidth = 3f)
        // Right tower leg
        drawLine(color = tint, start = Offset(w * 0.65f, h * 0.9f), end = Offset(w * 0.5f, h * 0.2f), strokeWidth = 3f)
        // Center mast
        drawLine(color = tint, start = Offset(w * 0.5f, h * 0.9f), end = Offset(w * 0.5f, h * 0.1f), strokeWidth = 4f)
        // Radio Waves
        drawCircle(color = tint.copy(alpha = 0.2f), radius = w * 0.25f, center = Offset(w * 0.5f, h * 0.2f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
        drawCircle(color = tint.copy(alpha = 0.4f), radius = w * 0.15f, center = Offset(w * 0.5f, h * 0.2f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
        // Top emitting bulb
        drawCircle(color = TechOrange, radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.2f))
    }
}

fun launchHiddenSettings(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            setClassName("com.android.settings", "com.android.settings.RadioInfo")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                setClassName("com.android.settings", "com.android.settings.Settings\$RadioInfoActivity")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (ex: Exception) {
            try {
                // Fallback to launch system cellular mobile data settings
                val intent = Intent(Settings.ACTION_DATA_ROAMING_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
            } catch (exc: Exception) {
                // Safe dialpad load fallback
                try {
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:*#*#4636#*#*")
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(intent)
                } catch (e5: Exception) {}
            }
        }
    }
}

@Composable
fun ApnTunerCard(viewModel: SignalViewModel) {
    val activeApn by viewModel.activeApnConfig.collectAsStateWithLifecycle()
    
    val apnOptions = listOf(
        com.example.ui.ApnConfig("fast.t-mobile.com", 1420, "IPv4/IPv6", "DEFAULT,SUPL,DUN"),
        com.example.ui.ApnConfig("ims.t-mobile", 1440, "IPv6", "IMS"),
        com.example.ui.ApnConfig("VZWINTERNET", 1428, "IPv4/IPv6", "DEFAULT,IMS,SUPL"),
        com.example.ui.ApnConfig("jionet", 1500, "IPv6", "DEFAULT,SUPL"),
        com.example.ui.ApnConfig("orange", 1400, "IPv4/IPv6", "DEFAULT,SUPL")
    )

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, cardBorderColor(0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "APN CONFIGURATION & MTU TUNER",
                style = MaterialTheme.typography.titleSmall,
                color = TechBlue,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Baseband packet drops are frequently caused by MTU size mismatches. Tune APNs and select optimal parameters to maintain signaling connection for IMS services.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Presets row
            Text("Carrier Presets:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                apnOptions.forEach { config ->
                    val selected = activeApn.apnName == config.apnName
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) TechBlue.copy(alpha = 0.15f) else cardSecondaryBgColor())
                            .border(BorderStroke(1.dp, if (selected) TechBlue else cardDividerColor()), RoundedCornerShape(8.dp))
                            .clickable { viewModel.setApn(config) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(config.apnName, fontSize = 11.sp, color = if (selected) TechBlue else cardTextWhite(), fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Detailed parameters
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardSecondaryBgColor(), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("APN Gateway Address", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text(activeApn.apnName, fontSize = 12.sp, color = cardTextWhite(), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Optimal Packet MTU", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("${activeApn.mtu} bytes", fontSize = 12.sp, color = TechGreen, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("IP Stack Protocol", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text(activeApn.protocol, fontSize = 12.sp, color = cardTextWhite(), fontFamily = FontFamily.Monospace)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("APN Routing Types", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text(activeApn.types, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Informational tip based on MTU
            val recommendation = when {
                activeApn.mtu >= 1500 -> "Standard Ethernet MTU. Recommended for generic 5G Standalone networks on high-capacity carrier bands like Jio."
                activeApn.mtu >= 1420 -> "Optimized LTE MTU. Prevents baseband encapsulation fragmentation on Verizon & T-Mobile."
                else -> "Conservative Safe MTU. Restores voice registration on restricted regional MVNO profiles prone to Jitter."
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TechBlue.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                    .border(BorderStroke(1.dp, TechBlue.copy(alpha = 0.15f)), RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = "Tip", tint = TechBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    recommendation,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
fun LatencyPingCard(viewModel: SignalViewModel) {
    val pingLogs by viewModel.pingLogs.collectAsStateWithLifecycle()
    val isPingRunning by viewModel.isPingRunning.collectAsStateWithLifecycle()
    val pingStats by viewModel.pingStats.collectAsStateWithLifecycle()

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, cardBorderColor(0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "IMS CORE SERVER LATENCY PROBE",
                    style = MaterialTheme.typography.titleSmall,
                    color = TechGreen,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Box(
                    modifier = Modifier
                        .background(
                            if (isPingRunning) TechOrange.copy(alpha = 0.15f) else TechGreen.copy(alpha = 0.15f),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        if (isPingRunning) "PROBE IN PROGRESS" else "PROBE IDLE",
                        fontSize = 9.sp,
                        color = if (isPingRunning) TechOrange else TechGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Measure transmission delay (RTT) and jitter between the device baseband and IMS core server proxies to analyze if the link supports stable VoLTE/VoWiFi calling rates.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { if (isPingRunning) viewModel.stopPing() else viewModel.startDiagnosticPing() },
                    modifier = Modifier.fillMaxWidth().testTag("ping_test_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPingRunning) TechRed else TechGreen
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (isPingRunning) {
                        Text("ABORT PATH PROBE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    } else {
                        Text("START IMS SIGNALING PATH PROBE", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Diagnostic stats grid
            pingStats?.let { stats ->
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        Triple("Avg Latency", "${stats.avgMs}ms", if (stats.avgMs < 80) TechGreen else if (stats.avgMs < 140) TechOrange else TechRed),
                        Triple("Jitter", "${stats.jitterMs}ms", if (stats.jitterMs < 15) TechGreen else if (stats.jitterMs < 35) TechOrange else TechRed),
                        Triple("Loss Rate", "${stats.lossRate}%", if (stats.lossRate == 0) TechGreen else if (stats.lossRate < 25) TechOrange else TechRed)
                    ).forEach { (label, value, color) ->
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = cardSecondaryBgColor()),
                            border = BorderStroke(0.5.dp, cardBorderColor(0.05f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(value, fontSize = 15.sp, fontWeight = FontWeight.Black, color = color, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }

            // Logs outputs
            if (pingLogs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .border(BorderStroke(1.dp, cardDividerColor()), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    val scrollState = rememberScrollState()
                    // Auto-scroll logic inside LaunchedEffect
                    LaunchedEffect(pingLogs.size) {
                        scrollState.animateScrollTo(scrollState.maxValue)
                    }
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(scrollState)
                    ) {
                        pingLogs.forEach { log ->
                            val color = when {
                                log.contains("TIMEOUT") -> TechRed
                                log.contains("result:") || log.contains("Finished") || log.contains("Probe") -> TechGreen
                                log.contains("seq=") -> Color.LightGray
                                else -> TechBlue
                            }
                            Text(
                                log,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = color,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CellTowerRadarCard(state: CellularInfo) {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val radarSweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RadarSweepAngle"
    )

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, cardBorderColor(0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "CELL MAST RANGE & AZIMUTH RADAR",
                    style = MaterialTheme.typography.titleSmall,
                    color = TechBlue,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Icon(
                    Icons.Default.Place,
                    contentDescription = "Radar",
                    tint = TechBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Real-time timing advance (TA) mapping. Converted propagation delays define current serving distance. Rotate device to match compass azimuth bearing.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Radar sweep Canvas
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(Color.Black.copy(alpha = 0.3f), CircleShape)
                        .border(BorderStroke(1.5.dp, TechBlue.copy(alpha = 0.3f)), CircleShape)
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2, size.height / 2)
                        val radius = size.width / 2

                        // Draw concentric range rings
                        drawCircle(
                            color = TechBlue.copy(alpha = 0.08f),
                            radius = radius * 0.33f,
                            center = center,
                            style = Stroke(
                                width = 1f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                            )
                        )
                        drawCircle(
                            color = TechBlue.copy(alpha = 0.12f),
                            radius = radius * 0.66f,
                            center = center,
                            style = Stroke(
                                width = 1f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                            )
                        )
                        drawCircle(
                            color = TechBlue.copy(alpha = 0.18f),
                            radius = radius,
                            center = center,
                            style = Stroke(width = 1.5f)
                        )

                        // Draw crosshairs
                        drawLine(
                            color = TechBlue.copy(alpha = 0.15f),
                            start = Offset(0f, center.y),
                            end = Offset(size.width, center.y),
                            strokeWidth = 1f
                        )
                        drawLine(
                            color = TechBlue.copy(alpha = 0.15f),
                            start = Offset(center.x, 0f),
                            end = Offset(center.x, size.height),
                            strokeWidth = 1f
                        )

                        // Draw rotating radar sweep beam
                        drawArc(
                            color = TechBlue.copy(alpha = 0.12f),
                            startAngle = radarSweepAngle - 45f,
                            sweepAngle = 45f,
                            useCenter = true,
                            size = size,
                            topLeft = Offset(0f, 0f)
                        )

                        // Base serving tower position dot
                        val angleRad = Math.toRadians(state.directionAngle - 90.0)
                        // Place tower coordinate based on mapped distance scale (Max range mapped is ~2km)
                        val boundTa = state.timingAdvance.coerceIn(1, 25)
                        val distanceFraction = boundTa / 25.0
                        val targetDistanceRadius = radius * distanceFraction

                        val towerX = center.x + (targetDistanceRadius * Math.cos(angleRad)).toFloat()
                        val towerY = center.y + (targetDistanceRadius * Math.sin(angleRad)).toFloat()

                        // Beacon glow ring
                        drawCircle(
                            color = TechBlue.copy(alpha = 0.35f),
                            radius = 12f + (Math.sin(System.currentTimeMillis() / 150.0).toFloat() * 4f),
                            center = Offset(towerX, towerY)
                        )
                        drawCircle(
                            color = TechGreen,
                            radius = 4f,
                            center = Offset(towerX, towerY)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Diagnostic Stats Column
                Column(modifier = Modifier.weight(1f)) {
                    Text("TIMING METRICS", fontSize = 10.sp, color = TechBlue, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Timing Advance", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text("${state.timingAdvance} (TA)", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = cardTextWhite())
                    }
                    Divider(color = cardDividerColor(), modifier = Modifier.padding(vertical = 4.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Meters (Est)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text("${String.format(Locale.US, "%.1f", state.towerDistanceMeters)} m", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TechGreen)
                    }
                    Divider(color = cardDividerColor(), modifier = Modifier.padding(vertical = 4.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Radial Compass", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text("${String.format(Locale.US, "%.1f", state.directionAngle)}° Az", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = TechOrange, fontWeight = FontWeight.Bold)
                    }
                    Divider(color = cardDividerColor(), modifier = Modifier.padding(vertical = 4.dp))
                    
                    val ratingText = when {
                        state.timingAdvance == 0 -> "Local Cell Mast (Excellent propagation delay)"
                        state.timingAdvance < 5 -> "Near Range Tower (< 400m delay)"
                        state.timingAdvance < 12 -> "Medium Range Mast (Stable calling)"
                        else -> "Far Range Operator (Increased Jitter danger)"
                    }
                    Text(
                        ratingText,
                        fontSize = 10.sp,
                        color = if (state.timingAdvance < 5) TechGreen else if (state.timingAdvance < 12) TechOrange else TechRed,
                        lineHeight = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ModemThermalsCard(state: CellularInfo) {
    val temp = state.modemTemperature
    val isHot = state.thermalThrottlingActive

    val dialColor = when {
        temp <= 34.0 -> TechGreen
        temp <= 41.0 -> TechOrange
        else -> TechRed
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, dialColor.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "MODEM THERMAL & THROTTLING SPECTRUM",
                    style = MaterialTheme.typography.titleSmall,
                    color = dialColor,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Box(
                    modifier = Modifier
                        .background(
                            if (isHot) TechRed.copy(alpha = 0.2f) else TechGreen.copy(alpha = 0.2f),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        if (isHot) "MODEM OVERHEATING" else "MODEM COOL",
                        fontSize = 8.sp,
                        color = if (isHot) TechRed else TechGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Google Tensor modems throttle baseband signaling loops when thermal limits peak. This causes sudden IMS VoLTE carrier dropouts.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar thermal spectrum
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Tensor Modem CPU/RF Link Temperature:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        "${String.format(Locale.US, "%.1f", temp)}°C",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = dialColor,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                // Custom segmented progress bar visual
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(cardDividerColor())
                ) {
                    val progressFraction = (temp.coerceIn(15.0, 50.0) - 15.0) / (50.0 - 15.0)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction.toFloat())
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(TechGreen, TechOrange, TechRed)
                                )
                            )
                    )
                }
                
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("15°C Ambient", fontSize = 9.sp, color = Color.Gray)
                    Text("35°C (Optimum)", fontSize = 9.sp, color = Color.Gray)
                    Text("50°C (Limit)", fontSize = 9.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Thermal throttle state explanation
            val recommendations = when {
                temp < 36.0 -> "Thermal parameters excellent. Transmit amplification (TxPower) running at peak L1 efficiency."
                temp < 41.5 -> "Modem temperature elevated. Slight baseband throttling might occur during multi-band carrier aggregation."
                else -> "⚠️ POWER PROTECTION THROTTLING IN EFFECT. Transmit power dialed back. Band NR/LTE aggregation turned off to lower telemetry heat. Hand off VoLTE/5G NR calls instantly."
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(dialColor.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                    .border(BorderStroke(1.dp, dialColor.copy(alpha = 0.15f)), RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Build,
                    contentDescription = "Alert",
                    tint = dialColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    recommendations,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
fun ShizukuAdbSetupCard() {
    val clipboardManager = LocalClipboardManager.current
    var copiedStep by remember { mutableStateOf<Int?>(null) }

    val adbCommands = listOf(
        "adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/files/start.sh",
        "adb tcpip 5555",
        "adb shell pm grant com.example android.permission.WRITE_SECURE_SETTINGS"
    )

    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, cardBorderColor(0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "ROOTLESS SHIZUKU / ADB TELEMETRY TWEAKER ENGINE",
                style = MaterialTheme.typography.titleSmall,
                color = TechGreen,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Because cellular carrier switches are locked in secure system partitions, you must bind Pixel Carrier Services to our applet using Shizuku or ADB wireless debugging ports bypass. Standard non-root steps below:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Step 1
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardSecondaryBgColor(), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text("STEP 1: Download Shizuku Manager", fontSize = 11.sp, color = TechGreen, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Deploy Shizuku directly from the Google Play Store on your Pixel device. It operates as an internal wireless debugging bridge.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Step 2
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardSecondaryBgColor(), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text("STEP 2: Enable Developer Options & Wireless Debugging", fontSize = 11.sp, color = TechGreen, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Go to Pixels Settings -> About Phone -> tap 'Build Number' 7 times. Then navigate to System -> Developer Options -> Toggle on both Wireless Debugging and USB Debugging.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Step 3
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardSecondaryBgColor(), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text("STEP 3: Start Shizuku Service", fontSize = 11.sp, color = TechGreen, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("If using a computer, launch Shizuku by opening standard Terminal/CMD prompts on your PC and sending the adb commands below:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                
                Spacer(modifier = Modifier.height(10.dp))

                adbCommands.forEachIndexed { index, cmd ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(cardSecondaryBgColor(), RoundedCornerShape(4.dp))
                            .border(BorderStroke(0.5.dp, cardDividerColor()), RoundedCornerShape(4.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            cmd,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TechBlue,
                            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (copiedStep == index) Icons.Default.Check else Icons.Default.Share,
                            contentDescription = "Copy",
                            tint = if (copiedStep == index) TechGreen else Color.LightGray,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(cmd))
                                    copiedStep = index
                                }
                        )
                    }
                    if (index < adbCommands.size - 1) {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Step 4
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardSecondaryBgColor(), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text("STEP 4: Grant Permission within Carrier Probe", fontSize = 11.sp, color = TechGreen, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Finally, reopen Shizuku Manager -> select 'Authorized Applications' -> Grant Carrier Probe permission. Toggling FORCE IMS OVERRIDE will now inject actual Pixel configs in real-time bypass!", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
fun CellTowerMapCard(state: CellularInfo, viewModel: SignalViewModel) {
    val logs by viewModel.allLogs.collectAsStateWithLifecycle()
    val isDark by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    var isExpanded by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .testTag("cell_tower_map_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, cardBorderColor(0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Place,
                        contentDescription = "Map icon",
                        tint = TechBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "GEOGRAPHIC CELL SITE MAP",
                        style = MaterialTheme.typography.titleSmall,
                        color = TechBlue,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand/Collapse Map",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "High-precision RF triangulation mapping estimated tower location (via timing advance distance and azimuth) alongside signal history logs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            if (isExpanded) {
                Spacer(modifier = Modifier.height(16.dp))
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color.Black.copy(alpha = 0.4f) else Color(0xFFF1F5F8))
                        .border(BorderStroke(1.dp, if (isDark) TechBlue.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)), RoundedCornerShape(12.dp))
                ) {
                    InteractiveCellMap(state = state, logs = logs, isDark = isDark)
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Map coordinates info overlay row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("DEVICE GPS POSITION", fontSize = 10.sp, color = TechGreen, fontWeight = FontWeight.Bold)
                        Text(
                            String.format(Locale.US, "%.5f, %.5f", state.latitude, state.longitude),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = cardTextWhite()
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("ESTIMATED CELL SITE", fontSize = 10.sp, color = TechBlue, fontWeight = FontWeight.Bold)
                        Text(
                            String.format(Locale.US, "%.5f, %.5f", state.towerLatitude, state.towerLongitude),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = cardTextWhite()
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InteractiveCellMap(state: CellularInfo, logs: List<SignalLog>, isDark: Boolean) {
    val historicalMarkersHtml = remember(logs) {
        val sb = StringBuilder()
        logs.take(20).forEachIndexed { index, log ->
            if (log.latitude != 0.0 && log.longitude != 0.0) {
                val logColor = when (log.signalQuality) {
                    "Excellent" -> "#00ff66"
                    "Good" -> "#00f0ff"
                    "Fair" -> "#ff9900"
                    else -> "#ff3333"
                }
                val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                val formattedTime = formatter.format(Date(log.timestamp))
                sb.append("""
                    L.circle([${log.latitude}, ${log.longitude}], {
                        color: '$logColor',
                        fillColor: '$logColor',
                        fillOpacity: 0.6,
                        radius: 8
                    }).addTo(map).bindPopup("<b>Log Entry #${index + 1}</b><br>Strength: ${log.signalStrengthDbm} dBm<br>Accuracy: ${log.signalQuality}<br>Time: $formattedTime");
                """.trimIndent())
            }
        }
        sb.toString()
    }

    val userLat = state.latitude
    val userLng = state.longitude
    val towerLat = state.towerLatitude
    val towerLng = state.towerLongitude
    val cellId = state.cellId
    val lacTac = state.lacTac
    val networkType = state.networkType
    val dbm = state.dbmStrength
    val quality = state.qualityRating

    val html = remember(userLat, userLng, towerLat, towerLng, cellId, lacTac, networkType, dbm, quality, historicalMarkersHtml, isDark) {
        val bgColor = if (isDark) "#0d1216" else "#f1f5f8"
        val textColor = if (isDark) "#ffffff" else "#191c1d"
        val popupBg = if (isDark) "#12191f" else "#ffffff"
        val popupBorderColor = if (isDark) "#00f0ff" else "#006978"
        val mapTileUrl = if (isDark) "https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png" else "https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png"
        val polylineColor = if (isDark) "#00f0ff" else "#006978"

        """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <link rel="stylesheet" href="https://unpkg.com/leaflet@1.7.1/dist/leaflet.css" />
            <script src="https://unpkg.com/leaflet@1.7.1/dist/leaflet.js"></script>
            <style>
                body { padding: 0; margin: 0; background-color: $bgColor; color: $textColor; font-family: monospace; }
                html, body, #map { height: 100%; width: 100vw; }
                .leaflet-popup-content-wrapper, .leaflet-popup-tip {
                    background: $popupBg;
                    color: $textColor;
                    border: 1px solid $popupBorderColor;
                    box-shadow: 0 0 10px rgba(0,240,255,0.3);
                    border-radius: 8px;
                }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                var map = L.map('map', { attributionControl: false }).setView([$userLat, $userLng], 14);
                
                L.tileLayer('$mapTileUrl', {
                    maxZoom: 18
                }).addTo(map);

                var towerIcon = L.divIcon({
                    html: '<div style="font-size: 24px; position: absolute; transform: translate(-30%, -30%); text-shadow: 0 0 4px $popupBorderColor, 0 0 10px $popupBorderColor;">📡</div>',
                    className: 'custom-icon',
                    iconSize: [30, 30]
                });
                
                var userIcon = L.divIcon({
                    html: '<div style="width: 14px; height: 14px; border-radius: 50%; background-color: #00ff66; border: 3px solid #ffffff; box-shadow: 0 0 8px #00ff66, 0 0 20px #00ff66; position: absolute; transform: translate(-10%, -10%);"></div>',
                    className: 'custom-icon',
                    iconSize: [20, 20]
                });

                L.marker([$towerLat, $towerLng], {icon: towerIcon}).addTo(map)
                    .bindPopup("<b>Serving Cell Tower</b><br>ID: $cellId<br>LAC: $lacTac<br>Type: $networkType");
                    
                L.marker([$userLat, $userLng], {icon: userIcon}).addTo(map)
                    .bindPopup("<b>Signal Probe Device</b><br>Strength: $dbm dBm<br>Accuracy: $quality");

                L.circle([$userLat, $userLng], {
                    color: '#00ff66',
                    fillColor: '#00ff66',
                    fillOpacity: 0.1,
                    radius: 80
                }).addTo(map);

                L.polyline([[$userLat, $userLng], [$towerLat, $towerLng]], {
                    color: '$polylineColor',
                    weight: 3,
                    opacity: 0.7,
                    dashArray: '5, 8'
                }).addTo(map);

                $historicalMarkersHtml
            </script>
        </body>
        </html>
        """.trimIndent()
    }

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                loadDataWithBaseURL("https://appassets.androidplatform.net", html, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL("https://appassets.androidplatform.net", html, "text/html", "UTF-8", null)
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun Lte5gSpectrumDashboardCard(state: CellularInfo) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lte_5g_spectrum_dashboard_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackgroundColor()),
        border = BorderStroke(1.dp, cardBorderColor(0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Spectrum icon",
                    tint = techBlueColor(),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "LTE / 5G RF SPECTRUM TELEMETRY",
                    style = MaterialTheme.typography.titleSmall,
                    color = techBlueColor(),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            
            // Grid-like structure with Row and Columns
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left side: Primary Band and Frequency
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(cardSecondaryBgColor(), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "ACTIVE BAND",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.primaryBand,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = cardTextWhite(),
                        modifier = Modifier.testTag("spectrum_band_text")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.frequencyMhz,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Right side: EARFCN / ARFCN
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(cardSecondaryBgColor(), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "EARFCN / ARFCN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = state.earfcn,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = techBlueColor(),
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.testTag("earfcn_text")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (state.networkType.contains("5g", ignoreCase = true)) "NR-ARFCN Channel" else "Absolute Radio Frequency",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Carrier Aggregation full-width panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = if (state.isCarrierAggregationActive) {
                            techGreenColor().copy(alpha = 0.08f)
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f)
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = if (state.isCarrierAggregationActive) {
                            techGreenColor().copy(alpha = 0.25f)
                        } else {
                            Color.Transparent
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pulse representation
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = if (state.isCarrierAggregationActive) techGreenColor() else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CARRIER AGGREGATION STATUS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (state.isCarrierAggregationActive) "CONNECTED / CAPABLE (Active)" else "INACTIVE / SINGLE CARRIER",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.isCarrierAggregationActive) techGreenColor() else cardTextWhite(),
                        modifier = Modifier.testTag("carrier_aggregation_status_pill")
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.Share, 
                    contentDescription = "Aggregation connection indicator",
                    tint = if (state.isCarrierAggregationActive) techGreenColor() else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


