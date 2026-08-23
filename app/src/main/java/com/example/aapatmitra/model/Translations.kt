package com.example.aapatmitra.model

data class AppTranslations(
    val appTitle: String,
    val tagline: String,
    val emergencySos: String,
    val nonEmergency: String,
    val bookAmbulance: String,
    val selectHospital: String,
    val familyPortal: String,
    val profileVault: String,
    val call108: String,
    val confirmPickup: String,
    val hospitalPreAdmission: String,
    val insuranceDesk: String,
    val cancelEmergency: String,
    val eta: String,
    val status: String
)

object Translations {
    private val en = AppTranslations(
        appTitle = "AapatMitra",
        tagline = "National Emergency Ambulance & Green Corridor Dispatch",
        emergencySos = "EMERGENCY SOS",
        nonEmergency = "Non-Emergency Medical Transport",
        bookAmbulance = "Book Ambulance",
        selectHospital = "Select Destination Hospital",
        familyPortal = "Family Medical Vault",
        profileVault = "Identity & Insurance",
        call108 = "Call 108 Emergency",
        confirmPickup = "Confirm Patient Picked Up",
        hospitalPreAdmission = "Hospital Pre-Admission",
        insuranceDesk = "Cashless Insurance Desk",
        cancelEmergency = "Cancel Emergency",
        eta = "ETA",
        status = "Status"
    )

    private val hi = AppTranslations(
        appTitle = "आपतमित्र",
        tagline = "राष्ट्रीय आपातकालीन एम्बुलेंस और ग्रीन कॉरिडोर डिस्पैच",
        emergencySos = "आपातकालीन SOS",
        nonEmergency = "गैर-आपातकालीन चिकित्सा परिवहन",
        bookAmbulance = "एम्बुलेंस बुक करें",
        selectHospital = "अस्पताल चुनें",
        familyPortal = "पारिवारिक मेडिकल वॉल्ट",
        profileVault = "पहचान और बीमा",
        call108 = "108 पर कॉल करें",
        confirmPickup = "मरीज बैठ गया (पुष्टि करें)",
        hospitalPreAdmission = "अस्पताल पूर्व-प्रवेश फॉर्म",
        insuranceDesk = "कैशलेस बीमा सहायता",
        cancelEmergency = "आपातकाल रद्द करें",
        eta = "समय",
        status = "स्थिति"
    )

    fun get(lang: Language): AppTranslations = when (lang) {
        Language.HI -> hi
        else -> en
    }
}
