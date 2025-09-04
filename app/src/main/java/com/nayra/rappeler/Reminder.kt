package com.nayra.rappeler

import java.util.UUID

data class Reminder(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val notes: String? = null,
    val latitude: Double? = null,    // New field for latitude
    val longitude: Double? = null,   // New field for longitude
    val locationName: String? = null, // New field for a human-readable location name
    val isActive: Boolean = true
)