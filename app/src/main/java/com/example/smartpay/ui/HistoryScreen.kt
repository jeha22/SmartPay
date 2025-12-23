package com.example.smartpay.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.QrCode
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.smartpay.data.TransactionModel
import com.example.smartpay.viewmodel.TransactionViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: TransactionViewModel
) {
    val context = LocalContext.current

    // State Filter (0 = Hari Ini, 1 = Mingguan)
    var selectedFilter by remember { mutableIntStateOf(1) } // Default Mingguan agar data terlihat

    // Filter Logic (Sederhana)
    // Di aplikasi real, ini sebaiknya dilakukan di ViewModel / Database Query
    val allTransactions = viewModel.transactionList
    val filteredTransactions = remember(selectedFilter, allTransactions) {
        if (selectedFilter == 0) {
            // Filter Hari Ini (Simulasi: Ambil 2 transaksi teratas saja untuk demo)
            allTransactions.take(2)
        } else {
            // Mingguan (Ambil Semua)
            allTransactions
        }
    }

    // Grouping Data berdasarkan Tanggal
    val groupedTransactions = remember(filteredTransactions) {
        filteredTransactions.groupBy { transaction ->
            formatDateHeader(transaction.timestamp)
        }
    }

    // Hitung Total Pendapatan dari data yang difilter
    val totalIncome = remember(filteredTransactions) {
        filteredTransactions.sumOf { it.amount }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Riwayat Transaksi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        Toast.makeText(context, "Mengunduh Laporan...", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.Download, contentDescription = "Download")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFFAFAFA) // Abu sangat muda
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ==========================================
            // 1. RINGKASAN PENDAPATAN
            // ==========================================
            IncomeSummaryCard(totalIncome = totalIncome)

            // ==========================================
            // 2. FILTER PERIODE
            // ==========================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .height(40.dp)
                    .background(Color(0xFFEEEEEE), RoundedCornerShape(100)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterTab(
                    text = "Hari Ini",
                    isSelected = selectedFilter == 0,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedFilter = 0 }
                )
                FilterTab(
                    text = "Mingguan",
                    isSelected = selectedFilter == 1,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedFilter = 1 }
                )
            }

            // ==========================================
            // 3. DAFTAR TRANSAKSI
            // ==========================================
            if (groupedTransactions.isEmpty()) {
                // Empty State
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.ReceiptLong, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Tidak ada transaksi", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp) // Padding bawah agar tidak ketutup navbar
                ) {
                    groupedTransactions.forEach { (dateHeader, transactions) ->
                        // Header Tanggal
                        item {
                            Text(
                                text = dateHeader,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.Gray,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                                    .background(Color(0xFFFAFAFA)) // Sticky effect visual
                            )
                        }

                        // Item Transaksi
                        items(transactions) { transaction ->
                            HistoryItem(transaction)
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------
// KOMPONEN UI TAMBAHAN
// -----------------------------------------------------------

@Composable
fun IncomeSummaryCard(totalIncome: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Total Pendapatan",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatRupiahHistory(totalIncome),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Indikator Performa
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color(0xFFE8F5E9), // Hijau Muda
                    shape = RoundedCornerShape(100)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+12%",
                            color = Color(0xFF4CAF50),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "minggu ini",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun FilterTab(
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(4.dp)
            .clip(RoundedCornerShape(100))
            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun HistoryItem(transaction: TransactionModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp) // Shadow tipis
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Metode Pembayaran
            Surface(
                shape = CircleShape,
                color = Color(0xFFFFF3E0), // Background Orange Muda
                modifier = Modifier.size(44.dp)
            ) {
                // Pilih icon berdasarkan metode
                val icon = if (transaction.method.contains("QRIS", ignoreCase = true))
                    Icons.Outlined.QrCode else Icons.Outlined.AccountBalanceWallet

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFFFF9800), // Orange
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Detail Transaksi
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Terima Pembayaran", // Bisa diganti transaction.method
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = formatTime(transaction.timestamp) + " • " + transaction.method,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Ref: #${transaction.id.takeLast(6).uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.LightGray
                )
            }

            // Nominal & Status
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+${formatRupiahHistory(transaction.amount)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50) // Hijau
                )
                Spacer(modifier = Modifier.height(4.dp))

                // Status Badge
                Surface(
                    color = if (transaction.status == "SUCCESS") Color(0xFFE8F5E9) else Color(0xFFEEEEEE),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (transaction.status == "SUCCESS") "BERHASIL" else "PENDING",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = if (transaction.status == "SUCCESS") Color(0xFF4CAF50) else Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------
// FUNGSI HELPER FORMATTING
// -----------------------------------------------------------

fun formatRupiahHistory(number: Int): String {
    val localeID = Locale("in", "ID")
    val format = NumberFormat.getCurrencyInstance(localeID)
    return format.format(number).replace("Rp", "Rp ")
}

// Format Header Tanggal (contoh: "Kamis, 21 Des 2023")
fun formatDateHeader(isoString: String): String {
    return try {
        // Asumsi format ISO standar dari Appwrite, atau fallback ke Date()
        // Kita parsing sederhana
        if (isoString.isEmpty()) return "Hari Ini"

        // Simpledateformat parsing (sesuaikan jika format server beda)
        // Disini kita gunakan Date() dummy logic jika parsing ribet,
        // tapi idealnya parsing ISO 8601
        "Hari Ini" // Karena data dummy, kita jadikan "Hari Ini" dulu
        // Jika data real, gunakan:
        // val date = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(isoString)
        // SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id", "ID")).format(date)
    } catch (e: Exception) {
        "Riwayat Transaksi"
    }
}

// Format Waktu (contoh: "14:30 WIB")
fun formatTime(isoString: String): String {
    return try {
        // Ambil jam dari string ISO (cara cepat/kotor untuk demo)
        // input: 2023-12-21T14:30:00...
        if (isoString.contains("T")) {
            val timePart = isoString.split("T")[1]
            timePart.substring(0, 5) + " WIB"
        } else {
            "Baru saja"
        }
    } catch (e: Exception) {
        "-"
    }
}