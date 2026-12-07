package com.progr3ss.habittracker.ui.progress

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.progr3ss.habittracker.data.model.ProgressResponseDto
import com.progr3ss.habittracker.data.repository.ProgressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AddProgressViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProgressRepository(application.applicationContext)

    private val _addProgressResult = MutableLiveData<Result<ProgressResponseDto>>()
    val addProgressResult: LiveData<Result<ProgressResponseDto>> get() = _addProgressResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun createProgress(
        scheduleId: Long,
        date: String,
        loggedTime: Int?,
        notes: String?,
        isCompleted: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val response = repository.createProgress(scheduleId, date, loggedTime, notes, isCompleted)
                _addProgressResult.postValue(Result.success(response))
            } catch (e: Exception) {
                _addProgressResult.postValue(Result.failure(e))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}
