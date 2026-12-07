package com.progr3ss.habittracker.data.repository

import android.content.Context
import com.progr3ss.habittracker.data.model.CreateCustomScheduleRequest
import com.progr3ss.habittracker.data.model.CreateRecurringScheduleRequest
import com.progr3ss.habittracker.data.model.CreateWeekdayScheduleRequest
import com.progr3ss.habittracker.data.model.ScheduleResponse
import com.progr3ss.habittracker.data.model.UpdateScheduleRequest
import com.progr3ss.habittracker.data.remote.RetrofitClient
import retrofit2.Response

class ScheduleRepository(context: Context) {

    private val api = RetrofitClient.getInstance(context)

    suspend fun getScheduleByDay(day: String): List<ScheduleResponse> {
        return api.getScheduleByDay(day)
    }

    suspend fun getScheduleById(id: Long): ScheduleResponse {
        return api.getScheduleById(id)
    }

    suspend fun createCustomSchedule(
        habitId: Long,
        date: String,
        startTime: String,
        durationMinutes: Int,
        notes: String?
    ): ScheduleResponse {
        val request = CreateCustomScheduleRequest(
            habitId = habitId,
            date = date,
            startTime = startTime,
            durationMinutes = durationMinutes,
            notes = notes
        )
        return api.createCustomSchedule(request)
    }

    suspend fun createWeekdaySchedules(
        habitId: Long,
        startTime: String,
        daysOfWeek: List<Int>,
        numberOfWeeks: Int,
        durationMinutes: Int,
        notes: String?
    ): List<ScheduleResponse> {
        val request = CreateWeekdayScheduleRequest(
            habitId = habitId,
            startTime = startTime,
            daysOfWeek = daysOfWeek,
            numberOfWeeks = numberOfWeeks,
            durationMinutes = durationMinutes,
            notes = notes
        )
        return api.createWeekdaySchedules(request)
    }

    suspend fun createRecurringSchedule(
        habitId: Long,
        startTime: String,
        durationMinutes: Int,
        repeatPattern: String,
        repeatDays: Int,
        notes: String?
    ): List<ScheduleResponse> {
        val request = CreateRecurringScheduleRequest(
            habitId = habitId,
            startTime = startTime,
            durationMinutes = durationMinutes,
            repeatPattern = repeatPattern,
            repeatDays = repeatDays,
            isCustom = true,
            notes = notes
        )
        return api.createRecurringSchedule(request)
    }

    suspend fun updateSchedule(id: Long, request: UpdateScheduleRequest): ScheduleResponse {
        return api.updateSchedule(id, request)
    }

    suspend fun deleteSchedule(id: Long): Response<Unit> {
        return api.deleteSchedule(id)
    }
}
