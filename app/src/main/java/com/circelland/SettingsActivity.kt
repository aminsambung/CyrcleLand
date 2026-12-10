package com.example.circelland

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

    var showPillDialog by remember { mutableStateOf(false) }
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
                    context.startActivity(Intent(context, ColorSettingsActivity::class.java))
                }
            )

            SettingsItem(
                emoji = "🔵",
                title = "Bentuk Pill",
                subtitle = when (currentPillStyle) {
                    LandPreferences.PILL_STYLE_ABOT -> "Abot"
                    LandPreferences.PILL_STYLE_ROBOT -> "Robot"
                    LandPreferences.PILL_STYLE_DOG -> "Anjing"
                    LandPreferences.PILL_STYLE_BURGER -> "Burger"
                    LandPreferences.PILL_STYLE_REDBOT -> "Redbot"
                    LandPreferences.PILL_STYLE_CATMON -> "Catmon"
                    LandPreferences.PILL_STYLE_JAMPASIR -> "Jam Pasir"
                    LandPreferences.PILL_STYLE_SEPEDA -> "Sepeda"
                    LandPreferences.PILL_STYLE_CRAB -> "Kepiting"
                    LandPreferences.PILL_STYLE_GURITA -> "Gurita"
                    LandPreferences.PILL_STYLE_CAT -> "Kucing"
                    LandPreferences.PILL_STYLE_WOLF -> "Serigala"
                    LandPreferences.PILL_STYLE_BEAR -> "Beruang"
                    LandPreferences.PILL_STYLE_BEO -> "Burung Beo"
                    LandPreferences.PILL_STYLE_BUNGLON -> "Bunglon"
                    LandPreferences.PILL_STYLE_DARA -> "Dara"
                    LandPreferences.PILL_STYLE_JEEP -> "Jeep"
                    LandPreferences.PILL_STYLE_AMBULAN -> "Ambulan"
                    else -> "Klasik (Lensa)"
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
                    context.startActivity(Intent(context, AboutActivity::class.java))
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
                    LandState.pillStyle.value = LandPreferences.DEFAULT_PILL_STYLE
                    currentPillStyle = LandPreferences.DEFAULT_PILL_STYLE
                }
            )

            Spacer(Modifier.height(40.dp))

            Text(
                "Made by Aminsambung",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }

    // 🔥 DIALOG PILIHAN GAYA PILL (19 Pilihan)
    if (showPillDialog) {
        AlertDialog(
            onDismissRequest = { showPillDialog = false },
            title = { Text("Pilih Bentuk Pill", fontWeight = FontWeight.Bold) },
            text = {
                // Menggunakan LazyColumn agar bisa di-scroll karena pilihannya banyak
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    val styles = listOf(
                        "Klasik (Lensa)" to LandPreferences.PILL_STYLE_CLASSIC,
                        "Abot 🤖" to LandPreferences.PILL_STYLE_ABOT,
                        "Robot 👾" to LandPreferences.PILL_STYLE_ROBOT,
                        "Anjing 🐕" to LandPreferences.PILL_STYLE_DOG,
                        "Burger 🍔" to LandPreferences.PILL_STYLE_BURGER,
                        "Redbot 🔴" to LandPreferences.PILL_STYLE_REDBOT,
                        "Catmon 🐱" to LandPreferences.PILL_STYLE_CATMON,
                        "Jam Pasir ⏳" to LandPreferences.PILL_STYLE_JAMPASIR,
                        "Sepeda 🚲" to LandPreferences.PILL_STYLE_SEPEDA,
                        "Kepiting 🦀" to LandPreferences.PILL_STYLE_CRAB,
                        "Gurita 🐙" to LandPreferences.PILL_STYLE_GURITA,
                        "Kucing 🐈" to LandPreferences.PILL_STYLE_CAT,
                        "Serigala 🐺" to LandPreferences.PILL_STYLE_WOLF,
                        "Beruang 🐻" to LandPreferences.PILL_STYLE_BEAR,
                        "Burung Beo 🦜" to LandPreferences.PILL_STYLE_BEO,
                        "Bunglon 🦎" to LandPreferences.PILL_STYLE_BUNGLON,
                        "Dara 🕊️" to LandPreferences.PILL_STYLE_DARA,
                        "Jeep 🚙" to LandPreferences.PILL_STYLE_JEEP,
                        "Ambulan 🚑" to LandPreferences.PILL_STYLE_AMBULAN
                    )
                    
                    items(styles) { (name, style) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    LandPreferences.setPillStyle(context, style)
                                    LandState.pillStyle.value = style
                                    currentPillStyle = style
                                    showPillDialog = false
                                }
                                .padding(vertical = 8.dp),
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
