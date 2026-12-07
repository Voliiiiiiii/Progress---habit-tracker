package com.progr3ss.habittracker.utils

import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.data.model.HabitCategory

object CategoryIcons {

    // Match on the category name first, then on the server's icon path
    fun getIconRes(category: HabitCategory?): Int {
        val categoryName = category?.name?.lowercase().orEmpty()
        val iconUrl = category?.iconUrl?.lowercase().orEmpty()

        return when {
            categoryName.contains("exercise") || iconUrl.contains("gym") -> R.drawable.ic_gym
            categoryName.contains("read") || iconUrl.contains("read") -> R.drawable.ic_read
            categoryName.contains("study") || iconUrl.contains("code") -> R.drawable.ic_code
            categoryName.contains("hydration") || iconUrl.contains("water") -> R.drawable.ic_water
            categoryName.contains("writing") || iconUrl.contains("write") -> R.drawable.ic_write
            categoryName.contains("running") || iconUrl.contains("run") -> R.drawable.ic_run
            else -> R.drawable.ic_other
        }
    }
}
