package com.example.ramah_tamah_app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "peserta_id")
    val pesertaId: String,

    @ColumnInfo(name = "nik")
    val nik: String,

    @ColumnInfo(name = "nama")
    val nama: String,

    @ColumnInfo(name = "departemen")
    val departemen: String,

    @ColumnInfo(name = "waktu_datang")
    val waktuDatang: String? = null,

    @ColumnInfo(name = "status")
    val status: String = "",

    @ColumnInfo(name = "last_synced")
    val lastSynced: Long = System.currentTimeMillis()
)