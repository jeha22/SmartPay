package com.example.smartpay.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.smartpay.viewmodel.AuthViewModel
import com.example.smartpay.viewmodel.TransactionViewModel

// Data class untuk item navigasi bawah
data class BottomNavItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: String
)

@Composable
fun SmartPayApp(
    authViewModel: AuthViewModel,
    transactionViewModel: TransactionViewModel
) {
    val navController = rememberNavController()

    // Tentukan halaman mana saja yang menampilkan Bottom Bar
    val bottomBarRoutes = listOf(
        Screen.Dashboard.route,
        Screen.History.route,
        Screen.Report.route, // Dompet
        Screen.Profile.route
    )

    // Cek rute saat ini untuk menentukan visibilitas Bottom Bar
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(navController, currentRoute)
            }
        }
    ) { innerPadding ->
        // NavHost sekarang berada di dalam Scaffold agar tidak tertutup Bottom Bar
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding) // Penting! Agar konten tidak tertutup navbar
        ) {
            // 1. Splash & Auth (Tanpa Bottom Bar)
            composable(Screen.Splash.route) { SplashScreen(navController, authViewModel) }
            composable(Screen.Onboarding.route) { OnboardingScreen(navController) }
            composable(Screen.Login.route) { LoginScreen(navController, authViewModel) }
            composable(Screen.Register.route) { RegisterScreen(navController, authViewModel) }

            // 2. Main Menu (Dengan Bottom Bar)
            composable(Screen.Dashboard.route) { DashboardScreen(navController, authViewModel, transactionViewModel) }
            composable(Screen.History.route) { HistoryScreen(navController, transactionViewModel) }
            composable(Screen.Report.route) { ReportScreen(navController, transactionViewModel, authViewModel) }
            composable(Screen.Profile.route) { ProfileScreen(navController, authViewModel) }

            // 3. Fitur Lain (QR Screen Fullpage, Simulasi)
            // QRIS biasanya full screen atau dialog, tapi kita masukkan ke navigasi biasa dulu
            composable(Screen.QRIS.route) {
                QRISScreen(navController, authViewModel)
            }
            composable(Screen.PaymentSimulation.route) { PaymentSimulationScreen(navController, transactionViewModel, authViewModel) }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController, currentRoute: String?) {
    val items = listOf(
        BottomNavItem("Beranda", Icons.Default.Home, Icons.Outlined.Home, Screen.Dashboard.route),
        BottomNavItem("Riwayat", Icons.Default.History, Icons.Outlined.History, Screen.History.route),
        // Item Kosong di tengah untuk memberi ruang pada tombol QR Besar
        BottomNavItem("", Icons.Default.Home, Icons.Default.Home, "placeholder"),
        BottomNavItem("Dompet", Icons.Default.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, Screen.Report.route),
        BottomNavItem("Profil", Icons.Default.Person, Icons.Outlined.Person, Screen.Profile.route),
    )

    Box(contentAlignment = Alignment.BottomCenter) {
        // 1. Navbar Standar
        NavigationBar(
            containerColor = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier.shadow(8.dp)
        ) {
            items.forEachIndexed { index, item ->
                if (index == 2) {
                    // Placeholder untuk tombol tengah, disable klik
                    NavigationBarItem(
                        selected = false,
                        onClick = { },
                        icon = {},
                        enabled = false
                    )
                } else {
                    val isSelected = currentRoute == item.route
                    val color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(Screen.Dashboard.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title,
                                tint = color
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                fontSize = 10.sp,
                                color = color
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color.Transparent // Hilangkan background oval default
                        )
                    )
                }
            }
        }

        // 2. Tombol QR Besar di Tengah (Floating)
        FloatingActionButton(
            onClick = { navController.navigate(Screen.QRIS.route) },
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary, // Merah
            contentColor = Color.White,
            modifier = Modifier
                .offset(y = (-30).dp) // Angkat sedikit ke atas agar menonjol
                .size(64.dp)
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = "Scan QR",
                modifier = Modifier.size(32.dp)
            )
        }
    }
}