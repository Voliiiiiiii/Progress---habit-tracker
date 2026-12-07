package com.progr3ss.habittracker.data.repository

import android.content.Context
import com.progr3ss.habittracker.data.model.CreateProgressRequest
import com.progr3ss.habittracker.data.model.ProgressResponseDto
import com.progr3ss.habittracker.data.remote.RetrofitClient

class ProgressRepository(context: Context) {

    private val api = RetrofitClient.getInstance(context)

    suspend fun createProgress(
        scheduleId: Long,
        date: String,
        loggedTime: Int?,
        notes: String?,
        isCompleted: Boolean
    ): ProgressResponseDto {
        val request = CreateProgressRequest(
            scheduleId = scheduleId,
            date = date,
            loggedTime = loggedTime,
            notes = notes,
            isCompleted = isCompleted
        )
        return api.createProgress(request)
    }
}
