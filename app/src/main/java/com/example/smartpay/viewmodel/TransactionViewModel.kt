package com.example.smartpay.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartpay.data.TransactionModel
import com.example.smartpay.data.TransactionRepository
import kotlinx.coroutines.launch

class TransactionViewModel : ViewModel() {
    private val repository = TransactionRepository()

    // State Data
    var transactionList by mutableStateOf<List<TransactionModel>>(emptyList())
        private set

    // State Dashboard (Total Omzet & Jumlah Transaksi)
    var totalOmzet by mutableIntStateOf(0)
        private set
    var totalTransactions by mutableIntStateOf(0)
        private set

    var isLoading by mutableStateOf(false)
        private set

    // Load data dengan parameter userId
    fun loadData(userId: String) {
        viewModelScope.launch {
            if (userId.isEmpty()) return@launch

            isLoading = true
            val list = repository.getTransactions(userId)
            transactionList = list

            // Hitung Ringkasan untuk Dashboard
            totalTransactions = list.size
            totalOmzet = list.sumOf { it.amount }

            isLoading = false
        }
    }

    // Proses pembayaran dan refresh data user tersebut
    fun processPayment(merchantId: String, amount: Int) {
        viewModelScope.launch {
            isLoading = true
            val result = repository.createTransaction(merchantId, amount)
            if (result.isSuccess) {
                loadData(merchantId) // Refresh data milik user ini
            }
            isLoading = false
        }
    }
}