package com.example.eventmanager.data

import android.content.Context
import com.example.eventmanagerapp.data.Event
import com.example.eventmanagerapp.data.Session

object EventRepository {
    private lateinit var dbHelper: EventDbHelper

    fun init(context: Context) {
        if (!::dbHelper.isInitialized) {
            dbHelper = EventDbHelper(context.applicationContext)
        }
    }

    fun getAllEvents(): List<Event> = dbHelper.getAllEvents()
    fun addEvent(event: Event): Boolean = dbHelper.insertEvent(event) > -1
    fun updateEvent(event: Event): Boolean = dbHelper.updateEvent(event) > 0
    fun deleteEvent(eventId: Int): Boolean = dbHelper.deleteEvent(eventId) > 0
    fun isDuplicateEvent(name: String, date: String, excludeId: Int): Boolean = dbHelper.isDuplicateEvent(name, date, excludeId)

    fun getSessionsForEvent(eventId: Int): List<Session> = dbHelper.getSessionsForEvent(eventId)
    fun addSession(session: Session): Boolean = dbHelper.insertSession(session) > -1
    fun updateSession(session: Session): Boolean = dbHelper.updateSession(session) > 0
    fun deleteSession(sessionId: Int): Boolean = dbHelper.deleteSession(sessionId) > 0

    fun searchEvents(query: String): List<Event> = dbHelper.searchEvents(query)

    fun advancedSearchEvents(date: String?, organizer: String?): List<Event> = dbHelper.advancedSearchEvents(date, organizer)

    fun searchSessions(eventId: Int, query: String): List<Session> = dbHelper.searchSessions(eventId, query)
}