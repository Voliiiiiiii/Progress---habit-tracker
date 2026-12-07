package com.progr3ss.habittracker.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.progr3ss.habittracker.data.model.AuthResponse
import com.progr3ss.habittracker.data.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Response

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(application.applicationContext)

    private val _signInResult = MutableLiveData<Result<AuthResponse>>()
    val signInResult: LiveData<Result<AuthResponse>> = _signInResult

    private val _signUpResult = MutableLiveData<Result<AuthResponse>>()
    val signUpResult: LiveData<Result<AuthResponse>> = _signUpResult

    fun signIn(email: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.signIn(email, password)
                handleResponse(response, _signInResult)
            } catch (e: Exception) {
                _signInResult.postValue(Result.failure(e))
            }
        }
    }

    fun signUp(username: String, email: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.signUp(username, email, password)
                handleResponse(response, _signUpResult)
            } catch (e: Exception) {
                _signUpResult.postValue(Result.failure(e))
            }
        }
    }

    private fun handleResponse(
        response: Response<AuthResponse>,
        liveData: MutableLiveData<Result<AuthResponse>>
    ) {
        if (response.isSuccessful && response.body() != null) {
            liveData.postValue(Result.success(response.body()!!))
        } else {
            val errorMsg = try {
                response.errorBody()?.string()
            } catch (_: Exception) {
                null
            } ?: "HTTP ${response.code()}"
            liveData.postValue(Result.failure(Exception(errorMsg)))
        }
    }
}
