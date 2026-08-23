package com.example.aapatmitra.model

enum class Language(val code: String, val label: String, val nativeName: String, val flag: String) {
    EN("en", "English", "English", "🇬🇧"),
    HI("hi", "Hindi", "हिन्दी", "🇮🇳"),
    BN("bn", "Bengali", "বাংলা", "🇮🇳"),
    TA("ta", "Tamil", "தமிழ்", "🇮🇳"),
    TE("te", "Telugu", "తెలుగు", "🇮🇳"),
    MR("mr", "Marathi", "मराठी", "🇮🇳"),
    ES("es", "Spanish", "Español", "🇪🇸"),
    FR("fr", "French", "Français", "🇫🇷"),
    DE("de", "German", "Deutsch", "🇩🇪");

    companion object {
        fun fromCode(code: String): Language = entries.firstOrNull { it.code == code } ?: EN
    }
}

data class FamilyMember(
    val id: String,
    val name: String,
    val relation: String, // 'Self', 'Spouse', 'Father', 'Mother', 'Son', 'Daughter', 'Brother', 'Sister', 'Grandfather', 'Grandmother', 'In-law', 'Other'
    val age: Int,
    val gender: String, // 'Male', 'Female', 'Other'
    val phone: String,
    val householdAnchorPhone: String? = null,
    val bloodGroup: String,
    val address: String,
    val allergies: List<String> = emptyList(),
    val chronicConditions: List<String> = emptyList(),
    val emergencyNotes: String = "",
    val primaryDoctorName: String? = null,
    val primaryDoctorPhone: String? = null,
    val insurances: List<InsurancePolicy> = emptyList(),
    val reports: List<MedicalReport> = emptyList(),
    val isDefaultPatient: Boolean = false,
    val avatarColor: String = "blue"
)

data class UserProfile(
    val name: String,
    val email: String = "kandpalu23@gmail.com",
    val age: Int = 34,
    val gender: String = "Male",
    val phone: String = "+91 98765 43210",
    val householdPhone: String? = "+91 98765 43210",
    val bloodGroup: String = "O+",
    val address: String = "Flat 402, Lotus Towers, Golf Course Road, Sector 54, Gurugram",
    val latitude: Double = 28.4595,
    val longitude: Double = 77.0725,
    val allergies: List<String> = emptyList(),
    val chronicConditions: List<String> = emptyList(),
    val emergencyNotes: String = "",
    val isLoggedIn: Boolean = false
)

data class AngelContact(
    val id: String,
    val name: String,
    val relation: String,
    val phone: String,
    val preferredLanguage: String = "English",
    val notificationPreference: String = "Push & Siren Alert", // "Push & Siren Alert", "SMS Alert", "Automated Voice Alert"
    val notifyOnEmergency: Boolean = true,
    val status: String = "ACTIVE", // "PENDING", "ACTIVE", "DECLINED"
    val canViewLocation: Boolean = true,
    val canTrackAmbulance: Boolean = true,
    val canViewHospital: Boolean = true,
    val canSubmitAssistance: Boolean = true,
    val lastAlertStatus: String = "idle", // 'idle', 'calling', 'connected', 'notified', 'opened', 'acknowledged', 'assistance_submitted'
    val lastAlertTime: String? = null,
    val assistanceNotes: String? = null
)

data class AngelRequest(
    val requestId: String,
    val senderPhone: String,
    val senderName: String,
    val receiverPhone: String,
    val relation: String = "Guardian Angel",
    val status: String = "PENDING", // "PENDING", "ACCEPTED", "DECLINED"
    val timestamp: Long = System.currentTimeMillis()
)

data class InsurancePolicy(
    val id: String,
    val provider: String,
    val policyNumber: String,
    val policyHolder: String,
    val sumInsured: String,
    val expiryDate: String,
    val isVerified: Boolean = false,
    val verificationCode: String? = null,
    val pdfUri: String? = null,
    val tpaDeskPhone: String = "1800-425-2255",
    val coverageType: String = "Cashless", // 'Cashless', 'Reimbursement', 'Both'
    val networkHospitals: List<String> = emptyList(),
    val verificationDate: String? = null,
    val notes: String? = null
)

data class MedicalReport(
    val id: String,
    val title: String,
    val date: String,
    val category: String, // 'Discharge Summary', 'Prescription', 'Lab Report', 'ECG/Cardiology', 'Radiology', 'Other'
    val doctorOrHospital: String,
    val summary: String,
    val tags: List<String> = emptyList(),
    val pdfUri: String? = null
)

data class Ambulance(
    val id: String,
    val name: String,
    val driverName: String,
    val driverPhone: String,
    val vehicleNo: String,
    val type: String, // 'ALS', 'BLS', 'ICU', 'PatientTransport'
    val hospitalAffiliation: String? = null,
    val isPrivateHospitalOwned: Boolean = false,
    val rating: Double = 4.8,
    val etaMinutes: Int = 5,
    val distanceKm: Double = 2.5,
    val currentLocationName: String = "Nearby Hub",
    val lat: Double = 28.4550,
    val lng: Double = 77.0810,
    val equipment: List<String> = emptyList(),
    val status: String = "available" // 'available', 'dispatched', 'stalled', 'arrived'
)

data class Hospital(
    val id: String,
    val name: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val phone: String,
    val hospitalType: String,
    val emergencyAvailable: Boolean = true,
    val is24x7: Boolean = true,
    val specialities: List<String> = emptyList(),
    val activeStatus: String = "ACTIVE",
    val distanceKm: Double = 0.0
) {
    val emergencyPhone: String get() = phone
    val specialties: List<String> get() = specialities
}

data class PatientVitals(
    val bp: String = "120/80 mmHg",
    val pulse: String = "78 bpm",
    val spO2: String = "98%",
    val temperature: String = "98.6°F"
)

data class HospitalFormData(
    val patientName: String = "",
    val age: Int = 0,
    val gender: String = "",
    val bloodGroup: String = "",
    val primaryComplaint: String = "",
    val painScale: Int = 5,
    val vitals: PatientVitals = PatientVitals(),
    val selectedInsuranceId: String = "",
    val allergies: String = "",
    val attachedReportIds: List<String> = emptyList(),
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val additionalNotes: String = "",
    val submittedAt: String? = null
)

enum class DispatchStatus {
    IDLE,
    SEARCHING,
    DRIVER_ASSIGNED,
    HOSPITAL_ACCEPTED,
    EN_ROUTE_PICKUP,
    PATIENT_PICKED_UP,
    EN_ROUTE_HOSPITAL,
    ARRIVED_HOSPITAL,
    STALLED_REDISPATCHING
}

data class NonEmergencyBooking(
    val id: String,
    val patientName: String,
    val phone: String,
    val serviceType: String, // 'Scheduled Clinic Visit', 'Dialysis Transfer', 'Wheelchair Van', 'Inter-facility Transfer'
    val pickupAddress: String,
    val dropAddress: String,
    val scheduledDate: String,
    val scheduledTime: String,
    val specialAssistance: List<String> = emptyList(),
    val status: String = "confirmed" // 'confirmed', 'pending', 'completed'
)

enum class AppRole(val label: String) {
    PATIENT("Citizen / Patient"),
    DRIVER("Ambulance Driver / EMT")
}

data class DriverProfile(
    val driverId: String,
    val name: String,
    val phone: String,
    val rating: Double = 4.9,
    val totalTrips: Int = 342,
    val ambulance: Ambulance,
    val dutyStatus: String = "ONLINE", // "ONLINE", "OFFLINE", "ON_TRIP"
    val currentLat: Double = 28.4550,
    val currentLng: Double = 77.0810,
    val heading: Float = 45f,
    val speedKmH: Int = 48,
    val badgeNumber: String = "EMT-NCR-8891"
)

data class EmergencyBroadcastRequest(
    val requestId: String,
    val patientId: String = "fam-1",
    val patientName: String,
    val patientAge: Int,
    val patientGender: String,
    val patientPhone: String,
    val bloodGroup: String,
    val pickupAddress: String,
    val pickupLat: Double = 28.4480,
    val pickupLng: Double = 77.0910,
    val destinationHospital: Hospital,
    val severity: String = "CRITICAL (ALS Required)",
    val allergies: List<String> = emptyList(),
    val chronicConditions: List<String> = emptyList(),
    val emergencyNotes: String = "",
    val insuranceProvider: String? = null,
    val insurancePolicyNumber: String? = null,
    val isCashless: Boolean = true,
    val createdAtTimestamp: Long = System.currentTimeMillis(),
    val status: String = "BROADCASTING", // BROADCASTING, ACCEPTED, EN_ROUTE_PICKUP, PATIENT_PICKED_UP, EN_ROUTE_HOSPITAL, ARRIVED, CANCELLED
    val assignedDriverId: String? = null,
    val assignedAmbulanceId: String? = null,
    val driverLiveLat: Double = 28.4550,
    val driverLiveLng: Double = 77.0810,
    val driverEtaMinutes: Int = 5,
    val driverDistanceKm: Double = 2.4,
    val progressPercent: Int = 10,
    val handoverNotes: String = ""
)

data class ChatMessage(
    val id: String,
    val sender: String, // 'user', 'assistant', 'system', 'driver', 'patient'
    val text: String,
    val timestamp: String,
    val quickReplies: List<String> = emptyList()
)

data class AmbulanceHealthData(
    val vehicleNo: String,
    val overallHealthScore: Int = 96,
    val readinessStatus: String = "MISSION READY (ALS Tier-1)",
    val analyzedBy: String = "AapatMitra Fleet Analytics AI",
    val lastSyncTime: String = "Live • 2s ago (OBD-II IoT)",
    val engineHealthPercent: Int = 98,
    val fuelPercent: Int = 84,
    val fuelRangeKm: Int = 480,
    val primaryBatteryVolts: Double = 14.2,
    val medicalInverterHealth: Int = 100,
    val oxygenTankAPsi: Int = 1850,
    val oxygenTankAMaxPsi: Int = 2000,
    val oxygenTankBPsi: Int = 2000,
    val oxygenTankBMaxPsi: Int = 2000,
    val ventilatorBatteryPercent: Int = 98,
    val ventilatorStatus: String = "Calibrated & Normal",
    val defibrillatorStatus: String = "Self-Test Passed • Ready",
    val defibrillatorPadsExpiry: String = "Nov 2027",
    val suctionPumpMmHg: Int = -600,
    val fridgeTempCelsius: Double = 4.2,
    val frontBrakePadPercent: Int = 88,
    val rearBrakePadPercent: Int = 84,
    val tirePressureFlPsi: Double = 35.0,
    val tirePressureFrPsi: Double = 35.2,
    val tirePressureRlPsi: Double = 38.0,
    val tirePressureRrPsi: Double = 38.1,
    val sirenStrobeStatus: String = "120 dB Operational",
    val gpsTelematicsStatus: String = "5G Uplink • -64 dBm",
    val dashcamStatus: String = "Recording 1080p Live",
    val nextServiceDueKm: Int = 2150,
    val nextServiceDueDays: Int = 42,
    val fitnessCertExpiry: String = "Nov 2026",
    val insuranceStatus: String = "Active • Cashless Fleet Coverage"
)
