package com.example.aapatmitra.data.repository

import com.example.aapatmitra.data.dao.*
import com.example.aapatmitra.data.entity.*
import com.example.aapatmitra.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AapatMitraRepository(
    private val userAccountDao: UserAccountDao,
    private val userDao: UserDao,
    private val insuranceDao: InsuranceDao,
    private val angelContactDao: AngelContactDao,
    private val angelRequestDao: AngelRequestDao,
    private val familyMemberDao: FamilyMemberDao,
    private val nonEmergencyBookingDao: NonEmergencyBookingDao,
    private val driverAccountDao: DriverAccountDao,
    private val hospitalDao: HospitalDao,
    private val medicalReportDao: com.example.aapatmitra.data.dao.MedicalReportDao
) {
    val userProfile: Flow<UserProfileEntity?> = userDao.getUserProfile()
    val activeUserAccount: Flow<UserAccountEntity?> = userAccountDao.getActiveLoggedInUser()

    val insurances: Flow<List<InsurancePolicy>> = insuranceDao.getAllInsurances().map { list ->
        list.map { it.toModel() }
    }

    val angelContacts: Flow<List<AngelContact>> = angelContactDao.getAllAngelContacts().map { list ->
        list.map { it.toModel() }
    }

    val activeAngelContacts: Flow<List<AngelContact>> = angelContactDao.getActiveAngelContacts().map { list ->
        list.map { it.toModel() }
    }

    val pendingAngelRequests: Flow<List<AngelRequest>> = angelRequestDao.getPendingAngelRequests().map { list ->
        list.map { it.toModel() }
    }

    val familyMembers: Flow<List<FamilyMember>> = familyMemberDao.getAllFamilyMembers().map { list ->
        list.map { entity ->
            val reports = medicalReportDao.getReportsForOwner(entity.id).map { it.toModel() }
            entity.toModel().copy(reports = reports)
        }
    }

    val nonEmergencyBookings: Flow<List<NonEmergencyBooking>> = nonEmergencyBookingDao.getAllBookings().map { list ->
        list.map { it.toModel() }
    }

    val allDrivers: Flow<List<DriverProfile>> = driverAccountDao.getAllDrivers().map { list ->
        list.map { it.toModel() }
    }

    val activeDriverAccount: Flow<DriverProfile?> = driverAccountDao.getActiveLoggedInDriver().map {
        it?.toModel()
    }

    val hospitals: Flow<List<Hospital>> = hospitalDao.getAllActiveHospitals().map { list ->
        list.map { it.toModel() }
    }

    suspend fun getAllActiveHospitals(): List<Hospital> {
        return hospitalDao.getAllActiveHospitalsOnce().map { it.toModel() }
    }

    suspend fun getNearestHospitals(lat: Double, lng: Double, maxRadiusKm: Double? = null): List<Hospital> {
        val entities = hospitalDao.getAllActiveHospitalsOnce()
        val listWithDistance = entities.map { entity ->
            val distance = com.example.aapatmitra.data.location.LocationHelper.calculateDistanceKm(
                lat1 = lat,
                lon1 = lng,
                lat2 = entity.latitude,
                lon2 = entity.longitude
            )
            entity.toModel(distanceKm = distance)
        }.sortedBy { it.distanceKm }

        return if (maxRadiusKm != null && maxRadiusKm > 0) {
            listWithDistance.filter { it.distanceKm <= maxRadiusKm }
        } else {
            listWithDistance
        }
    }

    suspend fun saveHospital(hospital: Hospital) {
        hospitalDao.insertHospital(hospital.toEntity())
    }

    suspend fun loginWithPhoneAndPassword(phone: String, password: String): UserAccountEntity? {
        val cleanPhone = phone.trim()
        val account = userAccountDao.loginWithPhoneAndPassword(cleanPhone, password.trim())
        if (account != null) {
            userAccountDao.logoutAllUsers()
            userAccountDao.setLoggedIn(cleanPhone)
            // Sync to legacy user_profile for instant screen hydration
            userDao.insertOrUpdateUserProfile(
                UserProfileEntity(
                    id = "primary_user",
                    name = account.name,
                    email = account.email,
                    phone = account.phone,
                    password = account.password,
                    age = account.age,
                    gender = account.gender,
                    householdPhone = account.householdPhone.ifBlank { account.phone },
                    bloodGroup = account.bloodGroup,
                    address = account.address,
                    latitude = account.latitude,
                    longitude = account.longitude,
                    allergies = account.allergies,
                    chronicConditions = account.chronicConditions,
                    emergencyNotes = account.emergencyNotes,
                    isLoggedIn = true
                )
            )
            
            // Auto-add primary user as family member "Self" if not exists
            val existing = familyMemberDao.getAllFamilyMembersOnce()
            if (existing.none { it.id == "fam_primary" }) {
                familyMemberDao.insertFamilyMember(
                    FamilyMemberEntity(
                        id = "fam_primary",
                        name = account.name,
                        relation = "Self",
                        age = account.age,
                        gender = account.gender,
                        phone = account.phone,
                        householdAnchorPhone = account.phone,
                        bloodGroup = account.bloodGroup,
                        address = account.address,
                        allergies = account.allergies,
                        chronicConditions = account.chronicConditions,
                        emergencyNotes = account.emergencyNotes,
                        primaryDoctorName = "",
                        primaryDoctorPhone = "",
                        isDefaultPatient = true,
                        avatarColor = "blue"
                    )
                )
            }
        }
        return account
    }

    suspend fun registerNewUser(
        account: UserAccountEntity,
        familyList: List<FamilyMember> = emptyList(),
        angelList: List<AngelContact> = emptyList(),
        insuranceList: List<InsurancePolicy> = emptyList()
    ) {
        userAccountDao.logoutAllUsers()
        userAccountDao.insertUserAccount(account.copy(isLoggedIn = true))

        userDao.insertOrUpdateUserProfile(
            UserProfileEntity(
                id = "primary_user",
                name = account.name,
                email = account.email,
                phone = account.phone,
                password = account.password,
                age = account.age,
                gender = account.gender,
                householdPhone = account.householdPhone.ifBlank { account.phone },
                bloodGroup = account.bloodGroup,
                address = account.address,
                latitude = account.latitude,
                longitude = account.longitude,
                allergies = account.allergies,
                chronicConditions = account.chronicConditions,
                emergencyNotes = account.emergencyNotes,
                isLoggedIn = true
            )
        )

        // Save customized family members
        if (familyList.isNotEmpty()) {
            familyMemberDao.insertAllFamilyMembers(familyList.map { it.toEntity() })
        }

        // Save customized angel contacts
        if (angelList.isNotEmpty()) {
            angelContactDao.insertAllAngelContacts(angelList.map { it.toEntity() })
        }

        // Save customized insurances
        if (insuranceList.isNotEmpty()) {
            insuranceDao.insertAllInsurances(insuranceList.map { it.toEntity() })
        }
    }

    suspend fun searchPersonByPhone(phone: String): FamilyMember? {
        val cleanPhone = phone.trim().replace(" ", "").replace("+91", "")
        if (cleanPhone.isBlank()) return null

        // 1. Check family_members table
        val existingFamily = familyMemberDao.getFamilyMemberByPhone(cleanPhone)
        if (existingFamily != null) {
            return existingFamily.toModel()
        }

        // 2. Check user_accounts table (other registered users)
        val existingUser = userAccountDao.getUserByPhone(cleanPhone)
        if (existingUser != null) {
            return FamilyMember(
                id = "user-match-${existingUser.phone}",
                name = existingUser.name,
                relation = "Family Member",
                age = existingUser.age,
                gender = existingUser.gender,
                phone = existingUser.phone,
                bloodGroup = existingUser.bloodGroup,
                address = existingUser.address,
                allergies = if (existingUser.allergies.isNotBlank()) existingUser.allergies.split(",").map { it.trim() } else emptyList(),
                chronicConditions = if (existingUser.chronicConditions.isNotBlank()) existingUser.chronicConditions.split(",").map { it.trim() } else emptyList(),
                emergencyNotes = existingUser.emergencyNotes,
                isDefaultPatient = false,
                avatarColor = "emerald"
            )
        }

        return null
    }

    suspend fun saveUserProfile(user: UserProfileEntity) {
        userDao.insertOrUpdateUserProfile(user)
    }

    suspend fun setLoginStatus(isLoggedIn: Boolean) {
        userDao.setLoginStatus(isLoggedIn)
        if (!isLoggedIn) {
            userAccountDao.logoutAllUsers()
        }
    }

    suspend fun saveInsurance(insurance: InsurancePolicy) {
        insuranceDao.insertInsurance(insurance.toEntity())
    }

    suspend fun verifyInsurance(id: String, verified: Boolean = true, code: String = "IRDAI-GENUINE-2026") {
        insuranceDao.updateInsuranceVerification(id, verified, code)
    }

    suspend fun verifyAllInsurances() {
        insuranceDao.verifyAllInsurances()
    }

    suspend fun deleteInsurance(id: String) {
        insuranceDao.deleteInsuranceById(id)
    }

    suspend fun saveAngelContact(contact: AngelContact) {
        angelContactDao.insertAngelContact(contact.toEntity())
    }

    suspend fun deleteAngelContact(id: String) {
        angelContactDao.deleteAngelContactById(id)
    }

    suspend fun updateAngelStatus(id: String, status: String) {
        angelContactDao.updateAngelStatus(id, status)
    }

    suspend fun updateAngelPermissions(id: String, viewLoc: Boolean, trackAmb: Boolean, viewHosp: Boolean, subAssist: Boolean) {
        angelContactDao.updateAngelPermissions(id, viewLoc, trackAmb, viewHosp, subAssist)
    }

    suspend fun updateAngelAlertStatus(status: String, time: String) {
        angelContactDao.updateAlertStatusForAll(status, time)
    }

    suspend fun updateAngelAlertStatus(id: String, status: String, time: String) {
        angelContactDao.updateAngelAlertStatus(id, status, time)
    }

    suspend fun updateAngelAssistance(id: String, status: String, notes: String, time: String) {
        angelContactDao.updateAngelAssistance(id, status, notes, time)
    }

    suspend fun saveAngelRequest(request: AngelRequest) {
        angelRequestDao.insertAngelRequest(request.toEntity())
    }

    suspend fun updateAngelRequestStatus(requestId: String, status: String) {
        angelRequestDao.updateRequestStatus(requestId, status)
    }

    suspend fun deleteAngelRequest(requestId: String) {
        angelRequestDao.deleteAngelRequestById(requestId)
    }

    suspend fun findRegisteredUserByPhone(phone: String): UserAccountEntity? {
        val cleanPhone = phone.trim().replace(" ", "").replace("+91", "")
        return userAccountDao.getUserByPhone(cleanPhone)
    }

    suspend fun searchRegisteredUsers(query: String): List<UserAccountEntity> {
        val clean = query.trim()
        if (clean.isBlank()) {
            return userAccountDao.getAllUserAccounts()
        }
        return userAccountDao.searchUsers(clean)
    }

    suspend fun findRegisteredUserByPhoneOrName(query: String): UserAccountEntity? {
        val clean = query.trim()
        if (clean.isBlank()) return null
        val cleanPhone = clean.replace(" ", "").replace("+91", "")
        val byPhone = userAccountDao.getUserByPhone(cleanPhone)
        if (byPhone != null) return byPhone
        val search = userAccountDao.searchUsers(clean)
        return search.firstOrNull()
    }

    suspend fun ensureRegisteredUser(name: String, phone: String, relation: String): UserAccountEntity {
        val cleanPhone = phone.trim().replace(" ", "").replace("+91", "")
        val existing = userAccountDao.getUserByPhone(cleanPhone)
        if (existing != null) return existing

        val formattedPhone = if (phone.trim().startsWith("+91")) phone.trim() else "+91 ${phone.trim()}"
        val newUser = UserAccountEntity(
            phone = formattedPhone,
            name = name.ifBlank { "Guardian Angel" },
            password = "1234",
            email = "${name.lowercase().replace(" ", "")}@aapatmitra.in",
            age = 29,
            gender = "Other",
            householdPhone = formattedPhone,
            bloodGroup = "B+",
            address = "Sector 62, Noida, Uttar Pradesh",
            allergies = "None",
            chronicConditions = "None",
            emergencyNotes = "Guardian Angel contact ($relation)",
            isLoggedIn = false
        )
        userAccountDao.insertUserAccount(newUser)
        return newUser
    }

    suspend fun registerDriver(driver: DriverAccountEntity) {
        driverAccountDao.logoutAllDrivers()
        driverAccountDao.insertDriver(driver.copy(isLoggedIn = true))
    }

    suspend fun loginDriver(phone: String, pin: String): DriverProfile? {
        val cleanPhone = phone.trim()
        val driverEntity = driverAccountDao.loginWithPhoneAndPin(cleanPhone, pin.trim())
        if (driverEntity != null) {
            driverAccountDao.logoutAllDrivers()
            driverAccountDao.setDriverLoggedIn(driverEntity.driverId)
            return driverEntity.toModel()
        }
        return null
    }

    suspend fun logoutDriver() {
        driverAccountDao.logoutAllDrivers()
    }

    suspend fun updateDriverDutyStatus(driverId: String, status: String) {
        driverAccountDao.updateDutyStatus(driverId, status)
    }

    suspend fun incrementDriverTrips(driverId: String) {
        driverAccountDao.incrementDriverTrips(driverId)
    }

    suspend fun saveMedicalReport(report: com.example.aapatmitra.model.MedicalReport, ownerId: String) {
        medicalReportDao.insertReport(report.toEntity(ownerId))
    }

    suspend fun deleteMedicalReport(reportId: String) {
        medicalReportDao.deleteReport(reportId)
    }

    suspend fun saveFamilyMember(member: FamilyMember) {
        familyMemberDao.insertFamilyMember(member.toEntity())
    }

    suspend fun deleteFamilyMember(id: String) {
        familyMemberDao.deleteFamilyMemberById(id)
    }

    suspend fun saveBooking(booking: NonEmergencyBooking) {
        nonEmergencyBookingDao.insertBooking(booking.toEntity())
    }

    suspend fun updateBookingStatus(id: String, status: String) {
        nonEmergencyBookingDao.updateBookingStatus(id, status)
    }

    suspend fun deleteBooking(id: String) {
        nonEmergencyBookingDao.deleteBookingById(id)
    }

    suspend fun seedInitialDataIfEmpty() {
        val initialUsers = listOf(
            UserAccountEntity(
                phone = "+91 98765 43210",
                name = "AapatMitra User",
                password = "1234",
                email = "user@aapatmitra.in",
                age = 30,
                gender = "Male",
                householdPhone = "+91 98765 43210",
                bloodGroup = "O+",
                address = "Sector 62, Noida, Uttar Pradesh",
                allergies = "None",
                chronicConditions = "None",
                emergencyNotes = "Primary user account",
                isLoggedIn = false
            )
        )

        for (user in initialUsers) {
            val existing = userAccountDao.getUserByPhone(user.phone)
            if (existing == null) {
                userAccountDao.insertUserAccount(user)
            }
        }

        val existingUser = userDao.getUserProfileOnce()
        if (existingUser == null) {
            userDao.insertOrUpdateUserProfile(
                UserProfileEntity(
                    id = "primary_user",
                    name = "AapatMitra User",
                    email = "user@aapatmitra.in",
                    phone = "+91 98765 43210",
                    password = "1234",
                    age = 30,
                    gender = "Male",
                    householdPhone = "+91 98765 43210",
                    bloodGroup = "O+",
                    address = "Sector 62, Noida, Uttar Pradesh",
                    allergies = "None",
                    chronicConditions = "None",
                    emergencyNotes = "Primary user profile",
                    isLoggedIn = false // start at Login / Signup screen
                )
            )
        }

        val existingInsurances = insuranceDao.getAllInsurancesOnce()
        if (existingInsurances.isEmpty()) {
            val defaultInsurances = MockData.initialInsurances.map { it.toEntity() }
            insuranceDao.insertAllInsurances(defaultInsurances)
        }

        // Angels and drivers list start empty or dynamically filled from cloud/registration!
        // No fake mock drivers are seeded.

        val existingFamily = familyMemberDao.getAllFamilyMembersOnce()
        if (existingFamily.isEmpty() && MockData.initialFamilyMembers.isNotEmpty()) {
            val defaultFamily = MockData.initialFamilyMembers.map { it.toEntity() }
            familyMemberDao.insertAllFamilyMembers(defaultFamily)
        }

        val existingHospitals = hospitalDao.getAllActiveHospitalsOnce()
        if (existingHospitals.isEmpty() || existingHospitals.none { it.hospitalId.startsWith("noida-") }) {
            hospitalDao.clearHospitals()
            val masterHospitals = MockData.hospitals.map { it.toEntity() }
            hospitalDao.insertAllHospitals(masterHospitals)
        }
    }
}

// Extension mappers
fun InsuranceEntity.toModel(): InsurancePolicy {
    return InsurancePolicy(
        id = id,
        provider = provider,
        policyNumber = policyNumber,
        policyHolder = policyHolder,
        sumInsured = sumInsured,
        expiryDate = expiryDate,
        isVerified = isVerified,
        verificationCode = verificationCode,
        pdfUri = pdfUri,
        tpaDeskPhone = tpaDeskPhone,
        coverageType = coverageType,
        networkHospitals = networkHospitals.split(",").map { it.trim() },
        notes = notes
    )
}

fun InsurancePolicy.toEntity(): InsuranceEntity {
    return InsuranceEntity(
        id = id,
        provider = provider,
        policyNumber = policyNumber,
        policyHolder = policyHolder,
        sumInsured = sumInsured,
        expiryDate = expiryDate,
        isVerified = isVerified,
        verificationCode = verificationCode,
        pdfUri = pdfUri,
        tpaDeskPhone = tpaDeskPhone,
        coverageType = coverageType,
        networkHospitals = networkHospitals.joinToString(", "),
        notes = notes
    )
}

fun AngelContactEntity.toModel(): AngelContact {
    return AngelContact(
        id = id,
        name = name,
        relation = relation,
        phone = phone,
        preferredLanguage = preferredLanguage,
        notificationPreference = notificationPreference,
        notifyOnEmergency = notifyOnEmergency,
        status = status,
        canViewLocation = canViewLocation,
        canTrackAmbulance = canTrackAmbulance,
        canViewHospital = canViewHospital,
        canSubmitAssistance = canSubmitAssistance,
        lastAlertStatus = lastAlertStatus,
        lastAlertTime = lastAlertTime,
        assistanceNotes = assistanceNotes
    )
}

fun AngelContact.toEntity(): AngelContactEntity {
    return AngelContactEntity(
        id = id,
        name = name,
        relation = relation,
        phone = phone,
        preferredLanguage = preferredLanguage,
        notificationPreference = notificationPreference,
        notifyOnEmergency = notifyOnEmergency,
        status = status,
        canViewLocation = canViewLocation,
        canTrackAmbulance = canTrackAmbulance,
        canViewHospital = canViewHospital,
        canSubmitAssistance = canSubmitAssistance,
        lastAlertStatus = lastAlertStatus,
        lastAlertTime = lastAlertTime,
        assistanceNotes = assistanceNotes
    )
}

fun AngelRequestEntity.toModel(): AngelRequest {
    return AngelRequest(
        requestId = requestId,
        senderPhone = senderPhone,
        senderName = senderName,
        receiverPhone = receiverPhone,
        relation = relation,
        status = status,
        timestamp = timestamp
    )
}

fun AngelRequest.toEntity(): AngelRequestEntity {
    return AngelRequestEntity(
        requestId = requestId,
        senderPhone = senderPhone,
        senderName = senderName,
        receiverPhone = receiverPhone,
        relation = relation,
        status = status,
        timestamp = timestamp
    )
}

fun DriverAccountEntity.toModel(): DriverProfile {
    return DriverProfile(
        driverId = driverId,
        name = name,
        phone = phone,
        rating = rating,
        totalTrips = totalTrips,
        ambulance = Ambulance(
            id = "amb-$driverId",
            name = "$name Paramedic Ambulance",
            driverName = name,
            driverPhone = phone,
            vehicleNo = vehicleNo.ifBlank { "DL-01-AM-108" },
            type = vehicleType.ifBlank { "ALS" },
            hospitalAffiliation = hospitalAffiliation,
            isPrivateHospitalOwned = hospitalAffiliation != "Independent Fleet",
            rating = rating,
            etaMinutes = 4,
            distanceKm = 1.8,
            currentLocationName = "Standby Location",
            lat = currentLat,
            lng = currentLng,
            equipment = equipment.split(",").map { it.trim() },
            status = if (dutyStatus == "ONLINE") "available" else "off_duty"
        ),
        dutyStatus = dutyStatus,
        currentLat = currentLat,
        currentLng = currentLng,
        badgeNumber = badgeNumber
    )
}

fun DriverProfile.toEntity(pin: String = "1080", email: String = ""): DriverAccountEntity {
    return DriverAccountEntity(
        driverId = driverId,
        name = name,
        phone = phone,
        pin = pin,
        email = email,
        licenseNumber = badgeNumber,
        vehicleNo = ambulance.vehicleNo,
        vehicleType = ambulance.type,
        hospitalAffiliation = ambulance.hospitalAffiliation ?: "Independent Fleet",
        equipment = ambulance.equipment.joinToString(", "),
        rating = rating,
        totalTrips = totalTrips,
        dutyStatus = dutyStatus,
        currentLat = currentLat,
        currentLng = currentLng,
        badgeNumber = badgeNumber,
        isVerified = true,
        isLoggedIn = false
    )
}

fun FamilyMemberEntity.toModel(): FamilyMember {
    return FamilyMember(
        id = id,
        name = name,
        relation = relation,
        age = age,
        gender = gender,
        phone = phone,
        householdAnchorPhone = householdAnchorPhone,
        bloodGroup = bloodGroup,
        address = address,
        allergies = if (allergies.isBlank()) emptyList() else allergies.split(",").map { it.trim() },
        chronicConditions = if (chronicConditions.isBlank()) emptyList() else chronicConditions.split(",").map { it.trim() },
        emergencyNotes = emergencyNotes,
        primaryDoctorName = primaryDoctorName,
        primaryDoctorPhone = primaryDoctorPhone,
        isDefaultPatient = isDefaultPatient,
        avatarColor = avatarColor,
        insurances = if (!insuranceProvider.isNullOrBlank()) {
            listOf(
                InsurancePolicy(
                    id = "ins-${id}",
                    provider = insuranceProvider,
                    policyNumber = insurancePolicyNumber ?: "POL-UNKNOWN",
                    policyHolder = name,
                    sumInsured = "₹10,00,000",
                    expiryDate = "31 Dec 2027",
                    isVerified = true
                )
            )
        } else emptyList()
    )
}

fun FamilyMember.toEntity(): FamilyMemberEntity {
    return FamilyMemberEntity(
        id = id,
        name = name,
        relation = relation,
        age = age,
        gender = gender,
        phone = phone,
        householdAnchorPhone = householdAnchorPhone,
        bloodGroup = bloodGroup,
        address = address,
        allergies = allergies.joinToString(", "),
        chronicConditions = chronicConditions.joinToString(", "),
        emergencyNotes = emergencyNotes,
        primaryDoctorName = primaryDoctorName,
        primaryDoctorPhone = primaryDoctorPhone,
        insuranceProvider = insurances.firstOrNull()?.provider,
        insurancePolicyNumber = insurances.firstOrNull()?.policyNumber,
        isDefaultPatient = isDefaultPatient,
        avatarColor = avatarColor
    )
}

fun NonEmergencyBookingEntity.toModel(): NonEmergencyBooking {
    return NonEmergencyBooking(
        id = id,
        patientName = patientName,
        phone = phone,
        serviceType = serviceType,
        pickupAddress = pickupAddress,
        dropAddress = dropAddress,
        scheduledDate = scheduledDate,
        scheduledTime = scheduledTime,
        specialAssistance = if (specialAssistance.isBlank()) emptyList() else specialAssistance.split(",").map { it.trim() },
        status = status
    )
}

fun NonEmergencyBooking.toEntity(): NonEmergencyBookingEntity {
    return NonEmergencyBookingEntity(
        id = id,
        patientName = patientName,
        phone = phone,
        serviceType = serviceType,
        pickupAddress = pickupAddress,
        dropAddress = dropAddress,
        scheduledDate = scheduledDate,
        scheduledTime = scheduledTime,
        specialAssistance = specialAssistance.joinToString(", "),
        status = status
    )
}

fun HospitalEntity.toModel(distanceKm: Double = 0.0): Hospital {
    return Hospital(
        id = hospitalId,
        name = name,
        address = address,
        lat = latitude,
        lng = longitude,
        phone = phone,
        hospitalType = hospitalType,
        emergencyAvailable = emergencyAvailable,
        is24x7 = is24x7,
        specialities = if (specialities.isBlank()) emptyList() else specialities.split(",").map { it.trim() },
        activeStatus = activeStatus,
        distanceKm = distanceKm
    )
}

fun Hospital.toEntity(): HospitalEntity {
    return HospitalEntity(
        hospitalId = id,
        name = name,
        address = address,
        latitude = lat,
        longitude = lng,
        phone = phone,
        hospitalType = hospitalType,
        emergencyAvailable = emergencyAvailable,
        is24x7 = is24x7,
        specialities = specialities.joinToString(", "),
        activeStatus = activeStatus
    )
}

fun com.example.aapatmitra.data.entity.MedicalReportEntity.toModel(): com.example.aapatmitra.model.MedicalReport {
    return com.example.aapatmitra.model.MedicalReport(
        id = id, title = title, date = date, category = category,
        doctorOrHospital = doctorOrHospital, summary = summary,
        tags = if (tags.isBlank()) emptyList() else tags.split(",").map { it.trim() },
        pdfUri = pdfUri
    )
}

fun com.example.aapatmitra.model.MedicalReport.toEntity(ownerId: String): com.example.aapatmitra.data.entity.MedicalReportEntity {
    return com.example.aapatmitra.data.entity.MedicalReportEntity(
        id = id, ownerId = ownerId, title = title, date = date, category = category,
        doctorOrHospital = doctorOrHospital, summary = summary,
        tags = tags.joinToString(","), pdfUri = pdfUri
    )
}
