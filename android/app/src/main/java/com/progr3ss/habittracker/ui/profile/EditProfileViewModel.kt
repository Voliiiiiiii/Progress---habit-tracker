package com.progr3ss.habittracker.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.progr3ss.habittracker.data.model.Profile
import com.progr3ss.habittracker.data.repository.ProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

sealed interface PhotoChange {
    object None : PhotoChange
    object Remove : PhotoChange
    class Replace(val bytes: ByteArray, val mimeType: String) : PhotoChange
}

class EditProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProfileRepository(application.applicationContext)

    private val _profile = MutableLiveData<Profile>()
    val profile: LiveData<Profile> get() = _profile

    private val _updateResult = MutableLiveData<Result<Profile>>()
    val updateResult: LiveData<Result<Profile>> get() = _updateResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    fun loadProfile() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                val response = repository.getProfile()
                if (response.isSuccessful && response.body() != null) {
                    _profile.postValue(response.body()!!)
                } else {
                    _errorMessage.postValue("Failed to load profile: ${response.code()}")
                }
            } catch (e: Exception) {
                _errorMessage.postValue(e.message ?: "Failed to load profile")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    /** The photo edit the user made. Nothing reaches the server until save(). */
    var photoChange: PhotoChange = PhotoChange.None

    fun save(username: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.postValue(true)
            try {
                var updated = repository.updateProfile(username)
                when (val change = photoChange) {
                    is PhotoChange.Replace ->
                        updated = repository.uploadProfileImage(change.bytes, change.mimeType)
                    PhotoChange.Remove -> updated = repository.deleteProfileImage()
                    PhotoChange.None -> Unit
                }
                _updateResult.postValue(Result.success(updated))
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
