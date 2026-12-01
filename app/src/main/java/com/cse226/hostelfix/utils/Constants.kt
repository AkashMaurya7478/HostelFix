package com.cse226.hostelfix.utils

/**
 * Global application constants.
 */
object Constants {
    // Firestore Collections
    const val COLLECTION_USERS = "users"
    const val COLLECTION_COMPLAINTS = "complaints"
    const val COLLECTION_DEPARTMENTS = "departments"
    const val COLLECTION_NOTIFICATIONS = "notifications"
    const val COLLECTION_FEEDBACK = "feedback"
    const val SUBCOLLECTION_MESSAGES = "messages"

    // Storage Paths
    const val STORAGE_COMPLAINT_IMAGES = "complaints"
    const val STORAGE_PROFILE_IMAGES = "profiles"

    // Complaint Categories
    val COMPLAINT_CATEGORIES = listOf(
        "Electricity",
        "Plumbing",
        "Water Supply",
        "Wi-Fi and Internet",
        "Cleaning",
        "Furniture",
        "Room Maintenance",
        "Other"
    )

    // Maintenance Departments
    val MAINTENANCE_DEPARTMENTS = listOf(
        "Electrical Department",
        "Plumbing Department",
        "Water & Sanitation",
        "IT & Network Services",
        "Housekeeping & Cleaning",
        "Carpentry & Furniture",
        "Civil & Room Maintenance",
        "General Maintenance"
    )

    // Default Hostel Names
    val HOSTEL_NAMES = listOf(
        "BH5",
        "BH1",
        "BH2",
        "BH3",
        "BH4",
        "GH1",
        "GH2",
        "Aryabhatta Hostel",
        "Bhaskara Hostel",
        "Chanakya Hostel",
        "Dr. Kalam Hostel",
        "Gargi Girls Hostel",
        "Sarojini Girls Hostel",
        "Tagore Hostel",
        "Visvesvaraya Hostel"
    )

    // Default Blocks
    val HOSTEL_BLOCKS = listOf("Block A", "Block B", "Block C", "Block D")
}
