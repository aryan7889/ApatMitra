package com.example.aapatmitra.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aapatmitra.MainActivity
import com.example.aapatmitra.data.cloud.CloudDispatcherService
import com.example.aapatmitra.model.*
import com.example.aapatmitra.ui.components.*
import com.example.aapatmitra.ui.theme.*
import com.example.aapatmitra.viewmodel.AapatMitraViewModel

/**
 * Dedicated standalone main screen for AapatMitra Driver / Paramedic Partner App.
 * Clean, modern light theme interface for paramedics.
 */
@Composable
fun DriverMainScreen(
    viewModel: AapatMitraViewModel
) {
    val context = LocalContext.current
    val isDriverLoggedIn by viewModel.isDriverLoggedIn.collectAsStateWithLifecycle()

    if (!isDriverLoggedIn) {
        DriverAuthScreen(
            onLoginWithCredentials = { phone, pin, callback ->
                viewModel.loginDriverWithCredentials(phone, pin, callback)
            },
            onRegisterDriver = { name, phone, pin, email, vehicleNo, vehicleType, hospital, equipment, callback ->
                viewModel.registerDriverAccount(
                    name = name,
                    phone = phone,
                    pin = pin,
                    email = email,
                    vehicleNo = vehicleNo,
                    vehicleType = vehicleType,
                    hospital = hospital,
                    equipment = equipment,
                    onResult = callback
                )
            }
        )
        return
    }

    val activeDriver by viewModel.activeDriver.collectAsStateWithLifecycle()
    val activeEmergencyBroadcast by viewModel.activeEmergencyBroadcast.collectAsStateWithLifecycle()
    val activeAmbulance by viewModel.activeAmbulance.collectAsStateWithLifecycle()
    val activePatient by viewModel.activePatient.collectAsStateWithLifecycle()
    val dispatchStatus by viewModel.dispatchStatus.collectAsStateWithLifecycle()
    val routeProgressPercent by viewModel.routeProgressPercent.collectAsStateWithLifecycle()
    val remainingEtaMinutes by viewModel.remainingEtaMinutes.collectAsStateWithLifecycle()
    val remainingDistanceKm by viewModel.remainingDistanceKm.collectAsStateWithLifecycle()
    val isPatientPickedUp by viewModel.isPatientPickedUp.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val hospitalFormData by viewModel.hospitalFormData.collectAsStateWithLifecycle()
    val nonEmergencyBookings by viewModel.nonEmergencyBookings.collectAsStateWithLifecycle()
    val activeScheduledTrip by viewModel.activeScheduledTrip.collectAsStateWithLifecycle()

    val isDriverCallModalOpen by viewModel.isDriverCallModalOpen.collectAsStateWithLifecycle()
    val isLiveChatOpen by viewModel.isLiveChatOpen.collectAsStateWithLifecycle()
    val isDriverPatientTriageOpen by viewModel.isDriverPatientTriageOpen.collectAsStateWithLifecycle()
    val isCloudConnected by CloudDispatcherService.isConnected.collectAsStateWithLifecycle()

    var callModalPatientName by remember { mutableStateOf("Citizen / Patient") }
    var callModalPatientPhone by remember { mutableStateOf("+91 98111 22334") }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            Surface(
                color = Color.White,
                shadowElevation = 1.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Pilot Logo & Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmergencyRedPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = "Driver App Logo",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(verticalArrangement = Arrangement.Center) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "AapatMitra Pilot",
                                    color = Color(0xFF0F172A),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(EmergencyRedPrimary.copy(alpha = 0.12f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "PILOT",
                                        color = EmergencyRedPrimary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isCloudConnected) Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                                    .padding(horizontal = 5.dp, vertical = 1.5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isCloudConnected) Color(0xFF16A34A) else Color(0xFFDC2626))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isCloudConnected) "Live Dispatch Relay" else "Offline",
                                    color = if (isCloudConnected) Color(0xFF15803D) else Color(0xFFB91C1C),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Online Duty Status Pill + Switch to Citizen + Logout Icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Online Duty Status Pill
                        Surface(
                            onClick = { viewModel.toggleDriverDutyStatus() },
                            shape = RoundedCornerShape(8.dp),
                            color = if (activeDriver.dutyStatus == "ONLINE") Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (activeDriver.dutyStatus == "ONLINE") Color(0xFF86EFAC) else Color(0xFFFCA5A5)
                            ),
                            modifier = Modifier.testTag("driver_duty_toggle_topbar")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.5.dp)
                                        .clip(CircleShape)
                                        .background(if (activeDriver.dutyStatus == "ONLINE") Color(0xFF16A34A) else Color(0xFFDC2626))
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = activeDriver.dutyStatus,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (activeDriver.dutyStatus == "ONLINE") Color(0xFF15803D) else Color(0xFFB91C1C),
                                    fontSize = 10.5.sp
                                )
                            }
                        }

                        // Switch to Citizen App button
                        IconButton(
                            onClick = {
                                context.startActivity(Intent(context, MainActivity::class.java))
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9))
                                .testTag("driver_switch_citizen_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Switch to Citizen App",
                                tint = Color(0xFF0284C7),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Logout button
                        IconButton(
                            onClick = { viewModel.logoutDriver() },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9))
                                .testTag("driver_logout_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Logout,
                                contentDescription = "Log out driver",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFFF8FAFC)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC)),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
            ) {
                DriverConsoleView(
                    activeDriver = activeDriver,
                    activeEmergencyRequest = activeEmergencyBroadcast,
                    activeAmbulance = activeAmbulance,
                    dispatchStatus = dispatchStatus,
                    routeProgressPercent = routeProgressPercent,
                    remainingEtaMinutes = remainingEtaMinutes,
                    remainingDistanceKm = remainingDistanceKm,
                    isPatientPickedUp = isPatientPickedUp,
                    nonEmergencyBookings = nonEmergencyBookings,
                    activeScheduledTrip = activeScheduledTrip,
                    onToggleDutyStatus = { viewModel.toggleDriverDutyStatus() },
                    onAcceptEmergency = { driver -> viewModel.acceptEmergencyFromDriver(driver) },
                    onDeclineEmergency = { viewModel.declineEmergencyFromDriver() },
                    onAdvanceDriverStage = { viewModel.advanceDriverStage() },
                    onFinishEmergencyHandover = { viewModel.finishEmergencyTripFromDriver() },
                    onOpenPatientCall = { name, phone ->
                        callModalPatientName = name
                        callModalPatientPhone = phone
                        viewModel.isDriverCallModalOpen.value = true
                    },
                    onOpenLiveChat = { viewModel.isLiveChatOpen.value = true },
                    onOpenMedicalTriage = { viewModel.isDriverPatientTriageOpen.value = true },
                    onCancelTrip = { viewModel.cancelEmergency() },
                    onAcceptScheduledTrip = { booking -> viewModel.acceptScheduledBookingFromDriver(booking) },
                    onStartScheduledTrip = { booking -> viewModel.startScheduledTrip(booking) },
                    onCompleteScheduledTrip = { booking -> viewModel.completeScheduledTrip(booking) },
                    onCancelScheduledTrip = { booking -> viewModel.cancelScheduledTripFromDriver(booking) }
                )
            }
        }
    }

    // Encrypted Real-time Responder Live Chat
    if (isLiveChatOpen) {
        LiveEmergencyChatDialog(
            messages = chatMessages,
            currentSenderRole = "driver",
            recipientName = activePatient?.name ?: (activeEmergencyBroadcast?.patientName ?: "Patient"),
            onSendMessage = { viewModel.sendChatMessage(it) },
            onDismiss = { viewModel.isLiveChatOpen.value = false }
        )
    }

    // Patient Call Modal
    if (isDriverCallModalOpen) {
        DriverCallSimulationDialog(
            patientName = callModalPatientName,
            patientPhone = callModalPatientPhone,
            onDismiss = { viewModel.isDriverCallModalOpen.value = false }
        )
    }

    // Patient Medical Triage Sheet
    if (isDriverPatientTriageOpen && activeEmergencyBroadcast != null) {
        PatientTriageBottomSheet(
            request = activeEmergencyBroadcast!!,
            hospitalFormData = hospitalFormData,
            onDismiss = { viewModel.isDriverPatientTriageOpen.value = false }
        )
    }
}
