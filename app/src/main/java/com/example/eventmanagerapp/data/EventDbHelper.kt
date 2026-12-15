package com.example.eventmanager.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.eventmanagerapp.data.Event
import com.example.eventmanagerapp.data.EventStatus
import com.example.eventmanagerapp.data.EventType
import com.example.eventmanagerapp.data.Session
import com.example.eventmanagerapp.data.SessionType

class EventDbHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "event_manager.db"
        private const val DATABASE_VERSION = 3
        // Events Table
        private const val TABLE_EVENTS = "events"
        private const val COL_ID = "id"
        private const val COL_NAME = "name"
        private const val COL_DATE = "date"
        private const val COL_LOCATION = "location"
        private const val COL_ORGANIZER = "organizer"
        private const val COL_DESCRIPTION = "description"
        private const val COL_CONTACT_EMAIL = "contact_email"
        private const val COL_CONTACT_PHONE = "contact_phone"
        private const val COL_TYPE = "type"
        private const val COL_STATUS = "status"

        // Sessions Table
        private const val TABLE_SESSIONS = "sessions"
        private const val COL_SESSION_ID = "id"
        private const val COL_SESSION_EVENT_ID = "event_id"
        private const val COL_SESSION_NAME = "name"
        private const val COL_SESSION_TIME = "time"
        private const val COL_SESSION_SPEAKER = "speaker"
        private const val COL_SESSION_ROOM = "room"
        private const val COL_SESSION_TYPE = "type"
        private const val COL_SESSION_DESC = "description"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createEventsTable = """
            CREATE TABLE $TABLE_EVENTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_DATE TEXT NOT NULL,
                $COL_LOCATION TEXT NOT NULL,
                $COL_ORGANIZER TEXT NOT NULL,
                $COL_DESCRIPTION TEXT,
                $COL_CONTACT_EMAIL TEXT,
                $COL_CONTACT_PHONE TEXT,
                $COL_TYPE TEXT NOT NULL,
                $COL_STATUS TEXT NOT NULL
            )
        """.trimIndent()

        val createSessionsTable = """
            CREATE TABLE $TABLE_SESSIONS (
                $COL_SESSION_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_SESSION_EVENT_ID INTEGER NOT NULL,
                $COL_SESSION_NAME TEXT NOT NULL,
                $COL_SESSION_TIME TEXT NOT NULL,
                $COL_SESSION_SPEAKER TEXT,
                $COL_SESSION_ROOM TEXT,
                $COL_SESSION_TYPE TEXT NOT NULL,
                $COL_SESSION_DESC TEXT,
                FOREIGN KEY($COL_SESSION_EVENT_ID) REFERENCES $TABLE_EVENTS($COL_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        db?.execSQL(createEventsTable)
        db?.execSQL(createSessionsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, oldVersion2: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_SESSIONS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_EVENTS")
        onCreate(db)
    }

    fun insertEvent(event: Event): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAME, event.name)
            put(COL_DATE, event.date)
            put(COL_LOCATION, event.location)
            put(COL_ORGANIZER, event.organizer)
            put(COL_DESCRIPTION, event.description)
            put(COL_CONTACT_EMAIL, event.contactEmail)
            put(COL_CONTACT_PHONE, event.contactPhone)
            put(COL_TYPE, event.type.displayName)
            put(COL_STATUS, event.status.displayName)
        }
        val result = db.insert(TABLE_EVENTS, null, values)
        db.close()
        return result
    }

    fun getAllEvents(): List<Event> {
        val eventList = mutableListOf<Event>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_EVENTS ORDER BY $COL_ID DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val event = Event(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                    location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                    organizer = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORGANIZER)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)) ?: "",
                    contactEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_EMAIL)) ?: "",
                    contactPhone = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_PHONE)) ?: "",
                    type = EventType.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE))),
                    status = EventStatus.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)))
                )
                eventList.add(event)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return eventList
    }

    fun updateEvent(event: Event): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAME, event.name)
            put(COL_DATE, event.date)
            put(COL_LOCATION, event.location)
            put(COL_ORGANIZER, event.organizer)
            put(COL_DESCRIPTION, event.description)
            put(COL_CONTACT_EMAIL, event.contactEmail)
            put(COL_CONTACT_PHONE, event.contactPhone)
            put(COL_TYPE, event.type.displayName)
            put(COL_STATUS, event.status.displayName)
        }
        val rows = db.update(TABLE_EVENTS, values, "$COL_ID=?", arrayOf(event.id.toString()))
        db.close()
        return rows
    }

    fun deleteEvent(eventId: Int): Int {
        val db = writableDatabase
        val rows = db.delete(TABLE_EVENTS, "$COL_ID=?", arrayOf(eventId.toString()))
        db.close()
        return rows
    }

    fun isDuplicateEvent(name: String, date: String, excludeId: Int): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_ID FROM $TABLE_EVENTS WHERE LOWER($COL_NAME) = LOWER(?) AND $COL_DATE = ? AND $COL_ID != ?",
            arrayOf(name, date, excludeId.toString())
        )
        val exists = cursor.moveToFirst()
        cursor.close()
        db.close()
        return exists
    }

    fun insertSession(session: Session): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_SESSION_EVENT_ID, session.eventId)
            put(COL_SESSION_NAME, session.name)
            put(COL_SESSION_TIME, session.time)
            put(COL_SESSION_SPEAKER, session.speaker)
            put(COL_SESSION_ROOM, session.room)
            put(COL_SESSION_TYPE, session.type.displayName)
            put(COL_SESSION_DESC, session.description)
        }
        val result = db.insert(TABLE_SESSIONS, null, values)
        db.close()
        return result
    }

    fun getSessionsForEvent(eventId: Int): List<Session> {
        val sessionList = mutableListOf<Session>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_SESSIONS WHERE $COL_SESSION_EVENT_ID = ?", arrayOf(eventId.toString()))

        if (cursor.moveToFirst()) {
            do {
                val session = Session(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SESSION_ID)),
                    eventId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SESSION_EVENT_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_NAME)),
                    time = cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_TIME)),
                    speaker = cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_SPEAKER)) ?: "",
                    room = cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_ROOM)) ?: "",
                    type = SessionType.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_TYPE))),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_DESC)) ?: ""
                )
                sessionList.add(session)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return sessionList
    }

    fun updateSession(session: Session): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_SESSION_NAME, session.name)
            put(COL_SESSION_TIME, session.time)
            put(COL_SESSION_SPEAKER, session.speaker)
            put(COL_SESSION_ROOM, session.room)
            put(COL_SESSION_TYPE, session.type.displayName)
            put(COL_SESSION_DESC, session.description)
        }
        val rows = db.update(TABLE_SESSIONS, values, "$COL_SESSION_ID=?", arrayOf(session.id.toString()))
        db.close()
        return rows
    }

    fun deleteSession(sessionId: Int): Int {
        val db = writableDatabase
        val rows = db.delete(TABLE_SESSIONS, "$COL_SESSION_ID=?", arrayOf(sessionId.toString()))
        db.close()
        return rows
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    fun searchEvents(query: String): List<Event> {
        val eventList = mutableListOf<Event>()
        val db = readableDatabase
        val searchQuery = "%$query%"
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_EVENTS WHERE $COL_NAME LIKE ? OR $COL_DESCRIPTION LIKE ? ORDER BY $COL_ID DESC",
            arrayOf(searchQuery, searchQuery)
        )

        if (cursor.moveToFirst()) {
            do {
                val event = Event(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                    location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                    organizer = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORGANIZER)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)) ?: "",
                    contactEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_EMAIL)) ?: "",
                    contactPhone = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_PHONE)) ?: "",
                    type = EventType.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE))),
                    status = EventStatus.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)))
                )
                eventList.add(event)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return eventList
    }

    fun advancedSearchEvents(date: String?, organizer: String?): List<Event> {
        val eventList = mutableListOf<Event>()
        val db = readableDatabase

        val selectionArgs = mutableListOf<String>()
        val selectionClauses = mutableListOf<String>()

        if (!date.isNullOrBlank()) {
            selectionClauses.add("$COL_DATE = ?")
            selectionArgs.add(date)
        }
        if (!organizer.isNullOrBlank()) {
            selectionClauses.add("$COL_ORGANIZER LIKE ?")
            selectionArgs.add("%$organizer%")
        }

        val clauseStr = if (selectionClauses.isNotEmpty()) selectionClauses.joinToString(" AND ") else "1"
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_EVENTS WHERE $clauseStr ORDER BY $COL_ID DESC",
            selectionArgs.toTypedArray()
        )

        if (cursor.moveToFirst()) {
            do {
                val event = Event(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                    location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                    organizer = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORGANIZER)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)) ?: "",
                    contactEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_EMAIL)) ?: "",
                    contactPhone = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_PHONE)) ?: "",
                    type = EventType.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE))),
                    status = EventStatus.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)))
                )
                eventList.add(event)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return eventList
    }

    fun searchSessions(eventId: Int, query: String): List<Session> {
        val sessionList = mutableListOf<Session>()
        val db = readableDatabase
        val searchQuery = "%$query%"
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_SESSIONS WHERE $COL_SESSION_EVENT_ID = ? AND ($COL_SESSION_NAME LIKE ? OR $COL_SESSION_DESC LIKE ?)",
            arrayOf(eventId.toString(), searchQuery, searchQuery)
        )

        if (cursor.moveToFirst()) {
            do {
                val session = Session(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SESSION_ID)),
                    eventId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SESSION_EVENT_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_NAME)),
                    time = cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_TIME)),
                    speaker = cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_SPEAKER)) ?: "",
                    room = cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_ROOM)) ?: "",
                    type = SessionType.fromString(cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_TYPE))),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_DESC)) ?: ""
                )
                sessionList.add(session)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return sessionList
    }
}