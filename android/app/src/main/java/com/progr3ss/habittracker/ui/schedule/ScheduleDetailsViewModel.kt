package com.progr3ss.habittracker.ui.schedule

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.progr3ss.habittracker.data.model.ScheduleResponse
import com.progr3ss.habittracker.data.repository.ScheduleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ScheduleDetailsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScheduleRepository(application.applicationContext)

    private val _schedule = MutableLiveData<ScheduleResponse>()
    val schedule: LiveData<ScheduleResponse> get() = _schedule

    private val _progressPercent = MutableLiveData<Int>()
    val progressPercent: LiveData<Int> get() = _progressPercent

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun loadScheduleDetails(scheduleId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val result = repository.getScheduleById(scheduleId)
                _schedule.postValue(result)

                // Calculate progress percentage based on completed progress entries
                val progressList = result.progress.orEmpty()
                val completedCount = progressList.count { it.isCompleted == true }
                val totalCount = progressList.size
                val percent = if (totalCount > 0) {
                    ((completedCount.toDouble() / totalCount) * 100).toInt()
                } else if (result.status == "Completed") {
                    100
                } else {
                    0
                }
                _progressPercent.postValue(percent)
                _errorMessage.postValue(null)
            } catch (e: Exception) {
                _errorMessage.postValue(e.message ?: "Failed to load schedule details")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
