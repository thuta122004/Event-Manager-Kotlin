package com.example.eventmanagerapp

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.eventmanagerapp.AddEventActivity
import com.example.eventmanager.data.EventRepository
import com.example.eventmanagerapp.adapter.EventAdapter
import com.example.eventmanagerapp.data.BackupManager
import com.example.eventmanagerapp.data.CloudSyncManager
import com.example.eventmanagerapp.data.Event
import com.example.eventmanagerapp.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: EventAdapter

    private val eventFormLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            refreshEventList()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        EventRepository.init(this)

        ViewCompat.setOnApplyWindowInsetsListener(binding.mainRoot) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = binding.toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.title = ""

        setupRecyclerView()

        // FAB to launch add event flow
        binding.fabAddEvent.setOnClickListener {
            val intent = Intent(this, AddEventActivity::class.java)
            eventFormLauncher.launch(intent)
        }

        // Open advanced filter dialog
        binding.btnAdvancedSearch.setOnClickListener {
            showAdvancedSearchDialog()
        }

        // Configure search view text listener
        binding.searchViewEvents.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrBlank()) {
                    val results = EventRepository.searchEvents(query)
                    adapter.updateEvents(results)
                    if (results.isEmpty()) {
                        Snackbar.make(binding.mainRoot, "No events found matching '$query'", Snackbar.LENGTH_SHORT).show()
                    }
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrBlank()) {
                    refreshEventList()
                } else {
                    val results = EventRepository.searchEvents(newText)
                    adapter.updateEvents(results)
                }
                return true
            }
        })

        // Trigger cloud data synchronization
        binding.btnCloudSync.setOnClickListener {
            Snackbar.make(binding.mainRoot, "Syncing data to cloud...", Snackbar.LENGTH_SHORT).show()

            CloudSyncManager.uploadAllData(this) { success, message ->
                runOnUiThread {
                    Snackbar.make(
                        binding.mainRoot,
                        message,
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshEventList()
    }

    private fun showAdvancedSearchDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_advanced_search, null)
        val etDate = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etSearchDate)
        val etOrganizer = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etSearchOrganizer)

        AlertDialog.Builder(this)
            .setTitle("Advanced Event Search")
            .setView(dialogView)
            .setPositiveButton("Search") { _, _ ->
                val dateQuery = etDate.text.toString().trim()
                val organizerQuery = etOrganizer.text.toString().trim()

                val results = EventRepository.advancedSearchEvents(
                    date = if (dateQuery.isNotEmpty()) dateQuery else null,
                    organizer = if (organizerQuery.isNotEmpty()) organizerQuery else null
                )

                adapter.updateEvents(results)

                if (results.isEmpty()) {
                    Snackbar.make(binding.mainRoot, "No events match the specified filter criteria", Snackbar.LENGTH_LONG).show()
                } else {
                    Snackbar.make(binding.mainRoot, "Found ${results.size} matching events", Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Clear Filter") { _, _ ->
                refreshEventList()
            }
            .setNeutralButton("Cancel", null)
            .show()
    }

    private fun setupRecyclerView() {
        adapter = EventAdapter(
            events = emptyList(),
            onEditClick = { event ->
                val intent   = Intent(this, EventDetailsActivity::class.java).apply {
                    putExtra("extra_event", event)
                }
                eventFormLauncher.launch(intent)
            }
        )
        binding.rvEvents.layoutManager = LinearLayoutManager(this)
        binding.rvEvents.adapter = adapter
    }

    private fun refreshEventList() {
        val events = EventRepository.getAllEvents()
        adapter.updateEvents(events)

        if (events.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvEvents.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvEvents.visibility = View.VISIBLE
        }
    }

    private val importFileLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            BackupManager.importDataFromJson(this, uri) { success, message ->
                runOnUiThread {
                    Snackbar.make(binding.mainRoot, message, Snackbar.LENGTH_LONG).show()
                    if (success) refreshEventList()
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_export -> {
                val exportFile = BackupManager.exportDataToJson(this)
                if (exportFile != null) {
                    val uri = androidx.core.content.FileProvider.getUriForFile(
                        this,
                        "${packageName}.fileprovider",
                        exportFile
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(intent, "Export Event Backup"))
                } else {
                    Snackbar.make(binding.mainRoot, "Failed to generate backup file", Snackbar.LENGTH_SHORT).show()
                }
                true
            }
            R.id.action_import -> {
                importFileLauncher.launch("application/json")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}