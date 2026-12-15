package com.example.eventmanagerapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eventmanagerapp.adapter.SessionAdapter
import com.example.eventmanagerapp.data.Event
import com.example.eventmanager.data.EventRepository
import com.example.eventmanagerapp.data.Session
import com.example.eventmanagerapp.databinding.ActivityEventDetailsBinding
import com.google.android.material.snackbar.Snackbar

class EventDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventDetailsBinding
    private lateinit var sessionAdapter: SessionAdapter
    private lateinit var currentEvent: Event

    private val editEventLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val updated = EventRepository.getAllEvents().find { it.id == currentEvent.id }
            if (updated != null) {
                currentEvent = updated
                displayEventDetails()
                Snackbar.make(binding.eventDetailsRoot, "Event updated successfully", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private val sessionFormLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            loadSessions()
            Snackbar.make(binding.eventDetailsRoot, "Session saved successfully", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        EventRepository.init(this)

        ViewCompat.setOnApplyWindowInsetsListener(binding.eventDetailsRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        currentEvent = IntentCompat.getParcelableExtra(intent, "extra_event", Event::class.java) ?: run {
            finish()
            return
        }

        displayEventDetails()
        setupSessionsRecyclerView()
        setupEventActionButtons()

        binding.searchViewSessions.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrBlank()) {
                    val results = EventRepository.searchSessions(currentEvent.id, query)
                    sessionAdapter.updateSessions(results)
                    if (results.isEmpty()) {
                        Snackbar.make(binding.eventDetailsRoot, "No matching sessions found for '$query'", Snackbar.LENGTH_SHORT).show()
                    }
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrBlank()) {
                    loadSessions()
                } else {
                    val results = EventRepository.searchSessions(currentEvent.id, newText)
                    sessionAdapter.updateSessions(results)
                }
                return true
            }
        })
    }

    private fun displayEventDetails() {
        with(binding) {
            tvDetailEventName.text = currentEvent.name
            tvDetailEventDate.text = currentEvent.date
            tvDetailEventLocation.text = currentEvent.location
            tvDetailEventOrganizer.text = "Organized by ${currentEvent.organizer}"
            tvDetailEventTypeStatus.text = "${currentEvent.type.displayName} • ${currentEvent.status.displayName}"

            val badgeColor = androidx.core.content.ContextCompat.getColor(this@EventDetailsActivity, currentEvent.type.colorResId)
            tvDetailEventTypeStatus.background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                cornerRadius = 24f
                setColor(badgeColor)
            }

            if (currentEvent.description.isNotBlank()) {
                tvDetailEventDescription.visibility = android.view.View.VISIBLE
                tvDetailEventDescription.text = currentEvent.description
            } else {
                tvDetailEventDescription.visibility = android.view.View.GONE
            }

            val contactDetails = mutableListOf<String>()
            if (currentEvent.contactEmail.isNotBlank()) contactDetails.add("✉️ ${currentEvent.contactEmail}")
            if (currentEvent.contactPhone.isNotBlank()) contactDetails.add("📞 ${currentEvent.contactPhone}")

            if (contactDetails.isNotEmpty()) {
                tvDetailEventContact.visibility = android.view.View.VISIBLE
                tvDetailEventContact.text = contactDetails.joinToString("\n")
            } else {
                tvDetailEventContact.visibility = android.view.View.GONE
            }
        }
    }

    private fun setupEventActionButtons() {
        binding.btnEditEvent.setOnClickListener {
            val intent = Intent(this, AddEventActivity::class.java).apply {
                putExtra("extra_event", currentEvent)
            }
            editEventLauncher.launch(intent)
        }

        binding.btnDeleteEvent.setOnClickListener {
            confirmDeleteEvent()
        }
    }

    private fun confirmDeleteEvent() {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_msg)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                if (EventRepository.deleteEvent(currentEvent.id)) {
                    setResult(RESULT_OK)
                    finish()
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun setupSessionsRecyclerView() {
        sessionAdapter = SessionAdapter(
            sessions = emptyList(),
            onEditSession = { session ->
                val intent = Intent(this, AddEditSessionActivity::class.java).apply {
                    putExtra("extra_event_id", currentEvent.id)
                    putExtra("extra_session", session)
                }
                sessionFormLauncher.launch(intent)
            },
            onDeleteSession = { session ->
                confirmDeleteSession(session)
            }
        )
        binding.rvSessions.layoutManager = LinearLayoutManager(this)
        binding.rvSessions.adapter = sessionAdapter
        loadSessions()

        binding.btnAddSession.setOnClickListener {
            val intent = Intent(this, AddEditSessionActivity::class.java).apply {
                putExtra("extra_event_id", currentEvent.id)
            }
            sessionFormLauncher.launch(intent)
        }
    }

    private fun loadSessions() {
        val sessions = EventRepository.getSessionsForEvent(currentEvent.id)
        sessionAdapter.updateSessions(sessions)
        binding.tvSessionCount.text = "Total Sessions: ${sessions.size}"
    }

    private fun confirmDeleteSession(session: Session) {
        AlertDialog.Builder(this)
            .setTitle("Delete Session")
            .setMessage("Are you sure you want to delete '${session.name}'?")
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                if (EventRepository.deleteSession(session.id)) {
                    loadSessions()
                    Snackbar.make(binding.eventDetailsRoot, "Session deleted successfully", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }
}