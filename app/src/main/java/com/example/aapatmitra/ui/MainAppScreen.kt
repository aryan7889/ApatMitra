package com.example.aapatmitra.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.aapatmitra.DriverActivity
import com.example.aapatmitra.model.*
import com.example.aapatmitra.ui.components.*
import com.example.aapatmitra.ui.theme.*
import com.example.aapatmitra.viewmodel.AapatMitraViewModel

@Composable
fun MainAppScreen(
    viewModel: AapatMitraViewModel
) {
    val context = LocalContext.current
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val currentLang by viewModel.currentLang.collectAsStateWithLifecycle()
    val appRole by viewModel.appRole.collectAsStateWithLifecycle()
    val activeDriver by viewModel.activeDriver.collectAsStateWithLifecycle()
    val allDrivers by viewModel.allDrivers.collectAsStateWithLifecycle()
    val activeEmergencyBroadcast by viewModel.activeEmergencyBroadcast.collectAsStateWithLifecycle()

    val activeNavTab by viewModel.activeNavTab.collectAsStateWithLifecycle()
    val transportMode by viewModel.transportMode.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val familyMembers by viewModel.familyMembers.collectAsStateWithLifecycle()
    val activePatient by viewModel.activePatient.collectAsStateWithLifecycle()
    val selectedHospital by viewModel.selectedHospital.collectAsStateWithLifecycle()
    val pickupAddress by viewModel.pickupAddress.collectAsStateWithLifecycle()
    val hospitalsList by viewModel.hospitalsList.collectAsStateWithLifecycle()
    val hospitalRadiusFilter by viewModel.hospitalRadiusFilter.collectAsStateWithLifecycle()
    val ambulancesList by viewModel.ambulancesList.collectAsStateWithLifecycle()
    val insurances by viewModel.insurances.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val angelContacts by viewModel.angelContacts.collectAsStateWithLifecycle()

    val dispatchStatus by viewModel.dispatchStatus.collectAsStateWithLifecycle()
    val isEmergencyActive by viewModel.isEmergencyActive.collectAsStateWithLifecycle()
    val activeAmbulance by viewModel.activeAmbulance.collectAsStateWithLifecycle()
    val searchRadiusKm by viewModel.searchRadiusKm.collectAsStateWithLifecycle()
    val currentTierIndex by viewModel.currentTierIndex.collectAsStateWithLifecycle()
    val countdownSeconds by viewModel.countdownSeconds.collectAsStateWithLifecycle()
    val isFastDemoMode by viewModel.isFastDemoMode.collectAsStateWithLifecycle()
    val isPatientPickedUp by viewModel.isPatientPickedUp.collectAsStateWithLifecycle()
    val isStalled by viewModel.isStalled.collectAsStateWithLifecycle()
    val routeProgressPercent by viewModel.routeProgressPercent.collectAsStateWithLifecycle()
    val remainingEtaMinutes by viewModel.remainingEtaMinutes.collectAsStateWithLifecycle()
    val remainingDistanceKm by viewModel.remainingDistanceKm.collectAsStateWithLifecycle()
    val hospitalFormSubmitted by viewModel.hospitalFormSubmitted.collectAsStateWithLifecycle()
    val hospitalFormData by viewModel.hospitalFormData.collectAsStateWithLifecycle()
    val nonEmergencyBookings by viewModel.nonEmergencyBookings.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val deviceLocation by viewModel.deviceLocation.collectAsStateWithLifecycle()
    val pendingAngelRequests by viewModel.pendingAngelRequests.collectAsStateWithLifecycle()
    val registeredUsers by viewModel.registeredUsers.collectAsStateWithLifecycle()

    val isAngelModalOpen by viewModel.isAngelModalOpen.collectAsStateWithLifecycle()
    val isAngelAssistanceModalOpen by viewModel.isAngelAssistanceModalOpen.collectAsStateWithLifecycle()
    val activeAngelForAssistance by viewModel.activeAngelForAssistance.collectAsStateWithLifecycle()
    val isInsuranceVaultOpen by viewModel.isInsuranceVaultOpen.collectAsStateWithLifecycle()
    val isInsuranceChatOpen by viewModel.isInsuranceChatOpen.collectAsStateWithLifecycle()
    val isMedicalReportOpen by viewModel.isMedicalReportOpen.collectAsStateWithLifecycle()
    val isHospitalAdmissionModalOpen by viewModel.isHospitalAdmissionModalOpen.collectAsStateWithLifecycle()
    val isDriverCallModalOpen by viewModel.isDriverCallModalOpen.collectAsStateWithLifecycle()
    val isLanguagePickerOpen by viewModel.isLanguagePickerOpen.collectAsStateWithLifecycle()
    val isHospitalPickerOpen by viewModel.isHospitalPickerOpen.collectAsStateWithLifecycle()
    val isLiveChatOpen by viewModel.isLiveChatOpen.collectAsStateWithLifecycle()
    val isDriverPatientTriageOpen by viewModel.isDriverPatientTriageOpen.collectAsStateWithLifecycle()

    val verifyingPolicyId by viewModel.verifyingPolicyId.collectAsStateWithLifecycle()
    val verificationCertificatePolicy by viewModel.verificationCertificatePolicy.collectAsStateWithLifecycle()

    // 2. Show Login / Signup Screen at first if not logged in
    if (!isLoggedIn) {
        LoginScreen(
            currentLang = currentLang,
            onLoginWithCredentials = { phone, password, callback ->
                viewModel.loginWithPhoneAndPassword(phone, password, callback)
            },
            onSearchPhoneInDatabase = { phone, callback ->
                viewModel.searchPersonByPhone(phone, callback)
            },
            onRegisterCompleteUser = { name, phone, password, email, age, gender, bloodGroup, address, latitude, longitude, allergies, chronicConditions, emergencyNotes, familyList, angelList, insuranceList ->
                viewModel.registerComprehensiveUser(
                    name = name,
                    phone = phone,
                    password = password,
                    email = email,
                    age = age,
                    gender = gender,
                    bloodGroup = bloodGroup,
                    address = address,
                    latitude = latitude,
                    longitude = longitude,
                    allergies = allergies,
                    chronicConditions = chronicConditions,
                    emergencyNotes = emergencyNotes,
                    familyList = familyList,
                    angelList = angelList,
                    insuranceList = insuranceList
                )
            },
            onOpenDriverApp = {
                context.startActivity(Intent(context, DriverActivity::class.java))
            }
        )
        return
    }

    // 3. Main Authenticated Application - Pure Citizen & Family App
    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            AppHeader(
                currentLang = currentLang,
                isEmergencyActive = isEmergencyActive,
                activeHospitalName = selectedHospital.name,
                pendingAngelRequestsCount = pendingAngelRequests.size,
                onOpenAngelPortal = { viewModel.isAngelModalOpen.value = true },
                onOpenLanguagePicker = { viewModel.isLanguagePickerOpen.value = true }
            )
        },
        bottomBar = {
            BottomNavigationBar(
                currentLang = currentLang,
                activeNavTab = activeNavTab,
                onTabSelected = { tab ->
                    viewModel.setActiveNavTab(tab)
                }
            )
        },
        containerColor = AppLightBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(AppLightBg),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                // ==================== CITIZEN / PATIENT EXPERIENCE ====================
                when (activeNavTab) {
                    "main" -> {
                        val isMissionActive = isEmergencyActive || dispatchStatus in listOf(
                            DispatchStatus.SEARCHING,
                            DispatchStatus.DRIVER_ASSIGNED,
                            DispatchStatus.HOSPITAL_ACCEPTED,
                            DispatchStatus.EN_ROUTE_PICKUP,
                            DispatchStatus.PATIENT_PICKED_UP,
                            DispatchStatus.EN_ROUTE_HOSPITAL,
                            DispatchStatus.ARRIVED_HOSPITAL,
                            DispatchStatus.STALLED_REDISPATCHING
                        )

                        if (!isMissionActive) {
                            if (transportMode == "non-emergency") {
                                NonEmergencyTransportView(
                                    currentLang = currentLang,
                                    activePatient = activePatient,
                                    familyMembers = familyMembers,
                                    bookings = nonEmergencyBookings,
                                    onBookRide = { viewModel.bookNonEmergency(it) },
                                    onCancelBooking = { viewModel.cancelNonEmergencyBooking(it) },
                                    onSwitchToEmergency = { viewModel.setTransportMode("emergency") }
                                )
                            } else {
                                SOSHoldButton(
                                    currentLang = currentLang,
                                    transportMode = transportMode,
                                    onModeChanged = { viewModel.setTransportMode(it) },
                                    activePatient = activePatient,
                                    familyMembers = familyMembers,
                                    onSelectPatient = { viewModel.selectPatient(it) },
                                    selectedHospital = selectedHospital,
                                    onOpenHospitalPicker = { viewModel.isHospitalPickerOpen.value = true },
                                    pickupAddress = pickupAddress,
                                    onUpdateAddress = { viewModel.setPickupAddress(it) },
                                    deviceLocation = deviceLocation,
                                    onRefreshLocation = { viewModel.refreshLocation() },
                                    isFastDemoMode = isFastDemoMode,
                                    onToggleFastDemoMode = { viewModel.toggleFastDemoMode() },
                                    onStartDispatch = { viewModel.startEmergencySearch() },
                                    onOpenFamilyPortal = { viewModel.setActiveNavTab("family") },
                                    pendingAngelRequests = pendingAngelRequests,
                                    onOpenAngelPortal = { viewModel.isAngelModalOpen.value = true }
                                )
                            }
                        } else if (dispatchStatus == DispatchStatus.SEARCHING) {
                            SearchingDispatchView(
                                currentLang = currentLang,
                                selectedHospital = selectedHospital,
                                searchRadiusKm = searchRadiusKm,
                                currentTierIndex = currentTierIndex,
                                countdownSeconds = countdownSeconds,
                                isFastDemoMode = isFastDemoMode,
                                onCancelEmergency = { viewModel.cancelEmergency() }
                            )
                        } else {
                            val resolvedAmbulance = activeAmbulance
                                ?: ambulancesList.firstOrNull()
                                ?: MockData.ambulances[0]

                            LiveAmbulanceTrackerView(
                                currentLang = currentLang,
                                ambulance = resolvedAmbulance,
                                selectedHospital = selectedHospital,
                                activePatient = activePatient,
                                pickupAddress = pickupAddress,
                                routeProgressPercent = routeProgressPercent,
                                remainingEtaMinutes = remainingEtaMinutes,
                                remainingDistanceKm = remainingDistanceKm,
                                isPatientPickedUp = isPatientPickedUp,
                                onConfirmPatientPickup = { viewModel.confirmPatientPickedUp() },
                                isStalled = isStalled,
                                onTriggerStall = { viewModel.triggerStallAndRedispatch() },
                                onOpenDriverCall = { viewModel.isDriverCallModalOpen.value = true },
                                onOpenLiveChat = { viewModel.isLiveChatOpen.value = true },
                                onOpenHospitalForm = { viewModel.isHospitalAdmissionModalOpen.value = true },
                                onOpenInsuranceChat = { viewModel.isInsuranceChatOpen.value = true },
                                onOpenMedicalReports = { viewModel.isMedicalReportOpen.value = true },
                                onCancelEmergency = { viewModel.cancelEmergency() },
                                hospitalFormSubmitted = hospitalFormSubmitted
                            )
                        }
                    }
                    "family" -> {
                        FamilyPortalView(
                            currentLang = currentLang,
                            familyMembers = familyMembers,
                            activePatient = activePatient,
                            onSelectPatientForEmergency = { member ->
                                viewModel.selectPatient(member)
                                viewModel.setActiveNavTab("main")
                            },
                            onSaveMember = { viewModel.addFamilyMember(it) },
                            onDeleteMember = { viewModel.deleteFamilyMember(it) },
                            onAddReport = { report, ownerId -> viewModel.addMedicalReport(report, ownerId) },
                            onDeleteReport = { viewModel.deleteMedicalReport(it) },
                            onUploadReportPdf = { /* mock upload */ }
                        )
                    }
                    "profile" -> {
                        ProfileVaultView(
                            userProfile = userProfile,
                            insurances = insurances,
                            reports = reports,
                            angelContacts = angelContacts,
                            onOpenInsuranceVault = { viewModel.isInsuranceVaultOpen.value = true },
                            onOpenReportsVault = { viewModel.isMedicalReportOpen.value = true },
                            onOpenAngelPortal = { viewModel.isAngelModalOpen.value = true },
                            onVerifyPolicy = { viewModel.verifyInsurancePolicy(it) },
                            onVerifyAllInsurances = { viewModel.verifyAllInsurancePolicies() },
                            onUpdateLocation = { address, lat, lng ->
                                viewModel.updateUserLocation(address, lat, lng)
                            },
                            onLogout = { viewModel.logout() },
                            onSwitchToDriverRole = {
                                context.startActivity(Intent(context, DriverActivity::class.java))
                            }
                        )
                    }
                }
            }
        }
    }

    // Modal Dialogs
    if (isHospitalPickerOpen) {
        HospitalPickerDialog(
            hospitals = hospitalsList,
            selectedHospital = selectedHospital,
            currentRadiusKm = hospitalRadiusFilter,
            onSelectRadius = { viewModel.setHospitalRadiusFilter(it) },
            onSelectHospital = { viewModel.setSelectedHospital(it) },
            onDismiss = { viewModel.isHospitalPickerOpen.value = false }
        )
    }

    if (isLanguagePickerOpen) {
        LanguagePickerDialog(
            onSelectLanguage = { viewModel.setLanguage(it) },
            onDismiss = { viewModel.isLanguagePickerOpen.value = false }
        )
    }

    if (isAngelModalOpen) {
        AngelGuardianDialog(
            angelContacts = angelContacts,
            pendingAngelRequests = pendingAngelRequests,
            registeredUsers = registeredUsers,
            onDismiss = { viewModel.isAngelModalOpen.value = false },
            onSendAngelRequest = { nameOrPhone, relation, callback ->
                viewModel.sendAngelRequest(nameOrPhone, relation, callback)
            },
            onAcceptRequest = { req ->
                viewModel.acceptAngelRequest(req)
            },
            onDeclineRequest = { req ->
                viewModel.declineAngelRequest(req)
            },
            onUpdatePermissions = { angelId, viewLoc, trackAmb, viewHosp, subAssist ->
                viewModel.updateAngelPermissions(angelId, viewLoc, trackAmb, viewHosp, subAssist)
            },
            onUpdateContact = { updated ->
                viewModel.updateAngelContact(updated)
            },
            onRemoveContact = { viewModel.removeAngelContact(it) },
            onOpenAssistanceForm = { angel ->
                viewModel.openAngelAssistance(angel)
            },
            onSimulateIncomingRequest = {
                viewModel.simulateIncomingAngelRequest()
            }
        )
    }

    if (isAngelAssistanceModalOpen && activeAngelForAssistance != null) {
        AngelAssistanceDialog(
            angel = activeAngelForAssistance!!,
            patientName = activePatient?.name ?: userProfile.name,
            patientPhone = activePatient?.phone ?: userProfile.phone,
            pickupAddress = pickupAddress,
            hospitalName = selectedHospital.name,
            onDismiss = {
                viewModel.isAngelAssistanceModalOpen.value = false
                viewModel.activeAngelForAssistance.value = null
            },
            onSubmitAssistance = { angelId, status, notes ->
                viewModel.submitAngelAssistance(angelId, status, notes)
            }
        )
    }

    if (isInsuranceVaultOpen) {
        InsuranceVaultDialog(
            insurances = insurances,
            verifyingPolicyId = verifyingPolicyId,
            onVerifyPolicy = { viewModel.verifyInsurancePolicy(it) },
            onVerifyAll = { viewModel.verifyAllInsurancePolicies() },
            onDismiss = { viewModel.isInsuranceVaultOpen.value = false },
            onOpenChatbot = { viewModel.isInsuranceChatOpen.value = true }
        )
    }

    if (verificationCertificatePolicy != null) {
        InsuranceAuthenticityDialog(
            policy = verificationCertificatePolicy!!,
            onDismiss = { viewModel.dismissVerificationCertificate() }
        )
    }

    if (isInsuranceChatOpen) {
        InsuranceChatbotDialog(
            messages = chatMessages,
            onSendMessage = { viewModel.sendChatMessage(it) },
            onDismiss = { viewModel.isInsuranceChatOpen.value = false }
        )
    }

    // Encrypted Real-time Responder Live Chat
    if (isLiveChatOpen) {
        LiveEmergencyChatDialog(
            messages = chatMessages,
            currentSenderRole = if (appRole == AppRole.DRIVER) "driver" else "patient",
            recipientName = if (appRole == AppRole.DRIVER) (activePatient?.name ?: "Patient") else (activeAmbulance?.driverName ?: "Ambulance EMT"),
            onSendMessage = { viewModel.sendChatMessage(it) },
            onDismiss = { viewModel.isLiveChatOpen.value = false }
        )
    }

    // Paramedic Triage & Medical Records Vault Sheet
    if (isDriverPatientTriageOpen) {
        DriverPatientTriageDialog(
            patient = activePatient,
            hospitalFormData = hospitalFormData,
            onDismiss = { viewModel.isDriverPatientTriageOpen.value = false }
        )
    }

    if (isMedicalReportOpen) {
        MedicalReportDialog(
            reports = reports,
            onDismiss = { viewModel.isMedicalReportOpen.value = false },
            onAddReport = { report -> viewModel.addMedicalReport(report, activePatient?.id ?: "") }
        )
    }

    if (isDriverCallModalOpen && activeAmbulance != null) {
        DriverCallDialog(
            ambulance = activeAmbulance!!,
            onEndCall = { viewModel.isDriverCallModalOpen.value = false }
        )
    }

    if (isHospitalAdmissionModalOpen) {
        HospitalPreAdmissionDialog(
            initialData = hospitalFormData,
            onDismiss = { viewModel.isHospitalAdmissionModalOpen.value = false },
            onSubmit = { viewModel.submitHospitalForm(it) },
            availableInsurances = insurances,
            availableReports = reports
        )
    }
}
