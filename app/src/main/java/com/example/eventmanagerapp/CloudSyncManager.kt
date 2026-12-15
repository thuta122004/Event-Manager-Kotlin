package com.example.eventmanagerapp.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.eventmanager.data.EventRepository
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object CloudSyncManager {

    private const val SERVER_URL = "http://10.0.2.2/eventapi/upload_events.php"

    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun uploadAllData(context: Context, onResult: (Boolean, String) -> Unit) {
        if (!isNetworkAvailable(context)) {
            onResult(false, "No internet connection available")
            return
        }

        Thread {
            try {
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

                // Make HTTP POST Request
                val url = URL(SERVER_URL)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    doOutput = true
                }

                OutputStreamWriter(conn.outputStream).use { writer ->
                    writer.write(jsonRoot.toString())
                    writer.flush()
                }

                val responseCode = conn.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseString = conn.inputStream.bufferedReader().use { it.readText() }
                    val jsonResponse = JSONObject(responseString)
                    val status = jsonResponse.optString("status")
                    val message = jsonResponse.optString("message", "Sync complete")
                    onResult(status == "success", message)
                } else {
                    onResult(false, "Server error code: $responseCode")
                }
            } catch (e: Exception) {
                onResult(false, "Sync failed: ${e.localizedMessage}")
            }
        }.start()
    }
}