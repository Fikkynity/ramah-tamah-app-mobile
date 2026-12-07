package com.example.ramah_tamah_app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @ColumnInfo(name = "user_id")
    val userId: Long = 0L,

    // NIK unik per user. Sebelumnya PK = user_id yang selalu 0 (id tidak ada di JSON),
    // sehingga semua user saling menimpa satu sama lain.
    @PrimaryKey
    @ColumnInfo(name = "nik")
    val nik: String,

    @ColumnInfo(name = "nama")
    val nama: String,

    @ColumnInfo(name = "departemen")
    val departemen: String,

    @ColumnInfo(name = "role")
    val role: String,

    @ColumnInfo(name = "created_at")
    val createdAt: String? = null,

    @ColumnInfo(name = "updated_at")
    val updatedAt: String? = null,

    @ColumnInfo(name = "password_hash")
    val passwordHash: String? = null,

    @ColumnInfo(name = "last_synced")
    val lastSynced: Long = System.currentTimeMillis(),

    // true hanya untuk user yang sedang login
    @ColumnInfo(name = "is_current", defaultValue = "0")
    val isCurrent: Boolean = false
) {
    val isAdministrator: Boolean
        get() = role == "administrator"

    val isDrawer: Boolean
        get() = role == "drawer"

    val isScanner: Boolean
        get() = role == "scanner"

    val isUser: Boolean
        get() = role == "user"

    val isAdmin: Boolean
        get() = isAdministrator
}