package com.example.eventmanagerapp

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.example.eventmanager.data.EventRepository
import com.example.eventmanagerapp.data.Session
import com.example.eventmanagerapp.data.SessionType
import com.example.eventmanagerapp.databinding.ActivityAddEditSessionBinding

class AddEditSessionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditSessionBinding
    private var eventId: Int = -1
    private var editingSession: Session? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditSessionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        EventRepository.init(this)

        ViewCompat.setOnApplyWindowInsetsListener(binding.addSessionRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        eventId = intent.getIntExtra("extra_event_id", -1)
        editingSession = IntentCompat.getParcelableExtra(intent, "extra_session", Session::class.java)

        setupDropdown()
        setupTextWatchers()

        if (editingSession != null) {
            populateFields(editingSession!!)
        }

        binding.btnSaveSession.setOnClickListener {
            saveOrUpdateSession()
        }
    }

    private fun setupDropdown() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, SessionType.getAllNames())
        binding.actvSessionType.setAdapter(adapter)
    }

    private fun setupTextWatchers() {
        binding.etSessionName.doOnTextChanged { _, _, _, _ -> binding.tilSessionName.error = null }
        binding.etSessionTime.doOnTextChanged { _, _, _, _ -> binding.tilSessionTime.error = null }
        binding.actvSessionType.doOnTextChanged { _, _, _, _ -> binding.tilSessionType.error = null }
    }

    private fun populateFields(session: Session) {
        binding.tvSessionFormTitle.text = getString(R.string.title_edit_session)
        binding.etSessionName.setText(session.name)
        binding.etSessionTime.setText(session.time)
        binding.actvSessionType.setText(session.type.displayName, false)
        binding.etSessionSpeaker.setText(session.speaker)
        binding.etSessionRoom.setText(session.room)
        binding.etSessionDescription.setText(session.description)
        binding.btnSaveSession.text = getString(R.string.btn_update_session)
    }

    private fun saveOrUpdateSession() {
        val name = binding.etSessionName.text.toString().trim()
        val time = binding.etSessionTime.text.toString().trim()
        val typeStr = binding.actvSessionType.text.toString().trim()
        val speaker = binding.etSessionSpeaker.text.toString().trim()
        val room = binding.etSessionRoom.text.toString().trim()
        val description = binding.etSessionDescription.text.toString().trim()

        var isValid = true

        if (name.isEmpty()) {
            binding.tilSessionName.error = getString(R.string.err_required_field)
            isValid = false
        }
        if (time.isEmpty()) {
            binding.tilSessionTime.error = getString(R.string.err_required_field)
            isValid = false
        }
        if (typeStr.isEmpty()) {
            binding.tilSessionType.error = getString(R.string.err_select_session_type)
            isValid = false
        }

        if (!isValid) return

        val session = Session(
            id = editingSession?.id ?: 0,
            eventId = eventId,
            name = name,
            time = time,
            speaker = speaker,
            room = room,
            type = SessionType.fromString(typeStr),
            description = description
        )

        if (editingSession == null) {
            EventRepository.addSession(session)
        } else {
            EventRepository.updateSession(session)
        }

        setResult(RESULT_OK)
        finish()
    }
}