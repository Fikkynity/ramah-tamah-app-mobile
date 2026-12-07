package com.example.ramah_tamah_app.data.api

import com.example.ramah_tamah_app.data.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/me")
    suspend fun getCurrentUser(): Response<LoginResponse>

    @GET("api/profile")
    suspend fun getProfile(): Response<ProfileResponse>

    @PATCH("api/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<ProfileResponse>

    @GET("api/dashboard")
    suspend fun getDashboard(): Response<AdminStatsResponse>

    @GET("api/users")
    suspend fun getUsersList(
        @Query("search") search: String = "",
        @Query("role") role: String = "",
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 50
    ): Response<UsersListResponse>

    @POST("api/users")
    suspend fun createUser(@Body request: CreateUserRequest): Response<CreateUserResponse>

    @PATCH("api/users/{nik}")
    suspend fun updateUser(@Path("nik") nik: String, @Body request: UpdateRoleRequest): Response<UpdateRoleResponse>

    @DELETE("api/users/{nik}")
    suspend fun deleteUser(@Path("nik") nik: String): Response<UpdateRoleResponse>

    @POST("api/users/import")
    suspend fun importUsers(@Body request: MultipartBody): Response<ImportUsersResponse>

    @POST("api/attendance/scan")
    suspend fun scanAttendance(@Body request: ScanRequest): Response<ScanResponse>

    @GET("api/attendance")
    suspend fun getAttendanceList(): Response<AttendanceListResponse>

    @POST("api/prizes/check")
    suspend fun checkPrize(@Body request: ScanRequest): Response<ScanResponse>

    @PATCH("api/prizes/{id}/take")
    suspend fun takePrize(@Path("id") id: String): Response<ScanResponse>

    @GET("api/winners")
    suspend fun getWinners(): Response<WinnersPaginatedResponse>

    @POST("api/draw/manual")
    suspend fun drawManual(@Body request: DrawRequest): Response<DrawResponse>

    @POST("api/draw/batch")
    suspend fun drawBatch(@Body request: DrawBatchRequest): Response<DrawResponse>

    @POST("api/logout")
    suspend fun logout(): Response<LogoutResponse>
}