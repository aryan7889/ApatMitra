package com.example.aapatmitra.model

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Real-time inter-app event and broadcast dispatcher hub.
 * Synchronizes emergency dispatch broadcasts, live tracking coordinates,
 * driver duty status, and live chat between Citizen App and Driver Partner App.
 */
object EmergencyDispatcherHub {
    val defaultDriverProfile = DriverProfile(
        driverId = "drv_pilot_primary",
        name = "Paramedic Pilot",
        phone = "+91 98111 00108",
        rating = 4.9,
        totalTrips = 1,
        ambulance = Ambulance(
            id = "amb_pilot_1",
            name = "AapatMitra ALS Rapid Unit",
            driverName = "Paramedic Pilot",
            driverPhone = "+91 98111 00108",
            vehicleNo = "UP-16-AM-108",
            type = "ALS",
            hospitalAffiliation = "Jaypee Hospital Noida",
            isPrivateHospitalOwned = true,
            rating = 4.9,
            etaMinutes = 4,
            distanceKm = 1.8,
            currentLocationName = "Sector 128 Standby",
            lat = 28.5173,
            lng = 77.3697,
            equipment = listOf("Ventilator", "Defibrillator / AED", "Cardiac Monitor", "Oxygen Cylinder", "Spine Board", "Suction Unit"),
            status = "available"
        ),
        dutyStatus = "ONLINE",
        currentLat = 28.5173,
        currentLng = 77.3697,
        badgeNumber = "EMT-NCR-108"
    )

    val appRole = MutableStateFlow(AppRole.PATIENT)
    val activeUserAccount = MutableStateFlow<UserProfile?>(null)
    val isDriverLoggedIn = MutableStateFlow(false)
    val activeEmergencyBroadcast = MutableStateFlow<EmergencyBroadcastRequest?>(null)
    val dispatchStatus = MutableStateFlow(DispatchStatus.IDLE)
    val isEmergencyActive = MutableStateFlow(false)
    val activeAmbulance = MutableStateFlow<Ambulance?>(null)
    val routeProgressPercent = MutableStateFlow(0)
    val remainingEtaMinutes = MutableStateFlow(6)
    val remainingDistanceKm = MutableStateFlow(2.4)
    val isPatientPickedUp = MutableStateFlow(false)
    val isStalled = MutableStateFlow(false)
    val activeDriver = MutableStateFlow<DriverProfile>(defaultDriverProfile)
    val allDrivers = MutableStateFlow<List<DriverProfile>>(emptyList())
    val chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "1",
                sender = "assistant",
                text = "Hello! I am your AapatMitra Emergency Insurance & TPA Assistant. How can I assist with your cashless claim or network hospital verification today?",
                timestamp = "Now",
                quickReplies = listOf("Check Cashless Network", "Pre-Authorization Steps", "Required Documents")
            )
        )
    )
    val hospitalFormData = MutableStateFlow(HospitalFormData())
    val hospitalFormSubmitted = MutableStateFlow(false)
    val passedRequestIds = MutableStateFlow<Set<String>>(emptySet())
}
