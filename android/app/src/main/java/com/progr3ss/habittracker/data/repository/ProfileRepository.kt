package com.progr3ss.habittracker.data.repository

import android.content.Context
import com.progr3ss.habittracker.data.model.HabitResponse
import com.progr3ss.habittracker.data.model.Profile
import com.progr3ss.habittracker.data.model.UpdateProfileRequest
import com.progr3ss.habittracker.data.remote.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

class ProfileRepository(context: Context) {

    private val api = RetrofitClient.getInstance(context)

    suspend fun getProfile(): Response<Profile> {
        return api.getProfile()
    }

    suspend fun updateProfile(username: String): Profile {
        return api.updateProfile(UpdateProfileRequest(username = username))
    }

    suspend fun uploadProfileImage(imageBytes: ByteArray, mimeType: String): Profile {
        val requestBody = imageBytes.toRequestBody(mimeType.toMediaTypeOrNull())
        val part = MultipartBody.Part.createFormData("profileImage", "profile.jpg", requestBody)
        return api.uploadProfileImage(part)
    }

    suspend fun deleteProfileImage(): Profile {
        return api.deleteProfileImage()
    }

    suspend fun getHabits(): List<HabitResponse> {
        return api.getHabits()
    }
}
