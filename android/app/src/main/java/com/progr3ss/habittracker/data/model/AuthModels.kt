package com.progr3ss.habittracker.data.model

import com.google.gson.annotations.SerializedName

data class SignInRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class AuthResponse(
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("user")
    val user: User? = null,
    @SerializedName("tokens")
    val tokens: Tokens? = null
)

data class User(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("auth_provider")
    val authProvider: String? = null,
    @SerializedName("profile")
    val profile: Profile? = null
)

data class Profile(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("username")
    val username: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("profileImageUrl")
    val profileImageUrl: String? = null,
    @SerializedName("profileImageBase64")
    val profileImageBase64: String? = null,
    @SerializedName("coverImageUrl")
    val coverImageUrl: String? = null,
    @SerializedName("fcmToken")
    val fcmToken: String? = null,
    @SerializedName("preferences")
    val preferences: Map<String, Any>? = null,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class Tokens(
    @SerializedName("accessToken")
    val accessToken: String? = null,
    @SerializedName("refreshToken")
    val refreshToken: String? = null
)
