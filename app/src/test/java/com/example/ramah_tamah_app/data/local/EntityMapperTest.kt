package com.example.ramah_tamah_app.data.local

import com.example.ramah_tamah_app.data.local.entity.UserEntity
import com.example.ramah_tamah_app.data.local.entity.WinnerEntity
import com.example.ramah_tamah_app.data.local.entity.AdminStatsEntity
import com.example.ramah_tamah_app.data.local.entity.AttendanceEntity
import com.example.ramah_tamah_app.data.model.User
import com.example.ramah_tamah_app.data.model.UserListItem
import com.example.ramah_tamah_app.data.model.WinnerItem
import com.example.ramah_tamah_app.data.model.AdminStats
import com.example.ramah_tamah_app.data.model.AttendanceItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class EntityMapperTest {

    @Test
    fun testUserEntity_toModel() {
        val entity = UserEntity(
            userId = 1,
            nik = "2022-001931",
            nama = "Admin User",
            departemen = "IT",
            role = "administrator",
            createdAt = "2024-01-01",
            updatedAt = "2024-01-01",
            passwordHash = "pass",
            lastSynced = 0,
            isCurrent = true
        )

        val model = entity.toModel()

        assertEquals("1", model.id)
        assertEquals("2022-001931", model.nik)
        assertEquals("Admin User", model.nama)
        assertEquals("IT", model.departemen)
        assertEquals("administrator", model.role)
        assertTrue(model.isAdministrator)
        assertFalse(model.isDrawer)
        assertFalse(model.isScanner)
        assertFalse(model.isUser)
        assertTrue(model.canAccessDashboard)
        assertTrue(model.canAccessLuckyDraw)
        assertTrue(model.canAccessScanKehadiran)
        assertTrue(model.canAccessScanHadiah)
        assertTrue(model.canManageUsers)
        assertTrue(model.canAccessProfile)
    }

    @Test
    fun testUserEntity_toModel_drawer() {
        val entity = UserEntity(
            userId = 2,
            nik = "DRAWER001",
            nama = "Drawer User",
            departemen = "Events",
            role = "drawer",
            createdAt = "2024-01-01",
            updatedAt = "2024-01-01",
            passwordHash = "pass",
            lastSynced = 0,
            isCurrent = false
        )

        val model = entity.toModel()

        assertEquals("drawer", model.role)
        assertFalse(model.isAdministrator)
        assertTrue(model.isDrawer)
        assertFalse(model.isScanner)
        assertFalse(model.isUser)
        assertTrue(model.canAccessDashboard)
        assertTrue(model.canAccessLuckyDraw)
        assertFalse(model.canAccessScanKehadiran)
        assertFalse(model.canAccessScanHadiah)
        assertFalse(model.canManageUsers)
        assertTrue(model.canAccessProfile)
    }

    @Test
    fun testUserEntity_toModel_scanner() {
        val entity = UserEntity(
            userId = 3,
            nik = "SCANNER001",
            nama = "Scanner User",
            departemen = "Security",
            role = "scanner",
            createdAt = "2024-01-01",
            updatedAt = "2024-01-01",
            passwordHash = "pass",
            lastSynced = 0,
            isCurrent = false
        )

        val model = entity.toModel()

        assertEquals("scanner", model.role)
        assertFalse(model.isAdministrator)
        assertFalse(model.isDrawer)
        assertTrue(model.isScanner)
        assertFalse(model.isUser)
        assertTrue(model.canAccessDashboard) // scanner can access dashboard per role matrix
        assertFalse(model.canAccessLuckyDraw)
        assertTrue(model.canAccessScanKehadiran)
        assertTrue(model.canAccessScanHadiah)
        assertFalse(model.canManageUsers)
        assertTrue(model.canAccessProfile)
    }

    @Test
    fun testUserEntity_toModel_user() {
        val entity = UserEntity(
            userId = 4,
            nik = "USER001",
            nama = "Regular User",
            departemen = "HR",
            role = "user",
            createdAt = "2024-01-01",
            updatedAt = "2024-01-01",
            passwordHash = "pass",
            lastSynced = 0,
            isCurrent = false
        )

        val model = entity.toModel()

        assertEquals("user", model.role)
        assertFalse(model.isAdministrator)
        assertFalse(model.isDrawer)
        assertFalse(model.isScanner)
        assertTrue(model.isUser)
        assertTrue(model.canAccessDashboard) // user can access dashboard per role matrix
        assertFalse(model.canAccessLuckyDraw)
        assertFalse(model.canAccessScanKehadiran)
        assertFalse(model.canAccessScanHadiah)
        assertFalse(model.canManageUsers)
        assertTrue(model.canAccessProfile)
    }

    @Test
    fun testUserEntity_toUserListItem() {
        val entity = UserEntity(
            userId = 1,
            nik = "2022-001931",
            nama = "Admin User",
            departemen = "IT",
            role = "administrator",
            createdAt = "2024-01-01",
            updatedAt = "2024-01-01",
            passwordHash = "pass",
            lastSynced = 0,
            isCurrent = true
        )

        val item = entity.toUserListItem()

        assertEquals("1", item.id)
        assertEquals("2022-001931", item.nik)
        assertEquals("Admin User", item.nama)
        assertEquals("IT", item.departemen)
        assertEquals("administrator", item.role)
    }

    @Test
    fun testWinnerEntity_toWinnerItem() {
        val entity = WinnerEntity(
            id = "1",
            pesertaId = "1",
            nik = "2022-001931",
            nama = "Admin User",
            departemen = "IT",
            hadiah = "Grand Prize",
            waktuMenang = "2024-01-01",
            statusPengambilan = "MENANG",
            waktuPengambilan = "2024-01-01",
            lastSynced = 0
        )

        val item = entity.toModel()

        assertEquals("1", item.id)
        assertEquals("1", item.pesertaId)
        assertEquals("2022-001931", item.nik)
        assertEquals("Admin User", item.nama)
        assertEquals("Grand Prize", item.hadiah)
    }

    @Test
    fun testAdminStatsEntity_toAdminStats() {
        val entity = AdminStatsEntity(
            id = 1,
            totalPeserta = 1200,
            totalHadir = 1000,
            totalPemenang = 10,
            totalHadiah = 50,
            lastSynced = 0
        )

        val stats = entity.toModel()

        assertEquals(1200, stats.totalPeserta)
        assertEquals(1000, stats.totalHadir)
        assertEquals(10, stats.totalPemenang)
        assertEquals(50, stats.totalHadiah)
    }

    @Test
    fun testAttendanceEntity_toAttendanceItem() {
        val entity = AttendanceEntity(
            id = "1",
            pesertaId = "1",
            nik = "2022-001931",
            nama = "Admin User",
            departemen = "IT",
            waktuDatang = "2024-01-01",
            status = "HADIR",
            lastSynced = 0
        )

        val item = entity.toModel()

        assertEquals("1", item.id)
        assertEquals("1", item.peserta_id)
        assertEquals("2022-001931", item.nik)
        assertEquals("Admin User", item.nama)
    }

    @Test
    fun testUserEntity_toModel_nullHandling() {
        val entity = UserEntity(
            userId = 0,
            nik = "",
            nama = "",
            departemen = "",
            role = "",
            createdAt = null,
            updatedAt = null,
            passwordHash = null,
            lastSynced = 0,
            isCurrent = false
        )

        val model = entity.toModel()

        assertNotNull(model)
        assertEquals("", model.nik)
        assertEquals("", model.nama)
        assertEquals("", model.role) // empty string passed through, not default
    }
}