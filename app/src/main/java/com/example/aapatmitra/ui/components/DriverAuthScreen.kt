package com.example.aapatmitra.ui.components

import android.content.Intent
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aapatmitra.MainActivity
import com.example.aapatmitra.model.DriverProfile
import com.example.aapatmitra.ui.theme.EmergencyRedPrimary

@Composable
fun DriverAuthScreen(
    onLoginWithCredentials: (String, String, (Boolean, String?) -> Unit) -> Unit,
    onRegisterDriver: (String, String, String, String, String, String, String, String, (Boolean, String?) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var isSignUpMode by remember { mutableStateOf(false) }

    // Login Fields
    var loginPhone by remember { mutableStateOf("") }
    var loginPin by remember { mutableStateOf("") }

    // Register Fields
    var regName by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPin by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regVehicleNo by remember { mutableStateOf("") }
    var regVehicleType by remember { mutableStateOf("ALS Intensive Care") }
    var regHospital by remember { mutableStateOf("Max Super Speciality Hospital") }
    var regEquipment by remember { mutableStateOf("Oxygen, Defibrillator, Ventilator, First Aid") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val vehicleTypes = listOf("ALS Intensive Care", "BLS Basic Life Support", "Neonatal ICU Ambulance", "Patient Transport Unit")
    val hospitals = listOf(
        "Max Super Speciality Hospital",
        "Fortis Memorial Research Institute",
        "Medanta - The Medicity",
        "Artemis Hospital",
        "Independent Paramedic Fleet"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 500.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Pilot Logo
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(EmergencyRedPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = "Pilot Logo",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "AapatMitra Pilot",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "EMT & Paramedic Dispatch Console",
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Mode Selector Tabs (Sign In / Register)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFEEF1F5)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    Surface(
                        onClick = { isSignUpMode = false; errorMessage = null },
                        shape = RoundedCornerShape(10.dp),
                        color = if (!isSignUpMode) Color.White else Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "Paramedic Sign In",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (!isSignUpMode) EmergencyRedPrimary else Color(0xFF64748B)
                            )
                        }
                    }
                    Surface(
                        onClick = { isSignUpMode = true; errorMessage = null },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSignUpMode) Color.White else Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "New EMT Registration",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isSignUpMode) EmergencyRedPrimary else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Error, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(errorMessage!!, color = Color(0xFFB91C1C), fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (!isSignUpMode) {
                // SIGN IN FORM
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFEEF1F5))
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Sign in to Active Duty", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
                        
                        OutlinedTextField(
                            value = loginPhone,
                            onValueChange = { loginPhone = it },
                            label = { Text("Driver Mobile Number") },
                            placeholder = { Text("e.g. +91 98765 11223") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF059669)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("driver_login_phone_input")
                        )

                        OutlinedTextField(
                            value = loginPin,
                            onValueChange = { if (it.length <= 6) loginPin = it },
                            label = { Text("Security PIN (4-6 digits)") },
                            placeholder = { Text("••••") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = EmergencyRedPrimary) },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("driver_login_pin_input")
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                if (loginPhone.isBlank() || loginPin.isBlank()) {
                                    errorMessage = "Please enter both mobile number and security PIN."
                                } else {
                                    isLoading = true
                                    errorMessage = null
                                    onLoginWithCredentials(loginPhone.trim(), loginPin.trim()) { success, err ->
                                        isLoading = false
                                        if (!success) {
                                            errorMessage = err ?: "Login failed. Please verify credentials."
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("driver_login_submit_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRedPrimary),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            } else {
                                Text("LOG IN TO DRIVER FLEET", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }
                }
            } else {
                // REGISTRATION FORM
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFEEF1F5))
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Register EMT Ambulance Profile", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))

                        OutlinedTextField(
                            value = regName,
                            onValueChange = { regName = it },
                            label = { Text("Full Name (EMT / Paramedic) *") },
                            placeholder = { Text("e.g. Paramedic Rajesh Kumar") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0284C7)) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = regPhone,
                            onValueChange = { regPhone = it },
                            label = { Text("Mobile Phone Number *") },
                            placeholder = { Text("e.g. +91 98111 22334") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF059669)) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = regPin,
                            onValueChange = { if (it.length <= 6) regPin = it },
                            label = { Text("Create 4-Digit PIN *") },
                            placeholder = { Text("e.g. 1234") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = EmergencyRedPrimary) },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = regEmail,
                            onValueChange = { regEmail = it },
                            label = { Text("Email Address") },
                            placeholder = { Text("e.g. rajesh.emt@hospital.org") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF64748B)) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = regVehicleNo,
                            onValueChange = { regVehicleNo = it },
                            label = { Text("Ambulance Vehicle Number *") },
                            placeholder = { Text("e.g. HR-26-EM-4512") },
                            leadingIcon = { Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color(0xFFD97706)) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Vehicle Type Dropdown
                        var typeExpanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = regVehicleType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Vehicle Classification") },
                                trailingIcon = { IconButton(onClick = { typeExpanded = true }) { Icon(Icons.Default.ArrowDropDown, contentDescription = null) } },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                                vehicleTypes.forEach { t ->
                                    DropdownMenuItem(
                                        text = { Text(t) },
                                        onClick = { regVehicleType = t; typeExpanded = false }
                                    )
                                }
                            }
                        }

                        // Hospital Dropdown
                        var hospExpanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = regHospital,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Hospital / Fleet Affiliation") },
                                trailingIcon = { IconButton(onClick = { hospExpanded = true }) { Icon(Icons.Default.ArrowDropDown, contentDescription = null) } },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            DropdownMenu(expanded = hospExpanded, onDismissRequest = { hospExpanded = false }) {
                                hospitals.forEach { h ->
                                    DropdownMenuItem(
                                        text = { Text(h) },
                                        onClick = { regHospital = h; hospExpanded = false }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = regEquipment,
                            onValueChange = { regEquipment = it },
                            label = { Text("Onboard Equipment & Capabilities") },
                            placeholder = { Text("e.g. Oxygen, Defibrillator, Ventilator") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                if (regName.isBlank() || regPhone.isBlank() || regPin.isBlank()) {
                                    errorMessage = "Please fill in all required fields (Name, Phone, PIN)."
                                } else {
                                    isLoading = true
                                    errorMessage = null
                                    onRegisterDriver(
                                        regName.trim(),
                                        regPhone.trim(),
                                        regPin.trim(),
                                        regEmail.trim(),
                                        regVehicleNo.trim().ifBlank { "HR-26-ALS-${(1000..9999).random()}" },
                                        regVehicleType,
                                        regHospital,
                                        regEquipment
                                    ) { success, err ->
                                        isLoading = false
                                        if (!success) {
                                            errorMessage = err ?: "Registration failed."
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                            } else {
                                Text("REGISTER & GO ON-DUTY", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Switch to Citizen App Option
            OutlinedButton(
                onClick = {
                    context.startActivity(Intent(context, MainActivity::class.java))
                },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Return to Citizen & Family App", color = Color(0xFF0F172A), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
