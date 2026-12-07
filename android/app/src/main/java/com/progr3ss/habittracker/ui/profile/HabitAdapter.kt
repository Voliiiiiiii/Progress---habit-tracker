package com.progr3ss.habittracker.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.progr3ss.habittracker.data.model.HabitResponse
import com.progr3ss.habittracker.databinding.ItemHabitBinding
import com.progr3ss.habittracker.utils.CategoryIcons

class HabitAdapter : ListAdapter<HabitResponse, HabitAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val binding: ItemHabitBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HabitResponse) {
            binding.tvHabitName.text = item.name
            showIfPresent(binding.tvCategory, item.category?.name)
            showIfPresent(binding.tvGoal, item.goal)
            showIfPresent(binding.tvDescription, item.description)

            val iconRes = CategoryIcons.getIconRes(item.category)
            binding.ivIcon.setImageResource(iconRes)
        }

        // Rows are recycled, so visibility has to be set both ways
        private fun showIfPresent(view: TextView, text: String?) {
            view.text = text
            view.visibility = if (text.isNullOrBlank()) View.GONE else View.VISIBLE
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<HabitResponse>() {
        override fun areItemsTheSame(oldItem: HabitResponse, newItem: HabitResponse) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: HabitResponse, newItem: HabitResponse) =
            oldItem == newItem
    }
}
