package com.example.smartpay.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.smartpay.viewmodel.AuthViewModel
import com.example.smartpay.viewmodel.TransactionViewModel
import java.text.NumberFormat
import java.util.Locale

// Data Class untuk Simulasi E-Wallet
data class WalletOption(
    val id: String,
    val name: String,
    val balance: Int,
    val isConnected: Boolean,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentSimulationScreen(
    navController: NavController,
    viewModel: TransactionViewModel,
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current
    val myUserId = authViewModel.user?.id ?: ""

    // State Input
    var amountText by remember { mutableStateOf("") }
    var targetMerchantId by remember { mutableStateOf(myUserId) }
    var isScanningMode by remember { mutableStateOf(false) } // State untuk menampilkan kamera

    // State Pilihan Wallet
    var selectedWalletId by remember { mutableStateOf<String?>(null) }

    // Data Dummy Wallet
    val wallets = listOf(
        WalletOption("gopay", "GoPay", 500000, true, Color(0xFF00AED5)),
        WalletOption("ovo", "OVO", 125000, true, Color(0xFF4C3494)),
        WalletOption("dana", "DANA", 0, false, Color(0xFF118EEA))
    )

    // Validasi
    val nominal = amountText.toIntOrNull() ?: 0
    val selectedWallet = wallets.find { it.id == selectedWalletId }
    val isButtonEnabled = nominal > 0 &&
            selectedWallet != null &&
            selectedWallet.isConnected &&
            selectedWallet.balance >= nominal

    // --- LOGIKA UTAMA UI ---
    if (isScanningMode) {
        // TAMPILKAN LAYAR KAMERA (FULL SCREEN)
        QRScannerView(
            onCodeScanned = { result ->
                // Ketika QR ditemukan:
                isScanningMode = false // Tutup kamera
                targetMerchantId = result // Isi target ID dengan hasil scan

                // Jika QR berisi data khusus (misal JSON), Anda bisa parsing di sini.
                // Untuk sekarang kita asumsikan QR berisi ID Merchant saja.
                Toast.makeText(context, "QR Terdeteksi: $result", Toast.LENGTH_SHORT).show()
            },
            onClose = {
                isScanningMode = false // Tutup kamera jika user menekan X
            }
        )
    } else {
        // TAMPILKAN LAYAR PEMBAYARAN NORMAL
        Scaffold(
            containerColor = Color(0xFFF8F9FA),
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Simulasi QRIS",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            // Indikator penerima
                            if (targetMerchantId != myUserId) {
                                Text(
                                    "Bayar ke: $targetMerchantId",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        // TOMBOL SCAN QR (Aktifkan Kamera)
                        IconButton(onClick = { isScanningMode = true }) {
                            Icon(
                                Icons.Default.QrCodeScanner,
                                contentDescription = "Scan QR User Lain",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color(0xFFF8F9FA)
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. INPUT TOTAL TAGIHAN
                Text("Total Tagihan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                Text("Masukkan nominal pembayaran", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Rp", style = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold, color = if (amountText.isEmpty()) Color.LightGray else Color.Black))
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicTextField(
                            value = amountText,
                            onValueChange = { if (it.all { char -> char.isDigit() }) amountText = it },
                            textStyle = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.Black),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                if (amountText.isEmpty()) { Text("0", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.LightGray) }
                                innerTextField()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // 2. PILIH SUMBER DANA
                Row(modifier = Modifier.fillMaxWidth()) { Text("Pilih Sumber Dana", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Saldo akan dipotong dari e-wallet pilihan", style = MaterialTheme.typography.bodySmall, color = Color.Gray, modifier = Modifier.fillMaxWidth())

                Spacer(modifier = Modifier.height(16.dp))

                wallets.forEach { wallet ->
                    WalletItem(
                        wallet = wallet,
                        isSelected = selectedWalletId == wallet.id,
                        onSelect = {
                            if (wallet.isConnected) selectedWalletId = wallet.id
                            else Toast.makeText(context, "Silakan hubungkan akun ${wallet.name}", Toast.LENGTH_SHORT).show()
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (selectedWallet != null && selectedWallet.balance < nominal) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Saldo tidak mencukupi", color = Color.Red, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // 3. TOMBOL AKSI UTAMA
                Button(
                    onClick = {
                        if (targetMerchantId.isNotEmpty()) {
                            viewModel.processPayment(targetMerchantId, nominal)
                            Toast.makeText(context, "Pembayaran Berhasil via ${selectedWallet?.name}!", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        }
                    },
                    enabled = isButtonEnabled && !viewModel.isLoading,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = Color.LightGray
                    )
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Bayar (Simulasi)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// Komponen UI Item E-Wallet (Sama seperti sebelumnya)
@Composable
fun WalletItem(wallet: WalletOption, isSelected: Boolean, onSelect: () -> Unit) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val backgroundColor = if (isSelected) Color(0xFFFFF0F0) else Color.White

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if(isSelected) 4.dp else 1.dp),
        modifier = Modifier.fillMaxWidth().border(1.5.dp, borderColor, RoundedCornerShape(12.dp)).clickable { onSelect() }
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = wallet.color.copy(alpha = 0.1f), shape = CircleShape, modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(text = wallet.name.take(1), fontWeight = FontWeight.Bold, color = wallet.color) }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = wallet.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                if (wallet.isConnected) { Text(text = "Saldo: ${formatRupiahSimple(wallet.balance)}", style = MaterialTheme.typography.bodySmall, color = Color.Gray) }
                else { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Blue); Spacer(modifier = Modifier.width(2.dp)); Text("Hubungkan Akun", style = MaterialTheme.typography.labelSmall, color = Color.Blue) } }
            }
            RadioButton(selected = isSelected, onClick = onSelect, enabled = wallet.isConnected, colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary))
        }
    }
}

fun formatRupiahSimple(number: Int): String {
    val localeID = Locale("in", "ID")
    val format = NumberFormat.getCurrencyInstance(localeID)
    return format.format(number).replace("Rp", "Rp ").substringBefore(",")
}