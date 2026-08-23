package com.example.aapatmitra.ui.components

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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aapatmitra.data.cloud.CloudDispatcherService
import com.example.aapatmitra.model.Language
import com.example.aapatmitra.model.Translations
import com.example.aapatmitra.ui.theme.CrimsonRed

@Composable
fun AppHeader(
    currentLang: Language,
    isEmergencyActive: Boolean,
    activeHospitalName: String?,
    pendingAngelRequestsCount: Int = 0,
    onOpenAngelPortal: () -> Unit,
    onOpenLanguagePicker: () -> Unit
) {
    val t = Translations.get(currentLang)
    val isConnected by CloudDispatcherService.isConnected.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "siren_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Surface(
        color = Color.White,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo & Branding
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CrimsonRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = "App Logo",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(verticalArrangement = Arrangement.Center) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "AapatMitra",
                                color = Color(0xFF0F172A),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (isEmergencyActive) CrimsonRed.copy(alpha = 0.15f)
                                        else Color(0xFF10B981).copy(alpha = 0.15f)
                                    )
                                    .padding(horizontal = 5.dp, vertical = 1.5.dp)
                            ) {
                                Text(
                                    text = if (isEmergencyActive) "SOS ACTIVE" else "24x7 READY",
                                    color = if (isEmergencyActive) CrimsonRed else Color(0xFF059669),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Citizen Mode",
                                color = Color(0xFF64748B),
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                            Text(
                                text = "•",
                                color = Color(0xFF94A3B8),
                                fontSize = 8.sp
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isConnected) Color(0xFFE0F2FE) else Color(0xFFFEE2E2))
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(if (isConnected) Color(0xFF0284C7) else Color(0xFFDC2626))
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (isConnected) "Relay Live" else "Offline",
                                    color = if (isConnected) Color(0xFF0369A1) else Color(0xFFDC2626),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Action Buttons (Angel Shield + Language Selector)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Angel Button with Notification Badge
                    BadgedBox(
                        badge = {
                            if (pendingAngelRequestsCount > 0) {
                                Badge(
                                    containerColor = Color(0xFF7C3AED),
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = "$pendingAngelRequestsCount",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    ) {
                        FilledTonalIconButton(
                            onClick = onOpenAngelPortal,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("angel_portal_button"),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (pendingAngelRequestsCount > 0) Color(0xFFEDE9FE) else Color(0xFFFEF3C7),
                                contentColor = if (pendingAngelRequestsCount > 0) Color(0xFF7C3AED) else Color(0xFFD97706)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Angel Guardians",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Language Selector
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF1F5F9))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            .clickable { onOpenLanguagePicker() }
                            .padding(horizontal = 7.dp, vertical = 5.dp)
                            .testTag("language_picker_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(text = currentLang.flag, fontSize = 11.sp)
                            Text(
                                text = currentLang.code.uppercase(),
                                color = Color(0xFF0F172A),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Emergency Active Banner
            if (isEmergencyActive && activeHospitalName != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFFEE2E2))
                        .border(1.dp, Color(0xFFFCA5A5), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(CrimsonRed)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "🚨 LIVE DISPATCH • Heading to $activeHospitalName",
                        color = CrimsonRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
