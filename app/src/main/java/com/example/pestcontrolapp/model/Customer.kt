package com.example.pestcontrolapp.model

import com.google.firebase.firestore.Exclude
import java.io.Serializable

/**
 * Represents a pest control service customer record stored in Firebase Firestore.
 */
data class Customer(
    var id: String? = null,
    var fullName: String = "",
    var phone: String = "",
    var email: String = "",
    var address: String = "",
    var city: String = "",
    var pincode: String = "",
    var pestType: String = "General Pest Control",
    var infestationLevel: String = "Medium",
    var preferredDate: String = "",
    var notes: String = "",
    var status: String = "Pending", // Pending, Scheduled, Completed, Cancelled
    var createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis()
) : Serializable {

    companion object {
        const val STATUS_PENDING = "Pending"
        const val STATUS_SCHEDULED = "Scheduled"
        const val STATUS_COMPLETED = "Completed"
        const val STATUS_CANCELLED = "Cancelled"

        val PEST_TYPES = listOf(
            "General Pest Control",
            "Cockroach Control",
            "Rodent Control",
            "Termite Control",
            "Bed Bug Control",
            "Mosquito Control",
            "Ant Control",
            "Other"
        )

        val INFESTATION_LEVELS = listOf("Low", "Medium", "High")
    }

    @Exclude
    fun hasRequiredFields(): Boolean {
        return fullName.isNotBlank() &&
            phone.isNotBlank() &&
            pestType.isNotBlank()
    }
}
