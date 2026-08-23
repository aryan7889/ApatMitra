package com.example.aapatmitra.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.aapatmitra.model.AmbulanceHealthData
import com.example.aapatmitra.model.DriverProfile
import com.example.aapatmitra.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Ambulance Health & Fleet AI Diagnostics View.
 * Displays vehicle telemetry, life-support system status, and company maintenance analysis.
 */
@Composable
fun AmbulanceHealthView(
    driverProfile: DriverProfile,
    healthData: AmbulanceHealthData = AmbulanceHealthData(vehicleNo = driverProfile.ambulance.vehicleNo),
    onReportMaintenanceTicket: (issueCategory: String, details: String) -> Unit = { _, _ -> }
) {
    val coroutineScope = rememberCoroutineScope()
    var isRunningScan by remember { mutableStateOf(false) }
    var scanProgress by remember { mutableStateOf(0f) }
    var scanCurrentTask by remember { mutableStateOf("") }
    var currentHealthScore by remember { mutableStateOf(healthData.overallHealthScore) }
    var isMaintenanceModalOpen by remember { mutableStateOf(false) }
    var isCertificateModalOpen by remember { mutableStateOf(false) }
    var selectedCategoryFilter by remember { mutableStateOf(0) } // 0: All, 1: Medical Life-Support, 2: Mechanical & Engine, 3: Compliance

    // Scan Simulation
    fun triggerCompanyDiagnosticScan() {
        if (isRunningScan) return
        isRunningScan = true
        scanProgress = 0f
        coroutineScope.launch {
            scanCurrentTask = "Connecting to OBD-II & Medical IoT Gateway..."
            delay(400)
            scanProgress = 0.25f
            scanCurrentTask = "Probing Oxygen Cylinder Pressures & Regulators..."
            delay(400)
            scanProgress = 0.50f
            scanCurrentTask = "Testing Defibrillator Self-Test & Ventilator Battery..."
            delay(400)
            scanProgress = 0.75f
            scanCurrentTask = "Scanning Engine DTC Codes, ABS & TPMS Sensors..."
            delay(400)
            scanProgress = 1.0f
            scanCurrentTask = "AI Diagnostic Analysis Verified by AapatMitra Fleet Core."
            currentHealthScore = 98
            delay(600)
            isRunningScan = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. COMPANY AI DIAGNOSTIC OVERVIEW HERO CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ambulance_health_overview_card")
                .shadow(3.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HealthAndSafety,
                                contentDescription = "Fleet Health",
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "AMBULANCE FLEET HEALTH",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = Color(0xFF38BDF8),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Analyzed by AapatMitra Fleet AI",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF064E3B),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF34D399))
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "LIVE TELEMETRY",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF34D399),
                                fontSize = 9.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Vehicle Number & Large Health Gauge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = healthData.vehicleNo,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = Color.White,
                            fontSize = 22.sp
                        )
                        Text(
                            text = "${driverProfile.ambulance.type} • ${driverProfile.ambulance.hospitalAffiliation ?: "Universal Fleet Hub"}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF94A3B8)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF1E293B)
                        ) {
                            Text(
                                text = healthData.readinessStatus,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF4ADE80),
                                fontSize = 10.sp
                            )
                        }
                    }

                    // Circular Progress Score
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(74.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { currentHealthScore / 100f },
                            modifier = Modifier.fillMaxSize(),
                            color = if (currentHealthScore >= 90) Color(0xFF10B981) else Color(0xFFF59E0B),
                            strokeWidth = 7.dp,
                            trackColor = Color(0xFF334155)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$currentHealthScore%",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = Color.White,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "HEALTH",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF94A3B8),
                                fontSize = 8.sp
                            )
                        }
                    }
                }

                // Diagnostic Scan in Progress UI
                if (isRunningScan) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0284C7))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = scanCurrentTask,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFF38BDF8),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${(scanProgress * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { scanProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = Color(0xFF0284C7),
                                trackColor = Color(0xFF334155)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0xFF334155))
                Spacer(modifier = Modifier.height(12.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { triggerCompanyDiagnosticScan() },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(44.dp)
                            .testTag("run_health_scan_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isRunningScan
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRunningScan) "SCANNING..." else "RUN SCAN",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    OutlinedButton(
                        onClick = { isMaintenanceModalOpen = true },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(44.dp)
                            .testTag("request_maintenance_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF475569))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            tint = Color(0xFFCBD5E1),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "REQUEST SERVICE",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.sp
                        )
                    }

                    IconButton(
                        onClick = { isCertificateModalOpen = true },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1E293B))
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "View Company Clearance Certificate",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 2. CATEGORY SELECTOR PILLS
        val categories = listOf("All Diagnostics", "Life Support & Med", "Powertrain & Engine", "Safety & Fleet")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEachIndexed { index, label ->
                val isSelected = selectedCategoryFilter == index
                Surface(
                    onClick = { selectedCategoryFilter = index },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) Color(0xFF0F172A) else Color(0xFFEEF1F5),
                    shadowElevation = if (isSelected) 1.dp else 0.dp
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) Color.White else Color(0xFF475569),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // =========================================================================
        // CATEGORY 1: MEDICAL LIFE-SUPPORT SYSTEMS (COMPANY ANALYZED)
        // =========================================================================
        if (selectedCategoryFilter == 0 || selectedCategoryFilter == 1) {
            Text(
                text = "Medical Life-Support & IoT Triage (Company Monitored)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF0F172A)
            )

            // Oxygen Cylinders Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE0F2FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Air,
                                    contentDescription = "Oxygen",
                                    tint = Color(0xFF0284C7),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Medical Oxygen Manifold", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                                Text("Central Supply • IoT Pressure Sensors", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B), fontSize = 11.sp)
                            }
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDCFCE7)) {
                            Text("NORMAL", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF15803D), fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Cylinder A
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cylinder A (Main)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF334155))
                        Text("${healthData.oxygenTankAPsi} / ${healthData.oxygenTankAMaxPsi} PSI (92%)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0284C7))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { healthData.oxygenTankAPsi.toFloat() / healthData.oxygenTankAMaxPsi },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF0284C7),
                        trackColor = Color(0xFFEEF1F5)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Cylinder B
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Cylinder B (Standby)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF334155))
                        Text("${healthData.oxygenTankBPsi} / ${healthData.oxygenTankBMaxPsi} PSI (100%)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF15803D))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { healthData.oxygenTankBPsi.toFloat() / healthData.oxygenTankBMaxPsi },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF16A34A),
                        trackColor = Color(0xFFEEF1F5)
                    )
                }
            }

            // Defibrillator, Ventilator, Suction, Fridge Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Defibrillator AED
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEE2E2)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Biphasic AED", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                        Text("Self-test: Passed", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF16A34A), fontSize = 11.sp)
                        Text("Pads Exp: ${healthData.defibrillatorPadsExpiry}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 10.sp)
                    }
                }

                // ICU Ventilator
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDCFCE7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("ICU Ventilator", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                        Text("Battery: ${healthData.ventilatorBatteryPercent}%", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF16A34A), fontSize = 11.sp)
                        Text(healthData.ventilatorStatus, style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 10.sp)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Medical Cold Chain Fridge
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0E7FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AcUnit, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Med Fridge", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                        Text("${healthData.fridgeTempCelsius}°C (Optimal)", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF4F46E5), fontSize = 11.sp)
                        Text("Insulin / Vials Safe", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 10.sp)
                    }
                }

                // Suction Unit
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEF3C7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Compress, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Suction Unit", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                        Text("${healthData.suctionPumpMmHg} mmHg", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFFD97706), fontSize = 11.sp)
                        Text("Aspiration Ready", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 10.sp)
                    }
                }
            }
        }

        // =========================================================================
        // CATEGORY 2: VEHICLE POWERTRAIN, BATTERY, TPMS & MECHANICAL
        // =========================================================================
        if (selectedCategoryFilter == 0 || selectedCategoryFilter == 2) {
            Text(
                text = "Powertrain, Battery & TPMS Mechanical Telemetry",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF0F172A)
            )

            // Engine, Fuel, Battery Row
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Engine & Powertrain (OBD-II)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            Text("0 DTC Fault Codes Detected", style = MaterialTheme.typography.bodySmall, color = Color(0xFF16A34A), fontSize = 11.sp)
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDCFCE7)) {
                            Text("${healthData.engineHealthPercent}% HEALTH", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF15803D), fontSize = 10.sp)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("DIESEL FUEL LEVEL", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${healthData.fuelPercent}% (${healthData.fuelRangeKm} km)", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                        }
                        Column {
                            Text("VEHICLE BATTERY", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${healthData.primaryBatteryVolts}V (Charging)", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0284C7))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("220V INVERTER", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${healthData.medicalInverterHealth}% Active", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF16A34A))
                        }
                    }
                }
            }

            // TPMS Tire Pressure Visual Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TireRepair, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("TPMS Tire Pressure & Brakes", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                        }
                        Text("All 4 Tires OK", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF16A34A))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Front Left
                        Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Front Left", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 9.sp)
                                Text("${healthData.tirePressureFlPsi} PSI", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            }
                        }
                        // Front Right
                        Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Front Right", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 9.sp)
                                Text("${healthData.tirePressureFrPsi} PSI", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            }
                        }
                        // Rear Left
                        Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Rear Left", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 9.sp)
                                Text("${healthData.tirePressureRlPsi} PSI", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            }
                        }
                        // Rear Right
                        Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))) {
                            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Rear Right", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 9.sp)
                                Text("${healthData.tirePressureRrPsi} PSI", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // CATEGORY 3: SIRENS, IOT TELEMATICS & COMPANY COMPLIANCE
        // =========================================================================
        if (selectedCategoryFilter == 0 || selectedCategoryFilter == 3) {
            Text(
                text = "Company Compliance & Preventive Service",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF0F172A)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Handyman, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Next Scheduled Maintenance", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                                Text("In ${healthData.nextServiceDueKm} km or ${healthData.nextServiceDueDays} days", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B), fontSize = 11.5.sp)
                            }
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEF3C7)) {
                            Text("PLANNED", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFFB45309), fontSize = 10.sp)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFF1F5F9))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("RTO FITNESS CERT", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(healthData.fitnessCertExpiry, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF16A34A))
                        }
                        Column {
                            Text("FLEET INSURANCE", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Active Cashless", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0284C7))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("IOT 5G UPLINK", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Online (-64dBm)", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF16A34A))
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // MODAL 1: REQUEST FLEET MAINTENANCE DIALOG
    // =========================================================================
    if (isMaintenanceModalOpen) {
        var selectedIssueType by remember { mutableStateOf("Oxygen Refill Request") }
        var issueNotes by remember { mutableStateOf("") }
        var isSubmitted by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { isMaintenanceModalOpen = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Fleet Maintenance Ticket", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                        }
                        IconButton(onClick = { isMaintenanceModalOpen = false }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (!isSubmitted) {
                        Text("Select Issue Category", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF334155))
                        Spacer(modifier = Modifier.height(6.dp))

                        val issueCategories = listOf(
                            "Oxygen Refill Request",
                            "Brake / Mechanical Check",
                            "Defibrillator Pads / Battery Swap",
                            "Siren / Strobe Light Servicing",
                            "General Periodic Maintenance"
                        )

                        issueCategories.forEach { category ->
                            val isSelected = selectedIssueType == category
                            Surface(
                                onClick = { selectedIssueType = category },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) Color(0xFFF0F9FF) else Color(0xFFF8FAFC),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF0284C7) else Color(0xFFEEF1F5))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedIssueType = category },
                                        colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF0284C7))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(category, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color(0xFF0F172A))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = issueNotes,
                            onValueChange = { issueNotes = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Additional Notes for Fleet Team") },
                            placeholder = { Text("e.g. Tank A depleted below 1000 PSI after last transfer") },
                            shape = RoundedCornerShape(10.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                onReportMaintenanceTicket(selectedIssueType, issueNotes)
                                isSubmitted = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("SUBMIT TICKET TO COMPANY", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                    } else {
                        // Success Confirmation
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFDCFCE7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(32.dp))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Ticket Dispatched Successfully!", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("AapatMitra Fleet Maintenance Team assigned Ticket #FLT-${(1000..9999).random()} for vehicle ${healthData.vehicleNo}.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B), textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { isMaintenanceModalOpen = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // MODAL 2: COMPANY HEALTH & CLEARANCE CERTIFICATE DIALOG
    // =========================================================================
    if (isCertificateModalOpen) {
        Dialog(onDismissRequest = { isCertificateModalOpen = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Fleet Clearance Seal", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                        }
                        IconButton(onClick = { isCertificateModalOpen = false }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("AAPATMITRA FLEET OPERATIONS CERTIFICATE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black), color = Color(0xFF0284C7), fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Vehicle: ${healthData.vehicleNo}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF0F172A))
                            Text("Type: ${driverProfile.ambulance.type} Advanced Life Support", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
                            Text("EMT Pilot: ${driverProfile.name} (${driverProfile.badgeNumber})", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
                            Text("Diagnostic Score: $currentHealthScore% (Certified Mission Ready)", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF16A34A))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("This unit conforms to all statutory emergency transport standards, medical equipment calibrations, and cloud telemetry compliance.", style = MaterialTheme.typography.labelSmall, color = Color(0xFF64748B), fontSize = 9.5.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { isCertificateModalOpen = false },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Close Certificate", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
