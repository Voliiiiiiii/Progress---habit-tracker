package com.progr3ss.habittracker.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.progr3ss.habittracker.data.model.ScheduleResponse
import com.progr3ss.habittracker.data.model.UpdateScheduleRequest
import com.progr3ss.habittracker.data.repository.ScheduleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class EditScheduleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScheduleRepository(application.applicationContext)

    // Current picker values, filled from the loaded schedule
    var startTime: LocalDateTime? = null
    var endTime: LocalDateTime? = null

    private val _schedule = MutableLiveData<ScheduleResponse>()
    val schedule: LiveData<ScheduleResponse> get() = _schedule

    private val _updateResult = MutableLiveData<Result<ScheduleResponse>>()
    val updateResult: LiveData<Result<ScheduleResponse>> get() = _updateResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun loadSchedule(scheduleId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val result = repository.getScheduleById(scheduleId)
                startTime = result.startTime
                endTime = result.endTime
                _schedule.postValue(result)
            } catch (e: Exception) {
                _errorMessage.postValue(e.message ?: "Failed to load schedule")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun updateSchedule(
        scheduleId: Long,
        startTime: String?,
        endTime: String?,
        durationMinutes: Int?,
        status: String?,
        notes: String?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val request = UpdateScheduleRequest(
                    startTime = startTime?.takeIf { it.isNotBlank() },
                    endTime = endTime?.takeIf { it.isNotBlank() },
                    durationMinutes = durationMinutes,
                    status = status,
                    notes = notes?.takeIf { it.isNotBlank() }
                )
                val result = repository.updateSchedule(scheduleId, request)
                _updateResult.postValue(Result.success(result))
            } catch (e: Exception) {
                _updateResult.postValue(Result.failure(e))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
