package com.example.smartpay.ui

import android.graphics.Color as AndroidColor
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CreditCard // <-- Ikon Pengganti (Core)
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.example.smartpay.data.TransactionModel
import com.example.smartpay.viewmodel.AuthViewModel
import com.example.smartpay.viewmodel.TransactionViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Enum untuk Pilihan Filter
enum class ReportRange(val label: String, val days: Int) {
    TODAY("Hari Ini", 1),
    WEEK("7 Hari Terakhir", 7),
    MONTH("30 Hari Terakhir", 30)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    navController: NavController,
    viewModel: TransactionViewModel,
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current
    val userId = authViewModel.user?.id ?: ""

    // State untuk Filter Dropdown
    var expandedFilter by remember { mutableStateOf(false) }
    var selectedRange by remember { mutableStateOf(ReportRange.WEEK) }

    // Load Data
    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            viewModel.loadData(userId)
        }
    }

    // --- LOGIKA FILTER DATA ---
    // 1. Hitung Grafik berdasarkan Range yang dipilih
    val (chartEntries, dayLabels) = remember(viewModel.transactionList, selectedRange) {
        calculateRevenueTrend(viewModel.transactionList, selectedRange.days)
    }

    // 2. Hitung Ringkasan (Turnover & Total Transaksi) berdasarkan Range
    val (filteredOmzet, filteredCount) = remember(viewModel.transactionList, selectedRange) {
        calculateSummary(viewModel.transactionList, selectedRange.days)
    }
    // --------------------------

    Scaffold(
        containerColor = Color(0xFFF5F5F5),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Laporan Penjualan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // --- DROPDOWN FILTER MENU ---
                    Box {
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .clickable { expandedFilter = true } // Buka menu saat diklik
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(selectedRange.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                            }
                        }

                        // Menu Dropdown
                        DropdownMenu(
                            expanded = expandedFilter,
                            onDismissRequest = { expandedFilter = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            ReportRange.values().forEach { range ->
                                DropdownMenuItem(
                                    text = { Text(range.label) },
                                    onClick = {
                                        selectedRange = range
                                        expandedFilter = false
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFFF5F5F5))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // ==========================================
            // KARTU RINGKASAN (TERFILTER)
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Kartu Omzet
                SummaryCard(
                    title = "Total Omzet",
                    value = formatRupiahReport(filteredOmzet),
                    percentage = if(selectedRange == ReportRange.TODAY) "Hari Ini" else "+12%",
                    icon = Icons.Default.TrendingUp,
                    backgroundColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.weight(1f)
                )

                // Kartu Jumlah Transaksi
                SummaryCard(
                    title = "Transaksi",
                    value = filteredCount.toString(),
                    percentage = "Berhasil",
                    icon = Icons.Default.Receipt,
                    backgroundColor = Color.White,
                    contentColor = Color.Black,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ==========================================
            // GRAFIK TREN PENJUALAN
            // ==========================================
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sales Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Grafik ${selectedRange.label}", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        }
                        Icon(Icons.Default.MoreVert, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    if (selectedRange == ReportRange.TODAY && chartEntries.size <= 1) {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text("Grafik harian membutuhkan lebih banyak data.", color = Color.Gray, fontSize = 12.sp)
                        }
                    } else {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            factory = { ctx ->
                                LineChart(ctx).apply {
                                    description.isEnabled = false
                                    setDrawGridBackground(false)
                                    legend.isEnabled = false

                                    xAxis.position = XAxis.XAxisPosition.BOTTOM
                                    xAxis.setDrawGridLines(false)
                                    xAxis.textColor = AndroidColor.GRAY
                                    xAxis.granularity = 1f

                                    axisLeft.textColor = AndroidColor.GRAY
                                    axisLeft.setDrawGridLines(true)
                                    axisLeft.gridColor = AndroidColor.parseColor("#EEEEEE")
                                    axisRight.isEnabled = false

                                    setTouchEnabled(true)
                                    isDragEnabled = true
                                    setScaleEnabled(false)
                                }
                            },
                            update = { chart ->
                                val dataSet = LineDataSet(chartEntries, "Revenue")
                                dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
                                dataSet.color = AndroidColor.parseColor("#D32F2F")
                                dataSet.lineWidth = 3f
                                dataSet.setCircleColor(AndroidColor.parseColor("#D32F2F"))
                                dataSet.circleRadius = 4f
                                dataSet.setDrawCircleHole(true)
                                dataSet.circleHoleColor = AndroidColor.WHITE
                                dataSet.setDrawFilled(true)
                                dataSet.fillColor = AndroidColor.parseColor("#D32F2F")
                                dataSet.fillAlpha = 30
                                dataSet.setDrawValues(false)

                                chart.xAxis.valueFormatter = IndexAxisValueFormatter(dayLabels)
                                chart.fitScreen()
                                chart.data = LineData(dataSet)
                                chart.invalidate()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ==========================================
            // RECENT ACTIVITY
            // ==========================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Aktivitas Terbaru", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = { navController.navigate(Screen.History.route) }) {
                    Text("Lihat Semua →", color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (viewModel.transactionList.isEmpty()) {
                Text("Belum ada aktivitas.", color = Color.Gray, modifier = Modifier.padding(8.dp))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    viewModel.transactionList.take(5).forEach { transaction ->
                        RecentActivityItem(transaction)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ==========================================
            // EXPORT BUTTON
            // ==========================================
            Button(
                onClick = { Toast.makeText(context, "Laporan ${selectedRange.label} diexport!", Toast.LENGTH_SHORT).show() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(100),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export PDF Report", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ----------------------------------------------------------------
// LOGIKA FILTER DAN HITUNG
// ----------------------------------------------------------------

fun calculateSummary(transactions: List<TransactionModel>, days: Int): Pair<Int, Int> {
    val calendar = Calendar.getInstance()
    if (days > 1) {
        calendar.add(Calendar.DAY_OF_YEAR, -(days - 1))
    }
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)

    val startTime = calendar.time

    val filteredList = transactions.filter {
        val date = parseDateSmart(it.timestamp)
        date != null && date >= startTime
    }

    return Pair(filteredList.sumOf { it.amount }, filteredList.size)
}

fun calculateRevenueTrend(transactions: List<TransactionModel>, days: Int): Pair<List<Entry>, List<String>> {
    val entries = ArrayList<Entry>()
    val labels = ArrayList<String>()

    val dayLabelFormat = SimpleDateFormat("dd/MM", Locale("id", "ID"))

    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)

    val steps = if (days <= 1) 1 else days - 1
    calendar.add(Calendar.DAY_OF_YEAR, -steps)

    val loops = if (days <= 1) 1 else days - 1

    for (i in 0..loops) {
        val currentDayStart = calendar.time
        labels.add(dayLabelFormat.format(currentDayStart))

        val nextDayCalendar = calendar.clone() as Calendar
        nextDayCalendar.add(Calendar.DAY_OF_YEAR, 1)
        val currentDayEnd = nextDayCalendar.time

        val dailyTotal = transactions.filter {
            try {
                val date = parseDateSmart(it.timestamp)
                date != null && date >= currentDayStart && date < currentDayEnd
            } catch (e: Exception) { false }
        }.sumOf { it.amount }

        entries.add(Entry(i.toFloat(), dailyTotal.toFloat()))
        calendar.add(Calendar.DAY_OF_YEAR, 1)
    }

    return Pair(entries, labels)
}

fun parseDateSmart(dateString: String): Date? {
    return try {
        SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy", Locale.ENGLISH).parse(dateString)
    } catch (e: Exception) {
        try {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).parse(dateString)
        } catch (e2: Exception) { null }
    }
}

// ----------------------------------------------------------------
// UI COMPONENTS
// ----------------------------------------------------------------

@Composable
fun SummaryCard(
    title: String,
    value: String,
    percentage: String,
    icon: ImageVector,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(140.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(color = contentColor.copy(alpha = 0.1f), shape = CircleShape, modifier = Modifier.size(32.dp)) {
                    Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.padding(6.dp))
                }
                Surface(color = if(backgroundColor == Color.White) Color(0xFFE8F5E9) else Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(100)) {
                    Text(percentage, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if(backgroundColor == Color.White) Color(0xFF4CAF50) else Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Column {
                Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = contentColor, fontSize = 22.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(title, style = MaterialTheme.typography.bodySmall, color = contentColor.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun RecentActivityItem(transaction: TransactionModel) {
    val isRefund = transaction.amount < 0 || transaction.status == "REFUNDED"
    val color = if (isRefund) Color(0xFFFF9800) else Color(0xFF4CAF50)
    val prefix = if (isRefund) "- " else "+ "
    // PERBAIKAN: Gunakan CreditCard (Core) sebagai pengganti AccountBalanceWallet (Extended)
    val icon = if (transaction.method.contains("QRIS")) Icons.Default.Receipt else Icons.Default.CreditCard

    Card(colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp), shape = RoundedCornerShape(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color(0xFFF5F5F5), shape = CircleShape, modifier = Modifier.size(48.dp)) {
                Icon(imageVector = icon, contentDescription = null, tint = Color.Black, modifier = Modifier.padding(12.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(if(isRefund) "Refund Processed" else "Pembayaran QRIS", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text("#TRX-${transaction.id.takeLast(4).uppercase()}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(prefix + formatRupiahReport(kotlin.math.abs(transaction.amount)), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
                Surface(color = color.copy(alpha = 0.1f), shape = RoundedCornerShape(4.dp), modifier = Modifier.padding(top = 4.dp)) {
                    Text(if(isRefund) "Refunded" else "Berhasil", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = color, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
        }
    }
}

fun formatRupiahReport(number: Int): String {
    val localeID = Locale("in", "ID")
    val format = NumberFormat.getCurrencyInstance(localeID)
    return format.format(number).replace("Rp", "Rp ").replace(",00", "")
}