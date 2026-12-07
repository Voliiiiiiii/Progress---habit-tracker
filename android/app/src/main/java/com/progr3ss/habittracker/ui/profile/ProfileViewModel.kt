package com.progr3ss.habittracker.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.progr3ss.habittracker.data.local.ThemeManager
import com.progr3ss.habittracker.data.model.HabitResponse
import com.progr3ss.habittracker.data.model.Profile
import com.progr3ss.habittracker.data.repository.AuthRepository
import com.progr3ss.habittracker.data.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val profileRepository = ProfileRepository(application.applicationContext)
    private val authRepository = AuthRepository(application.applicationContext)

    private val themeManager = ThemeManager(application.applicationContext)

    private val _profile = MutableLiveData<Profile>()
    val profile: LiveData<Profile> get() = _profile

    private val _habits = MutableLiveData<List<HabitResponse>>()
    val habits: LiveData<List<HabitResponse>> get() = _habits

    private val _logoutResult = MutableLiveData<Result<Unit>>()
    val logoutResult: LiveData<Result<Unit>> get() = _logoutResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun loadProfile() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val profileResponse = profileRepository.getProfile()
                if (profileResponse.isSuccessful && profileResponse.body() != null) {
                    _profile.postValue(profileResponse.body()!!)
                } else {
                    _errorMessage.postValue("Failed to load profile: ${profileResponse.code()}")
                }

                val habits = profileRepository.getHabits()
                _habits.postValue(habits)
            } catch (e: Exception) {
                _errorMessage.postValue(e.message ?: "Failed to load profile")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun logout() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                authRepository.logout()
                _logoutResult.postValue(Result.success(Unit))
            } catch (e: Exception) {
                _logoutResult.postValue(Result.failure(e))
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        themeManager.setDarkMode(enabled)
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
