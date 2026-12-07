package com.example.ramah_tamah_app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ramah_tamah_app.ui.admin.AdminDashboardScreen
import com.example.ramah_tamah_app.ui.admin.LuckyDrawScreen
import com.example.ramah_tamah_app.ui.admin.ScanAttendanceScreen
import com.example.ramah_tamah_app.ui.admin.ScanPrizeScreen
import com.example.ramah_tamah_app.ui.admin.UserManagementScreen
import com.example.ramah_tamah_app.ui.auth.LoginScreen
import com.example.ramah_tamah_app.ui.dashboard.DashboardHadiahScreen
import com.example.ramah_tamah_app.ui.profile.ProfileScreen
import com.example.ramah_tamah_app.ui.profile.EditProfileScreen
import com.example.ramah_tamah_app.ui.theme.Primary
import com.example.ramah_tamah_app.viewmodel.AuthViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val roles: List<String>) {
    object Login : Screen("login", "Login", Icons.Default.Login, listOf())
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.CheckCircle, listOf("administrator", "drawer", "scanner", "user"))
    object LuckyDraw : Screen("lucky_draw", "Lucky Draw", Icons.Default.CardGiftcard, listOf("administrator", "drawer"))
    object ScanAttendance : Screen("scan_attendance", "Scan Kehadiran", Icons.Default.QrCodeScanner, listOf("administrator", "scanner"))
    object ScanPrize : Screen("scan_prize", "Scan Hadiah", Icons.Default.CardGiftcard, listOf("administrator", "scanner"))
    object UserManagement : Screen("user_management", "Kelola User", Icons.Default.Group, listOf("administrator"))
    object Profile : Screen("profile", "Profil Saya", Icons.Default.QrCode, listOf("administrator", "drawer", "scanner", "user"))
    object EditProfile : Screen("edit_profile", "Edit Profil", Icons.Default.Settings, listOf("administrator", "drawer", "scanner", "user"))

    companion object {
        // JANGAN diubah jadi `val = listOf(...)`: companion diinisialisasi saat class Screen
        // dimuat, yaitu SAAT object turunan (Login, dst.) masih setengah jadi. Hasilnya elemen
        // list bernilai null dan crash NPE di Screen.getRoute(). Dengan getter, list dibuat
        // setiap diakses, setelah semua object selesai diinisialisasi.
        val allScreens: List<Screen>
            get() = listOf(Login, Dashboard, LuckyDraw, ScanAttendance, ScanPrize, UserManagement, Profile, EditProfile)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    viewModel: AuthViewModel
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    // destination.route returns the route pattern (e.g., "dashboard"), not full path with args
    val currentRoute = navBackStackEntry?.destination?.route

    val currentUser = viewModel.currentUser

    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    // startDestination HARUS konstan. Sebelumnya bergantung ke currentUser sehingga graph
    // dibuat ulang saat state berubah, dan LoginScreen tidak pernah memanggil onLoginSuccess.
    val startDestination = Screen.Login.route

    // Navigasi mengikuti status login
    LaunchedEffect(isLoggedIn, currentRoute) {
        if (currentRoute == null) return@LaunchedEffect
        if (isLoggedIn && currentRoute == Screen.Login.route) {
            navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
                launchSingleTop = true
            }
        } else if (!isLoggedIn && currentRoute != Screen.Login.route) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // Safely find screen for current route - handles routes with args by matching pattern prefix
    val currentScreen = currentRoute?.let { route ->
        // Match route pattern (e.g., "dashboard" matches "dashboard", "dashboard/args")
        Screen.allScreens.firstOrNull { screen ->
            route == screen.route || route.startsWith("${screen.route}/")
        }
    }

    // Check if current route is accessible by current user role - defensive null checks
    val isRouteAllowed = currentScreen?.let { screen ->
        screen.roles.contains(currentUser?.role ?: "")
    } ?: true

    Scaffold(
        topBar = {
            if (currentScreen != Screen.Login && currentUser != null) {
                TopAppBar(
                    title = {
                        Text(
                            text = currentScreen?.title ?: "Ramah Tamah",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    },
                    navigationIcon = {
                        // Show back button for sub-screens
                        if (currentScreen != Screen.Dashboard &&
                            currentScreen != Screen.Profile) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        }
                    },
                    actions = {
                        if (currentScreen == Screen.Profile) {
                            IconButton(
                                onClick = {
                                    navController.navigate(Screen.EditProfile.route)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profil",
                                    tint = Color.White
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                viewModel.logout()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "Logout",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Primary
                    )
                )
            }
        },
        bottomBar = {
            if (currentScreen != Screen.Login && currentUser != null) {
                NavigationBar(containerColor = Color.White) {
                    val navItems = getNavigationItemsForRole(currentUser.role)
                    navItems.forEach { item ->
                        // Extra defensive: skip null items
                        if (item == null) return@forEach
                        val itemRoute = item.route
                        val itemIcon = item.icon
                        val itemTitle = item.title
                        NavigationBarItem(
                            selected = currentScreen == item,
                            onClick = {
                                if (!isRouteAllowed) return@NavigationBarItem
                                navController.navigate(itemRoute) {
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = itemIcon,
                                    contentDescription = itemTitle
                                )
                            },
                            label = { Text(itemTitle) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Primary,
                                selectedTextColor = Primary,
                                indicatorColor = Primary.copy(alpha = 0.1f),
                                unselectedIconColor = Color.Gray.copy(alpha = 0.6f),
                                unselectedTextColor = Color.Gray.copy(alpha = 0.6f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Dashboard.route) {
                val user = viewModel.currentUser
                if (user != null) {
                    DashboardHadiahScreen(user = user, viewModel = viewModel)
                }
            }

            composable(Screen.LuckyDraw.route) {
                val user = viewModel.currentUser
                if (user != null && (user.isAdministrator || user.isDrawer)) {
                    LuckyDrawScreen(user = user, viewModel = viewModel)
                }
            }

            composable(Screen.ScanAttendance.route) {
                val user = viewModel.currentUser
                if (user != null && (user.isAdministrator || user.isScanner)) {
                    ScanAttendanceScreen(viewModel = viewModel)
                }
            }

            composable(Screen.ScanPrize.route) {
                val user = viewModel.currentUser
                if (user != null && (user.isAdministrator || user.isScanner)) {
                    ScanPrizeScreen(viewModel = viewModel)
                }
            }

            composable(Screen.UserManagement.route) {
                val user = viewModel.currentUser
                if (user != null && user.isAdministrator) {
                    UserManagementScreen(viewModel = viewModel)
                }
            }

            composable(Screen.Profile.route) {
                val user = viewModel.currentUser
                if (user != null) {
                    ProfileScreen(user = user, viewModel = viewModel)
                }
            }

            composable(Screen.EditProfile.route) {
                val user = viewModel.currentUser
                if (user != null) {
                    EditProfileScreen(
                        user = user,
                        viewModel = viewModel,
                        onProfileUpdated = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}

private fun getNavigationItemsForRole(role: String?): List<Screen> {
    return when (role) {
        "administrator" -> listOf(
            Screen.Dashboard,
            Screen.LuckyDraw,
            Screen.ScanAttendance,
            Screen.ScanPrize,
            Screen.UserManagement,
            Screen.Profile
        )
        "drawer" -> listOf(
            Screen.Dashboard,
            Screen.LuckyDraw,
            Screen.Profile
        )
        "scanner" -> listOf(
            Screen.Dashboard,
            Screen.ScanAttendance,
            Screen.ScanPrize,
            Screen.Profile
        )
        "user" -> listOf(
            Screen.Dashboard,
            Screen.Profile
        )
        else -> listOf(Screen.Dashboard, Screen.Profile)
    }.filterNotNull()
}