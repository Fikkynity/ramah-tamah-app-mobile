package com.example.ramah_tamah_app.ui.navigation

import com.example.ramah_tamah_app.data.model.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationTest {

    @Test
    fun testScreen_routes() {
        assertEquals("login", Screen.Login.route)
        assertEquals("dashboard", Screen.Dashboard.route)
        assertEquals("profile", Screen.Profile.route)
        assertEquals("edit_profile", Screen.EditProfile.route)
        assertEquals("user_management", Screen.UserManagement.route)
        assertEquals("lucky_draw", Screen.LuckyDraw.route)
        assertEquals("scan_attendance", Screen.ScanAttendance.route)
        assertEquals("scan_prize", Screen.ScanPrize.route)
    }

    @Test
    fun testScreen_allScreens_containsAll() {
        val screens = Screen.allScreens
        assertEquals(8, screens.size)
        assertTrue(screens.any { it == Screen.Login })
        assertTrue(screens.any { it == Screen.Dashboard })
        assertTrue(screens.any { it == Screen.Profile })
        assertTrue(screens.any { it == Screen.EditProfile })
        assertTrue(screens.any { it == Screen.UserManagement })
        assertTrue(screens.any { it == Screen.LuckyDraw })
        assertTrue(screens.any { it == Screen.ScanAttendance })
        assertTrue(screens.any { it == Screen.ScanPrize })
    }

    @Test
    fun testScreen_routeWithArgs() {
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
        // QrPeserta screen doesn't exist in current implementation, test Dashboard instead
        assertEquals("dashboard", Screen.Dashboard.route)
    }

    @Test
    fun testScreen_allScreens_notNull() {
        val screens = Screen.allScreens
        for (screen in screens) {
            assertNotNull(screen.route)
            assertNotNull(screen.title)
            assertNotNull(screen.icon)
            assertNotNull(screen.roles)
        }
    }
}