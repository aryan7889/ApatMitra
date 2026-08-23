package com.example.aapatmitra.ui.components

import androidx.compose.material3.Slider
import androidx.compose.material3.RadioButton

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.aapatmitra.data.entity.UserAccountEntity
import com.example.aapatmitra.model.*
import com.example.aapatmitra.ui.theme.*

@Composable
fun HospitalPickerDialog(
    hospitals: List<Hospital>,
    selectedHospital: Hospital,
    currentRadiusKm: Double? = null,
    onSelectRadius: (Double?) -> Unit = {},
    onSelectHospital: (Hospital) -> Unit,
    onDismiss: () -> Unit
) {
    val radiusOptions = listOf(
        Pair("All Noida", null),
        Pair("5 km", 5.0),
        Pair("10 km", 10.0),
        Pair("15 km", 15.0),
        Pair("25 km", 25.0)
    )

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // Dialog Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Destination Hospital Network",
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "Curated Noida hospitals sorted dynamically by GPS distance",
                            color = Color(0xFF64748B),
                            fontSize = 11.5.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                    }
                }

                HorizontalDivider(color = Color(0xFFEEF1F5), modifier = Modifier.padding(vertical = 8.dp))

                // Radius Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    radiusOptions.forEach { (label, radiusValue) ->
                        val isSelected = currentRadiusKm == radiusValue
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectRadius(radiusValue) },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF0284C7),
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFFF1F5F9),
                                labelColor = Color(0xFF334155)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) Color(0xFF0284C7) else Color(0xFFCBD5E1)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (hospitals.isEmpty()) {
                    // Empty state when no hospitals match configured radius
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFEF2F2)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.LocationOff,
                                    contentDescription = null,
                                    tint = CrimsonRed,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "No nearby hospitals found",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF0F172A),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "No verified hospital database records within ${currentRadiusKm?.toInt() ?: 0} km of current location.",
                                fontSize = 12.5.sp,
                                color = Color(0xFF64748B),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = { onSelectRadius(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.ZoomOutMap, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Expand Radius (Show All Noida)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(hospitals) { h ->
                            val isSelected = h.id == selectedHospital.id
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectHospital(h)
                                        onDismiss()
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFFF0F9FF) else Color(0xFFFAFAFA)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    if (isSelected) 1.5.dp else 1.dp,
                                    if (isSelected) Color(0xFF0284C7) else Color(0xFFEEF1F5)
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) Color(0xFF0284C7) else Color(0xFFFEE2E2)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.LocalHospital,
                                                    contentDescription = null,
                                                    tint = if (isSelected) Color.White else CrimsonRed,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = h.name,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0F172A),
                                                    fontSize = 14.sp
                                                )
                                                Text(
                                                    text = h.hospitalType,
                                                    color = Color(0xFF64748B),
                                                    fontSize = 11.5.sp
                                                )
                                            }
                                        }

                                        // Distance Tag
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) Color(0xFF0284C7) else Color(0xFFEEF1F5)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.NearMe,
                                                    contentDescription = null,
                                                    tint = if (isSelected) Color.White else Color(0xFF334155),
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "${h.distanceKm} km",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    color = if (isSelected) Color.White else Color(0xFF334155)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Address
                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(
                                            Icons.Default.Place,
                                            contentDescription = null,
                                            tint = Color(0xFF94A3B8),
                                            modifier = Modifier.size(14.dp).padding(top = 1.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = h.address,
                                            color = Color(0xFF475569),
                                            fontSize = 11.5.sp,
                                            lineHeight = 15.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Badges: Emergency Availability, 24x7, Contact Phone
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (h.emergencyAvailable) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFFDCFCE7),
                                                border = BorderStroke(1.dp, Color(0xFF86EFAC))
                                            ) {
                                                Text(
                                                    text = "🚨 Emergency Ready",
                                                    color = Color(0xFF166534),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        if (h.is24x7) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFFEFF6FF),
                                                border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                                            ) {
                                                Text(
                                                    text = "🕒 24x7 Open",
                                                    color = Color(0xFF1E40AF),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        if (h.phone.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFFF1F5F9)
                                            ) {
                                                Text(
                                                    text = "📞 ${h.phone}",
                                                    color = Color(0xFF475569),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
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
}

@Composable
fun LanguagePickerDialog(
    onSelectLanguage: (Language) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5)),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Select Language (भाषा चुनें)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
                Spacer(modifier = Modifier.height(12.dp))
                Language.entries.forEach { lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLanguage(lang); onDismiss() }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(lang.flag, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(lang.nativeName, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            Text(lang.label, color = Color(0xFF64748B), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AngelGuardianDialog(
    angelContacts: List<AngelContact>,
    pendingAngelRequests: List<AngelRequest> = emptyList(),
    registeredUsers: List<UserAccountEntity> = emptyList(),
    onDismiss: () -> Unit,
    onSendAngelRequest: (nameOrPhone: String, relation: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onAcceptRequest: (AngelRequest) -> Unit,
    onDeclineRequest: (AngelRequest) -> Unit,
    onUpdatePermissions: (angelId: String, viewLoc: Boolean, trackAmb: Boolean, viewHosp: Boolean, subAssist: Boolean) -> Unit,
    onUpdateContact: (AngelContact) -> Unit,
    onRemoveContact: (String) -> Unit,
    onOpenAssistanceForm: (AngelContact) -> Unit,
    onSimulateIncomingRequest: (() -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var customRelation by remember { mutableStateOf("Family / Guardian") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isSuccessMessage by remember { mutableStateOf(false) }
    var isSendingInvite by remember { mutableStateOf(false) }

    var expandedAngelPermissionsId by remember { mutableStateOf<String?>(null) }
    var showManualEntry by remember { mutableStateOf(false) }
    var manualName by remember { mutableStateOf("") }
    var manualPhone by remember { mutableStateOf("") }

    // Fallback sample contacts if local DB is initializing
    val displayDirectory = remember(registeredUsers, searchQuery, selectedCategory) {
        val baseList = if (registeredUsers.isNotEmpty()) {
            registeredUsers
        } else {
            listOf(
                UserAccountEntity(phone = "+91 98112 34567", name = "Aniket Goyal", password = "123", email = "aniket@gmail.com", age = 26, gender = "Male", bloodGroup = "B+", address = "Flat 502, DLF Phase 5, Gurugram", latitude = 28.4500, longitude = 77.0800, allergies = "None", chronicConditions = "None", emergencyNotes = "Brother & Emergency Contact", isLoggedIn = false),
                UserAccountEntity(phone = "+91 98765 11223", name = "Priya Sharma", password = "123", email = "priya.s@gmail.com", age = 29, gender = "Female", bloodGroup = "O+", address = "Sector 43, Golf Course Road, Gurugram", latitude = 28.4600, longitude = 77.0900, allergies = "Dust", chronicConditions = "None", emergencyNotes = "Sister & Primary Caregiver", isLoggedIn = false),
                UserAccountEntity(phone = "+91 98765 43210", name = "Rahul Sharma", password = "123", email = "rahul.sharma@gmail.com", age = 32, gender = "Male", bloodGroup = "O+", address = "Flat 402, Lotus Towers, Golf Course Road, Gurugram", latitude = 28.4595, longitude = 77.0725, allergies = "Penicillin", chronicConditions = "Mild Asthma", emergencyNotes = "Household Primary User", isLoggedIn = false),
                UserAccountEntity(phone = "+91 98234 56789", name = "Dr. Sameer Verma", password = "123", email = "dr.verma@fortis.in", age = 45, gender = "Male", bloodGroup = "A+", address = "Consultant Cardiologist, Fortis Hospital, Gurugram", latitude = 28.4520, longitude = 77.0700, allergies = "None", chronicConditions = "None", emergencyNotes = "Family Physician & Cardiologist", isLoggedIn = false),
                UserAccountEntity(phone = "+91 99887 76655", name = "Amit Patel (Neighbor)", password = "123", email = "amit.patel@gmail.com", age = 38, gender = "Male", bloodGroup = "B+", address = "Flat 403, Lotus Towers, Golf Course Road, Gurugram", latitude = 28.4596, longitude = 77.0726, allergies = "None", chronicConditions = "None", emergencyNotes = "Next Door Neighbor (2 mins away)", isLoggedIn = false),
                UserAccountEntity(phone = "+91 97112 88990", name = "Neha Kapoor", password = "123", email = "neha.k@gmail.com", age = 27, gender = "Female", bloodGroup = "AB+", address = "Sector 56, Gurugram", latitude = 28.4300, longitude = 77.1000, allergies = "Peanuts", chronicConditions = "None", emergencyNotes = "Cousin & EMT Volunteer", isLoggedIn = false)
            )
        }

        baseList.filter { user ->
            val matchesQuery = searchQuery.isBlank() ||
                    user.name.contains(searchQuery, ignoreCase = true) ||
                    user.phone.replace(" ", "").contains(searchQuery.replace(" ", "").replace("+91", "")) ||
                    user.emergencyNotes.contains(searchQuery, ignoreCase = true) ||
                    user.address.contains(searchQuery, ignoreCase = true)

            val matchesCategory = when (selectedCategory) {
                "Family" -> user.emergencyNotes.contains("Sister", ignoreCase = true) || user.emergencyNotes.contains("Brother", ignoreCase = true) || user.emergencyNotes.contains("Cousin", ignoreCase = true) || user.emergencyNotes.contains("Family", ignoreCase = true) || user.emergencyNotes.contains("Primary", ignoreCase = true)
                "Doctors" -> user.name.contains("Dr.", ignoreCase = true) || user.emergencyNotes.contains("Physician", ignoreCase = true) || user.emergencyNotes.contains("Doctor", ignoreCase = true) || user.emergencyNotes.contains("Cardiologist", ignoreCase = true)
                "Neighbors" -> user.emergencyNotes.contains("Neighbor", ignoreCase = true) || user.name.contains("Neighbor", ignoreCase = true)
                else -> true
            }

            matchesQuery && matchesCategory
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.94f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // Header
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
                                .background(Color(0xFFEDE9FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Emergency Angel Network", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF0F172A))
                                if (pendingAngelRequests.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = Color(0xFFC026D3),
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "${pendingAngelRequests.size} NEW",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text("Real-time Guardian Angels & First Responders (आपदा मित्र)", color = Color(0xFF64748B), fontSize = 11.sp)
                        }
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B)) }
                }

                HorizontalDivider(color = Color(0xFFEEF1F5), modifier = Modifier.padding(vertical = 8.dp))

                // Scrollable Content
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // ==========================================
                    // SECTION 1: INCOMING PENDING ANGEL REQUESTS
                    // ==========================================
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (pendingAngelRequests.isNotEmpty()) Color(0xFFFDF4FF) else Color(0xFFF8FAFC)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.5.dp,
                                if (pendingAngelRequests.isNotEmpty()) Color(0xFFE879F9) else Color(0xFFEEF1F5)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (pendingAngelRequests.isNotEmpty()) Icons.Default.NotificationImportant else Icons.Default.Inbox,
                                            contentDescription = null,
                                            tint = if (pendingAngelRequests.isNotEmpty()) Color(0xFFC026D3) else Color(0xFF64748B),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Incoming Angel Requests (${pendingAngelRequests.size})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (pendingAngelRequests.isNotEmpty()) Color(0xFF86198F) else Color(0xFF334155)
                                        )
                                    }

                                    if (onSimulateIncomingRequest != null) {
                                        Surface(
                                            color = Color(0xFFEDE9FE),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.clickable { onSimulateIncomingRequest() }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("Test Request", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
                                            }
                                        }
                                    }
                                }

                                if (pendingAngelRequests.isEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "No pending invitations right now. When another user adds you as their Angel, invitations will arrive here instantly with Accept / Decline controls.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    pendingAngelRequests.forEach { req ->
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color.White),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFFF5D0FE)),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .padding(10.dp)
                                                    .fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(36.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(0xFFF3E8FF)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = req.senderName.take(1).uppercase(),
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF7C3AED),
                                                            fontSize = 15.sp
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column {
                                                        Text(req.senderName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                                        Text("📞 ${req.senderPhone}", fontSize = 11.sp, color = Color(0xFF475569))
                                                        Text("Role: ${req.relation}", fontSize = 10.5.sp, color = Color(0xFF7C3AED), fontWeight = FontWeight.Medium)
                                                    }
                                                }

                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Button(
                                                        onClick = { onAcceptRequest(req) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                        modifier = Modifier.height(32.dp),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Text("Accept", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                    OutlinedButton(
                                                        onClick = { onDeclineRequest(req) },
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                        modifier = Modifier.height(32.dp),
                                                        shape = RoundedCornerShape(8.dp),
                                                        border = BorderStroke(1.dp, Color(0xFFEF4444))
                                                    ) {
                                                        Text("Decline", fontSize = 11.sp, color = CrimsonRed)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ==========================================
                    // SECTION 2: ACTIVE & CONNECTED ANGELS
                    // ==========================================
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Connected Angels (${angelContacts.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                            Text("Auto-notified in SOS", fontSize = 11.sp, color = Color(0xFF059669), fontWeight = FontWeight.SemiBold)
                        }
                    }

                    if (angelContacts.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                                    .border(1.dp, Color(0xFFEEF1F5), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("No Angels Connected Yet", fontWeight = FontWeight.Bold, color = Color(0xFF334155), fontSize = 12.5.sp)
                                    Text("Select from your synced phone contacts or search by name below to link Angels.", color = Color(0xFF64748B), fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                }
                            }
                        }
                    } else {
                        items(angelContacts) { angel ->
                            val isPending = angel.status == "PENDING"
                            val isDeclined = angel.status == "DECLINED"
                            val isExpanded = expandedAngelPermissionsId == angel.id

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isPending) Color(0xFFFFFBEB) else if (isDeclined) Color(0xFFFEF2F2) else Color(0xFFF8FAFC)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (angel.lastAlertStatus == "acknowledged") Color(0xFF059669) else if (angel.lastAlertStatus == "opened") Color(0xFF0284C7) else Color(0xFFEEF1F5))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(angel.name, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 13.5.sp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    color = if (isPending) Color(0xFFFEF3C7) else if (isDeclined) Color(0xFFFEE2E2) else Color(0xFFEDE9FE),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (isPending) "PENDING ACCEPTANCE" else if (isDeclined) "DECLINED" else angel.relation,
                                                        color = if (isPending) Color(0xFFB45309) else if (isDeclined) CrimsonRed else Color(0xFF7C3AED),
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text("📞 ${angel.phone} • ⚡ Emergency Alerts Active", color = Color(0xFF475569), fontSize = 11.sp)
                                            if (!angel.assistanceNotes.isNullOrBlank()) {
                                                Spacer(modifier = Modifier.height(3.dp))
                                                Text("📝 Assistance: ${angel.assistanceNotes}", color = Color(0xFF0284C7), fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
                                            }
                                        }
                                        Row {
                                            IconButton(
                                                onClick = { expandedAngelPermissionsId = if (isExpanded) null else angel.id },
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    if (isExpanded) Icons.Default.ExpandLess else Icons.Default.Tune,
                                                    contentDescription = "Permissions",
                                                    tint = Color(0xFF7C3AED),
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onRemoveContact(angel.id) },
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = CrimsonRed, modifier = Modifier.size(17.dp))
                                            }
                                        }
                                    }

                                    // Granular Permissions Accordion
                                    if (isExpanded) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        HorizontalDivider(color = Color(0xFFEEF1F5))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Angel Emergency Permissions:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF475569))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Live GPS Location Access", fontSize = 10.5.sp, color = Color(0xFF334155))
                                            Switch(
                                                checked = angel.canViewLocation,
                                                onCheckedChange = {
                                                    onUpdatePermissions(angel.id, it, angel.canTrackAmbulance, angel.canViewHospital, angel.canSubmitAssistance)
                                                },
                                                modifier = Modifier.scale(0.65f)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Ambulance Radar & Route", fontSize = 10.5.sp, color = Color(0xFF334155))
                                            Switch(
                                                checked = angel.canTrackAmbulance,
                                                onCheckedChange = {
                                                    onUpdatePermissions(angel.id, angel.canViewLocation, it, angel.canViewHospital, angel.canSubmitAssistance)
                                                },
                                                modifier = Modifier.scale(0.65f)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Hospital Coordination Access", fontSize = 10.5.sp, color = Color(0xFF334155))
                                            Switch(
                                                checked = angel.canSubmitAssistance,
                                                onCheckedChange = {
                                                    onUpdatePermissions(angel.id, angel.canViewLocation, angel.canTrackAmbulance, angel.canViewHospital, it)
                                                },
                                                modifier = Modifier.scale(0.65f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (angel.lastAlertStatus == "idle") "Alert: Standby" else "Alert: ${angel.lastAlertStatus.uppercase()} (${angel.lastAlertTime ?: "Recent"})",
                                            fontSize = 10.sp,
                                            color = if (angel.lastAlertStatus == "acknowledged") Color(0xFF059669) else if (angel.lastAlertStatus == "opened") Color(0xFF0284C7) else Color(0xFF64748B),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        OutlinedButton(
                                            onClick = { onOpenAssistanceForm(angel) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(26.dp),
                                            border = BorderStroke(1.dp, Color(0xFF7C3AED))
                                        ) {
                                            Text("Assistance Form", fontSize = 10.sp, color = Color(0xFF7C3AED), fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // =========================================================
                    // SECTION 3: SYNCED CONTACTS & NAME-BASED SEARCH DIRECTORY
                    // =========================================================
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Contacts, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "📇 Phone Contacts & AapatMitra Network",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                }
                                TextButton(
                                    onClick = { showManualEntry = !showManualEntry },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = if (showManualEntry) "Show Contacts" else "+ Custom Entry",
                                        fontSize = 11.sp,
                                        color = Color(0xFF7C3AED),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "Search by Name or Phone (No need to memorize numbers). Tap to connect in 1-click.",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    // Search Field
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search by name (e.g., Aniket, Priya, Dr. Sameer, Mom)...", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF7C3AED),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )
                    }

                    // Filter Chips (All, Family, Doctors, Neighbors)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("All", "Family", "Doctors", "Neighbors").forEach { cat ->
                                val isSelected = selectedCategory == cat
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFEDE9FE),
                                        selectedLabelColor = Color(0xFF7C3AED)
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = if (isSelected) Color(0xFF7C3AED) else Color(0xFFEEF1F5)
                                    ),
                                    modifier = Modifier.height(30.dp)
                                )
                            }
                        }
                    }

                    // Manual Entry Panel if toggled
                    if (showManualEntry) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Enter Custom Contact Details:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF334155))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = manualName,
                                            onValueChange = { manualName = it },
                                            placeholder = { Text("Full Name", fontSize = 11.5.sp) },
                                            shape = RoundedCornerShape(8.dp),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = manualPhone,
                                            onValueChange = { manualPhone = it },
                                            placeholder = { Text("+91 Mobile No.", fontSize = 11.5.sp) },
                                            shape = RoundedCornerShape(8.dp),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = customRelation,
                                        onValueChange = { customRelation = it },
                                        placeholder = { Text("Relation (e.g., Brother, Neighbor, Friend)", fontSize = 11.5.sp) },
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = {
                                            val queryInput = manualPhone.ifBlank { manualName }
                                            if (queryInput.isNotBlank()) {
                                                isSendingInvite = true
                                                statusMessage = null
                                                onSendAngelRequest(queryInput, customRelation) { success, msg ->
                                                    isSendingInvite = false
                                                    isSuccessMessage = success
                                                    statusMessage = msg
                                                    if (success) {
                                                        manualName = ""
                                                        manualPhone = ""
                                                        showManualEntry = false
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().height(38.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                        shape = RoundedCornerShape(8.dp),
                                        enabled = !isSendingInvite
                                    ) {
                                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Send Angel Invitation", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Filtered Contacts List (Name-based Search & 1-tap invite)
                    if (displayDirectory.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("No matching contacts found for '$searchQuery'", fontSize = 12.sp, color = Color(0xFF64748B))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = {
                                            isSendingInvite = true
                                            statusMessage = null
                                            onSendAngelRequest(searchQuery, "Family / Guardian") { success, msg ->
                                                isSendingInvite = false
                                                isSuccessMessage = success
                                                statusMessage = msg
                                                if (success) searchQuery = ""
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("Invite '$searchQuery' as Angel", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        items(displayDirectory) { user ->
                            val cleanUserPhone = user.phone.replace(" ", "").replace("+91", "")
                            val isAlreadyConnected = angelContacts.any {
                                it.phone.replace(" ", "").replace("+91", "") == cleanUserPhone && it.status == "ACTIVE"
                            }
                            val isPendingInvite = angelContacts.any {
                                it.phone.replace(" ", "").replace("+91", "") == cleanUserPhone && it.status == "PENDING"
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isAlreadyConnected) Color(0xFFF0FDF4) else if (isPendingInvite) Color(0xFFFFFBEB) else Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isAlreadyConnected) Color(0xFF86EFAC) else if (isPendingInvite) Color(0xFFFDE68A) else Color(0xFFEEF1F5)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (user.name.contains("Dr.")) Color(0xFFE0F2FE)
                                                    else Color(0xFFEDE9FE)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = user.name.take(1).uppercase(),
                                                fontWeight = FontWeight.Bold,
                                                color = if (user.name.contains("Dr.")) Color(0xFF0284C7) else Color(0xFF7C3AED),
                                                fontSize = 15.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                                if (user.bloodGroup.isNotBlank()) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Surface(color = Color(0xFFFEE2E2), shape = RoundedCornerShape(4.dp)) {
                                                        Text(
                                                            text = user.bloodGroup,
                                                            color = CrimsonRed,
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Black,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text("📞 ${user.phone}", fontSize = 11.sp, color = Color(0xFF475569))
                                            if (user.emergencyNotes.isNotBlank()) {
                                                Text(user.emergencyNotes, fontSize = 10.5.sp, color = Color(0xFF64748B), maxLines = 1)
                                            }
                                        }
                                    }

                                    // Action button
                                    if (isAlreadyConnected) {
                                        Surface(
                                            color = Color(0xFFDCFCE7),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("Connected", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF059669))
                                            }
                                        }
                                    } else if (isPendingInvite) {
                                        Surface(
                                            color = Color(0xFFFEF3C7),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("Pending", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                                            }
                                        }
                                    } else {
                                        Button(
                                            onClick = {
                                                isSendingInvite = true
                                                statusMessage = null
                                                val relationTag = when {
                                                    user.emergencyNotes.contains("Sister", ignoreCase = true) -> "Sister"
                                                    user.emergencyNotes.contains("Brother", ignoreCase = true) -> "Brother"
                                                    user.emergencyNotes.contains("Physician", ignoreCase = true) || user.name.contains("Dr.", ignoreCase = true) -> "Doctor"
                                                    user.emergencyNotes.contains("Neighbor", ignoreCase = true) -> "Neighbor"
                                                    else -> "Emergency Guardian"
                                                }
                                                onSendAngelRequest(user.phone, relationTag) { success, msg ->
                                                    isSendingInvite = false
                                                    isSuccessMessage = success
                                                    statusMessage = msg
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(30.dp),
                                            enabled = !isSendingInvite
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text("Connect", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Status Message Footer
                if (statusMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = if (isSuccessMessage) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (isSuccessMessage) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = if (isSuccessMessage) Color(0xFF059669) else CrimsonRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = statusMessage!!,
                                fontSize = 11.sp,
                                color = if (isSuccessMessage) Color(0xFF059669) else CrimsonRed,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AngelAssistanceDialog(
    angel: AngelContact,
    patientName: String,
    patientPhone: String,
    pickupAddress: String,
    hospitalName: String,
    onDismiss: () -> Unit,
    onSubmitAssistance: (String, String, String) -> Unit
) {
    val statusOptions = listOf(
        "En Route to Patient Location",
        "At Scene Supporting Patient",
        "Contacting Hospital ER Desk",
        "Arranging Cashless / Insurance Docs",
        "Coordinating with Local Police / Traffic",
        "Patient Handed Over to Paramedics"
    )

    var selectedStatus by remember { mutableStateOf(statusOptions[0]) }
    var notes by remember { mutableStateOf(angel.assistanceNotes ?: "") }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(Color(0xFFEDE9FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Angel Emergency Assistance Form", fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFF0F172A))
                            Text("Guardian: ${angel.name} (${angel.relation})", color = Color(0xFF7C3AED), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B)) }
                }
                HorizontalDivider(color = Color(0xFFEEF1F5), modifier = Modifier.padding(vertical = 8.dp))

                // Live Emergency Details Summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFFECACA))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("🚨 ACTIVE SOS DETAILS", fontWeight = FontWeight.Black, fontSize = 11.sp, color = CrimsonRed)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("👤 Patient: $patientName (📞 $patientPhone)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                        Text("📍 GPS Pickup: $pickupAddress", fontSize = 12.sp, color = Color(0xFF475569))
                        Text("🏥 Route: $hospitalName Emergency Trauma", fontSize = 12.sp, color = Color(0xFF475569))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Select Your Assistance Action / Status:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(statusOptions) { status ->
                        val isSelected = status == selectedStatus
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedStatus = status },
                            colors = CardDefaults.cardColors(containerColor = if (isSelected) Color(0xFFEDE9FE) else Color(0xFFF8FAFC)),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isSelected) Color(0xFF7C3AED) else Color(0xFFEEF1F5))
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { selectedStatus = status },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF7C3AED))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(status, fontSize = 12.5.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = Color(0xFF0F172A))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Coordination Notes / Special Instructions", fontSize = 12.sp) },
                    placeholder = { Text("e.g. Reaching in 5 mins with physical insurance card and house keys.", fontSize = 12.sp) },
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        onSubmitAssistance(angel.id, selectedStatus, notes.ifBlank { selectedStatus })
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Angel Assistance Response", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.5.sp)
                }
            }
        }
    }
}

@Composable
fun InsuranceVaultDialog(
    insurances: List<InsurancePolicy>,
    verifyingPolicyId: String?,
    onVerifyPolicy: (String) -> Unit,
    onVerifyAll: () -> Unit,
    onDismiss: () -> Unit,
    onOpenChatbot: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Insurance & TPA Cashless Vault", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF0F172A))
                        Text("Zero out-of-pocket hospital pre-authorization", color = Color(0xFF059669), fontSize = 11.sp)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B)) }
                }
                HorizontalDivider(color = Color(0xFFEEF1F5), modifier = Modifier.padding(vertical = 8.dp))

                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(insurances) { ins ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = if (ins.isVerified) Color(0xFFF0FDF4) else Color(0xFFFFFBEB)),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (ins.isVerified) Color(0xFF86EFAC) else Color(0xFFFDE68A))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text(ins.provider, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                                        Text("Policy: ${ins.policyNumber}", color = Color(0xFF64748B), fontSize = 12.sp)
                                        Text("Sum Insured: ${ins.sumInsured} • ${ins.coverageType}", color = Color(0xFF0284C7), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    if (ins.isVerified) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDCFCE7)) {
                                            Text("✓ Verified", color = Color(0xFF059669), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                        }
                                    } else {
                                        Button(
                                            onClick = { onVerifyPolicy(ins.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(if (verifyingPolicyId == ins.id) "Verifying..." else "Verify Now", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onOpenChatbot,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Chat with TPA Cashless Desk AI", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun InsuranceAuthenticityDialog(
    policy: InsurancePolicy,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFF86EFAC)),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text("POLICY AUTHENTICATED", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF059669))
                Text("Authorized for instant cashless ER admission", color = Color(0xFF64748B), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(policy.provider, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Text(policy.policyNumber, color = Color(0xFF64748B), fontSize = 12.sp)
                Text("Verification Code: ${policy.verificationCode ?: "VRF-AUTH-OK"}", color = Color(0xFF0284C7), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InsuranceChatbotDialog(
    messages: List<ChatMessage>,
    onSendMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("TPA Cashless Pre-Auth AI", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF0F172A))
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B)) }
                }
                HorizontalDivider(color = Color(0xFFEEF1F5), modifier = Modifier.padding(vertical = 8.dp))
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(messages) { msg ->
                        val isUser = msg.sender == "user"
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = if (isUser) Color(0xFF0284C7) else Color(0xFFF1F5F9))
                            ) {
                                Text(msg.text, modifier = Modifier.padding(10.dp), color = if (isUser) Color.White else Color(0xFF0F172A), fontSize = 13.sp)
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Ask about policy claim, cashless approval...", fontSize = 13.sp, color = Color(0xFF94A3B8)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, color = Color(0xFF0F172A)),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color(0xFF0284C7),
                            unfocusedBorderColor = Color(0xFFCBD5E1)
                        )
                    )
                    IconButton(
                        onClick = {
                            if (textInput.isNotBlank()) {
                                onSendMessage(textInput)
                                textInput = ""
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0284C7))
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun MedicalReportDialog(
    reports: List<MedicalReport>,
    onDismiss: () -> Unit,
    onAddReport: (MedicalReport) -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Card(
            modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Emergency Medical Records", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF0F172A))
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B)) }
                }
                HorizontalDivider(color = Color(0xFFEEF1F5), modifier = Modifier.padding(vertical = 8.dp))
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(reports) { rep ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(rep.title, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), fontSize = 14.sp)
                                Text("${rep.category} • ${rep.doctorOrHospital}", color = Color(0xFF64748B), fontSize = 12.sp)
                                Text(rep.summary, color = Color(0xFF334155), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DriverCallDialog(
    ambulance: Ambulance,
    onEndCall: () -> Unit
) {
    Dialog(onDismissRequest = onEndCall) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Calling Paramedic Lead", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Text(ambulance.driverName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(ambulance.driverPhone, color = Color(0xFF38BDF8), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onEndCall,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("End Call", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DriverCallSimulationDialog(
    patientName: String,
    patientPhone: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Connected with Patient", color = Color(0xFF94A3B8), fontSize = 12.sp)
                Text(patientName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(patientPhone, color = Color(0xFF38BDF8), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("End Call", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PatientTriageBottomSheet(
    request: EmergencyBroadcastRequest,
    hospitalFormData: HospitalFormData,
    onDismiss: () -> Unit
) {
    DriverPatientTriageDialog(
        patient = null,
        hospitalFormData = hospitalFormData,
        onDismiss = onDismiss
    )
}

@Composable
fun HospitalPreAdmissionDialog(
    initialData: HospitalFormData,
    onDismiss: () -> Unit,
    onSubmit: (HospitalFormData) -> Unit,
    availableInsurances: List<InsurancePolicy>,
    availableReports: List<MedicalReport>
) {
    var patientName by remember { mutableStateOf(initialData.patientName.ifBlank { "Rahul Sharma" }) }
    var age by remember { mutableStateOf(initialData.age.takeIf { it > 0 }?.toString() ?: "32") }
    var gender by remember { mutableStateOf(initialData.gender.ifBlank { "Male" }) }
    var bloodGroup by remember { mutableStateOf(initialData.bloodGroup.ifBlank { "O+" }) }
    var primaryComplaint by remember { mutableStateOf(initialData.primaryComplaint.ifBlank { "Severe chest pain and shortness of breath" }) }
    var allergies by remember { mutableStateOf(initialData.allergies.ifBlank { "Penicillin, Sulfa" }) }
    var painScale by remember { mutableStateOf(initialData.painScale.toFloat()) }
    var selectedInsuranceId by remember { mutableStateOf(initialData.selectedInsuranceId.ifBlank { availableInsurances.firstOrNull()?.id ?: "Self Pay" }) }
    var attachedReports by remember { mutableStateOf(initialData.attachedReportIds) }

    Dialog(
        onDismissRequest = onDismiss, 
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = true
        )
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(0.95f).fillMaxHeight(0.9f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
            border = BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFE0F2FE)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("ER Pre-Admission Triage", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color(0xFF0F172A))
                            Text("Fast-track hospital registration", color = Color(0xFF64748B), fontSize = 12.sp)
                        }
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B)) }
                }
                HorizontalDivider(color = Color(0xFFEEF1F5))

                // Scrollable Form
                Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    
                    Text("Patient Details", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7), modifier = Modifier.padding(bottom = -8.dp))
                    OutlinedTextField(
                        value = patientName, onValueChange = { patientName = it },
                        label = { Text("Full Name", fontSize = 12.sp) },
                        shape = RoundedCornerShape(12.dp), singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = age, onValueChange = { age = it },
                            label = { Text("Age", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp), singleLine = true, modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = gender, onValueChange = { gender = it },
                            label = { Text("Gender", fontSize = 12.sp) },
                            shape = RoundedCornerShape(12.dp), singleLine = true, modifier = Modifier.weight(1.5f)
                        )
                        OutlinedTextField(
                            value = bloodGroup, onValueChange = { bloodGroup = it },
                            label = { Text("Blood", fontSize = 12.sp) },
                            shape = RoundedCornerShape(12.dp), singleLine = true, modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    Text("Clinical Triage", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEA580C), modifier = Modifier.padding(bottom = -8.dp))
                    OutlinedTextField(
                        value = primaryComplaint, onValueChange = { primaryComplaint = it },
                        label = { Text("Chief Complaint", fontSize = 12.sp) },
                        shape = RoundedCornerShape(12.dp), minLines = 2, modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = allergies, onValueChange = { allergies = it },
                        label = { Text("Allergies & Medical History", fontSize = 12.sp) },
                        shape = RoundedCornerShape(12.dp), minLines = 2, modifier = Modifier.fillMaxWidth()
                    )
                    
                    Column(modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)).padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Pain Scale", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text("${painScale.toInt()}/10", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                        }
                        androidx.compose.material3.Slider(
                            value = painScale,
                            onValueChange = { painScale = it },
                            valueRange = 0f..10f,
                            steps = 9
                        )
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    Text("Attach Medical Reports", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6), modifier = Modifier.padding(bottom = -8.dp))
                    Column(modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)).padding(12.dp)) {
                        if (availableReports.isEmpty()) {
                            Text("No reports available in vault.", fontSize = 12.sp, color = Color(0xFF64748B))
                        } else {
                            availableReports.forEach { report ->
                                val isChecked = attachedReports.contains(report.id)
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        if (isChecked) attachedReports = attachedReports - report.id
                                        else attachedReports = attachedReports + report.id
                                    }.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    androidx.compose.material3.Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            if (checked) attachedReports = attachedReports + report.id
                                            else attachedReports = attachedReports - report.id
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(report.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("${report.date} • ${report.category}", fontSize = 12.sp, color = Color(0xFF64748B))
                                    }
                                    if (report.pdfUri != null) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF Attached", tint = Color(0xFFDC2626), modifier = Modifier.size(24.dp))
                                    } else {
                                        IconButton(onClick = { /* mock PDF upload */ }, modifier = Modifier.size(24.dp)) {
                                            Icon(Icons.Default.UploadFile, contentDescription = "Upload PDF", tint = Color(0xFF0284C7))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    Text("Insurance & Cashless Pre-Auth", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF059669), modifier = Modifier.padding(bottom = -8.dp))
                    Column(modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)).padding(12.dp)) {
                        availableInsurances.forEach { policy ->
                            Row(modifier = Modifier.fillMaxWidth().clickable { selectedInsuranceId = policy.id }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.RadioButton(
                                    selected = selectedInsuranceId == policy.id, 
                                    onClick = { selectedInsuranceId = policy.id }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(policy.provider, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Policy: ${policy.policyNumber}", fontSize = 12.sp, color = Color(0xFF64748B))
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().clickable { selectedInsuranceId = "Self Pay" }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.RadioButton(
                                selected = selectedInsuranceId == "Self Pay", 
                                onClick = { selectedInsuranceId = "Self Pay" }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Self Pay / Cashless at Hospital", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp)) {
                    Button(
                        onClick = {
                            try {
                                onSubmit(initialData.copy(
                                    patientName = patientName,
                                    age = age.toIntOrNull() ?: 32,
                                    gender = gender,
                                    bloodGroup = bloodGroup,
                                    primaryComplaint = primaryComplaint,
                                    allergies = allergies,
                                    painScale = painScale.toInt(),
                                    selectedInsuranceId = selectedInsuranceId,
                                    attachedReportIds = attachedReports
                                ))
                                onDismiss()
                            } catch (e: Exception) {
                                android.util.Log.e("HospitalForm", "Crash during onSubmit: ${e.message}")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Transmit to ER Desk", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
