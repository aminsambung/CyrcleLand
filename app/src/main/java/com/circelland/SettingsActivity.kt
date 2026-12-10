package com.example.circelland

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    SettingsMenuScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsMenuScreen() {
    val context = LocalContext.current
    val activity = context as? ComponentActivity

    // State untuk menampilkan dialog pilihan pill
    var showPillDialog by remember { mutableStateOf(false) }
    
    // State untuk membaca gaya pill saat ini
    var currentPillStyle by remember { mutableStateOf(LandState.pillStyle.value) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("⚙️ Setelan", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { activity?.finish() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(8.dp))

            SectionHeader("🎨 Tampilan")

            SettingsItem(
                emoji = "🎨",
                title = "Warna Island",
                subtitle = "Pilih warna / gradient island",
                onClick = {
                    context.startActivity(
                        Intent(context, ColorSettingsActivity::class.java)
                    )
                }
            )

            // 🔥 TAMBAHAN: Menu Pilihan Gaya Pill
            SettingsItem(
                emoji = "🔵",
                title = "Bentuk Pill",
                subtitle = when (currentPillStyle) {
                    LandPreferences.PILL_STYLE_LENS -> "Lensa Kamera"
                    LandPreferences.PILL_STYLE_MINIMAL -> "Minimalis (Titik)"
                    LandPreferences.PILL_STYLE_VINYL -> "Piringan Hitam (Vinyl)"
                    LandPreferences.PILL_STYLE_GOAT -> "Kambing Berjalan"
                    LandPreferences.PILL_STYLE_CHICKEN -> "Ayam Berjalan"
                    LandPreferences.PILL_STYLE_TREX -> "T-Rex Berjalan"
                    LandPreferences.PILL_STYLE_TURTLE -> "Kura-kura Berjalan"
                    else -> "Lensa Kamera"
                },
                onClick = { showPillDialog = true }
            )

            Spacer(Modifier.height(8.dp))

            SectionHeader("ℹ️ Info")

            SettingsItem(
                emoji = "ℹ️",
                title = "Tentang",
                subtitle = "Info developer & versi",
                onClick = {
                    context.startActivity(
                        Intent(context, AboutActivity::class.java)
                    )
                }
            )

            SettingsItem(
                emoji = "🔄",
                title = "Reset Semua Setting",
                subtitle = "Kembalikan ke pengaturan awal",
                color = Color(0xFFFF3B30),
                onClick = {
                    LandPreferences.resetAll(context)
                    LandState.islandColor.value = LandPreferences.DEFAULT_COLOR
                    LandState.islandColorBottom.value = LandPreferences.DEFAULT_COLOR
                    LandState.useGradient.value = false
                    LandState.glassAlpha.value = LandPreferences.DEFAULT_GLASS_ALPHA
                    LandState.borderAlpha.value = LandPreferences.DEFAULT_BORDER_ALPHA
                    // Reset pill style juga
                    LandState.pillStyle.value = LandPreferences.DEFAULT_PILL_STYLE
                    currentPillStyle = LandPreferences.DEFAULT_PILL_STYLE
                }
            )

            Spacer(Modifier.height(40.dp))

            Text(
                "Made by Aminsambung",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }

    // 🔥 DIALOG PILIHAN GAYA PILL
    if (showPillDialog) {
        AlertDialog(
            onDismissRequest = { showPillDialog = false },
            title = { Text("Pilih Bentuk Pill", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    val styles = listOf(
                        "Lensa Kamera" to LandPreferences.PILL_STYLE_LENS,
                        "Minimalis (Titik)" to LandPreferences.PILL_STYLE_MINIMAL,
                        "Vinyl (Piringan)" to LandPreferences.PILL_STYLE_VINYL,
                        "Kambing 🐐" to LandPreferences.PILL_STYLE_GOAT,
                        "Ayam 🐔" to LandPreferences.PILL_STYLE_CHICKEN,
                        "T-Rex 🦖" to LandPreferences.PILL_STYLE_TREX,
                        "Kura-kura 🐢" to LandPreferences.PILL_STYLE_TURTLE
                    )
                    
                    styles.forEach { (name, style) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    LandPreferences.setPillStyle(context, style)
                                    LandState.pillStyle.value = style
                                    currentPillStyle = style
                                    showPillDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (currentPillStyle == style),
                                onClick = {
                                    LandPreferences.setPillStyle(context, style)
                                    LandState.pillStyle.value = style
                                    currentPillStyle = style
                                    showPillDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(text = name, fontSize = 16.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPillDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun SettingsItem(
    emoji: String,
    title: String,
    subtitle: String,
    color: Color = Color.Unspecified,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 22.sp)
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (color != Color.Unspecified) color else Color.Unspecified
            )
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color.Gray
        )
    }
}
