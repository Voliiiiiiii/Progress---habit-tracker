package com.progr3ss.habittracker.ui.habit

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.progr3ss.habittracker.R
import com.progr3ss.habittracker.data.model.HabitCategory
import com.progr3ss.habittracker.data.model.HabitResponse
import com.progr3ss.habittracker.data.repository.HabitRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AddHabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = HabitRepository(application.applicationContext)

    private val _categories = MutableLiveData<List<HabitCategory>>()
    val categories: LiveData<List<HabitCategory>> get() = _categories

    private val _createHabitResult = MutableLiveData<Result<HabitResponse>>()
    val createHabitResult: LiveData<Result<HabitResponse>> get() = _createHabitResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun loadCategories() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val list = repository.getHabitCategories()
                _categories.postValue(list)
            } catch (e: Exception) {
                _errorMessage.postValue(getApplication<Application>().getString(R.string.msg_categories_failed))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun createHabit(name: String, description: String?, categoryId: Long, goal: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val response = repository.createHabit(name, description, categoryId, goal)
                _createHabitResult.postValue(Result.success(response))
            } catch (e: Exception) {
                _createHabitResult.postValue(Result.failure(e))
            } finally {
                _isLoading.postValue(false)
            }
        }
    }
}
