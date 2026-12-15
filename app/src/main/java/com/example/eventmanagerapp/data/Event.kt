package com.example.eventmanagerapp.data

import android.os.Parcelable
import com.example.eventmanagerapp.R
import kotlinx.parcelize.Parcelize

enum class EventType(val displayName: String, val colorResId: Int) {
    CONFERENCE("Conference", R.color.type_conference),
    WORKSHOP("Workshop", R.color.type_workshop),
    SEMINAR("Seminar", R.color.type_seminar),
    SOCIAL("Social", R.color.type_social),
    OTHER("Other", R.color.type_other);

    companion object {
        fun fromString(value: String): EventType {
            return entries.find { it.displayName.equals(value, ignoreCase = true) } ?: OTHER
        }

        fun getAllNames(): List<String> = entries.map { it.displayName }
    }
}

enum class EventStatus(val displayName: String) {
    UPCOMING("Upcoming"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    companion object {
        fun fromString(value: String): EventStatus {
            return entries.find { it.displayName.equals(value, ignoreCase = true) } ?: UPCOMING
        }

        fun getAllNames(): List<String> = entries.map { it.displayName }
    }
}

@Parcelize
data class Event(
    val id: Int = 0,
    val name: String,
    val date: String,
    val location: String,
    val organizer: String,
    val description: String = "",
    val contactEmail: String = "",
    val contactPhone: String = "",
    val type: EventType,
    val status: EventStatus = EventStatus.UPCOMING
) : Parcelable