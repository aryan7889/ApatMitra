package com.example.aapatmitra.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aapatmitra.data.cloud.CloudDispatcherService
import com.example.aapatmitra.data.cloud.EmergencyAlertNotifier
import com.example.aapatmitra.data.db.AapatMitraDatabase
import com.example.aapatmitra.data.entity.DriverAccountEntity
import com.example.aapatmitra.data.entity.UserAccountEntity
import com.example.aapatmitra.data.entity.UserProfileEntity
import com.example.aapatmitra.data.repository.AapatMitraRepository
import com.example.aapatmitra.data.repository.toModel
import com.example.aapatmitra.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AapatMitraViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AapatMitraDatabase.getDatabase(application)
    private val repository = AapatMitraRepository(
        userAccountDao = db.userAccountDao(),
        userDao = db.userDao(),
        insuranceDao = db.insuranceDao(),
        angelContactDao = db.angelContactDao(),
        angelRequestDao = db.angelRequestDao(),
        familyMemberDao = db.familyMemberDao(),
        nonEmergencyBookingDao = db.nonEmergencyBookingDao(),
        driverAccountDao = db.driverAccountDao(),
        hospitalDao = db.hospitalDao(),
        medicalReportDao = db.medicalReportDao()
    )

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentLang = MutableStateFlow(Language.EN)
    val currentLang: StateFlow<Language> = _currentLang.asStateFlow()

    // Dual-App Role: Citizen/Patient vs Paramedic/Driver Console
    private val _appRole = EmergencyDispatcherHub.appRole
    val appRole: StateFlow<AppRole> = _appRole.asStateFlow()

    private val _isDriverLoggedIn = EmergencyDispatcherHub.isDriverLoggedIn
    val isDriverLoggedIn: StateFlow<Boolean> = _isDriverLoggedIn.asStateFlow()

    // Driver Fleet State
    private val _allDrivers = EmergencyDispatcherHub.allDrivers
    val allDrivers: StateFlow<List<DriverProfile>> = _allDrivers.asStateFlow()

    private val _activeDriver = EmergencyDispatcherHub.activeDriver
    val activeDriver: StateFlow<DriverProfile> = _activeDriver.asStateFlow()

    // Real-Time Emergency Broadcast Request (Shared between User & All Drivers)
    private val _activeEmergencyBroadcast = EmergencyDispatcherHub.activeEmergencyBroadcast
    val activeEmergencyBroadcast: StateFlow<EmergencyBroadcastRequest?> = _activeEmergencyBroadcast.asStateFlow()

    private val _activeNavTab = MutableStateFlow("main") // "main", "family", "angels", "profile"
    val activeNavTab: StateFlow<String> = _activeNavTab.asStateFlow()

    private val _transportMode = MutableStateFlow("emergency") // "emergency", "non-emergency"
    val transportMode: StateFlow<String> = _transportMode.asStateFlow()

    private val _userProfile = MutableStateFlow(MockData.initialUserProfile)
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _familyMembers = MutableStateFlow(MockData.initialFamilyMembers)
    val familyMembers: StateFlow<List<FamilyMember>> = _familyMembers.asStateFlow()

    private val _activePatient = MutableStateFlow<FamilyMember?>(MockData.initialFamilyMembers.firstOrNull { it.isDefaultPatient } ?: MockData.initialFamilyMembers.firstOrNull())
    val activePatient: StateFlow<FamilyMember?> = _activePatient.asStateFlow()

    private val _angelContacts = MutableStateFlow<List<AngelContact>>(emptyList())
    val angelContacts: StateFlow<List<AngelContact>> = _angelContacts.asStateFlow()

    private val _pendingAngelRequests = MutableStateFlow<List<AngelRequest>>(emptyList())
    val pendingAngelRequests: StateFlow<List<AngelRequest>> = _pendingAngelRequests.asStateFlow()

    private val _registeredUsers = MutableStateFlow<List<UserAccountEntity>>(emptyList())
    val registeredUsers: StateFlow<List<UserAccountEntity>> = _registeredUsers.asStateFlow()

    private val _deviceLocation = MutableStateFlow(com.example.aapatmitra.data.location.DeviceLocation(28.4595, 77.0725, "Golf Course Road, Sector 54, Gurugram, Haryana 122002", isRealGps = false))
    val deviceLocation: StateFlow<com.example.aapatmitra.data.location.DeviceLocation> = _deviceLocation.asStateFlow()

    private val _insurances = MutableStateFlow(MockData.initialInsurances)
    val insurances: StateFlow<List<InsurancePolicy>> = _insurances.asStateFlow()

    private val _reports = MutableStateFlow(MockData.initialReports)
    val reports: StateFlow<List<MedicalReport>> = _reports.asStateFlow()

    private val _pickupAddress = MutableStateFlow("Flat 402, Lotus Towers, Golf Course Road, Sector 54, Gurugram")
    val pickupAddress: StateFlow<String> = _pickupAddress.asStateFlow()

    private val _selectedHospital = MutableStateFlow(MockData.hospitals[0])
    val selectedHospital: StateFlow<Hospital> = _selectedHospital.asStateFlow()

    private val _hospitalsList = MutableStateFlow(MockData.hospitals)
    val hospitalsList: StateFlow<List<Hospital>> = _hospitalsList.asStateFlow()

    private val _hospitalRadiusFilter = MutableStateFlow<Double?>(null) // null = all Noida, or 5.0, 10.0, 20.0 km
    val hospitalRadiusFilter: StateFlow<Double?> = _hospitalRadiusFilter.asStateFlow()

    private val _ambulancesList = MutableStateFlow(MockData.ambulances)
    val ambulancesList: StateFlow<List<Ambulance>> = _ambulancesList.asStateFlow()

    // Dispatch & Emergency State
    private val _dispatchStatus = EmergencyDispatcherHub.dispatchStatus
    val dispatchStatus: StateFlow<DispatchStatus> = _dispatchStatus.asStateFlow()

    private val _isEmergencyActive = EmergencyDispatcherHub.isEmergencyActive
    val isEmergencyActive: StateFlow<Boolean> = _isEmergencyActive.asStateFlow()

    private val _activeAmbulance = EmergencyDispatcherHub.activeAmbulance
    val activeAmbulance: StateFlow<Ambulance?> = _activeAmbulance.asStateFlow()

    private val _currentTierIndex = MutableStateFlow(0)
    val currentTierIndex: StateFlow<Int> = _currentTierIndex.asStateFlow()

    private val _searchRadiusKm = MutableStateFlow(2.5)
    val searchRadiusKm: StateFlow<Double> = _searchRadiusKm.asStateFlow()

    private val _countdownSeconds = MutableStateFlow(60)
    val countdownSeconds: StateFlow<Int> = _countdownSeconds.asStateFlow()

    private val _isFastDemoMode = MutableStateFlow(false)
    val isFastDemoMode: StateFlow<Boolean> = _isFastDemoMode.asStateFlow()

    private val _isPatientPickedUp = EmergencyDispatcherHub.isPatientPickedUp
    val isPatientPickedUp: StateFlow<Boolean> = _isPatientPickedUp.asStateFlow()

    private val _isStalled = EmergencyDispatcherHub.isStalled
    val isStalled: StateFlow<Boolean> = _isStalled.asStateFlow()

    private val _routeProgressPercent = EmergencyDispatcherHub.routeProgressPercent
    val routeProgressPercent: StateFlow<Int> = _routeProgressPercent.asStateFlow()

    private val _remainingEtaMinutes = EmergencyDispatcherHub.remainingEtaMinutes
    val remainingEtaMinutes: StateFlow<Int> = _remainingEtaMinutes.asStateFlow()

    private val _remainingDistanceKm = EmergencyDispatcherHub.remainingDistanceKm
    val remainingDistanceKm: StateFlow<Double> = _remainingDistanceKm.asStateFlow()

    private val _hospitalFormSubmitted = EmergencyDispatcherHub.hospitalFormSubmitted
    val hospitalFormSubmitted: StateFlow<Boolean> = _hospitalFormSubmitted.asStateFlow()

    private val _hospitalFormData = EmergencyDispatcherHub.hospitalFormData
    val hospitalFormData: StateFlow<HospitalFormData> = _hospitalFormData.asStateFlow()

    private val _nonEmergencyBookings = MutableStateFlow(MockData.initialNonEmergencyBookings)
    val nonEmergencyBookings: StateFlow<List<NonEmergencyBooking>> = _nonEmergencyBookings.asStateFlow()

    val activeScheduledTrip = MutableStateFlow<NonEmergencyBooking?>(null)

    // Active Dialog Overlays
    val isAngelModalOpen = MutableStateFlow(false)
    val isAngelAssistanceModalOpen = MutableStateFlow(false)
    val activeAngelForAssistance = MutableStateFlow<AngelContact?>(null)
    val isInsuranceVaultOpen = MutableStateFlow(false)
    val isInsuranceChatOpen = MutableStateFlow(false)
    val isMedicalReportOpen = MutableStateFlow(false)
    val isHospitalAdmissionModalOpen = MutableStateFlow(false)
    val isDriverCallModalOpen = MutableStateFlow(false)
    val isLanguagePickerOpen = MutableStateFlow(false)
    val isAddFamilyMemberOpen = MutableStateFlow(false)
    val isHospitalPickerOpen = MutableStateFlow(false)
    val isLiveChatOpen = MutableStateFlow(false)
    val isDriverPatientTriageOpen = MutableStateFlow(false)
    val editingFamilyMember = MutableStateFlow<FamilyMember?>(null)

    // Insurance Verification Result State
    private val _verifyingPolicyId = MutableStateFlow<String?>(null)
    val verifyingPolicyId: StateFlow<String?> = _verifyingPolicyId.asStateFlow()

    private val _verificationCertificatePolicy = MutableStateFlow<InsurancePolicy?>(null)
    val verificationCertificatePolicy: StateFlow<InsurancePolicy?> = _verificationCertificatePolicy.asStateFlow()

    // Chatbot state
    private val _chatMessages = EmergencyDispatcherHub.chatMessages
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private var searchTimerJob: Job? = null
    private var trackingSimJob: Job? = null

    init {
        // Initialize Real-time Cloud Synchronization
        CloudDispatcherService.startSyncLoop(isDriverApp = false)

        // Observe Dispatch Status changes to stop search timer and start tracking simulation when assigned
        viewModelScope.launch {
            _dispatchStatus.collectLatest { status ->
                if (status != DispatchStatus.IDLE && status != DispatchStatus.SEARCHING) {
                    searchTimerJob?.cancel()
                    searchTimerJob = null
                    if (trackingSimJob == null || trackingSimJob?.isActive != true) {
                        startRouteTrackingSimulation()
                    }
                }
            }
        }

        // Initialize Room Database & observe persisted flows
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }

        // Refresh Real Device GPS location
        refreshLocation()

        viewModelScope.launch {
            repository.userProfile.collectLatest { entity ->
                if (entity != null) {
                    val profile = UserProfile(
                        name = entity.name,
                        email = entity.email,
                        age = entity.age,
                        gender = entity.gender,
                        phone = entity.phone,
                        householdPhone = entity.householdPhone,
                        bloodGroup = entity.bloodGroup,
                        address = entity.address,
                        latitude = entity.latitude,
                        longitude = entity.longitude,
                        allergies = if (entity.allergies.isBlank()) emptyList() else entity.allergies.split(",").map { it.trim() },
                        chronicConditions = if (entity.chronicConditions.isBlank()) emptyList() else entity.chronicConditions.split(",").map { it.trim() },
                        emergencyNotes = entity.emergencyNotes,
                        isLoggedIn = entity.isLoggedIn
                    )
                    _userProfile.value = profile
                    EmergencyDispatcherHub.activeUserAccount.value = profile
                    _isLoggedIn.value = entity.isLoggedIn
                    if (entity.address.isNotBlank()) {
                        _pickupAddress.value = entity.address
                    }
                }
            }
        }

        viewModelScope.launch {
            repository.familyMembers.collectLatest { list ->
                if (list.isNotEmpty()) {
                    _familyMembers.value = list
                    if (_activePatient.value == null || !list.any { it.id == _activePatient.value?.id }) {
                        _activePatient.value = list.firstOrNull { it.isDefaultPatient } ?: list.firstOrNull()
                    }
                }
            }
        }

        viewModelScope.launch {
            repository.insurances.collectLatest { list ->
                if (list.isNotEmpty()) {
                    _insurances.value = list
                }
            }
        }

        viewModelScope.launch {
            repository.angelContacts.collectLatest { list ->
                _angelContacts.value = list
            }
        }

        viewModelScope.launch {
            repository.pendingAngelRequests.collectLatest { list ->
                _pendingAngelRequests.value = list
            }
        }

        viewModelScope.launch {
            repository.allDrivers.collectLatest { list ->
                if (list.isNotEmpty()) {
                    _allDrivers.value = list
                }
            }
        }

        viewModelScope.launch {
            repository.nonEmergencyBookings.collectLatest { list ->
                if (list.isNotEmpty()) {
                    _nonEmergencyBookings.value = list
                }
            }
        }

        loadRegisteredUsers()
    }

    fun loadRegisteredUsers() {
        viewModelScope.launch {
            val users = repository.searchRegisteredUsers("")
            _registeredUsers.value = users
        }
    }

    fun searchRegisteredUsers(query: String) {
        viewModelScope.launch {
            val users = repository.searchRegisteredUsers(query)
            _registeredUsers.value = users
        }
    }

    fun setHospitalRadiusFilter(radiusKm: Double?) {
        _hospitalRadiusFilter.value = radiusKm
        val loc = _deviceLocation.value
        refreshNearestHospitals(loc.latitude, loc.longitude, radiusKm)
    }

    fun refreshNearestHospitals(lat: Double, lng: Double, radiusKm: Double? = _hospitalRadiusFilter.value) {
        viewModelScope.launch {
            val nearest = repository.getNearestHospitals(lat, lng, radiusKm)
            _hospitalsList.value = nearest
            if (nearest.isNotEmpty()) {
                val currentSelectedId = _selectedHospital.value.id
                val matching = nearest.find { it.id == currentSelectedId }
                if (matching != null) {
                    _selectedHospital.value = matching
                } else {
                    _selectedHospital.value = nearest.first()
                }
            }
        }
    }

    fun refreshLocation(onComplete: ((com.example.aapatmitra.data.location.DeviceLocation) -> Unit)? = null) {
        viewModelScope.launch {
            _deviceLocation.value = _deviceLocation.value.copy(locationState = com.example.aapatmitra.data.location.LocationState.LOCATING)
            val loc = com.example.aapatmitra.data.location.LocationHelper.getCurrentLocation(getApplication())
            _deviceLocation.value = loc
            if (loc.isRealGps || _pickupAddress.value.isBlank()) {
                _pickupAddress.value = loc.address
            }
            // Dynamically query database for nearest hospitals sorted by distance from current GPS coordinates
            val nearest = repository.getNearestHospitals(loc.latitude, loc.longitude, _hospitalRadiusFilter.value)
            _hospitalsList.value = nearest
            if (nearest.isNotEmpty()) {
                val currentSelectedId = _selectedHospital.value.id
                val matching = nearest.find { it.id == currentSelectedId }
                _selectedHospital.value = matching ?: nearest.first()
            }
            onComplete?.invoke(loc)
        }
    }

    fun updateUserLocation(address: String, latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _pickupAddress.value = address
            val currentProf = _userProfile.value
            val updatedProf = currentProf.copy(address = address, latitude = latitude, longitude = longitude)
            _userProfile.value = updatedProf
            
            // Persist to Room
            repository.saveUserProfile(
                com.example.aapatmitra.data.entity.UserProfileEntity(
                    id = "primary_user",
                    name = updatedProf.name,
                    email = updatedProf.email,
                    phone = updatedProf.phone,
                    age = updatedProf.age,
                    gender = updatedProf.gender,
                    householdPhone = updatedProf.householdPhone ?: updatedProf.phone,
                    bloodGroup = updatedProf.bloodGroup,
                    address = address,
                    latitude = latitude,
                    longitude = longitude,
                    allergies = updatedProf.allergies.joinToString(", "),
                    chronicConditions = updatedProf.chronicConditions.joinToString(", "),
                    emergencyNotes = updatedProf.emergencyNotes,
                    isLoggedIn = true
                )
            )
            // Query nearest hospitals dynamically from database
            val nearest = repository.getNearestHospitals(latitude, longitude, _hospitalRadiusFilter.value)
            _hospitalsList.value = nearest
            if (nearest.isNotEmpty()) {
                val currentSelectedId = _selectedHospital.value.id
                val matching = nearest.find { it.id == currentSelectedId }
                _selectedHospital.value = matching ?: nearest.first()
            }
        }
    }

    fun loginWithPhoneAndPassword(phone: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val account = repository.loginWithPhoneAndPassword(phone, password)
            if (account != null) {
                _pickupAddress.value = account.address.ifBlank { _pickupAddress.value }
                _isLoggedIn.value = true
                onResult(true, null)
            } else {
                onResult(false, "Invalid phone number or password. Please verify your credentials or create a new account.")
            }
        }
    }

    fun searchPersonByPhone(phone: String, onResult: (FamilyMember?) -> Unit) {
        viewModelScope.launch {
            val result = repository.searchPersonByPhone(phone)
            onResult(result)
        }
    }

    fun registerComprehensiveUser(
        name: String,
        phone: String,
        password: String,
        email: String,
        age: Int,
        gender: String,
        bloodGroup: String,
        address: String,
        latitude: Double = 28.4595,
        longitude: Double = 77.0725,
        allergies: String,
        chronicConditions: String,
        emergencyNotes: String,
        familyList: List<FamilyMember>,
        angelList: List<AngelContact>,
        insuranceList: List<InsurancePolicy>
    ) {
        viewModelScope.launch {
            val account = UserAccountEntity(
                phone = phone.trim(),
                name = name.trim(),
                password = password.trim(),
                email = email.trim(),
                age = age,
                gender = gender,
                householdPhone = if (angelList.isNotEmpty()) angelList[0].phone else phone.trim(),
                bloodGroup = bloodGroup.trim(),
                address = address.trim(),
                latitude = latitude,
                longitude = longitude,
                allergies = allergies.trim(),
                chronicConditions = chronicConditions.trim(),
                emergencyNotes = emergencyNotes.trim(),
                isLoggedIn = true
            )

            val primarySelf = FamilyMember(
                id = "fam_primary_self",
                name = name.trim(),
                relation = "Self (Account Holder)",
                age = age,
                gender = gender,
                bloodGroup = bloodGroup.trim(),
                address = address.trim(),
                phone = phone.trim(),
                allergies = if (allergies.isBlank()) emptyList() else allergies.split(",").map { it.trim() },
                chronicConditions = if (chronicConditions.isBlank()) emptyList() else chronicConditions.split(",").map { it.trim() },
                insurances = insuranceList,
                isDefaultPatient = true,
                avatarColor = "blue"
            )

            val finalFamilyList = listOf(primarySelf) + familyList.filter { it.id != "fam_primary_self" }

            repository.registerNewUser(
                account = account,
                familyList = finalFamilyList,
                angelList = angelList,
                insuranceList = insuranceList
            )

            _pickupAddress.value = address.trim()
            _activePatient.value = primarySelf
            _isLoggedIn.value = true
        }
    }

    fun loginUser(userEntity: UserProfileEntity) {
        viewModelScope.launch {
            repository.saveUserProfile(userEntity.copy(isLoggedIn = true))
            _pickupAddress.value = userEntity.address.ifBlank { _pickupAddress.value }
            _isLoggedIn.value = true
        }
    }

    fun registerNewUser(
        name: String,
        email: String,
        phone: String,
        householdPhone: String,
        bloodGroup: String,
        address: String,
        allergies: String,
        chronicConditions: String,
        insuranceProvider: String,
        policyNumber: String,
        sumInsured: String
    ) {
        viewModelScope.launch {
            val userEntity = UserProfileEntity(
                id = "primary_user",
                name = name.trim(),
                email = email.trim(),
                phone = phone.trim(),
                age = 32,
                gender = "Primary",
                householdPhone = householdPhone.trim().ifBlank { phone.trim() },
                bloodGroup = bloodGroup.trim(),
                address = address.trim(),
                allergies = allergies.trim(),
                chronicConditions = chronicConditions.trim(),
                emergencyNotes = "Emergency Anchor: $householdPhone. Insurance: $insuranceProvider ($policyNumber)",
                isLoggedIn = true
            )
            repository.saveUserProfile(userEntity)

            val createdInsurances = if (insuranceProvider.isNotBlank() && policyNumber.isNotBlank()) {
                val ins = InsurancePolicy(
                    id = "ins-${System.currentTimeMillis()}",
                    provider = insuranceProvider,
                    policyNumber = policyNumber,
                    policyHolder = name.trim(),
                    sumInsured = sumInsured.ifBlank { "₹5,00,000" },
                    expiryDate = "Dec 2027",
                    isVerified = true,
                    verificationCode = "CASHLESS-AUTH-${(1000..9999).random()}",
                    tpaDeskPhone = "1800-425-2255",
                    coverageType = "Comprehensive Emergency & Critical Care",
                    networkHospitals = listOf("Medanta The Medicity", "Fortis Memorial Research Institute", "Max Super Speciality Hospital", "Artemis Hospital"),
                    notes = "Cashless Pre-Authorized for emergency triage"
                )
                repository.saveInsurance(ins)
                listOf(ins)
            } else {
                emptyList()
            }

            val primaryMember = FamilyMember(
                id = "fam_primary_self",
                name = name.trim(),
                relation = "Self",
                age = 32,
                gender = "Primary",
                bloodGroup = bloodGroup.trim(),
                address = address.trim(),
                phone = phone.trim(),
                allergies = if (allergies.isBlank()) emptyList() else allergies.split(",").map { it.trim() },
                chronicConditions = if (chronicConditions.isBlank()) emptyList() else chronicConditions.split(",").map { it.trim() },
                insurances = createdInsurances,
                isDefaultPatient = true
            )
            repository.saveFamilyMember(primaryMember)

            if (householdPhone.isNotBlank()) {
                val angel = AngelContact(
                    id = "angel_primary_guardian",
                    name = "Emergency Guardian Anchor",
                    relation = "Family Hub Anchor",
                    phone = householdPhone.trim(),
                    notifyOnEmergency = true,
                    lastAlertStatus = "Connected & Active",
                    lastAlertTime = "Live Synced"
                )
                repository.saveAngelContact(angel)
            }

            _pickupAddress.value = address.trim()
            _activePatient.value = primaryMember
            _isLoggedIn.value = true
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.setLoginStatus(false)
            _isLoggedIn.value = false
        }
    }

    fun setAppRole(role: AppRole) {
        _appRole.value = role
    }

    fun loginDriver(driver: DriverProfile) {
        _activeDriver.value = driver.copy(dutyStatus = "ONLINE")
        _isDriverLoggedIn.value = true
        _appRole.value = AppRole.DRIVER
    }

    fun logoutDriver() {
        _isDriverLoggedIn.value = false
    }

    fun selectDriver(driver: DriverProfile) {
        _activeDriver.value = driver
    }

    fun toggleDriverDutyStatus() {
        val current = _activeDriver.value
        val newStatus = if (current.dutyStatus == "ONLINE") "OFFLINE" else "ONLINE"
        val updatedDriver = current.copy(dutyStatus = newStatus)
        _activeDriver.value = updatedDriver
        _allDrivers.value = _allDrivers.value.map { if (it.driverId == updatedDriver.driverId) updatedDriver else it }
        viewModelScope.launch {
            repository.updateDriverDutyStatus(updatedDriver.driverId, newStatus)
        }
        CloudDispatcherService.broadcastDriverDutyStatus(
            driverId = updatedDriver.driverId,
            dutyStatus = newStatus,
            lat = _deviceLocation.value.latitude,
            lng = _deviceLocation.value.longitude
        )
    }

    fun acceptScheduledBookingFromDriver(booking: NonEmergencyBooking) {
        viewModelScope.launch {
            val updated = booking.copy(status = "accepted")
            repository.updateBookingStatus(booking.id, "accepted")
            _nonEmergencyBookings.value = _nonEmergencyBookings.value.map {
                if (it.id == booking.id) updated else it
            }
            CloudDispatcherService.broadcastScheduledBookingToCloud(updated)
            sendChatMessage("Paramedic ${_activeDriver.value.name} (${_activeDriver.value.ambulance.vehicleNo}) accepted scheduled transport for ${booking.patientName}.")
        }
    }

    fun startScheduledTrip(booking: NonEmergencyBooking) {
        viewModelScope.launch {
            val updated = booking.copy(status = "in_transit")
            activeScheduledTrip.value = updated
            repository.updateBookingStatus(booking.id, "in_transit")
            _nonEmergencyBookings.value = _nonEmergencyBookings.value.map {
                if (it.id == booking.id) updated else it
            }
            val current = _activeDriver.value
            val updatedDriver = current.copy(dutyStatus = "ON_TRIP")
            _activeDriver.value = updatedDriver
            CloudDispatcherService.broadcastScheduledBookingToCloud(updated)
            sendChatMessage("Scheduled Transit Started: Ambulance en route to ${booking.pickupAddress} for ${booking.patientName}.")
        }
    }

    fun completeScheduledTrip(booking: NonEmergencyBooking) {
        viewModelScope.launch {
            val updated = booking.copy(status = "completed")
            activeScheduledTrip.value = null
            repository.updateBookingStatus(booking.id, "completed")
            _nonEmergencyBookings.value = _nonEmergencyBookings.value.map {
                if (it.id == booking.id) updated else it
            }
            val currentDriver = _activeDriver.value
            repository.incrementDriverTrips(currentDriver.driverId)
            val updatedDriver = currentDriver.copy(
                totalTrips = currentDriver.totalTrips + 1,
                dutyStatus = "ONLINE"
            )
            _activeDriver.value = updatedDriver
            _allDrivers.value = _allDrivers.value.map { if (it.driverId == updatedDriver.driverId) updatedDriver else it }
            CloudDispatcherService.broadcastScheduledBookingToCloud(updated)
            sendChatMessage("Scheduled Mission Completed: Patient ${booking.patientName} safely transported to ${booking.dropAddress}. Earned ₹300 trip incentive.")
        }
    }

    fun cancelScheduledTripFromDriver(booking: NonEmergencyBooking) {
        viewModelScope.launch {
            if (activeScheduledTrip.value?.id == booking.id) {
                activeScheduledTrip.value = null
            }
            val current = _activeDriver.value
            _activeDriver.value = current.copy(dutyStatus = "ONLINE")
            repository.updateBookingStatus(booking.id, "confirmed")
            val updated = booking.copy(status = "confirmed")
            _nonEmergencyBookings.value = _nonEmergencyBookings.value.map {
                if (it.id == booking.id) updated else it
            }
            CloudDispatcherService.broadcastScheduledBookingToCloud(updated)
        }
    }

    fun finishEmergencyTripFromDriver() {
        val currentDriver = _activeDriver.value
        viewModelScope.launch {
            repository.incrementDriverTrips(currentDriver.driverId)
        }
        val updatedDriver = currentDriver.copy(
            totalTrips = currentDriver.totalTrips + 1,
            dutyStatus = "ONLINE"
        )
        _activeDriver.value = updatedDriver
        _allDrivers.value = _allDrivers.value.map { if (it.driverId == updatedDriver.driverId) updatedDriver else it }
        sendChatMessage("Mission Handover Completed: Patient admitted successfully. ₹300 credit added to Driver Wallet.")
        cancelEmergency()
    }

    fun setLanguage(lang: Language) {
        _currentLang.value = lang
    }

    fun setActiveNavTab(tab: String) {
        _activeNavTab.value = tab
    }

    fun setTransportMode(mode: String) {
        _transportMode.value = mode
    }

    fun setPickupAddress(addr: String) {
        _pickupAddress.value = addr
    }

    fun setSelectedHospital(hospital: Hospital) {
        _selectedHospital.value = hospital
    }

    fun toggleFastDemoMode() {
        _isFastDemoMode.value = !_isFastDemoMode.value
    }

    fun selectPatient(member: FamilyMember) {
        _activePatient.value = member
        if (member.address.isNotBlank()) {
            _pickupAddress.value = member.address
        }
    }

    fun startEmergencySearch() {
        _dispatchStatus.value = DispatchStatus.SEARCHING
        _currentTierIndex.value = 0
        _searchRadiusKm.value = 2.5
        _countdownSeconds.value = if (_isFastDemoMode.value) 5 else 60
        _isPatientPickedUp.value = false

        val patient = _activePatient.value
        val loc = _deviceLocation.value
        val destHospital = _selectedHospital.value.copy(
            distanceKm = com.example.aapatmitra.data.location.LocationHelper.calculateDistanceKm(
                loc.latitude, loc.longitude, _selectedHospital.value.lat, _selectedHospital.value.lng
            )
        )
        val broadcastRequest = EmergencyBroadcastRequest(
            requestId = "req-${System.currentTimeMillis()}",
            patientId = patient?.id ?: "pat-1",
            patientName = patient?.name ?: "Emergency Patient",
            patientAge = patient?.age ?: 42,
            patientGender = patient?.gender ?: "Male",
            patientPhone = patient?.phone ?: "+91 98111 22334",
            bloodGroup = patient?.bloodGroup ?: "O+",
            pickupAddress = _pickupAddress.value,
            pickupLat = loc.latitude,
            pickupLng = loc.longitude,
            destinationHospital = destHospital,
            severity = "CRITICAL (ALS Required)",
            allergies = patient?.allergies ?: listOf("Penicillin"),
            chronicConditions = patient?.chronicConditions ?: listOf("Hypertension"),
            emergencyNotes = patient?.emergencyNotes ?: "Immediate ALS critical dispatch",
            status = "BROADCASTING"
        )
        _activeEmergencyBroadcast.value = broadcastRequest

        // Broadcast to Cloud across physical devices
        CloudDispatcherService.broadcastEmergencyToCloud(broadcastRequest)

        // Send targeted push notifications to all registered Angels via the Cloud Relay
        viewModelScope.launch {
            val angels = _angelContacts.value
            for (angel in angels) {
                if (angel.notifyOnEmergency) {
                    CloudDispatcherService.broadcastAngelAlertToCloud(broadcastRequest, angel.phone, angel.name)
                }
            }
            repository.updateAngelAlertStatus("Alert Sent", "Just now")
        }

        searchTimerJob?.cancel()
        searchTimerJob = viewModelScope.launch {
            val tier1Duration = if (_isFastDemoMode.value) 5 else 60
            for (sec in tier1Duration downTo 1) {
                _countdownSeconds.value = sec
                delay(1000)
            }

            // Perform Dispatch Algorithm for Tier 1 (2.5 km)
            val result = DispatchAlgorithm.findBestAmbulance(
                targetHospital = _selectedHospital.value,
                currentRadiusKm = 2.5,
                availableAmbulances = _ambulancesList.value
            )

            if (result.ambulance != null) {
                // Auto-dispatch fallback
                confirmDispatch(result.ambulance)
            } else {
                // Expand to Tier 2 (5.0 km)
                _currentTierIndex.value = 1
                _searchRadiusKm.value = 5.0
                val tier2Duration = if (_isFastDemoMode.value) 3 else 30
                for (sec in tier2Duration downTo 1) {
                    _countdownSeconds.value = sec
                    delay(1000)
                }
                val resultTier2 = DispatchAlgorithm.findBestAmbulance(
                    targetHospital = _selectedHospital.value,
                    currentRadiusKm = 5.0,
                    availableAmbulances = _ambulancesList.value
                )
                if (resultTier2.ambulance != null) {
                    confirmDispatch(resultTier2.ambulance)
                } else {
                    // Expand to Tier 3 (10.0 km)
                    _currentTierIndex.value = 2
                    _searchRadiusKm.value = 10.0
                    delay(1500)
                    val fallbackAmbulance = _ambulancesList.value.firstOrNull() ?: Ambulance(
                        id = "amb-fallback",
                        vehicleNo = "HR-26-EM-9999",
                        name = "Apollo Critical ALS-1",
                        driverName = "Paramedic Vikram",
                        driverPhone = "+91 98765 11223",
                        distanceKm = 4.2,
                        etaMinutes = 7,
                        type = "ALS Intensive Care",
                        rating = 4.9,
                        equipment = listOf("Defibrillator", "Ventilator", "Oxygen", "Multipara Monitor"),
                        hospitalAffiliation = _selectedHospital.value.name
                    )
                    confirmDispatch(fallbackAmbulance)
                }
            }
        }
    }

    fun acceptEmergencyFromDriver(driver: DriverProfile) {
        searchTimerJob?.cancel()
        _activeDriver.value = driver
        val req = _activeEmergencyBroadcast.value
        if (req != null) {
            _activeEmergencyBroadcast.value = req.copy(
                status = "ACCEPTED",
                assignedDriverId = driver.driverId,
                assignedAmbulanceId = driver.ambulance.id,
                driverEtaMinutes = driver.ambulance.etaMinutes,
                driverDistanceKm = driver.ambulance.distanceKm
            )
        }
        confirmDispatch(driver.ambulance)
        CloudDispatcherService.acceptEmergencyOnCloud(driver, req?.requestId)
        sendChatMessage("Paramedic ${driver.name} has accepted emergency dispatch. En route with ${driver.ambulance.type} unit ${driver.ambulance.vehicleNo}.")
    }

    fun declineEmergencyFromDriver() {
        val req = _activeEmergencyBroadcast.value
        val reqId = req?.requestId
        if (!reqId.isNullOrBlank()) {
            EmergencyDispatcherHub.passedRequestIds.value = EmergencyDispatcherHub.passedRequestIds.value + reqId
            CloudDispatcherService.markRequestPassedLocally(reqId)
        }

        // 1. Immediately silence ambulance siren, stop vibration and dismiss notification
        EmergencyAlertNotifier.stopAlert(getApplication())

        // 2. Remove the incoming emergency SOS request from the driver app interface immediately
        _activeEmergencyBroadcast.value = null
        EmergencyDispatcherHub.activeEmergencyBroadcast.value = null
        _isEmergencyActive.value = false
        EmergencyDispatcherHub.isEmergencyActive.value = false
        _dispatchStatus.value = DispatchStatus.IDLE
        EmergencyDispatcherHub.dispatchStatus.value = DispatchStatus.IDLE
        _activeAmbulance.value = null
        EmergencyDispatcherHub.activeAmbulance.value = null
    }

    fun advanceDriverStage() {
        if (!_isPatientPickedUp.value) {
            confirmPatientPickedUp()
            val req = _activeEmergencyBroadcast.value
            if (req != null) {
                _activeEmergencyBroadcast.value = req.copy(status = "PATIENT_PICKED_UP")
            }
            CloudDispatcherService.updateMissionProgressToCloud(
                status = "PATIENT_PICKED_UP",
                progressPercent = 50,
                etaMinutes = 4,
                lat = 28.4595,
                lng = 77.0266,
                isPickedUp = true
            )
            sendChatMessage("Paramedic update: Patient successfully picked up and stabilized. High-speed transit to ${_selectedHospital.value.name} commenced.")
        } else if (_dispatchStatus.value != DispatchStatus.ARRIVED_HOSPITAL) {
            _routeProgressPercent.value = 100
            _remainingEtaMinutes.value = 0
            _remainingDistanceKm.value = 0.0
            _dispatchStatus.value = DispatchStatus.ARRIVED_HOSPITAL
            val req = _activeEmergencyBroadcast.value
            if (req != null) {
                _activeEmergencyBroadcast.value = req.copy(status = "ARRIVED")
            }
            CloudDispatcherService.updateMissionProgressToCloud(
                status = "ARRIVED_HOSPITAL",
                progressPercent = 100,
                etaMinutes = 0,
                lat = 28.4595,
                lng = 77.0266,
                isPickedUp = true
            )
            sendChatMessage("Ambulance arrived at ${_selectedHospital.value.name} Emergency Trauma Bay. Patient handoff in progress.")
        }
    }

    fun confirmPatientPickedUp() {
        _isPatientPickedUp.value = true
        _dispatchStatus.value = DispatchStatus.PATIENT_PICKED_UP
        if (_routeProgressPercent.value < 50) {
            _routeProgressPercent.value = 50
        }
        CloudDispatcherService.updateMissionProgressToCloud(
            status = "PATIENT_PICKED_UP",
            progressPercent = 50,
            etaMinutes = 4,
            lat = 28.4595,
            lng = 77.0266,
            isPickedUp = true
        )
        viewModelScope.launch {
            delay(1200)
            _dispatchStatus.value = DispatchStatus.EN_ROUTE_HOSPITAL
        }
    }

    fun confirmDispatch(ambulance: Ambulance) {
        searchTimerJob?.cancel()
        _activeAmbulance.value = ambulance
        _dispatchStatus.value = DispatchStatus.DRIVER_ASSIGNED
        _isEmergencyActive.value = true
        _isPatientPickedUp.value = false
        _remainingEtaMinutes.value = ambulance.etaMinutes
        _remainingDistanceKm.value = ambulance.distanceKm
        _routeProgressPercent.value = 10
        _isStalled.value = false

        val req = _activeEmergencyBroadcast.value
        if (req != null) {
            _activeEmergencyBroadcast.value = req.copy(
                status = "ACCEPTED",
                assignedAmbulanceId = ambulance.id
            )
        }

        // Alert Angel Contacts in Room Database
        viewModelScope.launch {
            repository.updateAngelAlertStatus("notified", "Just now")
        }

        // Initialize Hospital Form Data with active patient
        val patient = _activePatient.value
        if (patient != null) {
            _hospitalFormData.value = HospitalFormData(
                patientName = patient.name,
                age = patient.age,
                gender = patient.gender,
                bloodGroup = patient.bloodGroup,
                allergies = patient.allergies.joinToString(", "),
                additionalNotes = patient.emergencyNotes,
                selectedInsuranceId = patient.insurances.firstOrNull()?.id ?: "",
                attachedReportIds = patient.reports.map { it.id }
            )
        }

        startRouteTrackingSimulation()
    }

    private fun startRouteTrackingSimulation() {
        trackingSimJob?.cancel()
        trackingSimJob = viewModelScope.launch {
            var progress = 10
            while (_isEmergencyActive.value) {
                delay(if (_isFastDemoMode.value) 1500 else 3000)
                if (!_isStalled.value) {
                    if (progress < 50) {
                        // Phase 1: Ambulance -> House (Pickup)
                        progress += 10
                        if (progress >= 50) {
                            progress = 50
                            _dispatchStatus.value = DispatchStatus.EN_ROUTE_PICKUP
                        }
                        _routeProgressPercent.value = progress
                        val phase1Eta = ((50 - progress) * (_activeAmbulance.value?.etaMinutes ?: 4) / 50).coerceAtLeast(1)
                        _remainingEtaMinutes.value = phase1Eta
                        val phase1Dist = String.format("%.1f", ((50 - progress) * (_activeAmbulance.value?.distanceKm ?: 2.0) / 50).coerceAtLeast(0.1)).toDoubleOrNull() ?: 0.5
                        _remainingDistanceKm.value = phase1Dist
                    } else if (progress == 50) {
                        // At Patient's House: Waiting for Patient Pickup Confirmation
                        if (_isPatientPickedUp.value) {
                            progress += 10
                            _routeProgressPercent.value = progress
                            _dispatchStatus.value = DispatchStatus.EN_ROUTE_HOSPITAL
                        }
                    } else if (progress < 100) {
                        // Phase 2: House -> Hospital
                        progress += 10
                        if (progress > 100) progress = 100
                        _routeProgressPercent.value = progress
                        val phase2Eta = ((100 - progress) * 6 / 50).coerceAtLeast(1)
                        _remainingEtaMinutes.value = phase2Eta
                        val phase2Dist = String.format("%.1f", ((100 - progress) * 3.8 / 50).coerceAtLeast(0.1)).toDoubleOrNull() ?: 0.3
                        _remainingDistanceKm.value = phase2Dist

                        if (progress >= 100) {
                            _dispatchStatus.value = DispatchStatus.ARRIVED_HOSPITAL
                            break
                        }
                    }
                }
            }
        }
    }

    fun triggerStallAndRedispatch() {
        _isStalled.value = true
        _dispatchStatus.value = DispatchStatus.STALLED_REDISPATCHING

        viewModelScope.launch {
            delay(4000)
            val backup = _ambulancesList.value.firstOrNull { it.id != _activeAmbulance.value?.id } ?: _ambulancesList.value.last()
            _activeAmbulance.value = backup
            _isStalled.value = false
            _dispatchStatus.value = DispatchStatus.DRIVER_ASSIGNED
            _remainingEtaMinutes.value = backup.etaMinutes
            _remainingDistanceKm.value = backup.distanceKm
            _routeProgressPercent.value = 30
        }
    }

    fun cancelEmergency() {
        searchTimerJob?.cancel()
        trackingSimJob?.cancel()
        val currentReqId = _activeEmergencyBroadcast.value?.requestId
        _isEmergencyActive.value = false
        _activeAmbulance.value = null
        _activeEmergencyBroadcast.value = null
        _dispatchStatus.value = DispatchStatus.IDLE
        _isStalled.value = false
        _routeProgressPercent.value = 0
        _isPatientPickedUp.value = false
        CloudDispatcherService.clearEmergencyFromCloud(currentReqId)
    }

    fun submitHospitalForm(data: HospitalFormData) {
        _hospitalFormData.value = data.copy(submittedAt = "Just now")
        _hospitalFormSubmitted.value = true
        
        val currentReq = _activeEmergencyBroadcast.value
        if (currentReq != null) {
            CloudDispatcherService.submitHospitalFormToCloud(
                data = data,
                requestId = currentReq.requestId,
                hospitalId = currentReq.destinationHospital?.id ?: ""
            )
        }
    }

    fun sendChatMessage(text: String, overrideSender: String? = null) {
        val senderRole = overrideSender ?: if (_appRole.value == AppRole.DRIVER) "driver" else "patient"
        val msg = ChatMessage(
            id = System.currentTimeMillis().toString(),
            sender = senderRole,
            text = text,
            timestamp = "Just now"
        )
        _chatMessages.value = _chatMessages.value + msg
        CloudDispatcherService.sendChatMessageToCloud(msg)

        // Simulate intelligent response from other side
        viewModelScope.launch {
            delay(1000)
            if (senderRole == "patient" || senderRole == "user") {
                val replyText = when {
                    text.contains("gate", ignoreCase = true) || text.contains("floor", ignoreCase = true) ->
                        "Received! Siren is active. Driver is approaching your building."
                    text.contains("asthma", ignoreCase = true) || text.contains("oxygen", ignoreCase = true) ->
                        "Noted. Oxygen mask & nebulizer kit are prepped in the vehicle."
                    text.contains("network", ignoreCase = true) || text.contains("hospital", ignoreCase = true) ->
                        "Max Super Speciality and Fortis Memorial have verified cashless desks."
                    else ->
                        "Driver acknowledging: ETA is ${_remainingEtaMinutes.value} mins. Keep patient seated."
                }
                val autoMsg = ChatMessage((System.currentTimeMillis() + 1).toString(), "driver", replyText, "Just now")
                _chatMessages.value = _chatMessages.value + autoMsg
            } else if (senderRole == "driver") {
                val patientAck = "Acknowledged from patient side. Family is ready at pickup location."
                val autoMsg = ChatMessage((System.currentTimeMillis() + 1).toString(), "patient", patientAck, "Just now")
                _chatMessages.value = _chatMessages.value + autoMsg
            }
        }
    }

    fun saveFamilyMember(member: FamilyMember) {
        viewModelScope.launch {
            repository.saveFamilyMember(member)
        }
    }

    fun deleteFamilyMember(memberId: String) {
        viewModelScope.launch {
            repository.deleteFamilyMember(memberId)
        }
    }

    fun addAngelContact(
        name: String,
        relation: String,
        phone: String,
        preferredLanguage: String = "English",
        notificationPreference: String = "Push & Siren Alert"
    ) {
        val newContact = AngelContact(
            id = "angel-${System.currentTimeMillis()}",
            name = name.trim(),
            relation = relation.trim(),
            phone = phone.trim(),
            preferredLanguage = preferredLanguage.trim(),
            notificationPreference = notificationPreference.trim(),
            notifyOnEmergency = true,
            lastAlertStatus = "idle",
            lastAlertTime = null,
            assistanceNotes = null
        )
        viewModelScope.launch {
            repository.saveAngelContact(newContact)
        }
    }

    fun updateAngelContact(contact: AngelContact) {
        viewModelScope.launch {
            repository.saveAngelContact(contact)
        }
    }

    fun removeAngelContact(contactId: String) {
        viewModelScope.launch {
            repository.deleteAngelContact(contactId)
        }
    }

    fun updateAngelPermissions(angelId: String, viewLoc: Boolean, trackAmb: Boolean, viewHosp: Boolean, subAssist: Boolean) {
        viewModelScope.launch {
            repository.updateAngelPermissions(angelId, viewLoc, trackAmb, viewHosp, subAssist)
        }
    }

    fun sendAngelRequest(nameOrPhoneInput: String, relation: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val cleanInput = nameOrPhoneInput.trim()
            if (cleanInput.isBlank()) {
                onResult(false, "Please enter a contact name or mobile number.")
                return@launch
            }

            // Look up by phone or name
            var user = repository.findRegisteredUserByPhoneOrName(cleanInput)
            if (user == null) {
                // Determine if input is a phone or name
                val isNumeric = cleanInput.replace("+", "").replace(" ", "").all { it.isDigit() }
                val phone = if (isNumeric) cleanInput else "+91 98${(10000000..99999999).random()}"
                val name = if (!isNumeric) cleanInput else "Angel Guardian"
                user = repository.ensureRegisteredUser(name, phone, relation)
            }

            val currentAcc = _userProfile.value
            val senderPhone = currentAcc.phone
            val senderName = currentAcc.name
            val requestId = "req_ang_${System.currentTimeMillis()}"

            // Check if already an angel or already pending
            val existingAngel = _angelContacts.value.firstOrNull { 
                it.phone.replace(" ", "").replace("+91", "") == user.phone.replace(" ", "").replace("+91", "") 
            }
            if (existingAngel != null) {
                onResult(false, "${user.name} (${user.phone}) is already in your Guardian Angel Network!")
                return@launch
            }

            // Save locally as PENDING
            val newAngel = AngelContact(
                id = "angel_${System.currentTimeMillis()}",
                name = user.name,
                relation = relation.ifBlank { "Guardian Angel" },
                phone = user.phone,
                status = "PENDING",
                lastAlertStatus = "Pending Acceptance"
            )
            repository.saveAngelContact(newAngel)

            // Publish request to Cloud
            CloudDispatcherService.sendAngelRequestToCloud(
                requestId = requestId,
                senderPhone = senderPhone,
                senderName = senderName,
                receiverPhone = user.phone,
                relation = relation
            )

            loadRegisteredUsers()
            onResult(true, "Emergency Angel invitation sent to ${user.name} (${user.phone})!")
        }
    }

    fun simulateIncomingAngelRequest(
        senderName: String? = null,
        senderPhone: String? = null,
        relation: String? = null
    ) {
        viewModelScope.launch {
            val pool = listOf(
                Triple("Priya Sharma", "+91 98765 11223", "Sister & Family Guardian"),
                Triple("Dr. Sameer Verma", "+91 98334 55667", "Family Physician & Cardiologist"),
                Triple("Sneha Kapoor", "+91 98778 99001", "Work Colleague & CPR First Responder"),
                Triple("Amit Patel", "+91 98223 44556", "Next-door Neighbor (2 mins away)"),
                Triple("Aniket Goyal", "+91 98112 34567", "Brother & Emergency Contact")
            )
            val currentPendingPhones = _pendingAngelRequests.value.map { it.senderPhone }
            val candidate = pool.firstOrNull { it.second !in currentPendingPhones } ?: pool.random()

            val sName = senderName ?: candidate.first
            val sPhone = senderPhone ?: candidate.second
            val sRel = relation ?: candidate.third
            val reqId = "req_sim_${System.currentTimeMillis()}"

            val req = AngelRequest(
                requestId = reqId,
                senderPhone = sPhone,
                senderName = sName,
                receiverPhone = _userProfile.value.phone,
                relation = sRel,
                status = "PENDING",
                timestamp = System.currentTimeMillis()
            )
            repository.saveAngelRequest(req)

            try {
                getApplication<Application>()?.let { ctx ->
                    EmergencyAlertNotifier.triggerIncomingAngelRequestNotification(
                        context = ctx,
                        senderName = sName,
                        senderPhone = sPhone,
                        relation = sRel,
                        requestId = reqId
                    )
                }
            } catch (_: Exception) {}
        }
    }

    fun acceptAngelRequest(request: AngelRequest) {
        viewModelScope.launch {
            repository.updateAngelRequestStatus(request.requestId, "ACCEPTED")
            // Add sender as an active angel contact
            val newAngel = AngelContact(
                id = "angel_${System.currentTimeMillis()}",
                name = request.senderName,
                relation = request.relation,
                phone = request.senderPhone,
                status = "ACTIVE",
                lastAlertStatus = "Connected"
            )
            repository.saveAngelContact(newAngel)

            val currentAcc = _userProfile.value
            val myPhone = currentAcc.phone
            val myName = currentAcc.name

            CloudDispatcherService.respondAngelRequestToCloud(
                requestId = request.requestId,
                senderPhone = request.senderPhone,
                receiverPhone = myPhone,
                receiverName = myName,
                status = "ACCEPTED"
            )
        }
    }

    fun declineAngelRequest(request: AngelRequest) {
        viewModelScope.launch {
            repository.updateAngelRequestStatus(request.requestId, "DECLINED")
            val currentAcc = _userProfile.value
            val myPhone = currentAcc.phone
            val myName = currentAcc.name

            CloudDispatcherService.respondAngelRequestToCloud(
                requestId = request.requestId,
                senderPhone = request.senderPhone,
                receiverPhone = myPhone,
                receiverName = myName,
                status = "DECLINED"
            )
        }
    }

    fun acknowledgeAngelEmergency(angelId: String) {
        viewModelScope.launch {
            val time = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.US).format(java.util.Date())
            repository.updateAngelAlertStatus(angelId, "acknowledged", time)
            val currentAcc = _userProfile.value
            val req = _activeEmergencyBroadcast.value
            if (req != null) {
                CloudDispatcherService.submitAngelAssistanceToCloud(
                    requestId = req.requestId,
                    angelPhone = currentAcc.phone,
                    angelName = currentAcc.name,
                    assistanceNotes = "Emergency Acknowledged. En route / monitoring.",
                    status = "ACKNOWLEDGED"
                )
            }
        }
    }

    fun openAngelAssistance(angel: AngelContact) {
        activeAngelForAssistance.value = angel
        isAngelAssistanceModalOpen.value = true
        viewModelScope.launch {
            val time = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.US).format(java.util.Date())
            repository.updateAngelAlertStatus(angel.id, "opened", time)
        }
    }

    fun submitAngelAssistance(angelId: String, status: String, notes: String) {
        viewModelScope.launch {
            val time = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.US).format(java.util.Date())
            repository.updateAngelAssistance(angelId, status, notes, time)
            val angel = _angelContacts.value.firstOrNull { it.id == angelId }
            val angelName = angel?.name ?: "Angel Guardian"
            sendChatMessage("Angel Network: $angelName filled emergency coordination form: '$status' - $notes")
            
            val req = _activeEmergencyBroadcast.value
            if (req != null) {
                CloudDispatcherService.submitAngelAssistanceToCloud(
                    requestId = req.requestId,
                    angelPhone = angel?.phone ?: _userProfile.value.phone,
                    angelName = angelName,
                    assistanceNotes = notes,
                    status = "ASSISTANCE_SUBMITTED"
                )
            }

            isAngelAssistanceModalOpen.value = false
            activeAngelForAssistance.value = null
        }
    }

    fun registerDriverAccount(
        name: String,
        phone: String,
        pin: String,
        email: String,
        vehicleNo: String,
        vehicleType: String,
        hospital: String,
        equipment: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val driverId = "drv-${System.currentTimeMillis()}"
            val entity = com.example.aapatmitra.data.entity.DriverAccountEntity(
                driverId = driverId,
                name = name.trim(),
                phone = phone.trim(),
                pin = pin.trim(),
                email = email.trim(),
                licenseNumber = "DL-EMT-${(1000..9999).random()}",
                vehicleNo = vehicleNo.trim().ifBlank { "DL-01-AM-${(100..999).random()}" },
                vehicleType = vehicleType.trim().ifBlank { "ALS" },
                hospitalAffiliation = hospital.trim().ifBlank { "Jaypee Hospital Noida" },
                equipment = equipment.trim().ifBlank { "Oxygen Cylinder, AED Defibrillator, Stretcher, First Aid Kit" },
                rating = 4.95,
                totalTrips = 0,
                dutyStatus = "ONLINE",
                currentLat = _deviceLocation.value.latitude,
                currentLng = _deviceLocation.value.longitude,
                badgeNumber = "PARAMEDIC-${(100..999).random()}",
                isVerified = true,
                isLoggedIn = true
            )
            repository.registerDriver(entity)
            val profile = entity.toModel()
            _activeDriver.value = profile
            _isDriverLoggedIn.value = true
            _appRole.value = AppRole.DRIVER

            // Broadcast newly created driver to Firebase / Cloud Relay so all devices recognize this pilot
            CloudDispatcherService.broadcastDriverRegistration(profile, pin.trim())
            onResult(true, null)
        }
    }

    fun loginDriverWithCredentials(phone: String, pin: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val cleanPhone = phone.trim().replace(" ", "").replace("+91", "")
            var driver = repository.loginDriver(phone, pin)

            // If not found in local DB yet, check if matching driver was received via Cloud relay
            if (driver == null) {
                val cloudDriver = _allDrivers.value.firstOrNull {
                    it.phone.replace(" ", "").replace("+91", "") == cleanPhone
                }
                if (cloudDriver != null) {
                    val entity = com.example.aapatmitra.data.entity.DriverAccountEntity(
                        driverId = cloudDriver.driverId,
                        name = cloudDriver.name,
                        phone = cloudDriver.phone,
                        pin = pin.trim(),
                        vehicleNo = cloudDriver.ambulance.vehicleNo,
                        vehicleType = cloudDriver.ambulance.type,
                        hospitalAffiliation = cloudDriver.ambulance.hospitalAffiliation ?: "Independent Fleet",
                        equipment = cloudDriver.ambulance.equipment.joinToString(", "),
                        dutyStatus = "ONLINE",
                        badgeNumber = cloudDriver.badgeNumber,
                        isLoggedIn = true
                    )
                    repository.registerDriver(entity)
                    driver = cloudDriver
                }
            }

            if (driver != null) {
                val onlineDriver = driver.copy(dutyStatus = "ONLINE")
                _activeDriver.value = onlineDriver
                _isDriverLoggedIn.value = true
                _appRole.value = AppRole.DRIVER

                CloudDispatcherService.broadcastDriverDutyStatus(
                    driverId = driver.driverId,
                    dutyStatus = "ONLINE",
                    lat = _deviceLocation.value.latitude,
                    lng = _deviceLocation.value.longitude
                )
                onResult(true, null)
            } else {
                onResult(false, "Invalid driver credentials. Please register your ambulance profile or verify phone number & 4-digit PIN.")
            }
        }
    }

    fun addMedicalReport(report: MedicalReport) {
        _reports.value = listOf(report) + _reports.value
    }

    fun bookNonEmergency(booking: NonEmergencyBooking) {
        viewModelScope.launch {
            repository.saveBooking(booking)
            CloudDispatcherService.broadcastScheduledBookingToCloud(booking)
        }
    }

    fun cancelNonEmergencyBooking(bookingId: String) {
        viewModelScope.launch {
            repository.updateBookingStatus(bookingId, "cancelled")
            CloudDispatcherService.cancelScheduledBookingOnCloud(bookingId)
        }
    }

    fun deleteNonEmergencyBooking(bookingId: String) {
        viewModelScope.launch {
            repository.deleteBooking(bookingId)
        }
    }

    fun verifyInsurancePolicy(policyId: String) {
        val pol = _insurances.value.firstOrNull { it.id == policyId }
        if (pol != null) {
            verifyInsurancePolicy(pol)
        }
    }

    fun verifyInsurancePolicy(policy: InsurancePolicy) {
        viewModelScope.launch {
            _verifyingPolicyId.value = policy.id
            delay(1000) // Verification check with IRDAI & IIB Registry
            val authCode = "IRDAI-IIB-AUTH-${(10000..99999).random()}-2026"
            repository.verifyInsurance(policy.id, verified = true, code = authCode)
            val updated = policy.copy(isVerified = true, verificationCode = authCode)
            _verificationCertificatePolicy.value = updated
            _verifyingPolicyId.value = null
        }
    }

    fun verifyAllInsurancePolicies() {
        viewModelScope.launch {
            _verifyingPolicyId.value = "ALL"
            delay(1200)
            repository.verifyAllInsurances()
            _verifyingPolicyId.value = null
            _verificationCertificatePolicy.value = _insurances.value.firstOrNull()?.copy(isVerified = true, verificationCode = "IRDAI-ALL-GENUINE-2026")
        }
    }

    fun dismissVerificationCertificate() {
        _verificationCertificatePolicy.value = null
    }

    fun addFamilyMember(member: com.example.aapatmitra.model.FamilyMember) {
        viewModelScope.launch {
            repository.saveFamilyMember(member)
        }
    }


    fun addMedicalReport(report: com.example.aapatmitra.model.MedicalReport, ownerId: String) {
        viewModelScope.launch {
            repository.saveMedicalReport(report, ownerId)
        }
    }

    fun deleteMedicalReport(reportId: String) {
        viewModelScope.launch {
            repository.deleteMedicalReport(reportId)
        }
    }

    fun attachPdfToInsurance(policyId: String, uri: String) {
        viewModelScope.launch {
            val policy = insurances.value.find { it.id == policyId }
            if (policy != null) {
                repository.saveInsurance(policy.copy(pdfUri = uri))
            }
        }
    }
}
