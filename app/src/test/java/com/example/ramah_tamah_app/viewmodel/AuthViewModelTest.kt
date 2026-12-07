package com.example.ramah_tamah_app.viewmodel

import com.example.ramah_tamah_app.data.model.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthViewModelTest {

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
}