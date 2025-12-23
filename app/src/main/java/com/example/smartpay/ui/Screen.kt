package com.example.smartpay.ui

// Daftar rute halaman aplikasi sesuai rancangan
sealed class Screen(val route: String) {
    object Splash : Screen("splash")          // <-- Tambahan
    object Onboarding : Screen("onboarding")  // <-- Tambahan
    object Login : Screen("login")
    object Register : Screen("register") // <-- TAMBAHAN BARU
    object Dashboard : Screen("dashboard")
    object QRIS : Screen("qris")
    object PaymentSimulation : Screen("payment_simulation")
    object History : Screen("history")
    object Report : Screen("report")
    object Profile : Screen("profile")
}