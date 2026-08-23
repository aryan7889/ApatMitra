package com.example.aapatmitra.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val phone: String, // Normalized phone (e.g. "+91 98765 43210" or "9876543210")
    val name: String,
    val password: String,
    val email: String = "",
    val age: Int = 34,
    val gender: String = "Male",
    val householdPhone: String = "",
    val bloodGroup: String = "O+",
    val address: String = "",
    val latitude: Double = 28.4595,
    val longitude: Double = 77.0725,
    val allergies: String = "",
    val chronicConditions: String = "",
    val emergencyNotes: String = "",
    val isLoggedIn: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "primary_user",
    val name: String,
    val email: String,
    val phone: String,
    val password: String = "1234",
    val age: Int = 34,
    val gender: String = "Male",
    val householdPhone: String = "+91 98765 43210",
    val bloodGroup: String = "O+",
    val address: String = "Flat 402, Lotus Towers, Golf Course Road, Sector 54, Gurugram",
    val latitude: Double = 28.4595,
    val longitude: Double = 77.0725,
    val allergies: String = "Penicillin, Dust",
    val chronicConditions: String = "Mild Hypertension",
    val emergencyNotes: String = "Keep oxygen concentrator standby. Allergic to Sulfa drugs.",
    val isLoggedIn: Boolean = false
)

@Entity(tableName = "insurance_policies")
data class InsuranceEntity(
    @PrimaryKey val id: String,
    val provider: String,
    val policyNumber: String,
    val policyHolder: String,
    val sumInsured: String,
    val expiryDate: String,
    val isVerified: Boolean = false,
    val verificationCode: String? = null,
    val pdfUri: String? = null,
    val tpaDeskPhone: String = "1800-425-2255",
    val coverageType: String = "Cashless",
    val networkHospitals: String = "Medanta, Fortis, Max Healthcare, Artemis",
    val notes: String? = null
)

@Entity(tableName = "angel_contacts")
data class AngelContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val relation: String,
    val phone: String,
    val preferredLanguage: String = "English",
    val notificationPreference: String = "Push & Siren Alert",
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

@Entity(tableName = "angel_requests")
data class AngelRequestEntity(
    @PrimaryKey val requestId: String,
    val senderPhone: String,
    val senderName: String,
    val receiverPhone: String,
    val relation: String = "Guardian Angel",
    val status: String = "PENDING", // "PENDING", "ACCEPTED", "DECLINED"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "driver_accounts")
data class DriverAccountEntity(
    @PrimaryKey val driverId: String,
    val name: String,
    val phone: String,
    val pin: String = "1080",
    val email: String = "",
    val licenseNumber: String = "",
    val vehicleNo: String = "",
    val vehicleType: String = "ALS",
    val hospitalAffiliation: String = "Independent Fleet",
    val equipment: String = "Oxygen Cylinder, AED Defibrillator, Stretcher, First Aid Kit",
    val rating: Double = 4.9,
    val totalTrips: Int = 0,
    val dutyStatus: String = "ONLINE",
    val currentLat: Double = 28.4550,
    val currentLng: Double = 77.0810,
    val badgeNumber: String = "EMT-PILOT-01",
    val isVerified: Boolean = false,
    val isLoggedIn: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey val id: String,
    val name: String,
    val relation: String,
    val age: Int,
    val gender: String,
    val phone: String,
    val householdAnchorPhone: String? = null,
    val bloodGroup: String,
    val address: String,
    val allergies: String = "",
    val chronicConditions: String = "",
    val emergencyNotes: String = "",
    val primaryDoctorName: String? = null,
    val primaryDoctorPhone: String? = null,
    val insuranceProvider: String? = null,
    val insurancePolicyNumber: String? = null,
    val isDefaultPatient: Boolean = false,
    val avatarColor: String = "blue"
)

@Entity(tableName = "non_emergency_bookings")
data class NonEmergencyBookingEntity(
    @PrimaryKey val id: String,
    val patientName: String,
    val phone: String,
    val serviceType: String,
    val pickupAddress: String,
    val dropAddress: String,
    val scheduledDate: String,
    val scheduledTime: String,
    val specialAssistance: String = "",
    val status: String = "confirmed"
)

@Entity(tableName = "hospitals")
data class HospitalEntity(
    @PrimaryKey val hospitalId: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val phone: String,
    val hospitalType: String,
    val emergencyAvailable: Boolean = true,
    val is24x7: Boolean = true,
    val specialities: String,
    val activeStatus: String = "ACTIVE"
)

@androidx.room.Entity(tableName = "medical_reports")
data class MedicalReportEntity(
    @androidx.room.PrimaryKey val id: String,
    val ownerId: String,
    val title: String,
    val date: String,
    val category: String,
    val doctorOrHospital: String,
    val summary: String,
    val tags: String,
    val pdfUri: String? = null
)
