package com.example.smartpay

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartpay.data.AppwriteClient
import com.example.smartpay.ui.*
import com.example.smartpay.ui.theme.SmartPayTheme
import com.example.smartpay.viewmodel.AuthViewModel
import com.example.smartpay.viewmodel.TransactionViewModel

class MainActivity : ComponentActivity() {

    // 1. Inisialisasi ViewModel di Level Activity (Agar Data Tidak Hilang)
    private val authViewModel: AuthViewModel by viewModels()
    private val transactionViewModel: TransactionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Init Appwrite
        AppwriteClient.init(applicationContext)

        setContent {
            // GANTI MaterialTheme dengan SmartPayTheme
            SmartPayTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SmartPayApp(authViewModel, transactionViewModel)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    transactionViewModel: TransactionViewModel
) {
    val navController = rememberNavController()

    // Cek sesi login sekali saja saat aplikasi dibuka
    LaunchedEffect(Unit) {
        authViewModel.checkSession()
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {

        // --- AUTHENTICATION ---
        composable(Screen.Login.route) {
            LoginScreen(navController, authViewModel)
        }

        composable(Screen.Register.route) {
            RegisterScreen(navController, authViewModel)
        }

        // --- MAIN FEATURES ---
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController, authViewModel, transactionViewModel)
        }

        composable(Screen.History.route) {
            // PERBAIKAN DI SINI: Hapus authViewModel, cukup 2 parameter
            HistoryScreen(navController, transactionViewModel)
        }

        composable(Screen.QRIS.route) {
            QRISScreen(navController, authViewModel)
        }

        composable(Screen.Report.route) {
            ReportScreen(navController, transactionViewModel, authViewModel)
        }

        composable(Screen.Profile.route) {
            ProfileScreen(navController, authViewModel)
        }

        composable(Screen.PaymentSimulation.route) {
            PaymentSimulationScreen(navController, transactionViewModel, authViewModel)
        }
    }
}