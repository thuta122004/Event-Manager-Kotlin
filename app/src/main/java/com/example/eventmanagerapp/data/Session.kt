package com.example.eventmanagerapp.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

enum class SessionType(val displayName: String) {
    WORKSHOP("Workshop"),
    PRESENTATION("Presentation"),
    PANEL_DISCUSSION("Panel Discussion"),
    NETWORKING("Networking"),
    KEYNOTE("Keynote"),
    OTHERS("Others");

    companion object {
        fun fromString(value: String): SessionType {
            return entries.find { it.displayName.equals(value, ignoreCase = true) } ?: OTHERS
        }

        fun getAllNames(): List<String> = entries.map { it.displayName }
    }
}

@Parcelize
data class Session(
    val id: Int = 0,
    val eventId: Int,
    val name: String,
    val time: String,
    val speaker: String = "",
    val room: String = "",
    val type: SessionType,
    val description: String = ""
) : Parcelable