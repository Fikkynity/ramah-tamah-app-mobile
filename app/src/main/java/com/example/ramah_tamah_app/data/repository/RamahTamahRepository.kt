@file:Suppress("DEPRECATION")
package com.example.ramah_tamah_app.data.repository

import com.example.ramah_tamah_app.ApiClient
import com.example.ramah_tamah_app.data.local.AppDatabase
import com.example.ramah_tamah_app.data.local.toEntity
import com.example.ramah_tamah_app.data.local.toModel
import com.example.ramah_tamah_app.data.local.toUserListItem
import com.example.ramah_tamah_app.data.local.entity.AdminStatsEntity
import com.example.ramah_tamah_app.data.model.*
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import com.example.ramah_tamah_app.util.MediaTypeUtil
import retrofit2.Response

// Simple result wrapper using data class
data class RepoResult<out T>(
    val isSuccess: Boolean,
    val value: T? = null,
    val exception: Exception? = null
)

// Top-level factory functions
fun <T> repoSuccess(value: T): RepoResult<T> = RepoResult(true, value = value)
fun <T> repoFailure(exception: Exception): RepoResult<T> = RepoResult(false, exception = exception)

private val csvMediaType: MediaType = MediaTypeUtil.getCsvMediaType()

class RamahTamahRepository @javax.inject.Inject constructor(
    private val userDao: com.example.ramah_tamah_app.data.local.dao.UserDao,
    private val adminStatsDao: com.example.ramah_tamah_app.data.local.dao.AdminStatsDao,
    private val winnerDao: com.example.ramah_tamah_app.data.local.dao.WinnerDao,
    private val attendanceDao: com.example.ramah_tamah_app.data.local.dao.AttendanceDao,
    private val database: AppDatabase
) {

    companion object {
        @Volatile
        private var INSTANCE: RamahTamahRepository? = null

        @Deprecated("Use Hilt injection instead", ReplaceWith("RamahTamahRepository(userDao, adminStatsDao, winnerDao, attendanceDao, database)"))
        fun getInstance(application: android.app.Application): RamahTamahRepository {
            return INSTANCE ?: synchronized(this) {
                val database = AppDatabase.getInstance(application)
                val instance = RamahTamahRepository(
                    database.userDao(),
                    database.adminStatsDao(),
                    database.winnerDao(),
                    database.attendanceDao(),
                    database
                )
                INSTANCE = instance
                instance
            }
        }
    }

    // ==================== USER ====================

    private suspend fun saveCurrentUser(user: User) {
        database.withTransaction {
            userDao.clearCurrentFlag()
            userDao.insertUser(user.toEntity().copy(isCurrent = true))
        }
    }

    private suspend fun saveListUser(item: UserListItem) {
        val e = item.toEntity()
        if (userDao.insertIfAbsent(e) == -1L) {
            userDao.updateFromList(e.nik, e.userId, e.nama, e.departemen, e.role,
                e.createdAt, e.updatedAt, System.currentTimeMillis())
        }
    }

    suspend fun login(nik: String, password: String): RepoResult<User> {
        return try {
            val response = ApiClient.apiService.login(LoginRequest(nik, password))
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true && body.user != null) {
                    val user = body.user!!
                    saveCurrentUser(user)
                    adminStatsDao.insertOrReplace(AdminStatsEntity(
                        totalPeserta = 0, totalHadir = 0, totalPemenang = 0, totalHadiah = 0
                    ))
                    repoSuccess(user)
                } else {
                    repoFailure(Exception(body?.message ?: "Login gagal"))
                }
            } else {
                repoFailure(Exception("Login gagal: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    suspend fun getCurrentUser(): RepoResult<User> {
        return try {
            val response = ApiClient.apiService.getCurrentUser()
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true && body.user != null) {
                    val user = body.user!!
                    saveCurrentUser(user)
                    repoSuccess(user)
                } else {
                    repoFailure(Exception(body?.message ?: "Gagal ambil user"))
                }
            } else if (response.code() == 401) {
                repoFailure(Exception("Session expired"))
            } else {
                repoFailure(Exception("Gagal ambil user: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    suspend fun updateProfile(nik: String, nama: String, departemen: String): RepoResult<User> {
        return try {
            val response = ApiClient.apiService.updateProfile(UpdateProfileRequest(nik, nama, departemen))
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true && body.user != null) {
                    val profile = body.user!!
                    val user = User(
                        id = profile.id,
                        nik = profile.nik,
                        nama = profile.nama,
                        departemen = profile.departemen,
                        role = profile.role,
                        createdAt = profile.created_at,
                        updatedAt = profile.updated_at
                    )
                    saveCurrentUser(user)
                    repoSuccess(user)
                } else {
                    repoFailure(Exception("Gagal update profil"))
                }
            } else {
                repoFailure(Exception("Gagal update profil: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    // ==================== DASHBOARD ====================

    suspend fun getDashboardStats(): RepoResult<AdminStats> {
        return try {
            val response = ApiClient.apiService.getDashboard()
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true && body.stats != null) {
                    val stats = body.stats!!
                    adminStatsDao.insertOrReplace(stats.toEntity())
                    repoSuccess(stats)
                } else {
                    repoFailure(Exception("Gagal ambil dashboard"))
                }
            } else {
                repoFailure(Exception("Gagal ambil dashboard: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    fun getDashboardStatsFlow(): Flow<AdminStats?> {
        return adminStatsDao.getStatsFlow()
            .map { it?.toModel() }
    }

    // ==================== USERS ====================

    suspend fun getUsersList(search: String = "", role: String = "", page: Int = 1, perPage: Int = 50): RepoResult<UsersListResponse> {
        return try {
            val response = ApiClient.apiService.getUsersList(search, role, page, perPage)
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    body.data.forEach { user ->
                        saveListUser(user)
                    }
                    repoSuccess(body)
                } else {
                    repoFailure(Exception("Gagal ambil users"))
                }
            } else {
                repoFailure(Exception("Gagal ambil users: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    suspend fun getAllUsersList(search: String = "", role: String = ""): RepoResult<UsersListResponse> {
        return try {
            val perPage = 100 // max allowed by backend

            // 1) Ambil halaman pertama untuk mengetahui total halaman
            val firstResponse = ApiClient.apiService.getUsersList(search, role, 1, perPage)
            if (!firstResponse.isSuccessful) {
                return repoFailure<UsersListResponse>(Exception("Gagal ambil users: ${firstResponse.code()}"))
            }
            val firstBody = firstResponse.body()
            if (firstBody?.success != true) {
                return repoFailure<UsersListResponse>(Exception("Gagal ambil users"))
            }

            val allUsers = mutableListOf<UserListItem>()
            allUsers.addAll(firstBody.data)
            val totalPages = firstBody.pagination?.totalPages ?: 1

            // 2) Ambil sisa halaman secara PARALEL (per batch) alih-alih sekuensial,
            //    supaya waktu muat jauh lebih cepat.
            if (totalPages > 1) {
                (2..totalPages).toList().chunked(6).forEach { chunk ->
                    coroutineScope {
                        val responses = chunk.map { page ->
                            async { ApiClient.apiService.getUsersList(search, role, page, perPage) }
                        }.awaitAll()
                        responses.forEach { resp ->
                            if (resp.isSuccessful && resp.body()?.success == true) {
                                allUsers.addAll(resp.body()!!.data)
                            }
                        }
                    }
                }
            }

            // 3) Simpan seluruh hasil dalam SATU transaksi (bukan 1200 transaksi kecil).
            //    insertIfAbsent + updateFromList agar flag is_current user login tidak tertimpa.
            database.withTransaction {
                allUsers.forEach { user ->
                    val e = user.toEntity()
                    if (userDao.insertIfAbsent(e) == -1L) {
                        userDao.updateFromList(
                            e.nik, e.userId, e.nama, e.departemen, e.role,
                            e.createdAt, e.updatedAt, System.currentTimeMillis()
                        )
                    }
                }
            }

            // Return combined response
            repoSuccess<UsersListResponse>(
                UsersListResponse(
                    success = true,
                    data = allUsers,
                    pagination = null
                )
            )
        } catch (e: Exception) {
            repoFailure<UsersListResponse>(e)
        }
    }

    fun getUsersFlow(): Flow<List<UserListItem>> {
        return userDao.getAllUsersFlow()
            .map { it.map { it.toUserListItem() } }
    }

    fun getCurrentUserFlow(): Flow<com.example.ramah_tamah_app.data.model.User?> {
        return userDao.getCurrentUserFlow()
            .map { it?.toModel() }
    }

    suspend fun createUser(nik: String, nama: String, departemen: String, role: String, password: String): RepoResult<CreateUserResponse> {
        return try {
            val response = ApiClient.apiService.createUser(com.example.ramah_tamah_app.data.model.CreateUserRequest(nik, nama, departemen, role, password))
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    repoSuccess(body)
                } else {
                    repoFailure(Exception(body?.message ?: "Gagal buat user"))
                }
            } else {
                repoFailure(Exception("Gagal buat user: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    suspend fun updateUserRole(nik: String, role: String): RepoResult<UpdateRoleResponse> {
        return try {
            val response = ApiClient.apiService.updateUser(nik, UpdateRoleRequest(nik, role))
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    repoSuccess(body)
                } else {
                    repoFailure(Exception(body?.message ?: "Gagal update role"))
                }
            } else {
                repoFailure(Exception("Gagal update role: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    suspend fun deleteUser(nik: String): RepoResult<UpdateRoleResponse> {
        return try {
            val response = ApiClient.apiService.deleteUser(nik)
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    userDao.deleteByNik(nik)
                    repoSuccess(body)
                } else {
                    repoFailure(Exception(body?.message ?: "Gagal hapus user"))
                }
            } else {
                repoFailure(Exception("Gagal hapus user: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    suspend fun importUsers(file: java.io.File): RepoResult<ImportUsersResponse> {
        return try {
            val fileContent = file.readBytes()
            val mediaType = csvMediaType
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", file.name,
                    RequestBody.create(mediaType, fileContent))
                .build()

            val response = ApiClient.apiService.importUsers(requestBody)
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    repoSuccess(body)
                } else {
                    repoFailure(Exception(body?.message ?: "Gagal import"))
                }
            } else {
                repoFailure(Exception("Gagal import: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    // ==================== ATTENDANCE ====================

    suspend fun scanAttendance(nik: String): RepoResult<ScanResponse> {
        return try {
            val response = ApiClient.apiService.scanAttendance(ScanRequest(nik))
            if (response.isSuccessful) {
                val body = response.body()
                when {
                    body == null -> repoFailure(Exception("Gagal scan kehadiran"))
                    body.success -> {
                        if (body.participant != null) {
                            attendanceDao.insertAttendance(body.participant!!.toEntity())
                        }
                        repoSuccess(body)
                    }
                    // "already_attended" bukan error: peserta memang sudah pernah scan.
                    body.type == "already_attended" -> {
                        if (body.participant != null) {
                            attendanceDao.insertAttendance(body.participant!!.toEntity())
                        }
                        repoSuccess(body)
                    }
                    else -> repoFailure(Exception(body.message ?: "Gagal scan kehadiran"))
                }
            } else {
                repoFailure(Exception(errorMessageFrom(response, "Gagal scan kehadiran")))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    suspend fun getAttendanceList(): RepoResult<AttendanceListResponse> {
        return try {
            val response = ApiClient.apiService.getAttendanceList()
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    body.data.forEach { item ->
                        attendanceDao.insertAttendance(item.toEntity())
                    }
                    repoSuccess(body)
                } else {
                    repoFailure(Exception("Gagal ambil kehadiran"))
                }
            } else {
                repoFailure(Exception("Gagal ambil kehadiran: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    fun getAttendanceFlow(): Flow<List<AttendanceItem>> {
        return attendanceDao.getAllAttendanceFlow()
            .map { it.map { it.toModel() } }
    }

    // ==================== PRIZES / WINNERS ====================

    /**
     * Ambil pesan error dari body JSON backend (mis. 404 "Peserta bukan merupakan
     * pemenang Lucky Draw.") supaya UI tidak menampilkan kode HTTP mentah.
     */
    private fun errorMessageFrom(response: Response<*>, fallback: String): String {
        val raw = try {
            response.errorBody()?.string()
        } catch (_: Exception) {
            null
        }
        if (!raw.isNullOrBlank()) {
            try {
                val message = org.json.JSONObject(raw).optString("message")
                if (message.isNotBlank()) return message
            } catch (_: Exception) {
                // Body bukan JSON, gunakan fallback.
            }
        }
        return "$fallback (HTTP ${response.code()})"
    }

    suspend fun checkPrize(nik: String): RepoResult<ScanResponse> {
        return try {
            val response = ApiClient.apiService.checkPrize(ScanRequest(nik))
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    if (body.winner != null) {
                        winnerDao.insertWinner(body.winner!!.toEntity())
                    }
                    repoSuccess(body)
                } else {
                    repoFailure(Exception(body?.message ?: "Gagal cek hadiah"))
                }
            } else {
                repoFailure(Exception(errorMessageFrom(response, "Gagal cek hadiah")))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    suspend fun takePrize(id: String): RepoResult<ScanResponse> {
        return try {
            val response = ApiClient.apiService.takePrize(id)
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    if (body.winner != null) {
                        winnerDao.insertWinner(body.winner!!.toEntity())
                    }
                    repoSuccess(body)
                } else {
                    repoFailure(Exception(body?.message ?: "Gagal ambil hadiah"))
                }
            } else {
                repoFailure(Exception(errorMessageFrom(response, "Gagal ambil hadiah")))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    suspend fun getWinners(): RepoResult<WinnersPaginatedResponse> {
        return try {
            val response = ApiClient.apiService.getWinners()
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    // Ganti cache secara ATOMIK: hanya bersihkan jika fetch sukses,
                    // lalu tulis ulang sekaligus supaya tidak ada data pemenang basi
                    // (mis. hasil undian lama) yang tertinggal di Room.
                    val items = body.data.map { it.toEntity() }
                    database.withTransaction {
                        winnerDao.clearAll()
                        winnerDao.insertWinners(items)
                    }
                    repoSuccess(body)
                } else {
                    repoFailure(Exception("Gagal ambil pemenang"))
                }
            } else {
                repoFailure(Exception("Gagal ambil pemenang: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    fun getWinnersFlow(): Flow<List<WinnerItem>> {
        return winnerDao.getAllWinnersFlow()
            .map { it.map { it.toModel() } }
    }

    // ==================== LUCKY DRAW ====================

    suspend fun drawManual(hadiah: String, m: String = "0"): RepoResult<DrawResponse> {
        return try {
            val response = ApiClient.apiService.drawManual(DrawRequest(hadiah, m))
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    body.winner?.let { winner ->
                        winnerDao.insertWinner(winner.toEntity())
                    }
                    repoSuccess(body)
                } else {
                    repoFailure(Exception(body?.message ?: "Gagal undi manual"))
                }
            } else {
                repoFailure(Exception("Gagal undi manual: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    suspend fun drawBatch(hadiah: String, jumlah: Int, m: String = "0"): RepoResult<DrawResponse> {
        return try {
            val response = ApiClient.apiService.drawBatch(DrawBatchRequest(hadiah, jumlah, m))
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    body.winners?.forEach { winner ->
                        winnerDao.insertWinner(winner.toEntity())
                    }
                    repoSuccess(body)
                } else {
                    repoFailure(Exception(body?.message ?: "Gagal undi batch"))
                }
            } else {
                repoFailure(Exception("Gagal undi batch: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    // ==================== PROFILE ====================

    suspend fun getProfile(): RepoResult<ProfileResponse> {
        return try {
            val response = ApiClient.apiService.getProfile()
            if (response.isSuccessful) {
                val body = response.body()
                if (body?.success == true) {
                    repoSuccess(body)
                } else {
                    repoFailure(Exception("Gagal ambil profil"))
                }
            } else {
                repoFailure(Exception("Gagal ambil profil: ${response.code()}"))
            }
        } catch (e: Exception) {
            repoFailure(e)
        }
    }

    // ==================== LOGOUT ====================

    private suspend fun clearLocalData() {
        userDao.clearAll()
        attendanceDao.clearAll()
        winnerDao.clearAll()
        adminStatsDao.clearAll()
    }

    suspend fun logout(): RepoResult<LogoutResponse> {
        return try {
            // Best effort ke server; data lokal tetap dibersihkan walau server tidak terjangkau
            try { ApiClient.apiService.logout() } catch (_: Exception) { }
            clearLocalData()
            repoSuccess(LogoutResponse(true))
        } catch (e: Exception) {
            repoFailure(e)
        }
    }
}