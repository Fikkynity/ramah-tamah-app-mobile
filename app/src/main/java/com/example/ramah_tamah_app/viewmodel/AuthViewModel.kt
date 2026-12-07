package com.example.ramah_tamah_app.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ramah_tamah_app.data.local.toModel
import com.example.ramah_tamah_app.data.model.AdminStats
import com.example.ramah_tamah_app.data.model.User
import com.example.ramah_tamah_app.data.model.UserListItem
import com.example.ramah_tamah_app.data.model.WinnerItem
import com.example.ramah_tamah_app.data.model.ProfileResponse
import com.example.ramah_tamah_app.data.model.ScanResponse
import com.example.ramah_tamah_app.data.model.UserProfile
import com.example.ramah_tamah_app.data.model.WinnerInfo
import com.example.ramah_tamah_app.data.repository.RamahTamahRepository
import com.example.ramah_tamah_app.data.repository.RepoResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: RamahTamahRepository,
    application: Application
) : AndroidViewModel(application) {

    // Auth state
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentUser = mutableStateOf<User?>(null)
    var currentUser: User?
        @Suppress("UNUSED_GETTER") get() = _currentUser.value
        set(value) { _currentUser.value = value }

    // Profile state
    private val _userProfile = mutableStateOf<UserProfile?>(null)
    var userProfile: UserProfile?
        @Suppress("UNUSED_GETTER") get() = _userProfile.value
        set(value) { _userProfile.value = value }

    private val _profileQr = mutableStateOf<String?>(null)
    var profileQr: String?
        @Suppress("UNUSED_GETTER") get() = _profileQr.value
        set(value) { _profileQr.value = value }

    // Dashboard state
    private val _dashboardStats = MutableStateFlow<AdminStats?>(null)
    val dashboardStats: StateFlow<AdminStats?> = _dashboardStats.asStateFlow()

    private val _isLoading = mutableStateOf(false)
    var isLoading: Boolean
        @Suppress("UNUSED_GETTER") get() = _isLoading.value
        set(value) { _isLoading.value = value }

    private val _errorMessage = mutableStateOf<String?>(null)
    var errorMessage: String?
        @Suppress("UNUSED_GETTER") get() = _errorMessage.value
        set(value) { _errorMessage.value = value }

    // Prize scan state (hasil cek pemenang & konfirmasi pengambilan)
    private val _prizeResult = mutableStateOf<WinnerInfo?>(null)
    var prizeResult: WinnerInfo?
        @Suppress("UNUSED_GETTER") get() = _prizeResult.value
        set(value) { _prizeResult.value = value }

    private val _prizeMessage = mutableStateOf<String?>(null)
    var prizeMessage: String?
        @Suppress("UNUSED_GETTER") get() = _prizeMessage.value
        set(value) { _prizeMessage.value = value }

    private val _prizeError = mutableStateOf<String?>(null)
    var prizeError: String?
        @Suppress("UNUSED_GETTER") get() = _prizeError.value
        set(value) { _prizeError.value = value }

    // Attendance scan state (hasil scan kehadiran)
    private val _attendanceResult = mutableStateOf<ScanResponse?>(null)
    var attendanceResult: ScanResponse?
        @Suppress("UNUSED_GETTER") get() = _attendanceResult.value
        set(value) { _attendanceResult.value = value }

    private val _attendanceMessage = mutableStateOf<String?>(null)
    var attendanceMessage: String?
        @Suppress("UNUSED_GETTER") get() = _attendanceMessage.value
        set(value) { _attendanceMessage.value = value }

    private val _attendanceError = mutableStateOf<String?>(null)
    var attendanceError: String?
        @Suppress("UNUSED_GETTER") get() = _attendanceError.value
        set(value) { _attendanceError.value = value }

    // Users state - observe from repository (local DB)
    val users = repository.getUsersFlow()

    // Winners state - observe from repository (local DB)
    val winners = repository.getWinnersFlow()

    // Attendance state - observe from repository (local DB)
    val attendance = repository.getAttendanceFlow()

    // Role access helpers
    val isAdministrator: Boolean get() = currentUser?.isAdministrator == true
    val isDrawer: Boolean get() = currentUser?.isDrawer == true
    val isScanner: Boolean get() = currentUser?.isScanner == true
    val isUser: Boolean get() = currentUser?.isUser == true

    // Navigation access checks matching web app role matrix
    val canAccessDashboard: Boolean get() = currentUser?.canAccessDashboard == true
    val canAccessLuckyDraw: Boolean get() = currentUser?.canAccessLuckyDraw == true
    val canAccessScanKehadiran: Boolean get() = currentUser?.canAccessScanKehadiran == true
    val canAccessScanHadiah: Boolean get() = currentUser?.canAccessScanHadiah == true
    val canManageUsers: Boolean get() = currentUser?.canManageUsers == true
    val canAccessProfile: Boolean get() = currentUser?.canAccessProfile == true

    init {
        observeDatabase()
        checkSession()
    }

    private fun observeDatabase() {
        viewModelScope.launch {
            try {
                repository.getCurrentUserFlow()
                    .collect { user ->
                        // Status login ditentukan oleh server (checkSession/login/logout), bukan
                        // oleh cache Room, supaya cache lama tidak "menghidupkan" sesi yang sudah habis.
                        if (_isLoggedIn.value && user != null) {
                            _currentUser.value = user
                        }
                    }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        viewModelScope.launch {
            try {
                repository.getDashboardStatsFlow()
                    .collect { stats ->
                        _dashboardStats.value = stats
                    }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun checkSession() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val result = repository.getCurrentUser()
                _isLoading.value = false
                if (result.isSuccess) {
                    _currentUser.value = result.value
                    _isLoggedIn.value = true
                    loadProfile()
                } else {
                    // Session expired or invalid - clear local state gracefully
                    _isLoggedIn.value = false
                    _currentUser.value = null
                }
            } catch (e: Exception) {
                // Network error (server down, no internet) - don't crash, stay logged out
                e.printStackTrace()
                _isLoading.value = false
                _isLoggedIn.value = false
                _currentUser.value = null
            }
        }
    }

    fun login(nik: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.login(nik.uppercase(), password)
            _isLoading.value = false
            if (result.isSuccess) {
                _currentUser.value = result.value
                _isLoggedIn.value = true
                loadProfile()
                loadDashboardStats()
            } else {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.logout()
            _isLoading.value = false
            _currentUser.value = null
            _isLoggedIn.value = false
            _userProfile.value = null
            _profileQr.value = null
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            val result = repository.getProfile()
            if (result.isSuccess) {
                if (result.value?.user != null) {
                    _userProfile.value = result.value!!.user
                }
                _profileQr.value = result.value?.qr
            } else {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    fun updateProfile(nama: String, departemen: String) {
        val nik = currentUser?.nik ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.updateProfile(nik, nama, departemen)
            _isLoading.value = false
            if (result.isSuccess) {
                _currentUser.value = result.value
                loadProfile()
            } else {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    fun loadDashboardStats() {
        viewModelScope.launch {
            val result = repository.getDashboardStats()
            if (!result.isSuccess) {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    // Users management
    fun loadUsers(search: String = "", role: String = "") {
        // Show cached data immediately via Flow, then refresh in background
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getAllUsersList(search, role)
            _isLoading.value = false
            if (!result.isSuccess) {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    // Non-blocking background refresh - UI shows cached data immediately
    fun refreshUsers(search: String = "", role: String = "") {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.getAllUsersList(search, role)
            _isLoading.value = false
            if (!result.isSuccess) {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    fun createUser(nik: String, nama: String, departemen: String, role: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.createUser(nik.uppercase(), nama, departemen, role, password)
            _isLoading.value = false
            if (result.isSuccess) {
                loadUsers()
            } else {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    fun updateUserRole(nik: String, role: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.updateUserRole(nik, role)
            _isLoading.value = false
            if (result.isSuccess) {
                loadUsers()
            } else {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    fun deleteUser(nik: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.deleteUser(nik)
            _isLoading.value = false
            if (result.isSuccess) {
                loadUsers()
            } else {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    fun importUsers(file: java.io.File) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.importUsers(file)
            _isLoading.value = false
            if (result.isSuccess) {
                loadUsers()
            } else {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    // Attendance
    /** Membersihkan state scan kehadiran (dipanggil saat masuk layar / mulai scan baru). */
    fun resetAttendanceScan() {
        _attendanceResult.value = null
        _attendanceMessage.value = null
        _attendanceError.value = null
    }

    fun scanAttendance(nik: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _attendanceError.value = null
            _attendanceMessage.value = null
            _attendanceResult.value = null
            val result = repository.scanAttendance(nik.uppercase())
            _isLoading.value = false
            if (result.isSuccess) {
                _attendanceResult.value = result.value
                _attendanceMessage.value = result.value?.message
                if (result.value?.success == true) {
                    // Sinkronkan daftar kehadiran setelah ada peserta baru.
                    loadAttendance()
                }
            } else {
                _attendanceError.value = result.exception?.message
            }
        }
    }

    fun loadAttendance() {
        viewModelScope.launch {
            val result = repository.getAttendanceList()
            if (!result.isSuccess) {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    // Prizes / Winners
    /** Membersihkan state scan hadiah (dipanggil saat masuk layar / mulai scan baru). */
    fun resetPrizeScan() {
        _prizeResult.value = null
        _prizeMessage.value = null
        _prizeError.value = null
    }

    fun checkPrize(nik: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _prizeError.value = null
            _prizeMessage.value = null
            _prizeResult.value = null
            val result = repository.checkPrize(nik.uppercase())
            _isLoading.value = false
            if (result.isSuccess) {
                _prizeResult.value = result.value?.winner
                _prizeMessage.value = result.value?.message ?: "Data pemenang ditemukan."
            } else {
                _prizeError.value = result.exception?.message
            }
        }
    }

    fun takePrize(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _prizeError.value = null
            _prizeMessage.value = null
            val result = repository.takePrize(id)
            _isLoading.value = false
            if (result.isSuccess) {
                _prizeResult.value = result.value?.winner
                _prizeMessage.value = result.value?.message
                    ?: "Hadiah berhasil dikonfirmasi sebagai sudah diambil."
                // Sinkronkan daftar pemenang & dashboard dari server.
                loadWinners()
            } else {
                _prizeError.value = result.exception?.message
            }
        }
    }

    fun loadWinners() {
        viewModelScope.launch {
            val result = repository.getWinners()
            if (!result.isSuccess) {
                _errorMessage.value = result.exception?.message
            }
        }
    }

    // Lucky Draw
    /** [onResult] dipanggil di main thread setelah undian selesai (sukses maupun gagal). */
    fun drawManual(
        hadiah: String,
        m: String = "0",
        onResult: (RepoResult<com.example.ramah_tamah_app.data.model.DrawResponse>) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.drawManual(hadiah, m)
            _isLoading.value = false
            if (!result.isSuccess) {
                _errorMessage.value = result.exception?.message
            }
            onResult(result)
        }
    }

    fun drawBatch(
        hadiah: String,
        jumlah: Int,
        m: String = "0",
        onResult: (RepoResult<com.example.ramah_tamah_app.data.model.DrawResponse>) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = repository.drawBatch(hadiah, jumlah, m)
            _isLoading.value = false
            if (!result.isSuccess) {
                _errorMessage.value = result.exception?.message
            }
            onResult(result)
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}