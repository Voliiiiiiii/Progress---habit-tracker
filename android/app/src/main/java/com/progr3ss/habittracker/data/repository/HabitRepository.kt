package com.progr3ss.habittracker.data.repository

import android.content.Context
import com.progr3ss.habittracker.data.model.CreateHabitRequest
import com.progr3ss.habittracker.data.model.HabitCategory
import com.progr3ss.habittracker.data.model.HabitResponse
import com.progr3ss.habittracker.data.remote.RetrofitClient

class HabitRepository(context: Context) {

    private val api = RetrofitClient.getInstance(context)

    suspend fun getHabitCategories(): List<HabitCategory> {
        return api.getHabitCategories()
    }

    suspend fun getHabits(): List<HabitResponse> {
        return api.getHabits()
    }

    suspend fun createHabit(
        name: String,
        description: String?,
        categoryId: Long,
        goal: String
    ): HabitResponse {
        return api.createHabit(
            CreateHabitRequest(
                name = name,
                description = description,
                categoryId = categoryId,
                goal = goal
            )
        )
    }
}
