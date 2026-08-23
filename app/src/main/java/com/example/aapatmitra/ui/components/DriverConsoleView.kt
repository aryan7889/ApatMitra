package com.example.aapatmitra.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aapatmitra.model.*
import com.example.aapatmitra.ui.theme.*

/**
 * Modern, production-grade Paramedic & Ambulance Driver Console.
 * Supports Real-time SOS Dispatch, Scheduled Non-Emergency Transfers (Accept & Start Transit),
 * Working Online/Offline Duty Control, and Live Driver Earnings (₹300 per trip).
 */
@Composable
fun DriverConsoleView(
    activeDriver: DriverProfile,
    activeEmergencyRequest: EmergencyBroadcastRequest?,
    activeAmbulance: Ambulance?,
    dispatchStatus: DispatchStatus,
    routeProgressPercent: Int,
    remainingEtaMinutes: Int,
    remainingDistanceKm: Double,
    isPatientPickedUp: Boolean,
    nonEmergencyBookings: List<NonEmergencyBooking> = emptyList(),
    activeScheduledTrip: NonEmergencyBooking? = null,
    onToggleDutyStatus: () -> Unit,
    onAcceptEmergency: (DriverProfile) -> Unit,
    onDeclineEmergency: () -> Unit,
    onAdvanceDriverStage: () -> Unit,
    onFinishEmergencyHandover: () -> Unit,
    onOpenPatientCall: (patientName: String, phone: String) -> Unit,
    onOpenLiveChat: () -> Unit,
    onOpenMedicalTriage: () -> Unit,
    onCancelTrip: () -> Unit,
    onAcceptScheduledTrip: (NonEmergencyBooking) -> Unit,
    onStartScheduledTrip: (NonEmergencyBooking) -> Unit,
    onCompleteScheduledTrip: (NonEmergencyBooking) -> Unit,
    onCancelScheduledTrip: (NonEmergencyBooking) -> Unit
) {
    var selectedConsoleTab by remember { mutableStateOf(0) } // 0: SOS Dispatch, 1: Scheduled Rides, 2: Ambulance Health, 3: Earnings & Wallet

    // Pulsing animation for siren banner and GPS radar
    val infiniteTransition = rememberInfiniteTransition(label = "driver_console_anim")
    val sirenColorAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sirenAlpha"
    )
    val gpsPulseRadius by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gpsPulse"
    )

    val isOnline = activeDriver.dutyStatus == "ONLINE" || activeDriver.dutyStatus == "ON_TRIP"
    val isEmergencyActive = dispatchStatus != DispatchStatus.IDLE && dispatchStatus != DispatchStatus.SEARCHING && activeAmbulance != null
    val isScheduledTripActive = activeScheduledTrip != null

    // Auto-switch to SOS or Scheduled tab if an active mission is in progress
    LaunchedEffect(isEmergencyActive, isScheduledTripActive) {
        if (isEmergencyActive) {
            selectedConsoleTab = 0
        } else if (isScheduledTripActive) {
            selectedConsoleTab = 1
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. DRIVER PROFILE & DUTY STATUS HEADER CARD (NO WRONG SELECT DRIVER DROPDOWN)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("driver_status_card")
                    .shadow(2.dp, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Driver Avatar & Verified Profile
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(EmergencyRedPrimary, Color(0xFFEA580C))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsCar,
                                    contentDescription = "Driver Avatar",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = activeDriver.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF0F172A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified EMT Pilot",
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "${activeDriver.ambulance.vehicleNo} • ${activeDriver.ambulance.type}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFF64748B),
                                    maxLines = 1
                                )
                            }
                        }

                        // Real Working Online / Offline Duty Switch
                        Button(
                            onClick = onToggleDutyStatus,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOnline) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isOnline) Color(0xFF86EFAC) else Color(0xFFFCA5A5)
                            ),
                            modifier = Modifier.testTag("driver_duty_toggle")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnline) Color(0xFF16A34A) else Color(0xFFDC2626))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (activeDriver.dutyStatus == "ON_TRIP") "ON TRIP" else if (isOnline) "ONLINE" else "OFFLINE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = if (isOnline) Color(0xFF15803D) else Color(0xFFB91C1C),
                                fontSize = 11.sp
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color(0xFFEEF1F5)
                    )

                    // Duty Badges, Earnings Snapshot, Fleet Health & Hospital Base
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Base Hospital",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = activeDriver.ambulance.hospitalAffiliation ?: "Universal Fleet Hub",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF0F172A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Ambulance Health Pill (Company Analyzed)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF0F9FF),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBAE6FD)),
                                modifier = Modifier
                                    .clickable { selectedConsoleTab = 2 }
                                    .testTag("driver_health_quick_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.HealthAndSafety,
                                        contentDescription = "Fleet Health",
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Column {
                                        Text(
                                            text = "96% Health",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                            color = Color(0xFF0369A1)
                                        )
                                        Text(
                                            text = "Company AI",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = Color(0xFF0284C7),
                                            fontSize = 8.5.sp
                                        )
                                    }
                                }
                            }

                            // Earnings Pill (₹300 per trip)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF0FDF4),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0)),
                                modifier = Modifier.clickable { selectedConsoleTab = 3 }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = "Wallet",
                                        tint = Color(0xFF16A34A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Column {
                                        Text(
                                            text = "₹${activeDriver.totalTrips * 300}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                            color = Color(0xFF15803D)
                                        )
                                        Text(
                                            text = "${activeDriver.totalTrips} trips",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = Color(0xFF16A34A),
                                            fontSize = 8.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. CONSOLE TABS BAR: [🚨 Emergency SOS] | [📅 Scheduled Rides] | [🩺 Fleet Health] | [💰 Earnings & Wallet]
        item {
            val pendingScheduledCount = nonEmergencyBookings.count { it.status == "confirmed" || it.status == "accepted" }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFEEF1F5))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                // Tab 0: Emergency SOS
                Surface(
                    onClick = { selectedConsoleTab = 0 },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    color = if (selectedConsoleTab == 0) Color.White else Color.Transparent,
                    shadowElevation = if (selectedConsoleTab == 0) 2.dp else 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = if (selectedConsoleTab == 0) EmergencyRedPrimary else Color(0xFF64748B),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "SOS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selectedConsoleTab == 0) Color(0xFF0F172A) else Color(0xFF64748B),
                            fontSize = 11.sp
                        )
                    }
                }

                // Tab 1: Scheduled Rides
                Surface(
                    onClick = { selectedConsoleTab = 1 },
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(9.dp),
                    color = if (selectedConsoleTab == 1) Color.White else Color.Transparent,
                    shadowElevation = if (selectedConsoleTab == 1) 2.dp else 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = null,
                            tint = if (selectedConsoleTab == 1) Color(0xFF0284C7) else Color(0xFF64748B),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Rides ($pendingScheduledCount)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selectedConsoleTab == 1) Color(0xFF0F172A) else Color(0xFF64748B),
                            fontSize = 11.sp
                        )
                    }
                }

                // Tab 2: Ambulance Health (Company Analyzed)
                Surface(
                    onClick = { selectedConsoleTab = 2 },
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(9.dp),
                    color = if (selectedConsoleTab == 2) Color.White else Color.Transparent,
                    shadowElevation = if (selectedConsoleTab == 2) 2.dp else 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = null,
                            tint = if (selectedConsoleTab == 2) Color(0xFF0284C7) else Color(0xFF64748B),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Health",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selectedConsoleTab == 2) Color(0xFF0F172A) else Color(0xFF64748B),
                            fontSize = 11.sp
                        )
                    }
                }

                // Tab 3: Earnings
                Surface(
                    onClick = { selectedConsoleTab = 3 },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    color = if (selectedConsoleTab == 3) Color.White else Color.Transparent,
                    shadowElevation = if (selectedConsoleTab == 3) 2.dp else 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CurrencyRupee,
                            contentDescription = null,
                            tint = if (selectedConsoleTab == 3) Color(0xFF16A34A) else Color(0xFF64748B),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "Wallet",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selectedConsoleTab == 3) Color(0xFF0F172A) else Color(0xFF64748B),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // =========================================================================
        // TAB 0: EMERGENCY SOS DISPATCH & NAVIGATION
        // =========================================================================
        if (selectedConsoleTab == 0) {
            // Check if Offline
            if (!isOnline && !isEmergencyActive) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECDD3))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFEE2E2)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PowerSettingsNew,
                                    contentDescription = "Offline Mode",
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "You are Currently OFFLINE",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF991B1B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Turn Online to receive real-time SOS alerts and dispatch assignments from citizens nearby.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB91C1C),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onToggleDutyStatus,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("driver_go_online_btn")
                            ) {
                                Icon(Icons.Default.PowerSettingsNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("GO ONLINE NOW", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // INCOMING SOS BROADCAST ALERT CARD (When online & broadcasting)
            val isIncomingEmergency = isOnline && activeEmergencyRequest != null &&
                    (activeEmergencyRequest.status == "BROADCASTING" || activeEmergencyRequest.assignedDriverId == null) &&
                    (dispatchStatus == DispatchStatus.IDLE || dispatchStatus == DispatchStatus.SEARCHING)

            if (isIncomingEmergency && activeEmergencyRequest != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("incoming_emergency_alert_card")
                            .shadow(14.dp, RoundedCornerShape(20.dp), spotColor = EmergencyRedPrimary.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(2.dp, EmergencyRedPrimary.copy(alpha = sirenColorAlpha))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // Siren Banner
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(EmergencyRedPrimary, Color(0xFFB91C1C))
                                        )
                                    )
                                    .padding(vertical = 10.dp, horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.NotificationsActive,
                                            contentDescription = "Emergency Siren",
                                            tint = Color.White,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "LIVE SOS DISPATCH",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                            color = Color.White,
                                            letterSpacing = 0.5.sp,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "High Priority Tier-1 Alert • Earn ₹300",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.Black.copy(alpha = 0.3f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Timer,
                                            contentDescription = null,
                                            tint = Color(0xFFFBBF24),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "ALERT ACTIVE",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White,
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Patient details
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = activeEmergencyRequest.patientName,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color(0xFF0F172A),
                                            fontSize = 18.sp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(5.dp),
                                            color = Color(0xFFFEE2E2),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
                                        ) {
                                            Text(
                                                text = "BLOOD: ${activeEmergencyRequest.bloodGroup}",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = EmergencyRedPrimary,
                                                fontSize = 9.5.sp
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${activeEmergencyRequest.patientAge} Yrs • ${activeEmergencyRequest.patientGender} • ${activeEmergencyRequest.patientPhone}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(0xFF475569),
                                        fontSize = 12.sp
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmergencyRedPrimary
                                ) {
                                    Text(
                                        text = "CRITICAL (ALS)",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Pickup & Drop
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text("PICKUP ADDRESS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0284C7), fontSize = 10.sp)
                                            Text(activeEmergencyRequest.pickupAddress, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF0F172A))
                                        }
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFEEF1F5))
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text("DESTINATION HOSPITAL", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF15803D), fontSize = 10.sp)
                                            Text(activeEmergencyRequest.destinationHospital.name, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Action buttons: Pass & Accept (₹300)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onDeclineEmergency,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("driver_decline_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFF1F5F9)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                                ) {
                                    Text("Pass", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF475569))
                                }

                                Button(
                                    onClick = { onAcceptEmergency(activeDriver) },
                                    modifier = Modifier
                                        .weight(2.2f)
                                        .height(50.dp)
                                        .testTag("driver_accept_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("ACCEPT SOS (+ ₹300)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // ACTIVE RUNNING EMERGENCY JOB CONSOLE (When driver has accepted an emergency)
            if (isEmergencyActive) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("driver_navigation_card")
                            .shadow(3.dp, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (isPatientPickedUp) Color(0xFFD97706) else Color(0xFF16A34A))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (!isPatientPickedUp) "EN ROUTE TO PICKUP" else if (dispatchStatus == DispatchStatus.ARRIVED_HOSPITAL) "ARRIVED AT HOSPITAL" else "EN ROUTE TO HOSPITAL",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (isPatientPickedUp) Color(0xFFB45309) else Color(0xFF15803D)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFE0F2FE),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBAE6FD))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Speed, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${activeDriver.speedKmH} km/h (GPS Live)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF0369A1)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Uber-Style Map Canvas
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF0F172A))
                                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(14.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height

                                    val gridPaint = Color(0xFF1E293B)
                                    drawLine(gridPaint, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), strokeWidth = 14f)
                                    drawLine(gridPaint, Offset(0f, h * 0.7f), Offset(w, h * 0.7f), strokeWidth = 14f)
                                    drawLine(gridPaint, Offset(w * 0.3f, 0f), Offset(w * 0.3f, h), strokeWidth = 14f)
                                    drawLine(gridPaint, Offset(w * 0.75f, 0f), Offset(w * 0.75f, h), strokeWidth = 14f)

                                    val startX = w * 0.15f
                                    val startY = h * 0.7f
                                    val midX = w * 0.5f
                                    val midY = h * 0.35f
                                    val endX = w * 0.85f
                                    val endY = h * 0.35f

                                    drawLine(Color(0xFF334155), Offset(startX, startY), Offset(midX, startY), strokeWidth = 8f)
                                    drawLine(Color(0xFF334155), Offset(midX, startY), Offset(midX, midY), strokeWidth = 8f)
                                    drawLine(Color(0xFF334155), Offset(midX, midY), Offset(endX, endY), strokeWidth = 8f)

                                    val driverProgress = (routeProgressPercent / 100f).coerceIn(0f, 1f)
                                    val currentCarX: Float
                                    val currentCarY: Float

                                    if (driverProgress <= 0.5f) {
                                        val localP = driverProgress / 0.5f
                                        currentCarX = startX + (midX - startX) * localP
                                        currentCarY = startY + (midY - startY) * (localP * 0.5f)
                                    } else {
                                        val localP = (driverProgress - 0.5f) / 0.5f
                                        currentCarX = midX + (endX - midX) * localP
                                        currentCarY = midY
                                    }

                                    drawLine(
                                        color = if (isPatientPickedUp) EmergencyAmber else EmergencyGreen,
                                        start = Offset(startX, startY),
                                        end = Offset(currentCarX, currentCarY),
                                        strokeWidth = 6f
                                    )

                                    drawCircle(
                                        color = EmergencyCyan.copy(alpha = 0.35f),
                                        radius = gpsPulseRadius,
                                        center = Offset(currentCarX, currentCarY)
                                    )

                                    drawCircle(color = EmergencyRedPrimary, radius = 9f, center = Offset(midX, midY))
                                    drawCircle(color = EmergencyGreen, radius = 11f, center = Offset(endX, endY))
                                    drawCircle(color = Color.White, radius = 6f, center = Offset(currentCarX, currentCarY))
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(6.dp)
                                        .align(Alignment.BottomCenter),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(shape = RoundedCornerShape(5.dp), color = Color(0xCC000000)) {
                                        Text("📍 Fleet Hub", modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = Color(0xFFCBD5E1), fontSize = 9.sp)
                                    }
                                    Surface(shape = RoundedCornerShape(5.dp), color = Color(0xCC000000)) {
                                        Text("🏠 Patient Pickup", modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = Color(0xFFF87171), fontSize = 9.sp)
                                    }
                                    Surface(shape = RoundedCornerShape(5.dp), color = Color(0xCC000000)) {
                                        Text("🏥 Emergency Trauma", modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = Color(0xFF4ADE80), fontSize = 9.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Dynamic Metrics
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Card(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F9FF)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBAE6FD))
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("ETA", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0369A1))
                                        Text("$remainingEtaMinutes min", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0284C7))
                                    }
                                }
                                Card(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Distance", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B))
                                        Text(String.format("%.1f km", remainingDistanceKm), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                                    }
                                }
                                Card(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = if (isPatientPickedUp) Color(0xFFFFFBEB) else Color(0xFFF0FDF4)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isPatientPickedUp) Color(0xFFFDE68A) else Color(0xFFBBF7D0))
                                ) {
                                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Progress", style = MaterialTheme.typography.labelSmall, color = if (isPatientPickedUp) Color(0xFFB45309) else Color(0xFF15803D))
                                        Text("$routeProgressPercent%", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = if (isPatientPickedUp) Color(0xFFD97706) else Color(0xFF16A34A))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Stage Advancement Button
                            if (!isPatientPickedUp) {
                                Button(
                                    onClick = onAdvanceDriverStage,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("driver_advance_stage_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                ) {
                                    Icon(Icons.Default.PersonPinCircle, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("CONFIRM PATIENT PICKUP", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                }
                            } else if (dispatchStatus != DispatchStatus.ARRIVED_HOSPITAL) {
                                Button(
                                    onClick = onAdvanceDriverStage,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("driver_advance_stage_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                                ) {
                                    Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("ARRIVED AT HOSPITAL TRAUMA BAY", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                }
                            } else {
                                Button(
                                    onClick = onFinishEmergencyHandover,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                                ) {
                                    Icon(Icons.Default.DoneAll, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("COMPLETE HANDOVER (+ ₹300)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Quick Communication Actions
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val name = activeEmergencyRequest?.patientName ?: "Patient"
                                    val phone = activeEmergencyRequest?.patientPhone ?: "+91 98111 22334"
                                    onOpenPatientCall(name, phone)
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Call, contentDescription = "Call Patient", tint = Color(0xFF16A34A), modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Call Patient", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            }
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenLiveChat() },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = "Live Chat", tint = Color(0xFF0284C7), modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Live Chat", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            }
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenMedicalTriage() },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.MedicalServices, contentDescription = "Triage Vault", tint = Color(0xFFD97706), modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Patient Vault", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            }
                        }
                    }
                }
            }

            // STANDBY / IDLE RADAR
            if (!isEmergencyActive && !isIncomingEmergency && isOnline) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(2.dp, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDCFCE7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Sensors,
                                    contentDescription = "Radar Standby",
                                    tint = Color(0xFF16A34A),
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Standing By for Live SOS Dispatch",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF0F172A),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "GPS positioning is actively broadcasting. When any citizen activates Emergency SOS, your alert siren and dispatch overlay will trigger instantly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // =========================================================================
        // TAB 1: SCHEDULED MEDICAL TRIPS (ACCEPT & START TRANSIT)
        // =========================================================================
        if (selectedConsoleTab == 1) {
            // ACTIVE SCHEDULED TRIP IN TRANSIT
            if (activeScheduledTrip != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(18.dp)),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF0284C7))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFE0F2FE),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBAE6FD))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF0284C7)))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("SCHEDULED TRIP IN TRANSIT", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = Color(0xFF0369A1))
                                    }
                                }
                                Text("EARNING: + ₹300", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = Color(0xFF16A34A))
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = activeScheduledTrip.patientName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "${activeScheduledTrip.serviceType} • Contact: ${activeScheduledTrip.phone}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = Color(0xFF64748B)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text("PICKUP", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0284C7), fontSize = 9.5.sp)
                                            Text(activeScheduledTrip.pickupAddress, style = MaterialTheme.typography.bodySmall, color = Color(0xFF0F172A))
                                        }
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = Color(0xFFEEF1F5))
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text("DROP DESTINATION", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF15803D), fontSize = 9.5.sp)
                                            Text(activeScheduledTrip.dropAddress, style = MaterialTheme.typography.bodySmall, color = Color(0xFF0F172A))
                                        }
                                    }
                                }
                            }

                            if (activeScheduledTrip.specialAssistance.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    activeScheduledTrip.specialAssistance.forEach { tag ->
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFFFEF3C7)
                                        ) {
                                            Text(
                                                text = tag,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color(0xFF92400E),
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Contact Patient & Finish Trip Action
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenPatientCall(activeScheduledTrip.patientName, activeScheduledTrip.phone) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFF1F5F9))
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Call", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                }

                                Button(
                                    onClick = { onCompleteScheduledTrip(activeScheduledTrip) },
                                    modifier = Modifier.weight(2f).height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("COMPLETE TRIP (+ ₹300)", fontWeight = FontWeight.Black, color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // SCHEDULED BOOKINGS LIST
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Scheduled Medical Bookings",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "₹300 per trip",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF16A34A)
                    )
                }
            }

            if (nonEmergencyBookings.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.EventAvailable, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No Scheduled Bookings", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            Text("When patients schedule dialysis or clinic transports, they will appear here for you to accept.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B), textAlign = TextAlign.Center)
                        }
                    }
                }
            } else {
                items(nonEmergencyBookings) { booking ->
                    val isCurrentActive = activeScheduledTrip?.id == booking.id
                    val isAccepted = booking.status == "accepted"
                    val isCompleted = booking.status == "completed"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isCurrentActive) Color(0xFF0284C7) else if (isCompleted) Color(0xFFEEF1F5) else Color(0xFFCBD5E1)
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isCompleted) Color(0xFFF1F5F9) else if (isAccepted) Color(0xFFDCFCE7) else Color(0xFFE0F2FE)
                                    ) {
                                        Text(
                                            text = booking.serviceType,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isCompleted) Color(0xFF64748B) else if (isAccepted) Color(0xFF15803D) else Color(0xFF0369A1),
                                            fontSize = 10.5.sp
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isCompleted) Color(0xFFF1F5F9) else Color(0xFFF0FDF4)
                                ) {
                                    Text(
                                        text = if (isCompleted) "Earned: ₹300" else "+ ₹300 Payout",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        color = if (isCompleted) Color(0xFF64748B) else Color(0xFF16A34A),
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = booking.patientName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = "Phone: ${booking.phone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF64748B)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${booking.scheduledDate} • ${booking.scheduledTime}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = "Status: ${booking.status.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (isCompleted) Color(0xFF16A34A) else Color(0xFF0284C7)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Route
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TripOrigin, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(booking.pickupAddress, style = MaterialTheme.typography.bodySmall, color = Color(0xFF334155), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(booking.dropAddress, style = MaterialTheme.typography.bodySmall, color = Color(0xFF334155), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            if (!isCompleted && !isCurrentActive) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (!isAccepted) {
                                        Button(
                                            onClick = { onAcceptScheduledTrip(booking) },
                                            modifier = Modifier.weight(1f).height(42.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("ACCEPT RIDE (₹300)", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                        }
                                    } else {
                                        Button(
                                            onClick = { onStartScheduledTrip(booking) },
                                            modifier = Modifier.weight(1f).height(42.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                        ) {
                                            Icon(Icons.Default.Navigation, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("START TRANSIT", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // TAB 2: AMBULANCE FLEET HEALTH & AI DIAGNOSTICS (COMPANY MONITORED)
        // =========================================================================
        if (selectedConsoleTab == 2) {
            item {
                AmbulanceHealthView(
                    driverProfile = activeDriver
                )
            }
        }

        // =========================================================================
        // TAB 3: DRIVER EARNINGS & WALLET (₹300 PER TRIP)
        // =========================================================================
        if (selectedConsoleTab == 3) {
            item {
                // Large Earnings Overview Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TOTAL FLEET EARNINGS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF94A3B8), letterSpacing = 1.sp)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF16A34A).copy(alpha = 0.2f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF16A34A))
                            ) {
                                Text("₹300 / TRIP RATE", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = Color(0xFF4ADE80), fontSize = 9.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Big Total Rupee display
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "₹${activeDriver.totalTrips * 300}",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                                color = Color.White,
                                fontSize = 34.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "(${activeDriver.totalTrips} Total Trips)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        HorizontalDivider(color = Color(0xFF334155))

                        Spacer(modifier = Modifier.height(14.dp))

                        // Stats: Today's Runs & Settlement
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("TODAY'S MISSIONS", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), fontSize = 10.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("₹${minOf(activeDriver.totalTrips, 4) * 300}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF4ADE80))
                            }

                            Column {
                                Text("DAILY SETTLEMENT", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), fontSize = 10.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Direct Bank Transfer", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text("PAYOUT STATUS", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8), fontSize = 10.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Auto 11:59 PM", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF38BDF8))
                            }
                        }
                    }
                }
            }

            // Payout Guarantee & Banking Verification
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFDCFCE7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Paramedic Partner Direct Deposit", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                                Text("Guaranteed ₹300 credit for every Emergency SOS & Scheduled Patient trip accepted and completed.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B), fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }

            // Recent Completed Trip Receipts
            item {
                Text(
                    text = "Recent Trip Earnings Log",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF0F172A)
                )
            }

            val recentTrips = listOf(
                Triple("Emergency SOS ALS Dispatch", "Fortis Trauma Center", "Just now"),
                Triple("Scheduled Dialysis Transfer", "Max Super Speciality", "Today, 09:30 AM"),
                Triple("Routine Clinic Wheelchair Shift", "Apollo Multi-Speciality", "Yesterday"),
                Triple("Emergency Cardiac Critical Unit", "Medanta The Medicity", "2 days ago")
            )

            items(recentTrips) { (tripTitle, hospital, time) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF0FDF4)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(tripTitle, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                                Text("$hospital • $time", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B), fontSize = 11.sp)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFDCFCE7)
                        ) {
                            Text(
                                text = "+ ₹300",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = Color(0xFF15803D),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
