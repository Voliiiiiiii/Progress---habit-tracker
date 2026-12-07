package com.progr3ss.habittracker.ui.habit

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.data.model.HabitCategory
import com.progr3ss.habittracker.databinding.ItemCategoryBinding
import com.progr3ss.habittracker.utils.CategoryIcons

// A null entry is the "select a category" placeholder
class CategoryAdapter(
    context: Context,
    categories: List<HabitCategory?>
) : ArrayAdapter<HabitCategory?>(context, R.layout.item_category, categories) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        return bind(position, convertView, parent)
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return bind(position, convertView, parent)
    }

    private fun bind(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = if (convertView != null) {
            ItemCategoryBinding.bind(convertView)
        } else {
            ItemCategoryBinding.inflate(LayoutInflater.from(context), parent, false)
        }

        val category = getItem(position)
        if (category != null) {
            binding.tvCategoryName.text = category.name
            binding.ivCategoryIcon.setImageResource(CategoryIcons.getIconRes(category))
            binding.ivCategoryIcon.visibility = View.VISIBLE
        } else {
            binding.tvCategoryName.setText(R.string.hint_select_category)
            binding.ivCategoryIcon.visibility = View.INVISIBLE
        }

        return binding.root
    }
}
