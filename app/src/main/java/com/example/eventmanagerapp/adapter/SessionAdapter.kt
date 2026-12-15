package com.example.eventmanagerapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.eventmanagerapp.data.Session
import com.example.eventmanagerapp.databinding.ItemSessionBinding

class SessionAdapter(
    private var sessions: List<Session>,
    private val onEditSession: (Session) -> Unit,
    private val onDeleteSession: (Session) -> Unit
) : RecyclerView.Adapter<SessionAdapter.SessionViewHolder>() {

    class SessionViewHolder(val binding: ItemSessionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
        val binding = ItemSessionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SessionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
        val session = sessions[position]
        with(holder.binding) {
            tvSessionName.text = session.name
            tvSessionTime.text = "🕒 ${session.time}"
            tvSessionType.text = session.type.displayName

            val details = mutableListOf<String>()
            if (session.speaker.isNotBlank()) details.add("Speaker: ${session.speaker}")
            if (session.room.isNotBlank()) details.add("Room: ${session.room}")

            tvSessionDetails.text = if (details.isNotEmpty()) details.joinToString(" • ") else "No extra details"

            root.setOnClickListener { onEditSession(session) }
            root.setOnLongClickListener {
                onDeleteSession(session)
                true
            }
        }
    }

    override fun getItemCount(): Int = sessions.size

    fun updateSessions(newSessions: List<Session>) {
        sessions = newSessions
        notifyDataSetChanged()
    }
}