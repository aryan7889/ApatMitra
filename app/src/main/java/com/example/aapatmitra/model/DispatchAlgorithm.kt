package com.example.aapatmitra.model

data class DispatchResult(
    val ambulance: Ambulance?,
    val matchScore: Double,
    val reason: String
)

object DispatchAlgorithm {
    fun findBestAmbulance(
        targetHospital: Hospital,
        currentRadiusKm: Double,
        availableAmbulances: List<Ambulance>
    ): DispatchResult {
        val candidates = availableAmbulances.filter { it.distanceKm <= currentRadiusKm }
        if (candidates.isEmpty()) {
            return DispatchResult(null, 0.0, "No available ambulance in ${currentRadiusKm}km")
        }

        // Priority 1: Hospital affiliated
        val hospitalOwned = candidates.firstOrNull { it.hospitalAffiliation == targetHospital.name }
        if (hospitalOwned != null) {
            return DispatchResult(hospitalOwned, 98.5, "Direct hospital-affiliated ALS unit dispatched")
        }

        // Priority 2: Closest distance
        val nearest = candidates.minByOrNull { it.distanceKm }
        return DispatchResult(nearest, 92.0, "Nearest active ALS emergency unit dispatched")
    }
}
