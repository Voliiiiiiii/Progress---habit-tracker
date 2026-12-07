package com.progr3ss.habittracker.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.progr3ss.habittracker.data.model.HabitResponse
import com.progr3ss.habittracker.data.model.ScheduleResponse
import com.progr3ss.habittracker.data.repository.HabitRepository
import com.progr3ss.habittracker.data.repository.ScheduleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class CreateScheduleViewModel(application: Application) : AndroidViewModel(application) {

    private val habitRepository = HabitRepository(application.applicationContext)
    private val scheduleRepository = ScheduleRepository(application.applicationContext)

    // Picked values live here so they survive a trip to Add Habit and rotation
    var startDate: LocalDate = LocalDate.now()
    var startTime: LocalTime = LocalTime.now().truncatedTo(ChronoUnit.MINUTES)

    private val _habits = MutableLiveData<List<HabitResponse>>()
    val habits: LiveData<List<HabitResponse>> get() = _habits

    private val _createScheduleResult = MutableLiveData<Result<List<ScheduleResponse>>>()
    val createScheduleResult: LiveData<Result<List<ScheduleResponse>>> get() = _createScheduleResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun loadHabits() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val list = habitRepository.getHabits()
                _habits.postValue(list)
            } catch (e: Exception) {
                _habits.postValue(emptyList())
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun createCustomSchedule(habitId: Long, durationMinutes: Int, notes: String?) {
        val start = toUtc(startDate)
        createSchedule {
            // The server requires date to be the same UTC day as start_time
            val schedule = scheduleRepository.createCustomSchedule(
                habitId = habitId,
                date = start.toLocalDate().toString(),
                startTime = formatIso(start),
                durationMinutes = durationMinutes,
                notes = notes
            )
            listOf(schedule)
        }
    }

    fun createRecurringSchedule(
        habitId: Long,
        durationMinutes: Int,
        repeatPattern: String,
        repeatDays: Int,
        notes: String?
    ) {
        // Recurring endpoints only read the time of day and start from today
        val start = toUtc(LocalDate.now())
        createSchedule {
            scheduleRepository.createRecurringSchedule(
                habitId = habitId,
                startTime = formatIso(start),
                durationMinutes = durationMinutes,
                repeatPattern = repeatPattern,
                repeatDays = repeatDays,
                notes = notes
            )
        }
    }

    fun createWeekdaySchedules(
        habitId: Long,
        durationMinutes: Int,
        daysOfWeek: List<Int>,
        numberOfWeeks: Int,
        notes: String?
    ) {
        // Recurring endpoints only read the time of day and start from today
        val start = toUtc(LocalDate.now())
        createSchedule {
            scheduleRepository.createWeekdaySchedules(
                habitId = habitId,
                startTime = formatIso(start),
                daysOfWeek = daysOfWeek,
                numberOfWeeks = numberOfWeeks,
                durationMinutes = durationMinutes,
                notes = notes
            )
        }
    }

    private fun createSchedule(request: suspend () -> List<ScheduleResponse>) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                _createScheduleResult.postValue(Result.success(request()))
            } catch (e: Exception) {
                _createScheduleResult.postValue(Result.failure(e))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    // Convert the picked local time on the given day to UTC
    private fun toUtc(date: LocalDate): LocalDateTime {
        return LocalDateTime.of(date, startTime)
            .atZone(ZoneId.systemDefault())
            .withZoneSameInstant(ZoneOffset.UTC)
            .toLocalDateTime()
    }

    private fun formatIso(dateTime: LocalDateTime): String {
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"))
    }
}
