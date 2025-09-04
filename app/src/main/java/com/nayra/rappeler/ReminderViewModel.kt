package com.nayra.rappeler

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

class ReminderViewModel : ViewModel() {

    private val _reminders = mutableStateListOf<Reminder>()
    val reminders: List<Reminder> get() = _reminders

    fun addReminder(
        title: String,
        notes: String?,
        latitude: Double?,
        longitude: Double?,
        locationName: String?
    ) {
        val newReminder = Reminder(
            title = title,
            notes = notes?.ifBlank { null },
            latitude = latitude,
            longitude = longitude,
            locationName = locationName?.ifBlank { null }
        )
        _reminders.add(newReminder)
    }

    fun getReminderById(id: String): Reminder? {
        return _reminders.find { it.id == id }
    }

    fun updateReminder(
        id: String,
        newTitle: String,
        newNotes: String?,
        newLatitude: Double?,
        newLongitude: Double?,
        newLocationName: String?
    ) {
        val index = _reminders.indexOfFirst { it.id == id }
        if (index != -1) {
            val updatedReminder = _reminders[index].copy(
                title = newTitle,
                notes = newNotes?.ifBlank { null },
                latitude = newLatitude,
                longitude = newLongitude,
                locationName = newLocationName?.ifBlank { null }
            )
            _reminders[index] = updatedReminder
        }
    }

    fun removeReminder(reminder: Reminder) {
        _reminders.remove(reminder)
    }

    fun updateReminderStatus(reminderId: String, isActive: Boolean) {
        val index = _reminders.indexOfFirst { it.id == reminderId }
        if (index != -1) {
            _reminders[index] = _reminders[index].copy(isActive = isActive)
        }
    }

    // init {
    //     // Sample data for testing with location
    //     _reminders.addAll(
    //         listOf(
    //             Reminder(title = "Pick up package", notes = "From post office", latitude = 34.0522, longitude = -118.2437, locationName = "LA Post Office"),
    //             Reminder(title = "Meeting with Alex", notes = "Discuss Q3 roadmap", latitude = 40.7128, longitude = -74.0060, locationName = "NYC Office"),
    //             Reminder(title = "Gym session", isActive = false)
    //         )
    //     )
    // }
}
