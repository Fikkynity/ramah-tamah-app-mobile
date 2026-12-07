package com.example.ramah_tamah_app.data.local

import com.example.ramah_tamah_app.data.local.entity.AdminStatsEntity
import com.example.ramah_tamah_app.data.local.entity.AttendanceEntity
import com.example.ramah_tamah_app.data.local.entity.UserEntity
import com.example.ramah_tamah_app.data.local.entity.WinnerEntity
import com.example.ramah_tamah_app.data.model.AdminStats
import com.example.ramah_tamah_app.data.model.AttendanceItem
import com.example.ramah_tamah_app.data.model.ParticipantInfo
import com.example.ramah_tamah_app.data.model.User
import com.example.ramah_tamah_app.data.model.UserListItem
import com.example.ramah_tamah_app.data.model.WinnerInfo
import com.example.ramah_tamah_app.data.model.WinnerItem

// User mapping
fun User.toEntity(): UserEntity {
    return UserEntity(
        userId = this.id?.toLongOrNull() ?: 0L,
        nik = this.nik,
        nama = this.nama,
        departemen = this.departemen,
        role = this.role,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        passwordHash = this.passwordHash
    )
}

fun UserEntity.toModel(): User {
    return User(
        id = this.userId.toString(),
        nik = this.nik,
        nama = this.nama,
        departemen = this.departemen,
        role = this.role,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
        passwordHash = this.passwordHash
    )
}

// UserListItem mapping
fun UserListItem.toEntity(): UserEntity {
    return UserEntity(
        userId = this.id?.toLongOrNull() ?: 0L,
        nik = this.nik,
        nama = this.nama,
        departemen = this.departemen,
        role = this.role,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}

fun UserEntity.toUserListItem(): UserListItem {
    return UserListItem(
        id = this.userId.toString(),
        nik = this.nik,
        nama = this.nama,
        departemen = this.departemen,
        role = this.role,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}

// AdminStats mapping
fun AdminStats.toEntity(): AdminStatsEntity {
    return AdminStatsEntity(
        id = 1,
        totalPeserta = this.totalPeserta,
        totalHadir = this.totalHadir,
        totalPemenang = this.totalPemenang,
        totalHadiah = this.totalHadiah
    )
}

fun AdminStatsEntity.toModel(): AdminStats {
    return AdminStats(
        totalPeserta = this.totalPeserta,
        totalHadir = this.totalHadir,
        totalPemenang = this.totalPemenang,
        totalHadiah = this.totalHadiah
    )
}

// Winner mapping - use String IDs directly (API returns String IDs)
fun WinnerInfo.toEntity(): WinnerEntity {
    return WinnerEntity(
        id = this.id,
        pesertaId = this.peserta_id,
        nik = this.nik,
        nama = this.nama,
        departemen = this.departemen,
        hadiah = this.hadiah,
        waktuMenang = this.waktuPengambilan, // Not available in WinnerInfo, use waktuPengambilan as fallback
        statusPengambilan = this.statusPengambilan ?: "MENANG",
        waktuPengambilan = this.waktuPengambilan
    )
}

// Winner mapping - use String IDs directly (API returns String IDs)
fun WinnerItem.toEntity(): WinnerEntity {
    return WinnerEntity(
        id = this.id,
        pesertaId = this.pesertaId,
        nik = this.nik,
        nama = this.nama,
        departemen = this.departemen,
        hadiah = this.hadiah,
        waktuMenang = this.waktuMenang,
        statusPengambilan = this.statusPengambilan,
        waktuPengambilan = this.waktuPengambilan
    )
}

fun WinnerEntity.toModel(): WinnerItem {
    return WinnerItem(
        id = this.id,
        pesertaId = this.pesertaId,
        nik = this.nik,
        nama = this.nama,
        departemen = this.departemen,
        hadiah = this.hadiah,
        waktuMenang = this.waktuMenang,
        statusPengambilan = this.statusPengambilan,
        waktuPengambilan = this.waktuPengambilan
    )
}

// Attendance mapping - already String
fun AttendanceItem.toEntity(): AttendanceEntity {
    return AttendanceEntity(
        id = this.id,
        pesertaId = this.peserta_id,
        nik = this.nik,
        nama = this.nama,
        departemen = this.departemen,
        waktuDatang = this.waktu_datang,
        status = this.status
    )
}

fun AttendanceEntity.toModel(): AttendanceItem {
    return AttendanceItem(
        id = this.id,
        peserta_id = this.pesertaId,
        nik = this.nik,
        nama = this.nama,
        departemen = this.departemen,
        waktu_datang = this.waktuDatang,
        status = this.status
    )
}

// ParticipantInfo mapping (for scan attendance response)
fun ParticipantInfo.toEntity(): AttendanceEntity {
    return AttendanceEntity(
        id = this.id,
        pesertaId = this.id,
        nik = this.nik,
        nama = this.nama,
        departemen = this.departemen,
        waktuDatang = null,
        status = "HADIR"
    )
}