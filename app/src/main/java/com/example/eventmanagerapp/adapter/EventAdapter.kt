package com.example.eventmanagerapp.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.eventmanagerapp.data.Event
import com.example.eventmanagerapp.databinding.ItemEventBinding

class EventAdapter(
    private var events: List<Event>,
    private val onEditClick: (Event) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    class EventViewHolder(val binding: ItemEventBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]
        val context = holder.itemView.context

        with(holder.binding) {
            tvEventName.text = event.name
            tvEventDate.text = event.date
            tvEventLocation.text = event.location
            tvEventOrganizer.text = "Organized by ${event.organizer}"
            tvEventType.text = "${event.type.displayName} • ${event.status.displayName}"

            // Toggle description visibility
            if (event.description.isNotBlank()) {
                tvEventDescription.visibility = android.view.View.VISIBLE
                tvEventDescription.text = event.description
            } else {
                tvEventDescription.visibility = android.view.View.GONE
            }

            // Compile contact details
            val contactDetails = mutableListOf<String>()
            if (event.contactEmail.isNotBlank()) contactDetails.add("✉️ ${event.contactEmail}")
            if (event.contactPhone.isNotBlank()) contactDetails.add("📞 ${event.contactPhone}")

            if (contactDetails.isNotEmpty()) {
                tvEventContact.visibility = android.view.View.VISIBLE
                tvEventContact.text = contactDetails.joinToString("\n")
            } else {
                tvEventContact.visibility = android.view.View.GONE
            }

            val badgeColor = ContextCompat.getColor(context, event.type.colorResId)
            tvEventType.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f
                setColor(badgeColor)
            }

            root.setOnClickListener { onEditClick(event) }
        }
    }

    override fun getItemCount(): Int = events.size

    fun updateEvents(newEvents: List<Event>) {
        events = newEvents
        notifyDataSetChanged()
    }
}