package com.example.taskfin.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.taskfin.data.local.EventEntity
import com.example.taskfin.data.local.categoryColorFor
import com.example.taskfin.databinding.ItemCalendarEventBinding

class EventAdapter(
    private val onClick: (EventEntity) -> Unit
) : ListAdapter<EventEntity, EventAdapter.EventViewHolder>(DIFF) {

    inner class EventViewHolder(val binding: ItemCalendarEventBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemCalendarEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = getItem(position)
        val binding = holder.binding
        binding.tvEventTitle.text = event.title
        binding.tvEventSubtitle.text = event.location.ifBlank { event.category }
        binding.accentBar.setBackgroundColor(categoryColorFor(event.category))
        binding.tvStartTime.text = event.startTime
        binding.tvEndTime.text = event.endTime
        binding.root.setOnClickListener { onClick(event) }
    }

    fun eventAt(position: Int): EventEntity = getItem(position)

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<EventEntity>() {
            override fun areItemsTheSame(oldItem: EventEntity, newItem: EventEntity) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: EventEntity, newItem: EventEntity) = oldItem == newItem
        }
    }
}