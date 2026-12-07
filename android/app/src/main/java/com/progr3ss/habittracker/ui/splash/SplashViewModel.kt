package com.progr3ss.habittracker.ui.splash

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.progr3ss.habittracker.data.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SplashDestination {
    HOME, LOGIN
}

class SplashViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(application.applicationContext)

    private val _destination = MutableLiveData<SplashDestination?>()
    val destination: LiveData<SplashDestination?> get() = _destination

    fun checkAuthentication() {
        viewModelScope.launch(Dispatchers.IO) {
            // Keep splash screen displayed for at least 2.5 seconds
            delay(2500)

            var targetDestination = SplashDestination.LOGIN
            val accessToken = repository.sessionManager.fetchAccessToken()

            if (!accessToken.isNullOrBlank()) {
                try {
                    val profileResponse = repository.getProfile()
                    if (profileResponse.isSuccessful && profileResponse.body() != null) {
                        targetDestination = SplashDestination.HOME
                    } else if (profileResponse.code() == 401) {
                        val refreshed = repository.refreshToken()
                        if (refreshed) {
                            val retryResponse = repository.getProfile()
                            if (retryResponse.isSuccessful && retryResponse.body() != null) {
                                targetDestination = SplashDestination.HOME
                            } else {
                                repository.sessionManager.clearTokens()
                                targetDestination = SplashDestination.LOGIN
                            }
                        } else {
                            repository.sessionManager.clearTokens()
                            targetDestination = SplashDestination.LOGIN
                        }
                    } else {
                        repository.sessionManager.clearTokens()
                        targetDestination = SplashDestination.LOGIN
                    }
                } catch (e: Exception) {
                    targetDestination = SplashDestination.LOGIN
                }
            }

            _destination.postValue(targetDestination)
        }
    }

    fun clearDestination() {
        _destination.value = null
    }
}
