package com.example.eventmanagerapp

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.example.eventmanager.data.EventRepository
import com.example.eventmanagerapp.R
import com.example.eventmanagerapp.data.Event
import com.example.eventmanagerapp.data.EventStatus
import com.example.eventmanagerapp.data.EventType
import com.example.eventmanagerapp.databinding.ActivityAddEventBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEventBinding
    private val calendar = Calendar.getInstance()
    private var editingEvent: Event? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        EventRepository.init(this)

        ViewCompat.setOnApplyWindowInsetsListener(binding.addEventRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupDropdowns()
        setupDatePicker()
        setupTextWatchers()

        editingEvent = IntentCompat.getParcelableExtra(intent, "extra_event", Event::class.java)
        editingEvent?.let { populateFieldsForEdit(it) }

        binding.btnSave.setOnClickListener {
            validateAndShowConfirmation()
        }
    }

    private fun setupDropdowns() {
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, EventType.getAllNames())
        binding.actvEventType.setAdapter(typeAdapter)

        val statusAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, EventStatus.getAllNames())
        binding.actvEventStatus.setAdapter(statusAdapter)
    }

    private fun setupDatePicker() {
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            binding.etEventDate.setText(sdf.format(calendar.time))
            binding.tilEventDate.error = null
        }

        val showDatePicker = {
            DatePickerDialog(
                this,
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.etEventDate.setOnClickListener { showDatePicker() }
        binding.tilEventDate.setEndIconOnClickListener { showDatePicker() }
    }

    private fun setupTextWatchers() {
        binding.etEventName.doOnTextChanged { _, _, _, _ -> binding.tilEventName.error = null }
        binding.etEventDate.doOnTextChanged { _, _, _, _ -> binding.tilEventDate.error = null }
        binding.etEventLocation.doOnTextChanged { _, _, _, _ -> binding.tilEventLocation.error = null }
        binding.etEventOrganizer.doOnTextChanged { _, _, _, _ -> binding.tilEventOrganizer.error = null }
        binding.etEventEmail.doOnTextChanged { _, _, _, _ -> binding.tilEventEmail.error = null }
        binding.etEventPhone.doOnTextChanged { _, _, _, _ -> binding.tilEventPhone.error = null }
        binding.actvEventType.doOnTextChanged { _, _, _, _ -> binding.tilEventType.error = null }
        binding.actvEventStatus.doOnTextChanged { _, _, _, _ -> binding.tilEventStatus.error = null }
    }

    private fun populateFieldsForEdit(event: Event) {
        binding.tvFormTitle.text = getString(R.string.title_edit_event)
        binding.etEventName.setText(event.name)
        binding.etEventDate.setText(event.date)
        binding.etEventLocation.setText(event.location)
        binding.etEventOrganizer.setText(event.organizer)
        binding.etEventDescription.setText(event.description)
        binding.etEventEmail.setText(event.contactEmail)
        binding.etEventPhone.setText(event.contactPhone)
        binding.actvEventType.setText(event.type.displayName, false)
        binding.actvEventStatus.setText(event.status.displayName, false)
        binding.btnSave.text = getString(R.string.btn_update_event)
    }

    private fun isValidDate(dateStr: String): Boolean {
        if (dateStr.isBlank()) return false
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        sdf.isLenient = false
        return try {
            sdf.parse(dateStr)
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun validateAndShowConfirmation() {
        val name = binding.etEventName.text.toString().trim()
        val date = binding.etEventDate.text.toString().trim()
        val location = binding.etEventLocation.text.toString().trim()
        val organizer = binding.etEventOrganizer.text.toString().trim()
        val description = binding.etEventDescription.text.toString().trim()
        val email = binding.etEventEmail.text.toString().trim()
        val phone = binding.etEventPhone.text.toString().trim()
        val typeStr = binding.actvEventType.text.toString().trim()
        val statusStr = binding.actvEventStatus.text.toString().trim()

        var isValid = true

        if (name.isEmpty()) {
            binding.tilEventName.error = getString(R.string.err_required_field)
            isValid = false
        }
        if (!isValidDate(date)) {
            binding.tilEventDate.error = getString(R.string.err_select_date)
            isValid = false
        }
        if (location.isEmpty()) {
            binding.tilEventLocation.error = getString(R.string.err_required_field)
            isValid = false
        }
        if (organizer.isEmpty()) {
            binding.tilEventOrganizer.error = getString(R.string.err_required_field)
            isValid = false
        }
        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEventEmail.error = getString(R.string.err_invalid_email)
            isValid = false
        }
        if (phone.isNotEmpty() && !Patterns.PHONE.matcher(phone).matches()) {
            binding.tilEventPhone.error = getString(R.string.err_invalid_phone)
            isValid = false
        }
        if (typeStr.isEmpty()) {
            binding.tilEventType.error = getString(R.string.err_select_type)
            isValid = false
        }
        if (statusStr.isEmpty()) {
            binding.tilEventStatus.error = getString(R.string.err_select_status)
            isValid = false
        }

        if (!isValid) return

        val currentId = editingEvent?.id ?: 0
        if (EventRepository.isDuplicateEvent(name, date, currentId)) {
            binding.tilEventName.error = getString(R.string.err_duplicate_event)
            binding.tilEventDate.error = getString(R.string.err_duplicate_event)
            return
        }

        val eventToSave = Event(
            id = currentId,
            name = name,
            date = date,
            location = location,
            organizer = organizer,
            description = description,
            contactEmail = email,
            contactPhone = phone,
            type = EventType.fromString(typeStr),
            status = EventStatus.fromString(statusStr)
        )

        showConfirmationDialog(eventToSave)
    }

    private fun showConfirmationDialog(event: Event) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_event_preview, null)
        // Populate basic event details into the preview dialog
        dialogView.findViewById<TextView>(R.id.tvPreviewName).text = "Event: ${event.name}"
        dialogView.findViewById<TextView>(R.id.tvPreviewDate).text = "Date: ${event.date}"
        dialogView.findViewById<TextView>(R.id.tvPreviewLocation).text = "Location: ${event.location}"
        dialogView.findViewById<TextView>(R.id.tvPreviewOrganizer).text = "Organizer: ${event.organizer}"
        dialogView.findViewById<TextView>(R.id.tvPreviewTypeStatus).text = "Type & Status: ${event.type.displayName} • ${event.status.displayName}"

        val tvDesc = dialogView.findViewById<TextView>(R.id.tvPreviewDescription)
        if (event.description.isNotBlank()) {
            tvDesc.visibility = View.VISIBLE
            tvDesc.text = "Description: ${event.description}"
        } else {
            tvDesc.visibility = View.GONE
        }

        val tvContact = dialogView.findViewById<TextView>(R.id.tvPreviewContact)
        val contactInfo = mutableListOf<String>()
        if (event.contactEmail.isNotBlank()) contactInfo.add("Email: ${event.contactEmail}")
        if (event.contactPhone.isNotBlank()) contactInfo.add("Phone: ${event.contactPhone}")

        if (contactInfo.isNotEmpty()) {
            tvContact.visibility = View.VISIBLE
            tvContact.text = contactInfo.joinToString("\n")
        } else {
            tvContact.visibility = View.GONE
        }

        // Show confirmation dialog with positive and negative actions
        AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton(R.string.btn_confirm) { _, _ ->
                saveEventToDatabase(event)
            }
            .setNegativeButton(R.string.btn_edit, null)
            .show()
    }

    private fun saveEventToDatabase(event: Event) {
        if (editingEvent == null) {
            EventRepository.addEvent(event)
        } else {
            EventRepository.updateEvent(event)
        }

        val resultIntent = Intent().apply {
            putExtra("extra_is_update", editingEvent != null)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }
}