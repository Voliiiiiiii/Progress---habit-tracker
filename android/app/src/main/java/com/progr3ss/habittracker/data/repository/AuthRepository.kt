package com.progr3ss.habittracker.data.repository

import android.content.Context
import com.progr3ss.habittracker.data.local.SessionManager
import com.progr3ss.habittracker.data.model.AuthResponse
import com.progr3ss.habittracker.data.model.Profile
import com.progr3ss.habittracker.data.model.SignInRequest
import com.progr3ss.habittracker.data.remote.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

class AuthRepository(context: Context) {

    private val api = RetrofitClient.getInstance(context)
    val sessionManager = SessionManager(context)

    suspend fun signIn(email: String, password: String): Response<AuthResponse> {
        val response = api.signIn(SignInRequest(email = email, password = password))
        if (response.isSuccessful && response.body() != null) {
            val tokens = response.body()?.tokens
            sessionManager.saveTokens(tokens?.accessToken, tokens?.refreshToken)
        }
        return response
    }

    suspend fun signUp(username: String, email: String, password: String): Response<AuthResponse> {
        val mediaType = "text/plain".toMediaTypeOrNull()
        val usernamePart = username.toRequestBody(mediaType)
        val emailPart = email.toRequestBody(mediaType)
        val passwordPart = password.toRequestBody(mediaType)

        val response = api.signUp(usernamePart, emailPart, passwordPart)
        if (response.isSuccessful && response.body() != null) {
            val tokens = response.body()?.tokens
            sessionManager.saveTokens(tokens?.accessToken, tokens?.refreshToken)
        }
        return response
    }

    suspend fun getProfile(): Response<Profile> {
        return api.getProfile()
    }

    suspend fun logout() {
        try {
            api.logout()
        } finally {
            sessionManager.clearTokens()
        }
    }

    suspend fun refreshToken(): Boolean {
        val refreshToken = sessionManager.fetchRefreshToken() ?: return false
        val response = api.refreshToken("Bearer $refreshToken")
        if (response.isSuccessful && response.body() != null) {
            val tokens = response.body()?.tokens
            if (tokens?.accessToken != null) {
                sessionManager.saveTokens(tokens.accessToken, tokens.refreshToken ?: refreshToken)
                return true
            }
        }
        return false
    }
}
