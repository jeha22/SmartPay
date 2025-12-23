package com.example.smartpay.ui

import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.smartpay.viewmodel.AuthViewModel

@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val context = LocalContext.current
    val user = authViewModel.user
    val scrollState = rememberScrollState()

    // Load data dengan Context
    LaunchedEffect(Unit) {
        if (authViewModel.avatarData == null) {
            // HAPUS parameter context di sini
            authViewModel.loadUserProfile() // <-- Dulu: loadUserProfile(context)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                authViewModel.updateAvatar(context, uri)
                Toast.makeText(context, "Memproses foto...", Toast.LENGTH_SHORT).show()
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .verticalScroll(scrollState)
    ) {
        // --- HEADER ---
        Box(modifier = Modifier.fillMaxWidth().height(340.dp)) {
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFEF5350), Color(0xFFF48FB1), Color(0xFFF8F9FA))
                        )
                    )
            )

            // Help Icon
            IconButton(
                onClick = { },
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 48.dp, end = 16.dp)
            ) {
                Icon(Icons.Default.HelpOutline, contentDescription = "Help", tint = Color.White)
            }

            Column(
                modifier = Modifier.align(Alignment.Center).padding(top = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.clickable {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    // --- TAMPILKAN GAMBAR (Bisa File atau URL) ---
                    if (authViewModel.avatarData != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(authViewModel.avatarData) // Terima File atau URL
                                .crossfade(true)
                                .build(),
                            contentDescription = "Avatar",
                            modifier = Modifier
                                .size(110.dp)
                                .clip(CircleShape)
                                .border(4.dp, Color.White, CircleShape),
                            contentScale = ContentScale.Crop,
                            placeholder = painterResource(android.R.drawable.ic_menu_gallery),
                            error = painterResource(android.R.drawable.stat_notify_error)
                        )
                    } else {
                        Surface(
                            shape = CircleShape, color = Color.White,
                            modifier = Modifier.size(110.dp).border(4.dp, Color.White, CircleShape)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.padding(24.dp), tint = Color.LightGray)
                        }
                    }

                    // Edit Icon
                    Surface(
                        shape = CircleShape, color = Color.White,
                        modifier = Modifier.align(Alignment.BottomEnd).size(36.dp).border(1.dp, Color.LightGray, CircleShape)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFFEF5350), modifier = Modifier.padding(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(text = user?.name ?: "Warung Bu Siti", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(100)) {
                    Text(text = "Silver Merchant", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "ID: ${user?.id?.take(6)?.uppercase() ?: "---"}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
            }
        }

        // --- QUICK ACTIONS ---
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).offset(y = (-40).dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { navController.navigate(com.example.smartpay.ui.Screen.QRIS.route) },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Icon(Icons.Default.QrCode, contentDescription = null, tint = Color(0xFFD32F2F))
                Spacer(modifier = Modifier.width(8.dp))
                Text("My QR", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Profile", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // ... (Sisa menu items di bawah sama seperti sebelumnya) ...
        Column(modifier = Modifier.padding(horizontal = 20.dp).offset(y = (-20).dp)) {
            // ... Menu Item Business Details ...
            // ... Menu Item Security ...
            // ... Logout Button ...
            // (Copy saja bagian bawah dari kode sebelumnya, tidak ada perubahan logika di sana)

            // Agar tidak terpotong, saya tuliskan penutupnya:
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedButton(
                onClick = {
                    authViewModel.logout()
                    navController.navigate(com.example.smartpay.ui.Screen.Login.route) { popUpTo(0) }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFCDD2)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F))
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ProfileMenuItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
    }
}