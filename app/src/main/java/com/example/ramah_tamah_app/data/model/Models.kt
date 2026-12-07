package com.example.ramah_tamah_app.data.model

import com.google.gson.annotations.SerializedName

// Login
data class LoginRequest(
    val nik: String,
    val password: String
)

data class LoginResponse(
    val success: Boolean,
    val message: String? = null,
    val user: User? = null
)

// User model
data class User(
    @SerializedName("_id") val id: String? = null,
    val nik: String = "",
    val nama: String = "",
    val departemen: String = "",
    val role: String = "user",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("password_hash") val passwordHash: String? = null
) {
    val isAdministrator: Boolean get() = role == "administrator"
    val isDrawer: Boolean get() = role == "drawer"
    val isScanner: Boolean get() = role == "scanner"
    val isUser: Boolean get() = role == "user"
    val isAdmin: Boolean get() = isAdministrator // legacy compatibility
    val canAccessDashboard: Boolean get() = isAdministrator || isDrawer || isScanner || isUser
    val canAccessLuckyDraw: Boolean get() = isAdministrator || isDrawer
    val canAccessScanKehadiran: Boolean get() = isAdministrator || isScanner
    val canAccessScanHadiah: Boolean get() = isAdministrator || isScanner
    val canManageUsers: Boolean get() = isAdministrator
    val canAccessProfile: Boolean get() = true
}

data class UserProfile(
    val id: String = "",
    val nik: String = "",
    val nama: String = "",
    val departemen: String = "",
    val role: String = "user",
    val created_at: String? = null,
    val updated_at: String? = null
) {
    val isAdministrator: Boolean get() = role == "administrator"
    val isDrawer: Boolean get() = role == "drawer"
    val isScanner: Boolean get() = role == "scanner"
    val isUser: Boolean get() = role == "user"
    val isAdmin: Boolean get() = isAdministrator
    val canAccessDashboard: Boolean get() = isAdministrator || isDrawer || isScanner || isUser
    val canAccessLuckyDraw: Boolean get() = isAdministrator || isDrawer
    val canAccessScanKehadiran: Boolean get() = isAdministrator || isScanner
    val canAccessScanHadiah: Boolean get() = isAdministrator || isScanner
    val canManageUsers: Boolean get() = isAdministrator
    val canAccessProfile: Boolean get() = true
}

data class ProfileResponse(
    val success: Boolean,
    val user: UserProfile? = null,
    val qr: String? = null
)

// Dashboard stats
data class AdminStatsResponse(
    val success: Boolean,
    val stats: AdminStats? = null
)

data class AdminStats(
    @SerializedName("total_peserta") val totalPeserta: Int = 0,
    @SerializedName("total_hadir") val totalHadir: Int = 0,
    @SerializedName("total_pemenang") val totalPemenang: Int = 0,
    @SerializedName("total_hadiah") val totalHadiah: Int = 0
)

// Scan
data class ScanRequest(
    val nik: String
)

data class ScanResponse(
    val success: Boolean,
    val type: String? = null,
    val message: String? = null,
    val participant: ParticipantInfo? = null,
    val winner: WinnerInfo? = null,
    @SerializedName("waktu_datang") val waktuDatang: String? = null
)

data class ParticipantInfo(
    val id: String = "",
    val nik: String = "",
    val nama: String = "",
    val departemen: String = ""
)

data class WinnerInfo(
    val id: String = "",
    val peserta_id: String = "",
    val nik: String = "",
    val nama: String = "",
    val departemen: String = "",
    val hadiah: String = "",
    @SerializedName("status_pengambilan") val statusPengambilan: String? = null,
    @SerializedName("waktu_pengambilan") val waktuPengambilan: String? = null
)

// Winners
data class WinnerItem(
    val id: String = "",
    @SerializedName("peserta_id") val pesertaId: String = "",
    val nik: String = "",
    val nama: String = "",
    val departemen: String = "",
    val hadiah: String = "",
    @SerializedName("waktu_menang") val waktuMenang: String? = null,
    @SerializedName("status_pengambilan") val statusPengambilan: String = "MENANG",
    @SerializedName("waktu_pengambilan") val waktuPengambilan: String? = null
)

data class WinnersPaginatedResponse(
    val success: Boolean,
    val data: List<WinnerItem> = emptyList()
)

// Users management
data class UserListItem(
    @SerializedName("_id") val id: String? = null,
    val nik: String = "",
    val nama: String = "",
    val departemen: String = "",
    val role: String = "user",
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class UsersListResponse(
    val success: Boolean,
    val data: List<UserListItem> = emptyList(),
    val pagination: PaginationInfo? = null
)

data class PaginationInfo(
    val page: Int = 1,
    @SerializedName("per_page") val perPage: Int = 50,
    val total: Int = 0,
    @SerializedName("total_pages") val totalPages: Int = 1
)

data class UpdateRoleRequest(
    val nik: String,
    val role: String
)

data class UpdateRoleResponse(
    val success: Boolean,
    val message: String? = null,
    val user: UserListItem? = null
)

data class CreateUserRequest(
    val nik: String,
    val nama: String,
    val departemen: String,
    val role: String,
    val password: String
)

data class CreateUserResponse(
    val success: Boolean,
    val message: String? = null
)

data class ImportUsersResponse(
    val success: Boolean,
    val message: String? = null
)

data class UpdateProfileRequest(
    val nik: String,
    val nama: String,
    val departemen: String
)

data class DrawRequest(
    val hadiah: String,
    val m: String = "0"
)

data class DrawBatchRequest(
    val hadiah: String,
    val jumlah: Int,
    val m: String = "0"
)

data class DrawResponse(
    val success: Boolean,
    val type: String? = null,
    val message: String? = null,
    val winner: WinnerInfo? = null,
    val winners: List<WinnerInfo>? = null,
    val available: Int? = null,
    val requested: Int? = null
)

data class AttendanceItem(
    val id: String = "",
    val peserta_id: String = "",
    val nik: String = "",
    val nama: String = "",
    val departemen: String = "",
    val waktu_datang: String? = null,
    val status: String = ""
)

data class AttendanceListResponse(
    val success: Boolean,
    val data: List<AttendanceItem> = emptyList()
)

data class LogoutResponse(
    val success: Boolean
)