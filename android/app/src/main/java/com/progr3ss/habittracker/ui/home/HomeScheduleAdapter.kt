package com.progr3ss.habittracker.ui.home

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.data.model.ScheduleResponse
import com.progr3ss.habittracker.databinding.ItemHomeScheduleBinding
import com.progr3ss.habittracker.utils.CategoryIcons
import java.time.format.DateTimeFormatter

class HomeScheduleAdapter(
    private val onItemClick: (ScheduleResponse) -> Unit = {}
) : ListAdapter<ScheduleResponse, HomeScheduleAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHomeScheduleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        private val binding: ItemHomeScheduleBinding,
        private val onItemClick: (ScheduleResponse) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ScheduleResponse) {
            val context = itemView.context
            val habit = item.habit
            binding.tvTitle.text = habit?.name ?: context.getString(R.string.schedule_default_title)

            // Format start and end time
            val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
            val startTimeStr = item.startTime?.format(timeFormatter)
            val endTimeStr = item.endTime?.format(timeFormatter)

            val timeText = when {
                startTimeStr != null && endTimeStr != null ->
                    context.getString(R.string.time_range, startTimeStr, endTimeStr)
                startTimeStr != null -> startTimeStr
                else -> item.date ?: ""
            }
            val durationText = item.durationMinutes?.let { context.getString(R.string.duration_minutes, it) }
            binding.tvTime.text = listOfNotNull(timeText, durationText).joinToString("  •  ")

            // Notes
            if (!item.notes.isNullOrBlank()) {
                binding.tvNotes.text = item.notes
                binding.tvNotes.visibility = View.VISIBLE
            } else {
                binding.tvNotes.visibility = View.GONE
            }

            // Status chip
            val statusStr = item.status ?: "Planned"
            binding.tvStatus.text = statusStr
            val statusColorRes = when (statusStr) {
                "Completed" -> R.color.color_status_completed
                "Skipped" -> R.color.color_status_skipped
                else -> R.color.color_status_planned
            }
            val statusColor = ContextCompat.getColor(context, statusColorRes)
            binding.tvStatus.backgroundTintList = ColorStateList.valueOf(statusColor)
            binding.viewAccent.setBackgroundColor(statusColor)

            // Icon mapping based on category
            val iconRes = CategoryIcons.getIconRes(habit?.category)

            binding.ivIcon.setImageResource(iconRes)

            itemView.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ScheduleResponse>() {
        override fun areItemsTheSame(oldItem: ScheduleResponse, newItem: ScheduleResponse): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ScheduleResponse, newItem: ScheduleResponse): Boolean {
            return oldItem == newItem
        }
    }
}
