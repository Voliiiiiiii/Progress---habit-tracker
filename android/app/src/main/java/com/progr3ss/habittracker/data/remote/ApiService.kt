package com.progr3ss.habittracker.data.remote

import com.progr3ss.habittracker.data.model.AuthResponse
import com.progr3ss.habittracker.data.model.CreateCustomScheduleRequest
import com.progr3ss.habittracker.data.model.CreateHabitRequest
import com.progr3ss.habittracker.data.model.CreateProgressRequest
import com.progr3ss.habittracker.data.model.CreateRecurringScheduleRequest
import com.progr3ss.habittracker.data.model.CreateWeekdayScheduleRequest
import com.progr3ss.habittracker.data.model.HabitCategory
import com.progr3ss.habittracker.data.model.HabitResponse
import com.progr3ss.habittracker.data.model.Profile
import com.progr3ss.habittracker.data.model.ProgressResponseDto
import com.progr3ss.habittracker.data.model.ScheduleResponse
import com.progr3ss.habittracker.data.model.SignInRequest
import com.progr3ss.habittracker.data.model.UpdateProfileRequest
import com.progr3ss.habittracker.data.model.UpdateScheduleRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/local/signin")
    suspend fun signIn(
        @Body request: SignInRequest
    ): Response<AuthResponse>

    @Multipart
    @POST("auth/local/signup")
    suspend fun signUp(
        @Part("username") username: RequestBody,
        @Part("email") email: RequestBody,
        @Part("password") password: RequestBody,
        @Part profileImage: MultipartBody.Part? = null
    ): Response<AuthResponse>

    @POST("auth/local/refresh")
    suspend fun refreshToken(
        @Header("Authorization") refreshTokenHeader: String
    ): Response<AuthResponse>

    @POST("auth/local/logout")
    suspend fun logout(): Response<Unit>

    // Profile
    @GET("profile")
    suspend fun getProfile(): Response<Profile>

    @PATCH("profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): Profile

    @Multipart
    @POST("profile/upload-profile-image")
    suspend fun uploadProfileImage(
        @Part profileImage: MultipartBody.Part
    ): Profile

    @DELETE("profile/profile-image")
    suspend fun deleteProfileImage(): Profile

    // Habits & Categories
    @GET("habit/categories")
    suspend fun getHabitCategories(): List<HabitCategory>

    @GET("habit")
    suspend fun getHabits(): List<HabitResponse>

    @GET("habit/user/{userId}")
    suspend fun getHabitsByUser(
        @Path("userId") userId: Long
    ): List<HabitResponse>

    @POST("habit")
    suspend fun createHabit(
        @Body request: CreateHabitRequest
    ): HabitResponse

    // Schedules
    @GET("schedule/day")
    suspend fun getScheduleByDay(
        @Query("date") day: String
    ): List<ScheduleResponse>

    @GET("schedule/{id}")
    suspend fun getScheduleById(
        @Path("id") id: Long
    ): ScheduleResponse

    @POST("schedule/custom")
    suspend fun createCustomSchedule(
        @Body request: CreateCustomScheduleRequest
    ): ScheduleResponse

    @POST("schedule/recurring/weekdays")
    suspend fun createWeekdaySchedules(
        @Body request: CreateWeekdayScheduleRequest
    ): List<ScheduleResponse>

    @POST("schedule/recurring")
    suspend fun createRecurringSchedule(
        @Body request: CreateRecurringScheduleRequest
    ): List<ScheduleResponse>

    @PATCH("schedule/{id}")
    suspend fun updateSchedule(
        @Path("id") id: Long,
        @Body request: UpdateScheduleRequest
    ): ScheduleResponse

    @DELETE("schedule/{id}")
    suspend fun deleteSchedule(
        @Path("id") id: Long
    ): Response<Unit>

    // Progress
    @POST("progress")
    suspend fun createProgress(
        @Body request: CreateProgressRequest
    ): ProgressResponseDto
}
