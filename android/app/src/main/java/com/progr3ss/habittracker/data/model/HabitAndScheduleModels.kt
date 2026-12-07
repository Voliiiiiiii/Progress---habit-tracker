package com.progr3ss.habittracker.data.model

import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

data class HabitCategory(
    @SerializedName("id")
    val id: Long,
    @SerializedName("name")
    val name: String,
    @SerializedName("iconUrl")
    val iconUrl: String? = null
)

data class HabitResponse(
    @SerializedName("id")
    val id: Long,
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("category")
    val category: HabitCategory? = null,
    @SerializedName("goal")
    val goal: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class CreateHabitRequest(
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("categoryId")
    val categoryId: Long,
    @SerializedName("goal")
    val goal: String
)

data class ScheduleResponse(
    @SerializedName("id")
    val id: Long,
    @SerializedName("start_time")
    val startTime: LocalDateTime? = null,
    @SerializedName("end_time")
    val endTime: LocalDateTime? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("date")
    val date: String? = null,
    @SerializedName("is_custom")
    val isCustom: Boolean? = true,
    @SerializedName("created_at")
    val createdAt: LocalDateTime? = null,
    @SerializedName("updated_at")
    val updatedAt: LocalDateTime? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("duration_minutes")
    val durationMinutes: Int? = null,
    @SerializedName("notes")
    val notes: String? = null,
    @SerializedName("participants")
    val participants: List<ParticipantDto>? = emptyList(),
    @SerializedName("habit")
    val habit: HabitResponse? = null,
    @SerializedName("progress")
    val progress: List<ProgressResponseDto>? = emptyList(),
    @SerializedName("is_participant_only")
    val isParticipantOnly: Boolean? = false
)

data class CreateRecurringScheduleRequest(
    @SerializedName("habitId")
    val habitId: Long,
    @SerializedName("start_time")
    val startTime: String,
    @SerializedName("end_time")
    val endTime: String? = null,
    @SerializedName("duration_minutes")
    val durationMinutes: Int = 30,
    @SerializedName("repeatPattern")
    val repeatPattern: String = "daily",
    @SerializedName("repeatDays")
    val repeatDays: Int = 90,
    @SerializedName("is_custom")
    val isCustom: Boolean = true,
    @SerializedName("participantIds")
    val participantIds: List<Long> = emptyList(),
    @SerializedName("notes")
    val notes: String? = null
)

data class CreateCustomScheduleRequest(
    @SerializedName("habitId")
    val habitId: Long,
    @SerializedName("date")
    val date: String,
    @SerializedName("start_time")
    val startTime: String,
    @SerializedName("duration_minutes")
    val durationMinutes: Int,
    @SerializedName("is_custom")
    val isCustom: Boolean = true,
    @SerializedName("notes")
    val notes: String? = null
)

data class CreateWeekdayScheduleRequest(
    @SerializedName("habitId")
    val habitId: Long,
    @SerializedName("start_time")
    val startTime: String,
    @SerializedName("daysOfWeek")
    val daysOfWeek: List<Int>,
    @SerializedName("numberOfWeeks")
    val numberOfWeeks: Int,
    @SerializedName("duration_minutes")
    val durationMinutes: Int,
    @SerializedName("notes")
    val notes: String? = null
)

data class UpdateScheduleRequest(
    @SerializedName("start_time")
    val startTime: String? = null,
    @SerializedName("end_time")
    val endTime: String? = null,
    @SerializedName("duration_minutes")
    val durationMinutes: Int? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("date")
    val date: String? = null,
    @SerializedName("is_custom")
    val isCustom: Boolean? = null,
    @SerializedName("participantIds")
    val participantIds: List<Long>? = null,
    @SerializedName("notes")
    val notes: String? = null
)

data class ProgressResponseDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("date")
    val date: String? = null,
    @SerializedName("logged_time")
    val loggedTime: Int? = null,
    @SerializedName("notes")
    val notes: String? = null,
    @SerializedName("is_completed")
    val isCompleted: Boolean? = false
)

data class CreateProgressRequest(
    @SerializedName("scheduleId")
    val scheduleId: Long,
    @SerializedName("date")
    val date: String,
    @SerializedName("logged_time")
    val loggedTime: Int? = null,
    @SerializedName("notes")
    val notes: String? = null,
    @SerializedName("is_completed")
    val isCompleted: Boolean = false
)

data class ParticipantDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("profileImage")
    val profileImage: String? = null
)

data class UpdateProfileRequest(
    @SerializedName("username")
    val username: String
)
