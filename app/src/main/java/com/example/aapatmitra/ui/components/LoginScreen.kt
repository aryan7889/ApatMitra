package com.example.aapatmitra.ui.components

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aapatmitra.data.location.LocationHelper
import com.example.aapatmitra.data.location.LocationState
import com.example.aapatmitra.model.AngelContact
import com.example.aapatmitra.model.FamilyMember
import com.example.aapatmitra.model.InsurancePolicy
import com.example.aapatmitra.model.Language
import com.example.aapatmitra.ui.theme.*
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun LoginScreen(
    currentLang: Language,
    onLoginWithCredentials: (phone: String, password: String, onResult: (Boolean, String?) -> Unit) -> Unit,
    onSearchPhoneInDatabase: (phone: String, onResult: (FamilyMember?) -> Unit) -> Unit,
    onRegisterCompleteUser: (
        name: String,
        phone: String,
        password: String,
        email: String,
        age: Int,
        gender: String,
        bloodGroup: String,
        address: String,
        latitude: Double,
        longitude: Double,
        allergies: String,
        chronicConditions: String,
        emergencyNotes: String,
        familyList: List<FamilyMember>,
        angelList: List<AngelContact>,
        insuranceList: List<InsurancePolicy>
    ) -> Unit,
    onOpenDriverApp: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var authMode by remember { mutableStateOf("login") } // "login" or "signup"
    var signupStep by remember { mutableStateOf(1) } // 1: Credentials, 2: Health, 3: Family, 4: Angels, 5: Insurance

    // Sign in state
    var loginPhone by remember { mutableStateOf("+91 98765 43210") }
    var loginPassword by remember { mutableStateOf("1234") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var loginErrorMessage by remember { mutableStateOf<String?>(null) }
    var isLoggingIn by remember { mutableStateOf(false) }

    // Step 1: Credentials
    var regName by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }

    // Step 2: Health Profile & Real GPS Location
    var regAge by remember { mutableStateOf("34") }
    var regGender by remember { mutableStateOf("Male") }
    var regBloodGroup by remember { mutableStateOf("O+") }
    var regAddress by remember { mutableStateOf("Flat 402, Lotus Towers, Golf Course Road, Sector 54, Gurugram") }
    var regLat by remember { mutableDoubleStateOf(28.4595) }
    var regLng by remember { mutableDoubleStateOf(77.0725) }
    var regIsRealGps by remember { mutableStateOf(false) }
    var isLocatingGps by remember { mutableStateOf(false) }
    var gpsStatusMessage by remember { mutableStateOf<String?>(null) }
    var regAllergies by remember { mutableStateOf("None") }
    var regChronicConditions by remember { mutableStateOf("None") }
    var regEmergencyNotes by remember { mutableStateOf("Standard priority") }

    // Step 3: Family Circle State
    val familyMembersList = remember {
        mutableStateListOf(
            FamilyMember(
                id = "fam_seed_1",
                name = "Priya Sharma",
                relation = "Spouse",
                age = 32,
                gender = "Female",
                phone = "+91 98111 22334",
                bloodGroup = "B+",
                address = "Flat 402, Lotus Towers, Gurugram",
                allergies = listOf("Penicillin"),
                isDefaultPatient = false,
                avatarColor = "rose"
            )
        )
    }
    var phoneSearchQuery by remember { mutableStateOf("") }
    var isSearchingPhone by remember { mutableStateOf(false) }
    var searchStatusMessage by remember { mutableStateOf<String?>(null) }
    var foundFamilySearchResult by remember { mutableStateOf<FamilyMember?>(null) }

    // Manual Add Family Member Modal
    var showManualAddFamilyDialog by remember { mutableStateOf(false) }
    var manualFamName by remember { mutableStateOf("") }
    var manualFamRelation by remember { mutableStateOf("Father") }
    var manualFamAge by remember { mutableStateOf("62") }
    var manualFamGender by remember { mutableStateOf("Male") }
    var manualFamPhone by remember { mutableStateOf("") }
    var manualFamBloodGroup by remember { mutableStateOf("O+") }
    var manualFamAllergies by remember { mutableStateOf("") }

    // Step 4: Angel Contacts State
    val angelContactsList = remember {
        mutableStateListOf(
            AngelContact(
                id = "angel_seed_1",
                name = "Dr. Sameer Verma",
                relation = "Family Physician",
                phone = "+91 98765 00112",
                notifyOnEmergency = true,
                lastAlertStatus = "Connected"
            ),
            AngelContact(
                id = "angel_seed_2",
                name = "Kavita Sharma",
                relation = "Sister",
                phone = "+91 99887 76655",
                notifyOnEmergency = true,
                lastAlertStatus = "Connected"
            )
        )
    }
    var showAddAngelDialog by remember { mutableStateOf(false) }
    var newAngelName by remember { mutableStateOf("") }
    var newAngelRelation by remember { mutableStateOf("Friend") }
    var newAngelPhone by remember { mutableStateOf("") }

    // Step 5: Cashless Health Insurance
    var insProvider by remember { mutableStateOf("Star Health Insurance") }
    var insPolicyNumber by remember { mutableStateOf("SH-2026-88192-IND") }
    var insSumInsured by remember { mutableStateOf("₹ 15,00,000") }
    var insCoverageType by remember { mutableStateOf("Cashless") }

    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    val insuranceProviders = listOf("Star Health Insurance", "HDFC ERGO", "Care Health Insurance", "Niva Bupa", "ICICI Lombard", "Max Bupa")

    val lightFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFF0F172A),
        unfocusedTextColor = Color(0xFF0F172A),
        focusedLabelColor = Color(0xFF0284C7),
        unfocusedLabelColor = Color(0xFF64748B),
        focusedBorderColor = Color(0xFF0284C7),
        unfocusedBorderColor = Color(0xFFCBD5E1),
        focusedLeadingIconColor = Color(0xFF0284C7),
        unfocusedLeadingIconColor = Color(0xFF64748B)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppLightBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // App Emblem — flat, minimal mark instead of a gradient/heavy-border badge
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(CrimsonRed),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Emergency,
                    contentDescription = "AapatMitra Logo",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "AapatMitra",
                color = Color(0xFF0F172A),
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.2.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Emergency SOS & Local Room Database",
                color = Color(0xFF64748B),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Quick Driver / Pilot Mode Shortcut for Testing on Phone 2
            if (onOpenDriverApp != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenDriverApp)
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .testTag("driver_app_login_shortcut_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Driver App",
                        tint = Color(0xFF0284C7),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Driver / Pilot Partner Mode",
                        color = Color(0xFF0284C7),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Auth Mode Toggle (Sign In vs Create Account)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF1F5F9))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (authMode == "login") CrimsonRed else Color.Transparent)
                        .clickable {
                            authMode = "login"
                            loginErrorMessage = null
                        }
                        .padding(vertical = 10.dp)
                        .testTag("tab_login"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Sign In (लॉग इन)",
                        color = if (authMode == "login") Color.White else Color(0xFF64748B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (authMode == "signup") Color(0xFF0284C7) else Color.Transparent)
                        .clickable {
                            authMode = "signup"
                            signupStep = 1
                            loginErrorMessage = null
                        }
                        .padding(vertical = 10.dp)
                        .testTag("tab_signup"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Create Account (नया खाता)",
                        color = if (authMode == "signup") Color.White else Color(0xFF64748B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (authMode == "login") {
                // ==================== SIGN IN VIEW ====================
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Login to Your Account",
                            color = Color(0xFF0F172A),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Enter your registered phone number and password to access your health vault and SOS services.",
                            color = Color(0xFF64748B),
                            fontSize = 12.sp
                        )

                        // Demo Quick Login Card
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    loginPhone = "+91 98765 43210"
                                    loginPassword = "1234"
                                    isLoggingIn = true
                                    loginErrorMessage = null
                                    onLoginWithCredentials(loginPhone, loginPassword) { success, err ->
                                        isLoggingIn = false
                                        if (!success) {
                                            loginErrorMessage = err
                                        }
                                    }
                                }
                                .testTag("demo_quick_login_card"),
                            color = Color(0xFFF0FDF4),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF059669),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Verified Citizen Account (1-Tap Fast Fill)",
                                            color = Color(0xFF059669),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Rahul Sharma • +91 98765 43210 (Pass: 1234)",
                                        color = Color(0xFF0F172A),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    tint = Color(0xFF059669)
                                )
                            }
                        }

                        // Phone Number
                        OutlinedTextField(
                            value = loginPhone,
                            onValueChange = { loginPhone = it },
                            label = { Text("Mobile Phone Number") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_phone_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = lightFieldColors,
                            singleLine = true
                        )

                        // Password
                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                    Icon(
                                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle password visibility",
                                        tint = Color(0xFF64748B)
                                    )
                                }
                            },
                            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = lightFieldColors,
                            singleLine = true
                        )

                        if (loginErrorMessage != null) {
                            Surface(
                                color = Color(0xFFFEE2E2),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ErrorOutline,
                                        contentDescription = null,
                                        tint = CrimsonRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = loginErrorMessage ?: "",
                                        color = CrimsonDark,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (loginPhone.isBlank() || loginPassword.isBlank()) {
                                    loginErrorMessage = "Please enter both mobile number and password"
                                } else {
                                    isLoggingIn = true
                                    loginErrorMessage = null
                                    onLoginWithCredentials(loginPhone, loginPassword) { success, err ->
                                        isLoggingIn = false
                                        if (!success) {
                                            loginErrorMessage = err
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("login_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isLoggingIn
                        ) {
                            if (isLoggingIn) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Default.Login, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Sign In with Room Database",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(
                                onClick = {
                                    authMode = "signup"
                                    signupStep = 1
                                }
                            ) {
                                Text(
                                    text = "Don't have an account? Create New Account",
                                    color = Color(0xFF0284C7),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            } else {
                // ==================== MULTI-STEP REGISTRATION WIZARD ====================
                // Step Indicator Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Account", "Health", "Family", "Angels", "Insurance").forEachIndexed { idx, label ->
                        val stepNum = idx + 1
                        val isDone = stepNum < signupStep
                        val isCurrent = stepNum == signupStep

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        isCurrent -> Color(0xFF0284C7)
                                        isDone -> Color(0xFF059669)
                                        else -> Color(0xFFEEF1F5)
                                    }
                                )
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${stepNum}. $label",
                                color = if (isCurrent || isDone) Color.White else Color(0xFF64748B),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (signupStep) {
                            // STEP 1: Account Credentials
                            1 -> {
                                Text(
                                    text = "Step 1: Account Credentials",
                                    color = Color(0xFF0F172A),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Create your phone number and password for on-device database authentication.",
                                    color = Color(0xFF64748B),
                                    fontSize = 12.sp
                                )

                                OutlinedTextField(
                                    value = regName,
                                    onValueChange = { regName = it },
                                    label = { Text("Full Name *") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                    modifier = Modifier.fillMaxWidth().testTag("reg_name_input"),
                                    colors = lightFieldColors,
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = regPhone,
                                    onValueChange = { regPhone = it },
                                    label = { Text("Mobile Phone Number *") },
                                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                    modifier = Modifier.fillMaxWidth().testTag("reg_phone_input"),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = lightFieldColors,
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = regPassword,
                                    onValueChange = { regPassword = it },
                                    label = { Text("Create Password *") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                    modifier = Modifier.fillMaxWidth().testTag("reg_password_input"),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    visualTransformation = PasswordVisualTransformation(),
                                    colors = lightFieldColors,
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = regConfirmPassword,
                                    onValueChange = { regConfirmPassword = it },
                                    label = { Text("Confirm Password *") },
                                    leadingIcon = { Icon(Icons.Default.LockReset, contentDescription = null) },
                                    modifier = Modifier.fillMaxWidth().testTag("reg_confirm_password_input"),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    visualTransformation = PasswordVisualTransformation(),
                                    colors = lightFieldColors,
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = regEmail,
                                    onValueChange = { regEmail = it },
                                    label = { Text("Email ID (For TPA Claims)") },
                                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                                    modifier = Modifier.fillMaxWidth(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    colors = lightFieldColors,
                                    singleLine = true
                                )

                                Button(
                                    onClick = {
                                        if (regName.isBlank() || regPhone.isBlank() || regPassword.isBlank()) {
                                            loginErrorMessage = "Please fill in Name, Phone, and Password"
                                        } else if (regPassword != regConfirmPassword) {
                                            loginErrorMessage = "Passwords do not match"
                                        } else {
                                            loginErrorMessage = null
                                            signupStep = 2
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "Next: Personal Health Profile ->",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // STEP 2: Personal Health Profile
                            2 -> {
                                Text(
                                    text = "Step 2: Personal Health Profile",
                                    color = Color(0xFF0F172A),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Critical clinical data shared with emergency triage and paramedic pilots.",
                                    color = Color(0xFF64748B),
                                    fontSize = 12.sp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = regAge,
                                        onValueChange = { regAge = it },
                                        label = { Text("Age") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = lightFieldColors,
                                        singleLine = true
                                    )

                                    Column(modifier = Modifier.weight(2f)) {
                                        Text(text = "Gender:", color = Color(0xFF64748B), fontSize = 11.sp)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            listOf("Male", "Female", "Other").forEach { g ->
                                                val isSel = regGender == g
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (isSel) CrimsonRed else Color(0xFFF1F5F9))
                                                        .clickable { regGender = g }
                                                        .padding(vertical = 10.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(text = g, color = if (isSel) Color.White else Color(0xFF0F172A), fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Blood Group Picker
                                Column {
                                    Text(text = "Blood Group (Critical):", color = Color(0xFF64748B), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        bloodGroups.take(4).forEach { bg ->
                                            val isSel = regBloodGroup == bg
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSel) CrimsonRed else Color(0xFFF1F5F9))
                                                    .clickable { regBloodGroup = bg }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = bg, color = if (isSel) Color.White else Color(0xFF0F172A), fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        bloodGroups.drop(4).forEach { bg ->
                                            val isSel = regBloodGroup == bg
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSel) CrimsonRed else Color(0xFFF1F5F9))
                                                    .clickable { regBloodGroup = bg }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = bg, color = if (isSel) Color.White else Color(0xFF0F172A), fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                                            }
                                        }
                                    }
                                }

                                // Home / Pickup Location & Real Device GPS Section
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFF8FAFC),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Place,
                                                    contentDescription = null,
                                                    tint = CrimsonRed,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Home / Pickup Location *",
                                                    color = Color(0xFF0F172A),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    isLocatingGps = true
                                                    gpsStatusMessage = "Detecting GPS location..."
                                                    coroutineScope.launch {
                                                        val loc = LocationHelper.getCurrentLocation(context)
                                                        isLocatingGps = false
                                                        regLat = loc.latitude
                                                        regLng = loc.longitude
                                                        regIsRealGps = loc.isRealGps
                                                        if (loc.isRealGps) {
                                                            regAddress = loc.address
                                                            gpsStatusMessage = "GPS coordinates locked"
                                                        } else {
                                                            gpsStatusMessage = loc.errorMessage ?: "GPS unavailable, please enter address manually"
                                                        }
                                                    }
                                                },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    contentColor = Color(0xFF0284C7)
                                                ),
                                                modifier = Modifier.testTag("use_current_location_gps_btn")
                                            ) {
                                                if (isLocatingGps) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(14.dp),
                                                        strokeWidth = 2.dp,
                                                        color = Color(0xFF0284C7)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Locating...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Default.MyLocation,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Use GPS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        // GPS Status Pill / Coordinate Display
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (regIsRealGps) Color(0xFFDCFCE7) else Color(0xFFF1F5F9)
                                            ) {
                                                Text(
                                                    text = if (regIsRealGps) "● Real GPS Active" else "● Lat: ${String.format(Locale.US, "%.4f", regLat)}, Lng: ${String.format(Locale.US, "%.4f", regLng)}",
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    color = if (regIsRealGps) Color(0xFF059669) else Color(0xFF64748B),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            if (gpsStatusMessage != null) {
                                                Text(
                                                    text = gpsStatusMessage ?: "",
                                                    color = if (regIsRealGps) Color(0xFF059669) else Color(0xFFB45309),
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }

                                        OutlinedTextField(
                                            value = regAddress,
                                            onValueChange = { regAddress = it },
                                            placeholder = { Text("Enter door/flat, building, street, area, city...") },
                                            modifier = Modifier.fillMaxWidth().testTag("reg_address_input"),
                                            colors = lightFieldColors,
                                            maxLines = 2
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = regAllergies,
                                    onValueChange = { regAllergies = it },
                                    label = { Text("Known Allergies (e.g. Penicillin, Dust)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = lightFieldColors,
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = regChronicConditions,
                                    onValueChange = { regChronicConditions = it },
                                    label = { Text("Chronic Conditions (e.g. Hypertension, Asthma)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = lightFieldColors,
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = regEmergencyNotes,
                                    onValueChange = { regEmergencyNotes = it },
                                    label = { Text("Emergency Notes (e.g. Inhaler standby)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = lightFieldColors,
                                    singleLine = true
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { signupStep = 1 },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Back", color = Color(0xFF0F172A))
                                    }

                                    Button(
                                        onClick = {
                                            if (regAddress.isBlank()) {
                                                loginErrorMessage = "Please enter emergency home address"
                                            } else {
                                                loginErrorMessage = null
                                                signupStep = 3
                                            }
                                        },
                                        modifier = Modifier.weight(2f).height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Next: Family Members ->", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // STEP 3: Family Members (Phone Search + Create New)
                            3 -> {
                                Text(
                                    text = "Step 3: Family Circle",
                                    color = Color(0xFF0F172A),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Find registered family members by phone number or create new member profiles.",
                                    color = Color(0xFF64748B),
                                    fontSize = 12.sp
                                )

                                // Phone Search Bar
                                Surface(
                                    color = Color(0xFFF8FAFC),
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "🔍 Search Member by Phone Number:",
                                            color = Color(0xFF0284C7),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = phoneSearchQuery,
                                                onValueChange = {
                                                    phoneSearchQuery = it
                                                    searchStatusMessage = null
                                                    foundFamilySearchResult = null
                                                },
                                                placeholder = { Text("e.g. 9876543210") },
                                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                                modifier = Modifier.weight(1f),
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                                colors = lightFieldColors,
                                                singleLine = true
                                            )

                                            Button(
                                                onClick = {
                                                    if (phoneSearchQuery.isBlank()) {
                                                        searchStatusMessage = "Please enter a phone number"
                                                    } else {
                                                        isSearchingPhone = true
                                                        onSearchPhoneInDatabase(phoneSearchQuery) { match ->
                                                            isSearchingPhone = false
                                                            if (match != null) {
                                                                foundFamilySearchResult = match
                                                                searchStatusMessage = "Match Found in Database!"
                                                            } else {
                                                                foundFamilySearchResult = null
                                                                searchStatusMessage = "No existing profile for +91 $phoneSearchQuery. You can create a new record below."
                                                            }
                                                        }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                if (isSearchingPhone) {
                                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                                } else {
                                                    Text("Search", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            }
                                        }

                                        if (foundFamilySearchResult != null) {
                                            val found = foundFamilySearchResult!!
                                            Surface(
                                                color = Color(0xFFECFDF5),
                                                shape = RoundedCornerShape(8.dp),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF059669))
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(text = "✓ ${found.name} (${found.bloodGroup})", color = Color(0xFF065F46), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text(text = "Phone: ${found.phone} • Age: ${found.age}", color = Color(0xFF047857), fontSize = 11.sp)
                                                    }
                                                    Button(
                                                        onClick = {
                                                            if (!familyMembersList.any { it.phone == found.phone }) {
                                                                familyMembersList.add(found)
                                                            }
                                                            foundFamilySearchResult = null
                                                            phoneSearchQuery = ""
                                                            searchStatusMessage = "Added ${found.name} to Family Circle!"
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                                    ) {
                                                        Text("+ Link to Circle", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        } else if (searchStatusMessage != null) {
                                            Text(
                                                text = searchStatusMessage ?: "",
                                                color = if (searchStatusMessage!!.startsWith("No")) Color(0xFFD97706) else Color(0xFF059669),
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }

                                // Manual Add Button
                                OutlinedButton(
                                    onClick = {
                                        manualFamPhone = phoneSearchQuery
                                        showManualAddFamilyDialog = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color(0xFF0284C7))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("+ Add New Family Member Manually", color = Color(0xFF0284C7), fontSize = 12.sp)
                                }

                                // Display Added Family Members
                                if (familyMembersList.isNotEmpty()) {
                                    Text(text = "Added Family Circle (${familyMembersList.size}):", color = Color(0xFF64748B), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    familyMembersList.forEach { member ->
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            color = Color(0xFFF1F5F9),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(text = "${member.name} (${member.relation})", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text(text = "Blood: ${member.bloodGroup} • Phone: ${member.phone}", color = Color(0xFF64748B), fontSize = 11.sp)
                                                }
                                                IconButton(
                                                    onClick = { familyMembersList.remove(member) }
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = CrimsonRed, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { signupStep = 2 },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Back", color = Color(0xFF0F172A))
                                    }

                                    Button(
                                        onClick = { signupStep = 4 },
                                        modifier = Modifier.weight(2f).height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Next: Angel Contacts ->", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // STEP 4: Angel Guardian Contacts
                            4 -> {
                                Text(
                                    text = "Step 4: Angel Guardian Contacts",
                                    color = Color(0xFF0F172A),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Emergency contacts who will receive automated SOS alerts with your live telemetry.",
                                    color = Color(0xFF64748B),
                                    fontSize = 12.sp
                                )

                                angelContactsList.forEach { angel ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Color(0xFFF1F5F9),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(text = "${angel.name} (${angel.relation})", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(text = "Phone: ${angel.phone} • 24/7 SOS Alert Enabled", color = Color(0xFF059669), fontSize = 11.sp)
                                            }
                                            IconButton(
                                                onClick = { angelContactsList.remove(angel) }
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = CrimsonRed, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = { showAddAngelDialog = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF0284C7))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("+ Add Another Angel Contact", color = Color(0xFF0284C7), fontSize = 12.sp)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { signupStep = 3 },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Back", color = Color(0xFF0F172A))
                                    }

                                    Button(
                                        onClick = { signupStep = 5 },
                                        modifier = Modifier.weight(2f).height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Next: Insurance Vault ->", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // STEP 5: Cashless Health Insurance & Finish
                            5 -> {
                                Text(
                                    text = "Step 5: Cashless Health Insurance",
                                    color = Color(0xFF0F172A),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Pre-authorization details for zero-deposit hospital emergency admissions.",
                                    color = Color(0xFF64748B),
                                    fontSize = 12.sp
                                )

                                Column {
                                    Text(text = "Insurance Provider:", color = Color(0xFF64748B), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        insuranceProviders.forEach { prov ->
                                            val isSel = insProvider == prov
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSel) Color(0xFF0284C7) else Color(0xFFF1F5F9))
                                                    .clickable { insProvider = prov }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(text = prov, color = if (isSel) Color.White else Color(0xFF0F172A), fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = insPolicyNumber,
                                        onValueChange = { insPolicyNumber = it },
                                        label = { Text("Policy Number") },
                                        modifier = Modifier.weight(1.2f),
                                        colors = lightFieldColors,
                                        singleLine = true
                                    )

                                    OutlinedTextField(
                                        value = insSumInsured,
                                        onValueChange = { insSumInsured = it },
                                        label = { Text("Sum Insured") },
                                        modifier = Modifier.weight(1f),
                                        colors = lightFieldColors,
                                        singleLine = true
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { signupStep = 4 },
                                        modifier = Modifier.weight(1f).height(50.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Back", color = Color(0xFF0F172A))
                                    }

                                    Button(
                                        onClick = {
                                            val createdInsurances = if (insPolicyNumber.isNotBlank()) {
                                                listOf(
                                                    InsurancePolicy(
                                                        id = "ins-${System.currentTimeMillis()}",
                                                        provider = insProvider,
                                                        policyNumber = insPolicyNumber,
                                                        policyHolder = regName.ifBlank { "User" },
                                                        sumInsured = insSumInsured,
                                                        expiryDate = "2027-12-31",
                                                        isVerified = true,
                                                        verificationCode = "VRF-IRDAI-OK-${(1000..9999).random()}",
                                                        tpaDeskPhone = "1800-425-2255",
                                                        coverageType = insCoverageType,
                                                        networkHospitals = listOf("Max Super Speciality Hospital", "Fortis Memorial Research Institute", "Medanta The Medicity", "Apollo Multi-Speciality"),
                                                        notes = "Cashless Pre-Authorized"
                                                    )
                                                )
                                            } else emptyList()

                                            onRegisterCompleteUser(
                                                regName,
                                                regPhone,
                                                regPassword,
                                                regEmail,
                                                regAge.toIntOrNull() ?: 32,
                                                regGender,
                                                regBloodGroup,
                                                regAddress,
                                                regLat,
                                                regLng,
                                                regAllergies,
                                                regChronicConditions,
                                                regEmergencyNotes,
                                                familyMembersList.toList(),
                                                angelContactsList.toList(),
                                                createdInsurances
                                            )
                                        },
                                        modifier = Modifier.weight(2f).height(50.dp).testTag("finish_registration_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Save & Enter App", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    }
                                }
                            }
                        }

                        if (loginErrorMessage != null) {
                            Text(
                                text = loginErrorMessage ?: "",
                                color = CrimsonRed,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Security Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Encrypted On-Device Room SQLite Database",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Add Family Member Manually Dialog
        if (showManualAddFamilyDialog) {
            AlertDialog(
                onDismissRequest = { showManualAddFamilyDialog = false },
                title = { Text("Add Family Member Profile", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = manualFamName,
                            onValueChange = { manualFamName = it },
                            label = { Text("Full Name *") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = lightFieldColors
                        )
                        OutlinedTextField(
                            value = manualFamRelation,
                            onValueChange = { manualFamRelation = it },
                            label = { Text("Relation (Spouse, Child, Parent, etc.)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = lightFieldColors
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = manualFamAge,
                                onValueChange = { manualFamAge = it },
                                label = { Text("Age") },
                                modifier = Modifier.weight(1f),
                                colors = lightFieldColors
                            )
                            OutlinedTextField(
                                value = manualFamBloodGroup,
                                onValueChange = { manualFamBloodGroup = it },
                                label = { Text("Blood Group") },
                                modifier = Modifier.weight(1f),
                                colors = lightFieldColors
                            )
                        }
                        OutlinedTextField(
                            value = manualFamPhone,
                            onValueChange = { manualFamPhone = it },
                            label = { Text("Phone Number") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = lightFieldColors
                        )
                        OutlinedTextField(
                            value = manualFamAllergies,
                            onValueChange = { manualFamAllergies = it },
                            label = { Text("Known Allergies") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = lightFieldColors
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (manualFamName.isNotBlank()) {
                                familyMembersList.add(
                                    FamilyMember(
                                        id = "fam_manual_${System.currentTimeMillis()}",
                                        name = manualFamName.trim(),
                                        relation = manualFamRelation.trim(),
                                        age = manualFamAge.toIntOrNull() ?: 30,
                                        gender = manualFamGender,
                                        phone = manualFamPhone.trim(),
                                        bloodGroup = manualFamBloodGroup.trim(),
                                        address = regAddress,
                                        allergies = if (manualFamAllergies.isNotBlank()) manualFamAllergies.split(",").map { it.trim() } else emptyList(),
                                        isDefaultPatient = false,
                                        avatarColor = "purple"
                                    )
                                )
                                manualFamName = ""
                                manualFamPhone = ""
                                showManualAddFamilyDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                    ) {
                        Text("Add Member", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showManualAddFamilyDialog = false }) {
                        Text("Cancel", color = Color(0xFF64748B))
                    }
                },
                containerColor = Color.White
            )
        }

        // Add Angel Contact Dialog
        if (showAddAngelDialog) {
            AlertDialog(
                onDismissRequest = { showAddAngelDialog = false },
                title = { Text("Add Angel Guardian Contact", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newAngelName,
                            onValueChange = { newAngelName = it },
                            label = { Text("Guardian Name *") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = lightFieldColors
                        )
                        OutlinedTextField(
                            value = newAngelRelation,
                            onValueChange = { newAngelRelation = it },
                            label = { Text("Relation (e.g. Brother, Friend, Doctor)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = lightFieldColors
                        )
                        OutlinedTextField(
                            value = newAngelPhone,
                            onValueChange = { newAngelPhone = it },
                            label = { Text("Mobile Phone Number *") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = lightFieldColors
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newAngelName.isNotBlank() && newAngelPhone.isNotBlank()) {
                                angelContactsList.add(
                                    AngelContact(
                                        id = "angel_${System.currentTimeMillis()}",
                                        name = newAngelName.trim(),
                                        relation = newAngelRelation.trim(),
                                        phone = newAngelPhone.trim(),
                                        notifyOnEmergency = true,
                                        lastAlertStatus = "Connected"
                                    )
                                )
                                newAngelName = ""
                                newAngelPhone = ""
                                showAddAngelDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                    ) {
                        Text("Add Angel", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddAngelDialog = false }) {
                        Text("Cancel", color = Color(0xFF64748B))
                    }
                },
                containerColor = Color.White
            )
        }
    }
}
