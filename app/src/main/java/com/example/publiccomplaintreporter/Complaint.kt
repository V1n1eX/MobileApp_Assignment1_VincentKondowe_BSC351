package com.example.publiccomplaintreporter

/**
 * Data class representing a public complaint.
 * All fields have default values so Firestore deserialization won't fail.
 */
data class Complaint(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val category: String = "",
    val imageUrl: String = "",
    val status: String = "Pending",
    val timestamp: Long = System.currentTimeMillis()
)
