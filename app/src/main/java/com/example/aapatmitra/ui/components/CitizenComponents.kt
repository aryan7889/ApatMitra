package com.example.aapatmitra.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aapatmitra.data.location.LocationHelper
import com.example.aapatmitra.model.*
import com.example.aapatmitra.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun BottomNavigationBar(
    currentLang: Language,
    activeNavTab: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0))
            .testTag("citizen_bottom_navigation_bar")
    ) {
        NavigationBarItem(
            selected = activeNavTab == "main",
            onClick = { onTabSelected("main") },
            icon = {
                Icon(
                    imageVector = Icons.Default.Emergency,
                    contentDescription = "Emergency",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = {
                Text(
                    text = "Emergency",
                    fontWeight = if (activeNavTab == "main") FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 11.5.sp
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = CrimsonRed,
                selectedTextColor = CrimsonRed,
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = Color(0xFFFEE2E2)
            )
        )
        NavigationBarItem(
            selected = activeNavTab == "family",
            onClick = { onTabSelected("family") },
            icon = {
                Icon(
                    imageVector = Icons.Default.People,
                    contentDescription = "Family Vault",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = {
                Text(
                    text = "Family Vault",
                    fontWeight = if (activeNavTab == "family") FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 11.5.sp
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF0284C7),
                selectedTextColor = Color(0xFF0284C7),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = Color(0xFFE0F2FE)
            )
        )
        NavigationBarItem(
            selected = activeNavTab == "profile",
            onClick = { onTabSelected("profile") },
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = {
                Text(
                    text = "Profile & TPA",
                    fontWeight = if (activeNavTab == "profile") FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 11.5.sp
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF059669),
                selectedTextColor = Color(0xFF059669),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = Color(0xFFDCFCE7)
            )
        )
    }
}

@Composable
fun SOSHoldButton(
    currentLang: Language,
    transportMode: String,
    onModeChanged: (String) -> Unit,
    activePatient: FamilyMember?,
    familyMembers: List<FamilyMember>,
    onSelectPatient: (FamilyMember) -> Unit,
    selectedHospital: Hospital,
    onOpenHospitalPicker: () -> Unit,
    pickupAddress: String,
    onUpdateAddress: (String) -> Unit,
    deviceLocation: com.example.aapatmitra.data.location.DeviceLocation? = null,
    onRefreshLocation: (() -> Unit)? = null,
    isFastDemoMode: Boolean,
    onToggleFastDemoMode: () -> Unit,
    onStartDispatch: () -> Unit,
    onOpenFamilyPortal: () -> Unit,
    pendingAngelRequests: List<AngelRequest> = emptyList(),
    onOpenAngelPortal: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var selectedSymptom by remember { mutableStateOf<String?>("Cardiac / Chest Pain") }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            val step = 0.05f
            while (holdProgress < 1f) {
                delay(50)
                holdProgress += step
            }
            onStartDispatch()
            holdProgress = 0f
        } else {
            holdProgress = 0f
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "sos_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val waveScale1 by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.32f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveScale1"
    )
    val waveAlpha1 by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveAlpha1"
    )

    val waveScale2 by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.20f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveScale2"
    )
    val waveAlpha2 by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveAlpha2"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(AppLightBg)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Pending Angel Requests Alert Banner
        if (pendingAngelRequests.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAngelPortal?.invoke() },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF4FF)),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, Color(0xFFE879F9)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEDE9FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "🛡️ ${pendingAngelRequests.size} Incoming Angel Invitation${if (pendingAngelRequests.size > 1) "s" else ""}",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = Color(0xFF86198F)
                            )
                            Text(
                                text = "${pendingAngelRequests.first().senderName} wants to link as emergency guardian",
                                color = Color(0xFF475569),
                                fontSize = 11.sp
                            )
                        }
                    }
                    Surface(
                        color = Color(0xFF7C3AED),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Review",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Mode Selector: Emergency SOS vs Scheduled Transport
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (transportMode == "emergency") CrimsonRed else Color.Transparent)
                        .clickable { onModeChanged("emergency") }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Emergency,
                            contentDescription = null,
                            tint = if (transportMode == "emergency") Color.White else Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Critical SOS",
                            color = if (transportMode == "emergency") Color.White else Color(0xFF475569),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (transportMode == "non-emergency") Color(0xFF0284C7) else Color.Transparent)
                        .clickable { onModeChanged("non-emergency") }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = if (transportMode == "non-emergency") Color.White else Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Scheduled Ride",
                            color = if (transportMode == "non-emergency") Color.White else Color(0xFF475569),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Active Patient Selector Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0F2FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(14.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Patient for Dispatch",
                            color = Color(0xFF0F172A),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = onOpenFamilyPortal,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Family Vault +",
                            fontSize = 12.sp,
                            color = Color(0xFF0284C7),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(familyMembers) { member ->
                        val isSelected = activePatient?.id == member.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectPatient(member) },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${member.name} (${member.relation})",
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (isSelected) Color(0xFF0284C7) else Color(0xFFCBD5E1)
                                    ) {
                                        Text(
                                            text = member.bloodGroup,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFE0F2FE),
                                selectedLabelColor = Color(0xFF0284C7),
                                containerColor = Color(0xFFF8FAFC),
                                labelColor = Color(0xFF334155)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) Color(0xFF0284C7) else Color(0xFFCBD5E1),
                                selectedBorderColor = Color(0xFF0284C7)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }
        }

        // Destination Hospital Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenHospitalPicker() },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEE2E2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Destination Trauma Center", color = Color(0xFF64748B), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = Color(0xFFDCFCE7),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "24x7 Ready",
                                    color = Color(0xFF059669),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(selectedHospital.name, color = Color(0xFF0F172A), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Spacer(modifier = Modifier.height(1.dp))
                        Text("${selectedHospital.distanceKm} km away • ${if (selectedHospital.emergencyAvailable) "🚨 Fast-track Green Corridor" else "Standard Care"}", color = Color(0xFF059669), fontSize = 11.5.sp, maxLines = 1)
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
            }
        }

        // Pickup Location Input with GPS Status & Refresh
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (deviceLocation?.isRealGps == true) Color(0xFF059669) else Color(0xFF0284C7))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (deviceLocation?.isRealGps == true) "Real GPS Fix Acquired" else "Pickup Location",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (deviceLocation?.isRealGps == true) Color(0xFF059669) else Color(0xFF475569)
                        )
                    }

                    if (onRefreshLocation != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF1F5F9),
                            modifier = Modifier.clickable { onRefreshLocation() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.MyLocation,
                                    contentDescription = "Refresh GPS",
                                    tint = Color(0xFF0284C7),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Update GPS",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = pickupAddress,
                    onValueChange = onUpdateAddress,
                    placeholder = { Text("Enter pickup address or landmark...", fontSize = 13.sp, color = Color(0xFF94A3B8)) },
                    leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.fillMaxWidth().testTag("sos_pickup_address_input"),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A)),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedBorderColor = Color(0xFF0284C7),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )
            }
        }

        // Quick Triage Symptom Tags
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Pre-Triage Emergency Condition (Optional)",
                color = Color(0xFF64748B),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
            val symptoms = listOf("🫀 Cardiac / Chest Pain", "🩸 Severe Trauma / Bleed", "🚗 Accident / Collision", "⚡ Fainting / Stroke")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(symptoms) { s ->
                    val isSel = selectedSymptom == s
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSel) Color(0xFFFEE2E2) else Color.White,
                        border = BorderStroke(1.dp, if (isSel) CrimsonRed else Color(0xFFE2E8F0)),
                        modifier = Modifier.clickable { selectedSymptom = if (isSel) null else s }
                    ) {
                        Text(
                            text = s,
                            color = if (isSel) CrimsonRed else Color(0xFF475569),
                            fontSize = 11.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Giant Concentric Pulsing SOS Emergency Dispatch Button
        Box(
            modifier = Modifier
                .size(230.dp),
            contentAlignment = Alignment.Center
        ) {
            // Wave 1 Outer Glow
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .scale(waveScale1)
                    .clip(CircleShape)
                    .background(CrimsonRed.copy(alpha = waveAlpha1))
            )

            // Wave 2 Middle Glow
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .scale(waveScale2)
                    .clip(CircleShape)
                    .background(Color(0xFFEF4444).copy(alpha = waveAlpha2))
            )

            // Main Tactile Button
            Box(
                modifier = Modifier
                    .size(185.dp)
                    .scale(if (isPressed) 0.93f else pulseScale)
                    .shadow(16.dp, CircleShape, spotColor = CrimsonRed)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFF87171),
                                Color(0xFFDC2626),
                                Color(0xFF991B1B)
                            )
                        )
                    )
                    .border(4.dp, Color(0xFFFEE2E2).copy(alpha = 0.85f), CircleShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onStartDispatch() }
                    )
                    .testTag("sos_hold_trigger_button"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Emergency,
                        contentDescription = "SOS",
                        tint = Color.White,
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "EMERGENCY",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "SOS DISPATCH",
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (holdProgress > 0f) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${(holdProgress * 100).toInt()}%",
                            color = Color(0xFFFEF08A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        Text(
            text = "Tap or Hold to trigger instant Green Corridor ALS Ambulance Dispatch",
            color = Color(0xFF64748B),
            fontSize = 11.5.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        // Fast Demo Mode Toggle Pill
        Surface(
            modifier = Modifier
                .clickable { onToggleFastDemoMode() },
            shape = RoundedCornerShape(20.dp),
            color = if (isFastDemoMode) Color(0xFFFEF3C7) else Color(0xFFF1F5F9),
            border = BorderStroke(1.dp, if (isFastDemoMode) Color(0xFFF59E0B) else Color(0xFFCBD5E1))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = null,
                    tint = if (isFastDemoMode) Color(0xFFB45309) else Color(0xFF64748B),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isFastDemoMode) "⚡ Fast 5s Demo Mode Active" else "Standard 60s Dispatch Tiering",
                    color = if (isFastDemoMode) Color(0xFFB45309) else Color(0xFF475569),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SearchingDispatchView(
    currentLang: Language,
    selectedHospital: Hospital,
    searchRadiusKm: Double,
    currentTierIndex: Int,
    countdownSeconds: Int,
    isFastDemoMode: Boolean,
    onCancelEmergency: () -> Unit
) {
    val tierNames = listOf("Tier 1: Local Paramedics (2.5 km)", "Tier 2: Regional ALS Fleet (5.0 km)", "Tier 3: Multi-Zone Emergency Network (10.0 km)")

    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val radarScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarScale"
    )
    val radarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppLightBg)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .scale(radarScale)
                            .clip(CircleShape)
                            .background(CrimsonRed.copy(alpha = radarAlpha))
                    )
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(CrimsonRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = "Radar Broadcast",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Broadcasting Emergency SOS",
                    color = CrimsonRed,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Searching on-duty paramedics within ${searchRadiusKm} km",
                    color = Color(0xFF64748B),
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tierNames.getOrElse(currentTierIndex) { tierNames[0] },
                    color = Color(0xFF0284C7),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { (60 - countdownSeconds) / 60f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFF0284C7),
                    trackColor = Color(0xFFE2E8F0)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Destination Trauma Center & Triage",
                    color = Color(0xFF0284C7),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFEE2E2)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(selectedHospital.name, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 13.5.sp)
                        Text("${selectedHospital.distanceKm} km • ${if (selectedHospital.emergencyAvailable) "🚨 24x7 Emergency Ready" else "Standard Care"}", color = Color(0xFF059669), fontSize = 11.5.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onCancelEmergency,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Cancel Emergency Broadcast", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NonEmergencyTransportView(
    currentLang: Language,
    activePatient: FamilyMember?,
    familyMembers: List<FamilyMember>,
    bookings: List<NonEmergencyBooking>,
    onBookRide: (NonEmergencyBooking) -> Unit,
    onCancelBooking: ((String) -> Unit)? = null,
    onSwitchToEmergency: () -> Unit
) {
    var patientName by remember(activePatient) { mutableStateOf(activePatient?.name ?: "") }
    var contactPhone by remember(activePatient) { mutableStateOf(activePatient?.phone ?: "") }
    var serviceType by remember { mutableStateOf("Dialysis / Therapy Transfer") }
    var pickupAddress by remember(activePatient) { mutableStateOf(activePatient?.address ?: "") }
    var dropAddress by remember { mutableStateOf("Jaypee Hospital, Sector 128, Noida") }
    var scheduledDate by remember { mutableStateOf("Tomorrow, 09:30 AM") }
    val selectedAssistance = remember { mutableStateListOf("Wheelchair Ramp", "Oxygen Standby") }
    var showSuccessBanner by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val serviceTypes = listOf(
        "Dialysis / Therapy Transfer" to Icons.Default.MedicalServices,
        "Wheelchair Accessible Van" to Icons.Default.Accessible,
        "Routine OPD & Clinic Visit" to Icons.Default.LocalHospital,
        "Post-Surgery Stretcher Transfer" to Icons.Default.AirlineSeatFlat,
        "Inter-Hospital Medical Shift" to Icons.Default.DirectionsCar
    )

    val assistanceOptions = listOf(
        "Oxygen Standby",
        "Wheelchair Ramp",
        "2-Paramedic Stretcher Crew",
        "Escort Attendant Accompanying",
        "Cardiac Monitor Pre-equipped"
    )

    val quickDatePresets = listOf(
        "Today, 04:00 PM",
        "Tomorrow, 09:30 AM",
        "Tomorrow, 02:00 PM",
        "Day After, 10:00 AM"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(AppLightBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F9FF)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFBAE6FD))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0284C7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ScheduleSend, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Schedule Non-Emergency Medical Ride",
                        color = Color(0xFF0F172A),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Pre-book patient transport for dialysis, chemotherapy, wheelchair transfers & post-op hospital discharges.",
                        color = Color(0xFF475569),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        if (showSuccessBanner) {
            Surface(
                color = Color(0xFFDCFCE7),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF166534), modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Transport Booked & Synced to Cloud", fontWeight = FontWeight.Bold, color = Color(0xFF166534), fontSize = 13.5.sp)
                        Text("Ambulance partner is assigned and scheduled. Live tracking activates on pickup day.", color = Color(0xFF15803D), fontSize = 11.5.sp)
                    }
                    IconButton(onClick = { showSuccessBanner = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF166534), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Form Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "BOOKING DETAILS",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0284C7),
                    letterSpacing = 0.8.sp
                )

                // Select Family Member or Self
                if (familyMembers.isNotEmpty()) {
                    Text(
                        text = "Select Registered Patient",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(familyMembers) { member ->
                            val isSel = patientName.equals(member.name, ignoreCase = true)
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    patientName = member.name
                                    if (member.phone.isNotBlank()) contactPhone = member.phone
                                    if (member.address.isNotBlank()) pickupAddress = member.address
                                },
                                label = { Text("${member.name} (${member.relation})", fontSize = 12.sp) },
                                leadingIcon = if (isSel) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFE0F2FE),
                                    selectedLabelColor = Color(0xFF0284C7)
                                )
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it; formError = null },
                    label = { Text("Patient Full Name *", fontSize = 12.sp) },
                    placeholder = { Text("Enter patient's name", fontSize = 13.sp, color = Color(0xFF94A3B8)) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.fillMaxWidth().testTag("schedule_patient_name_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = contactPhone,
                    onValueChange = { contactPhone = it; formError = null },
                    label = { Text("Contact Mobile Number *", fontSize = 12.sp) },
                    placeholder = { Text("e.g. +91 98111 22334", fontSize = 13.sp, color = Color(0xFF94A3B8)) },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.fillMaxWidth().testTag("schedule_phone_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(
                    text = "Transport Category / Vehicle Type",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    serviceTypes.forEach { (sType, icon) ->
                        val isSel = serviceType == sType
                        FilterChip(
                            selected = isSel,
                            onClick = { serviceType = sType },
                            label = { Text(sType, fontSize = 11.5.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                            leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF0284C7),
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = pickupAddress,
                    onValueChange = { pickupAddress = it; formError = null },
                    label = { Text("Pickup Location *", fontSize = 12.sp) },
                    placeholder = { Text("House / Apartment / Landmark", fontSize = 13.sp, color = Color(0xFF94A3B8)) },
                    leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.fillMaxWidth().testTag("schedule_pickup_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = dropAddress,
                    onValueChange = { dropAddress = it; formError = null },
                    label = { Text("Hospital / Diagnostic Clinic Destination *", fontSize = 12.sp) },
                    placeholder = { Text("e.g. Fortis Hospital, Sector 62", fontSize = 13.sp, color = Color(0xFF94A3B8)) },
                    leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.fillMaxWidth().testTag("schedule_drop_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(
                    text = "Scheduled Date & Time *",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569)
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickDatePresets.forEach { preset ->
                        val isSel = scheduledDate == preset
                        SuggestionChip(
                            onClick = { scheduledDate = preset },
                            label = { Text(preset, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = if (isSel) Color(0xFFFEF3C7) else Color(0xFFF1F5F9),
                                labelColor = if (isSel) Color(0xFFB45309) else Color(0xFF475569)
                            ),
                            border = BorderStroke(1.dp, if (isSel) Color(0xFFF59E0B) else Color(0xFFE2E8F0))
                        )
                    }
                }

                OutlinedTextField(
                    value = scheduledDate,
                    onValueChange = { scheduledDate = it; formError = null },
                    label = { Text("Custom Date & Slot", fontSize = 12.sp) },
                    placeholder = { Text("e.g. 24th Oct 2026, 11:00 AM", fontSize = 13.sp, color = Color(0xFF94A3B8)) },
                    leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(20.dp)) },
                    modifier = Modifier.fillMaxWidth().testTag("schedule_date_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Text(
                    text = "Special Medical Assistance Requirements",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569)
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    assistanceOptions.forEach { opt ->
                        val isChecked = selectedAssistance.contains(opt)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isChecked) selectedAssistance.remove(opt)
                                    else selectedAssistance.add(opt)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { chk ->
                                    if (chk) selectedAssistance.add(opt)
                                    else selectedAssistance.remove(opt)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF0284C7))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = opt, fontSize = 12.5.sp, color = Color(0xFF1E293B))
                        }
                    }
                }

                if (formError != null) {
                    Text(
                        text = formError!!,
                        color = Color(0xFFDC2626),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        if (patientName.isBlank()) {
                            formError = "Please enter patient name."
                            return@Button
                        }
                        if (pickupAddress.isBlank()) {
                            formError = "Please enter pickup address."
                            return@Button
                        }
                        if (dropAddress.isBlank()) {
                            formError = "Please enter destination hospital/clinic."
                            return@Button
                        }
                        if (scheduledDate.isBlank()) {
                            formError = "Please specify scheduled date & time."
                            return@Button
                        }

                        val newBooking = NonEmergencyBooking(
                            id = "neb_${System.currentTimeMillis()}",
                            patientName = patientName.trim(),
                            phone = contactPhone.trim().ifBlank { "+91 98111 00108" },
                            serviceType = serviceType,
                            pickupAddress = pickupAddress.trim(),
                            dropAddress = dropAddress.trim(),
                            scheduledDate = scheduledDate.trim(),
                            scheduledTime = "Pre-booked Slot",
                            specialAssistance = selectedAssistance.toList(),
                            status = "confirmed"
                        )
                        onBookRide(newBooking)
                        showSuccessBanner = true
                        formError = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_schedule_booking_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CONFIRM SCHEDULED AMBULANCE", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 13.5.sp)
                }
            }
        }

        // Active / Past Bookings List Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SCHEDULED TRIPS (${bookings.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Surface(
                        color = Color(0xFFDCFCE7),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "FIREBASE LIVE SYNC",
                            color = Color(0xFF166534),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                if (bookings.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.EventAvailable, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No upcoming scheduled rides.", color = Color(0xFF64748B), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text("Book non-emergency hospital transport using the form above.", color = Color(0xFF94A3B8), fontSize = 11.5.sp)
                        }
                    }
                } else {
                    bookings.forEach { booking ->
                        val isCancelled = booking.status.equals("cancelled", ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isCancelled) Color(0xFFF8FAFC) else Color(0xFFF0F9FF),
                            border = BorderStroke(1.dp, if (isCancelled) Color(0xFFE2E8F0) else Color(0xFFBAE6FD)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = if (isCancelled) Color(0xFF94A3B8) else Color(0xFF0284C7), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(booking.serviceType, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                    }

                                    Surface(
                                        color = if (isCancelled) Color(0xFFFEE2E2) else Color(0xFFDCFCE7),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = booking.status.uppercase(),
                                            color = if (isCancelled) Color(0xFF991B1B) else Color(0xFF166534),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text("👤 Patient: ${booking.patientName} (${booking.phone})", fontSize = 12.sp, color = Color(0xFF334155), fontWeight = FontWeight.Medium)
                                Text("📍 Pickup: ${booking.pickupAddress}", fontSize = 12.sp, color = Color(0xFF475569))
                                Text("🏥 Drop: ${booking.dropAddress}", fontSize = 12.sp, color = Color(0xFF475569))
                                Text("🗓️ Slot: ${booking.scheduledDate}", fontSize = 12.sp, color = Color(0xFF0284C7), fontWeight = FontWeight.SemiBold)

                                if (booking.specialAssistance.isNotEmpty()) {
                                    Text("🧰 Assistance: ${booking.specialAssistance.joinToString(", ")}", fontSize = 11.5.sp, color = Color(0xFF64748B))
                                }

                                if (!isCancelled && onCancelBooking != null) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        TextButton(
                                            onClick = { onCancelBooking(booking.id) },
                                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFDC2626))
                                        ) {
                                            Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Cancel Ride", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Return to Emergency SOS button
        OutlinedButton(
            onClick = onSwitchToEmergency,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, CrimsonRed),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonRed)
        ) {
            Icon(Icons.Default.Emergency, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("SWITCH BACK TO EMERGENCY SOS MODE", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyPortalView(
    currentLang: Language,
    familyMembers: List<FamilyMember>,
    activePatient: FamilyMember?,
    onSelectPatientForEmergency: (FamilyMember) -> Unit,
    onSaveMember: (FamilyMember) -> Unit,
    onDeleteMember: (String) -> Unit,
    onAddReport: (MedicalReport, String) -> Unit,
    onDeleteReport: (String) -> Unit,
    onUploadReportPdf: (String) -> Unit
) {
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var activeReportMember by remember { mutableStateOf<FamilyMember?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(AppLightBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Family Emergency Medical Vault", color = Color(0xFF0F172A), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Pre-register health records, chronic conditions and allergies for rapid paramedic triage.", color = Color(0xFF64748B), fontSize = 12.sp)
            }
            IconButton(onClick = { showAddMemberDialog = true }, modifier = Modifier.background(Color(0xFF059669), CircleShape).size(36.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Add Member", tint = Color.White)
            }
        }

        familyMembers.forEach { member ->
            val isSelected = activePatient?.id == member.id
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFF0FDF4) else Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (isSelected) Color(0xFF86EFAC) else Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color(0xFFDCFCE7) else Color(0xFFE0F2FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(member.name.take(1), fontWeight = FontWeight.Black, color = if (isSelected) Color(0xFF059669) else Color(0xFF0284C7), fontSize = 17.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("${member.name} (${member.relation})", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                                Text("${member.age} yrs • Blood ${member.bloodGroup} • ${member.gender}", color = Color(0xFF64748B), fontSize = 11.5.sp)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!member.isDefaultPatient) {
                                IconButton(onClick = { onDeleteMember(member.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color(0xFFEF4444))
                                }
                            }
                            Button(
                                onClick = { onSelectPatientForEmergency(member) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) Color(0xFF059669) else Color(0xFF0284C7)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(if (isSelected) "Active ✓" else "Select", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (member.allergies.isNotEmpty() || member.chronicConditions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            member.allergies.forEach { allergy ->
                                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEE2E2)) {
                                    Text("Allergy: $allergy", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = CrimsonRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            member.chronicConditions.forEach { condition ->
                                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEF3C7)) {
                                    Text(condition, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color(0xFFB45309), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    
                    // Medical Reports Section
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Medical Reports", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        TextButton(onClick = { activeReportMember = member }, contentPadding = PaddingValues(0.dp), modifier = Modifier.height(24.dp)) {
                            Text("+ Add Report", fontSize = 11.sp, color = Color(0xFF0284C7))
                        }
                    }
                    if (member.reports.isEmpty()) {
                        Text("No reports uploaded.", fontSize = 11.sp, color = Color(0xFF94A3B8), fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                            member.reports.forEach { report ->
                                Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(report.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
                                        Text("${report.date} • ${report.category}", fontSize = 10.sp, color = Color(0xFF64748B))
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (report.pdfUri == null) {
                                            IconButton(onClick = { onUploadReportPdf(report.id) }, modifier = Modifier.size(28.dp)) {
                                                Icon(Icons.Default.UploadFile, contentDescription = "Upload PDF", tint = Color(0xFF0284C7), modifier = Modifier.size(20.dp))
                                            }
                                        } else {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF Attached", tint = Color(0xFFDC2626), modifier = Modifier.size(20.dp).padding(end = 4.dp))
                                        }
                                        IconButton(onClick = { onDeleteReport(report.id) }, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Report", tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    



}

@Composable
fun ProfileVaultView(
    userProfile: UserProfile,
    insurances: List<InsurancePolicy>,
    reports: List<MedicalReport>,
    angelContacts: List<AngelContact>,
    onOpenInsuranceVault: () -> Unit,
    onOpenReportsVault: () -> Unit,
    onOpenAngelPortal: () -> Unit,
    onVerifyPolicy: (String) -> Unit,
    onVerifyAllInsurances: () -> Unit,
    onUpdateLocation: ((address: String, latitude: Double, longitude: Double) -> Unit)? = null,
    onLogout: () -> Unit,
    onSwitchToDriverRole: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showEditLocationDialog by remember { mutableStateOf(false) }
        var editAddress by remember { mutableStateOf(userProfile.address) }
    var editLat by remember { mutableDoubleStateOf(userProfile.latitude) }
    var editLng by remember { mutableDoubleStateOf(userProfile.longitude) }
    var isDetectingGps by remember { mutableStateOf(false) }
    var gpsDetectMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(userProfile) {
        editAddress = userProfile.address
        editLat = userProfile.latitude
        editLng = userProfile.longitude
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(AppLightBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // User Profile Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(32.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(userProfile.name, fontWeight = FontWeight.Black, color = Color(0xFF0F172A), fontSize = 16.sp)
                    Text("${userProfile.phone} • Blood ${userProfile.bloodGroup}", color = Color(0xFF64748B), fontSize = 12.sp)
                    Text(userProfile.email, color = Color(0xFF94A3B8), fontSize = 11.sp)
                }
                IconButton(onClick = onLogout) {
                    Icon(Icons.Default.Logout, contentDescription = "Logout", tint = CrimsonRed)
                }
            }
        }

        // Home / Pickup Location & Real Device GPS Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEE2E2)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = CrimsonRed)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Home / Emergency Pickup Location", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                            Text("Stored GPS coordinates & primary address", color = Color(0xFF64748B), fontSize = 11.sp)
                        }
                    }
                    if (onUpdateLocation != null) {
                        TextButton(
                            onClick = {
                                editAddress = userProfile.address
                                editLat = userProfile.latitude
                                editLng = userProfile.longitude
                                gpsDetectMessage = null
                                showEditLocationDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("profile_edit_location_btn")
                        ) {
                            Icon(Icons.Default.EditLocationAlt, contentDescription = "Edit Location", tint = Color(0xFF0284C7), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Update", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFEEF1F5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = userProfile.address.ifBlank { "No address configured" },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1E293B)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF059669)))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "GPS: ${String.format(Locale.US, "%.5f", userProfile.latitude)}, ${String.format(Locale.US, "%.5f", userProfile.longitude)}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF059669)
                            )
                        }
                    }
                }
            }
        }

        // Cashless Insurance Hub
        Card(
            modifier = Modifier.fillMaxWidth().clickable { onOpenInsuranceVault() },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFDCFCE7)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF059669))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("TPA & Health Insurance Vault", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                        Text("${insurances.size} policies saved (Verification Pending)", color = Color(0xFFB45309), fontSize = 11.sp)
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
            }
        }

        // Guardian Angels Card
        Card(
            modifier = Modifier.fillMaxWidth().clickable { onOpenAngelPortal() },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFFEF3C7)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PhoneCallback, contentDescription = null, tint = Color(0xFFB45309))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Guardian Angels Network", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                        Text("${angelContacts.size} emergency contacts receive live SMS & calls", color = Color(0xFF64748B), fontSize = 11.sp)
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
            }
        }

        // Medical Reports Card
        Card(
            modifier = Modifier.fillMaxWidth().clickable { onOpenReportsVault() },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFF3E8FF)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.FolderShared, contentDescription = null, tint = Color(0xFF9333EA))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("EHR Medical Records & Prescriptions", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                        Text("${reports.size} synchronized files for hospital trauma desk", color = Color(0xFF64748B), fontSize = 11.sp)
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
            }
        }

        // Ambulance Pilot Console Link (Clean separate tile)
        if (onSwitchToDriverRole != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSwitchToDriverRole() },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE2E8F0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = Color(0xFF475569))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Switch to Ambulance Pilot Console", fontWeight = FontWeight.Bold, color = Color(0xFF334155), fontSize = 13.5.sp)
                            Text("For authorized emergency response drivers & paramedics", color = Color(0xFF64748B), fontSize = 11.sp)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF94A3B8))
                }
            }
        }
    } // End of Column



    if (showEditLocationDialog) {
        AlertDialog(
            onDismissRequest = { showEditLocationDialog = false },
            title = { Text("Update Pickup Location & GPS", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Update your primary address or capture real GPS coordinates from your device.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )

                    OutlinedButton(
                        onClick = {
                            isDetectingGps = true
                            gpsDetectMessage = "Acquiring GPS fix..."
                            coroutineScope.launch {
                                val loc = LocationHelper.getCurrentLocation(context)
                                isDetectingGps = false
                                editLat = loc.latitude
                                editLng = loc.longitude
                                if (loc.isRealGps) {
                                    editAddress = loc.address
                                    gpsDetectMessage = "Live GPS coordinates detected"
                                } else {
                                    gpsDetectMessage = loc.errorMessage ?: "GPS unavailable, manual entry active"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("profile_detect_gps_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (isDetectingGps) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF0284C7))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Acquiring GPS...", fontSize = 12.sp)
                        } else {
                            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Detect Current Device GPS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (gpsDetectMessage != null) {
                        Text(
                            text = gpsDetectMessage ?: "",
                            fontSize = 11.sp,
                            color = Color(0xFF059669),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    OutlinedTextField(
                        value = editAddress,
                        onValueChange = { editAddress = it },
                        label = { Text("Address / Landmark") },
                        modifier = Modifier.fillMaxWidth().testTag("profile_edit_address_input"),
                        maxLines = 3
                    )

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Coordinates: ${String.format(Locale.US, "%.5f", editLat)}, ${String.format(Locale.US, "%.5f", editLng)}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            fontSize = 11.sp,
                            color = Color(0xFF475569),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editAddress.isNotBlank()) {
                            onUpdateLocation?.invoke(editAddress, editLat, editLng)
                            showEditLocationDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    modifier = Modifier.testTag("profile_save_location_btn")
                ) {
                    Text("Save Location")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditLocationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
fun FamilyVaultView(
    currentLang: Language,
    familyMembers: List<FamilyMember>,
    activePatient: FamilyMember?,
    onSelectPatientForEmergency: (FamilyMember) -> Unit,
    onSaveMember: (FamilyMember) -> Unit,
    onDeleteMember: (String) -> Unit,
    onAddReport: (FamilyMember) -> Unit,
    onDeleteReport: (String) -> Unit,
    onUploadReportPdf: (String) -> Unit
) {
    var showAddMemberDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(AppLightBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Family Emergency Medical Vault", color = Color(0xFF0F172A), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Pre-register health records, chronic conditions and allergies for rapid paramedic triage.", color = Color(0xFF64748B), fontSize = 12.sp)
            }
            IconButton(onClick = { showAddMemberDialog = true }, modifier = Modifier.background(Color(0xFF059669), CircleShape).size(36.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Add Member", tint = Color.White)
            }
        }

        familyMembers.forEach { member ->
            val isSelected = activePatient?.id == member.id
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFF0FDF4) else Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (isSelected) Color(0xFF86EFAC) else Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color(0xFFDCFCE7) else Color(0xFFE0F2FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(member.name.take(1), fontWeight = FontWeight.Black, color = if (isSelected) Color(0xFF059669) else Color(0xFF0284C7), fontSize = 17.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("${member.name} (${member.relation})", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                                Text("${member.age} yrs • Blood ${member.bloodGroup} • ${member.gender}", color = Color(0xFF64748B), fontSize = 11.5.sp)
                            }
                        }

                        Row {
                            if (!member.isDefaultPatient) {
                                IconButton(onClick = { onDeleteMember(member.id) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color(0xFFEF4444))
                                }
                            }
                            Button(
                                onClick = { onSelectPatientForEmergency(member) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) Color(0xFF059669) else Color(0xFF0284C7)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(if (isSelected) "Active ✓" else "Select", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (member.allergies.isNotEmpty() || member.chronicConditions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            member.allergies.forEach { allergy ->
                                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEE2E2)) {
                                    Text("Allergy: $allergy", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = CrimsonRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            member.chronicConditions.forEach { condition ->
                                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEF3C7)) {
                                    Text(condition, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color(0xFFB45309), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    
                    // Medical Reports Section
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Medical Reports", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        TextButton(onClick = { onAddReport(member) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.height(24.dp)) {
                            Text("+ Add Report", fontSize = 11.sp, color = Color(0xFF0284C7))
                        }
                    }
                    if (member.reports.isEmpty()) {
                        Text("No reports uploaded.", fontSize = 11.sp, color = Color(0xFF94A3B8), fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                            member.reports.forEach { report ->
                                Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(report.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
                                        Text("${report.date} • ${report.category}", fontSize = 10.sp, color = Color(0xFF64748B))
                                    }
                                    Row {
                                        if (report.pdfUri == null) {
                                            IconButton(onClick = { onUploadReportPdf(report.id) }, modifier = Modifier.size(24.dp)) {
                                                Icon(Icons.Default.UploadFile, contentDescription = "Upload PDF", tint = Color(0xFF0284C7))
                                            }
                                        } else {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF Attached", tint = Color(0xFFDC2626), modifier = Modifier.size(20.dp).padding(end = 4.dp))
                                        }
                                        IconButton(onClick = { onDeleteReport(report.id) }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Report", tint = Color(0xFFEF4444))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    

}

