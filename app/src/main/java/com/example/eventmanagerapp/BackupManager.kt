package com.example.eventmanagerapp.data

import android.content.Context
import android.net.Uri
import com.example.eventmanager.data.EventRepository
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object BackupManager {

    fun exportDataToJson(context: Context): File? {
        return try {
            val events = EventRepository.getAllEvents()
            val jsonRoot = JSONObject()
            val jsonEventsArray = JSONArray()

            for (event in events) {
                val eventObj = JSONObject().apply {
                    put("name", event.name)
                    put("date", event.date)
                    put("location", event.location)
                    put("organizer", event.organizer)
                    put("description", event.description)
                    put("contactEmail", event.contactEmail)
                    put("contactPhone", event.contactPhone)
                    put("type", event.type.displayName)
                    put("status", event.status.displayName)
                }

                val sessions = EventRepository.getSessionsForEvent(event.id)
                val jsonSessionsArray = JSONArray()
                for (session in sessions) {
                    val sessionObj = JSONObject().apply {
                        put("name", session.name)
                        put("time", session.time)
                        put("speaker", session.speaker)
                        put("room", session.room)
                        put("type", session.type.displayName)
                        put("description", session.description)
                    }
                    jsonSessionsArray.put(sessionObj)
                }
                eventObj.put("sessions", jsonSessionsArray)
                jsonEventsArray.put(eventObj)
            }
            jsonRoot.put("events", jsonEventsArray)

            val file = File(context.cacheDir, "event_manager_backup.json")
            file.writeText(jsonRoot.toString())
            file
        } catch (e: Exception) {
            null
        }
    }

    fun importDataFromJson(context: Context, uri: Uri, onResult: (Boolean, String) -> Unit) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val jsonString = inputStream?.bufferedReader().use { it?.readText() } ?: run {
                onResult(false, "Failed to read backup file")
                return
            }

            val jsonRoot = JSONObject(jsonString)
            val jsonEventsArray = jsonRoot.getJSONArray("events")
            var importedCount = 0

            for (i in 0 until jsonEventsArray.length()) {
                val eventObj = jsonEventsArray.getJSONObject(i)
                val event = Event(
                    id = 0,
                    name = eventObj.getString("name"),
                    date = eventObj.getString("date"),
                    location = eventObj.getString("location"),
                    organizer = eventObj.getString("organizer"),
                    description = eventObj.optString("description", ""),
                    contactEmail = eventObj.optString("contactEmail", ""),
                    contactPhone = eventObj.optString("contactPhone", ""),
                    type = EventType.fromString(eventObj.getString("type")),
                    status = EventStatus.fromString(eventObj.getString("status"))
                )

                val isSuccess = EventRepository.addEvent(event)

                if (isSuccess) {
                    importedCount++

                    val matchingEvent = EventRepository.getAllEvents().find { it.name == event.name && it.date == event.date }
                    val eventId = matchingEvent?.id ?: 0

                    if (eventId > 0 && eventObj.has("sessions")) {
                        val jsonSessionsArray = eventObj.getJSONArray("sessions")
                        for (j in 0 until jsonSessionsArray.length()) {
                            val sessionObj = jsonSessionsArray.getJSONObject(j)
                            val session = Session(
                                id = 0,
                                eventId = eventId,
                                name = sessionObj.getString("name"),
                                time = sessionObj.getString("time"),
                                speaker = sessionObj.optString("speaker", ""),
                                room = sessionObj.optString("room", ""),
                                type = SessionType.fromString(sessionObj.getString("type")),
                                description = sessionObj.optString("description", "")
                            )
                            EventRepository.addSession(session)
                        }
                    }
                }
            }
            onResult(true, "Successfully imported $importedCount events!")
        } catch (e: Exception) {
            onResult(false, "Import failed: ${e.localizedMessage}")
        }
    }
}