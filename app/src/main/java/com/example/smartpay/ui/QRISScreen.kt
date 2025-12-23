package com.example.smartpay.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.smartpay.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRISScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current
    val user = authViewModel.user
    val merchantName = user?.name ?: "Warung Berkah"

    var selectedTab by remember { mutableIntStateOf(0) }
    var amountText by remember { mutableStateOf("") }

    // Gunakan Column agar tidak ada TopBar default
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // TOMBOL BACK (Manual, di pojok kiri atas)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.Black)
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { Toast.makeText(context, "Share...", Toast.LENGTH_SHORT).show() }) {
                Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.Black)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // IDENTITAS MERCHANT
        Box {
            Surface(shape = CircleShape, color = Color(0xFFFFEBEE), modifier = Modifier.size(64.dp)) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.padding(12.dp))
            }
            Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(Color(0xFF4CAF50)).border(2.dp, Color.White, CircleShape).align(Alignment.BottomEnd))
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(text = merchantName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(text = "NMID: ID102394857", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        // ... (SISANYA SAMA: TAB, INPUT, KARTU QR, TOMBOL BAWAH) ...
        Row(modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(100)).background(Color(0xFFEEEEEE)), verticalAlignment = Alignment.CenterVertically) {
            TabButton("Static QR", selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0; amountText = "" }
            TabButton("Dynamic QR", selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
        }
        Spacer(modifier = Modifier.height(24.dp))
        val isDynamic = selectedTab == 1
        OutlinedTextField(
            value = amountText,
            onValueChange = { if (it.all { char -> char.isDigit() }) amountText = it },
            label = { Text("Enter Amount (Optional)") },
            placeholder = { Text("Rp 0") },
            modifier = Modifier.fillMaxWidth(),
            enabled = isDynamic,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFD32F2F), unfocusedBorderColor = Color.LightGray, disabledContainerColor = Color(0xFFF5F5F5))
        )
        Spacer(modifier = Modifier.height(24.dp))
        Card(shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(defaultElevation = 8.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.QrCode2, contentDescription = "QR Code", modifier = Modifier.size(220.dp), tint = Color.Black)
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "Scan to Pay", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = if (amountText.isNotEmpty()) "Rp $amountText" else "Show this code to the customer", style = MaterialTheme.typography.bodyMedium, color = Color.Gray, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(24.dp))
                Divider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("SmartPay Merchant", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Text("Powered by SmartPay", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedButton(
                onClick = { Toast.makeText(context, "Disimpan!", Toast.LENGTH_SHORT).show() },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD32F2F)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F))
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save")
            }
            Button(
                onClick = { Toast.makeText(context, "Share...", Toast.LENGTH_SHORT).show() },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share QR")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun TabButton(text: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.fillMaxHeight().padding(4.dp).clip(RoundedCornerShape(100))
            .background(if (isSelected) Color(0xFFD32F2F) else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = if (isSelected) Color.White else Color.Gray, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
    }
}