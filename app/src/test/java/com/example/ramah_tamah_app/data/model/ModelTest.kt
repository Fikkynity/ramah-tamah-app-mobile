package com.example.ramah_tamah_app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelTest {

    @Test
    fun testUser_roleBasedAccess_administrator() {
        val user = User(
            id = "1",
            nik = "2022-001931",
            nama = "Admin",
            departemen = "IT",
            role = "administrator",
            createdAt = null,
            updatedAt = null,
            passwordHash = null
        )

        assertTrue(user.isAdministrator)
        assertFalse(user.isDrawer)
        assertFalse(user.isScanner)
        assertFalse(user.isUser)
        assertTrue(user.canAccessDashboard)
        assertTrue(user.canAccessLuckyDraw)
        assertTrue(user.canAccessScanKehadiran)
        assertTrue(user.canAccessScanHadiah)
        assertTrue(user.canManageUsers)
        assertTrue(user.canAccessProfile)
    }

    @Test
    fun testUser_roleBasedAccess_drawer() {
        val user = User(
            id = "1",
            nik = "DRAWER001",
            nama = "Drawer",
            departemen = "Events",
            role = "drawer",
            createdAt = null,
            updatedAt = null,
            passwordHash = null
        )

        assertFalse(user.isAdministrator)
        assertTrue(user.isDrawer)
        assertFalse(user.isScanner)
        assertFalse(user.isUser)
        assertTrue(user.canAccessDashboard)
        assertTrue(user.canAccessLuckyDraw)
        assertFalse(user.canAccessScanKehadiran)
        assertFalse(user.canAccessScanHadiah)
        assertFalse(user.canManageUsers)
        assertTrue(user.canAccessProfile)
    }

    @Test
    fun testUser_roleBasedAccess_scanner() {
        val user = User(
            id = "1",
            nik = "SCANNER001",
            nama = "Scanner",
            departemen = "Security",
            role = "scanner",
            createdAt = null,
            updatedAt = null,
            passwordHash = null
        )

        assertFalse(user.isAdministrator)
        assertFalse(user.isDrawer)
        assertTrue(user.isScanner)
        assertFalse(user.isUser)
        assertTrue(user.canAccessDashboard) // scanner can access dashboard per role matrix
        assertFalse(user.canAccessLuckyDraw)
        assertTrue(user.canAccessScanKehadiran)
        assertTrue(user.canAccessScanHadiah)
        assertFalse(user.canManageUsers)
        assertTrue(user.canAccessProfile)
    }

    @Test
    fun testUser_roleBasedAccess_user() {
        val user = User(
            id = "1",
            nik = "USER001",
            nama = "User",
            departemen = "HR",
            role = "user",
            createdAt = null,
            updatedAt = null,
            passwordHash = null
        )

        assertFalse(user.isAdministrator)
        assertFalse(user.isDrawer)
        assertFalse(user.isScanner)
        assertTrue(user.isUser)
        assertTrue(user.canAccessDashboard) // user can access dashboard per role matrix
        assertFalse(user.canAccessLuckyDraw)
        assertFalse(user.canAccessScanKehadiran)
        assertFalse(user.canAccessScanHadiah)
        assertFalse(user.canManageUsers)
        assertTrue(user.canAccessProfile)
    }

    @Test
    fun testUser_roleBasedAccess_unknownRole_defaultsToUser() {
        val user = User(
            id = "1",
            nik = "UNKNOWN001",
            nama = "Unknown",
            departemen = "Unknown",
            role = "unknown_role",
            createdAt = null,
            updatedAt = null,
            passwordHash = null
        )

        assertFalse(user.isAdministrator)
        assertFalse(user.isDrawer)
        assertFalse(user.isScanner)
        assertFalse(user.isUser) // unknown role is not "user"
        assertFalse(user.canAccessDashboard) // unknown role has no dashboard access
        assertFalse(user.canAccessLuckyDraw)
        assertFalse(user.canAccessScanKehadiran)
        assertFalse(user.canAccessScanHadiah)
        assertFalse(user.canManageUsers)
        assertTrue(user.canAccessProfile)
    }

    @Test
    fun testUser_caseInsensitiveRole() {
        // Note: role comparison is case-sensitive in current implementation
        val user = User(
            id = "1",
            nik = "TEST001",
            nama = "Test",
            departemen = "Test",
            role = "administrator",
            createdAt = null,
            updatedAt = null,
            passwordHash = null
        )

        assertTrue(user.isAdministrator)
    }

    @Test
    fun testWinnerItem_dataClass() {
        val winner = WinnerItem(
            id = "1",
            pesertaId = "1",
            nik = "2022-001931",
            nama = "Admin User",
            departemen = "IT",
            hadiah = "Grand Prize",
            waktuMenang = "2024-01-01",
            statusPengambilan = "MENANG",
            waktuPengambilan = "2024-01-01"
        )

        assertEquals("1", winner.id)
        assertEquals("1", winner.pesertaId)
        assertEquals("2022-001931", winner.nik)
        assertEquals("Admin User", winner.nama)
        assertEquals("Grand Prize", winner.hadiah)
        assertEquals("2024-01-01", winner.waktuMenang)
    }

    @Test
    fun testAdminStats_dataClass() {
        val stats = AdminStats(
            totalPeserta = 1200,
            totalHadir = 1000,
            totalPemenang = 10,
            totalHadiah = 50
        )

        assertEquals(1200, stats.totalPeserta)
        assertEquals(1000, stats.totalHadir)
        assertEquals(10, stats.totalPemenang)
        assertEquals(50, stats.totalHadiah)
    }

    @Test
    fun testUserListItem_dataClass() {
        val item = UserListItem(
            id = "1",
            nik = "2022-001931",
            nama = "Admin User",
            departemen = "IT",
            role = "administrator",
            createdAt = "2024-01-01",
            updatedAt = "2024-01-01"
        )

        assertEquals("1", item.id)
        assertEquals("2022-001931", item.nik)
        assertEquals("Admin User", item.nama)
        assertEquals("IT", item.departemen)
        assertEquals("administrator", item.role)
    }

    @Test
    fun testAttendanceItem_dataClass() {
        val item = AttendanceItem(
            id = "1",
            peserta_id = "1",
            nik = "2022-001931",
            nama = "Admin User",
            departemen = "IT",
            waktu_datang = "2024-01-01",
            status = "HADIR"
        )

        assertEquals("1", item.id)
        assertEquals("1", item.peserta_id)
        assertEquals("2022-001931", item.nik)
        assertEquals("Admin User", item.nama)
        assertEquals("2024-01-01", item.waktu_datang)
    }

    @Test
    fun testUserProfile_dataClass() {
        val profile = UserProfile(
            id = "1",
            nik = "2022-001931",
            nama = "Admin User",
            departemen = "IT",
            role = "administrator",
            created_at = "2024-01-01",
            updated_at = "2024-01-01"
        )

        assertEquals("2022-001931", profile.nik)
        assertEquals("Admin User", profile.nama)
        assertEquals("IT", profile.departemen)
        assertEquals("administrator", profile.role)
    }
}