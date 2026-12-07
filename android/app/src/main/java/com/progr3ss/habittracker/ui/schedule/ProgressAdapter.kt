package com.progr3ss.habittracker.ui.schedule

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.data.model.ProgressResponseDto
import com.progr3ss.habittracker.databinding.ItemProgressBinding
import com.progr3ss.habittracker.utils.DateFormats

class ProgressAdapter :
    ListAdapter<ProgressResponseDto, ProgressAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProgressBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val binding: ItemProgressBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ProgressResponseDto) {
            val context = itemView.context
            binding.tvDate.text = DateFormats.formatDay(item.date) ?: context.getString(R.string.progress_default_date)

            val loggedStr = item.loggedTime?.let { context.getString(R.string.duration_minutes, it) }.orEmpty()
            val notesStr = item.notes.orEmpty()
            val subtitle = listOf(loggedStr, notesStr).filter { it.isNotBlank() }.joinToString(" - ")
            binding.tvLoggedTimeAndNotes.text = if (subtitle.isNotBlank()) subtitle else context.getString(R.string.progress_no_details)

            val isCompleted = item.isCompleted == true
            val colorRes = if (isCompleted) R.color.color_status_completed else R.color.color_status_planned
            binding.ivCheck.setImageResource(if (isCompleted) R.drawable.ic_check else R.drawable.ic_clock)
            binding.ivCheck.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(context, colorRes)
            )
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<ProgressResponseDto>() {
        override fun areItemsTheSame(oldItem: ProgressResponseDto, newItem: ProgressResponseDto): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ProgressResponseDto, newItem: ProgressResponseDto): Boolean {
            return oldItem == newItem
        }
    }
}
