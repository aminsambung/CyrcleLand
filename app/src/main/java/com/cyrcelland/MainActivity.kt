package com.example.dynamicisland

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current

    // State Status
    var hasOverlay by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var serviceRunning by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    // State Pemutar Musik
    var showPlaylistSheet by remember { mutableStateOf(false) }
    var musicList by remember { mutableStateOf<List<Song>>(emptyList()) }
    var currentSong by remember { mutableStateOf<Song?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    // Launcher Izin Membaca File Audio (Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            musicList = MusicManager.scanMusic(context)
            if (musicList.isNotEmpty()) {
                showPlaylistSheet = true
            } else {
                Toast.makeText(context, "Tidak ada musik di HP", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Izin baca musik ditolak!", Toast.LENGTH_SHORT).show()
        }
    }

    // Sync status musik dari IslandState (agar UI konsisten dengan overlay)
    LaunchedEffect(Unit) {
        while (true) {
            val m = IslandState.music.value
            if (m != null) {
                isPlaying = m.isPlaying
                if (currentSong == null || currentSong?.title != m.title) {
                    // best-effort sync — Song di musicList dicari berdasarkan judul
                    musicList.firstOrNull { it.title == m.title }?.let { currentSong = it }
                }
            }
            delay(800)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "🌴 Cyrcelland",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("⚙️ Setelan") },
                            onClick = {
                                showMenu = false
                                try {
                                    context.startActivity(Intent(context, SettingsActivity::class.java))
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Halaman Setelan belum siap", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("🎨 Warna Island") },
                            onClick = {
                                showMenu = false
                                try {
                                    context.startActivity(Intent(context, ColorSettingsActivity::class.java))
                                } catch (e: Exception) {}
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("🎯 Notifikasi") },
                            onClick = {
                                showMenu = false
                                try {
                                    context.startActivity(Intent(context, NotificationSettingsActivity::class.java))
                                } catch (e: Exception) {}
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("ℹ️ Tentang") },
                            onClick = {
                                showMenu = false
                                try {
                                    context.startActivity(Intent(context, AboutActivity::class.java))
                                } catch (e: Exception) {}
                            }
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Overlay pill & pemutar musik ala iPhone",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(Modifier.height(24.dp))

            // ================= SETUP CARD =================
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("⚙️ Setup", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))

                    StatusRow("Izin Overlay", hasOverlay)
                    Spacer(Modifier.height(8.dp))
                    StatusRow("Service Aktif", serviceRunning)

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (!Settings.canDrawOverlays(context)) {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !hasOverlay
                    ) {
                        Text(if (hasOverlay) "✅ Overlay diizinkan" else "1. Izinkan Overlay")
                    }

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = {
                            context.startActivity(
                                Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("2. Izinkan Akses Notifikasi") }

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val intent = Intent(context, DynamicIslandService::class.java)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                context.startForegroundService(intent)
                            } else {
                                context.startService(intent)
                            }
                            serviceRunning = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = hasOverlay && !serviceRunning
                    ) { Text("3. Aktifkan Cyrcelland") }

                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            context.stopService(Intent(context, DynamicIslandService::class.java))
                            serviceRunning = false
                            IslandState.reset()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = serviceRunning
                    ) { Text("Matikan Service") }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ================= PEMUTAR MUSIK CARD =================
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("🎵 Pemutar Musik", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))

                    // --- Now Playing Box ---
                    val song = currentSong
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF1DB954).copy(alpha = 0.12f))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = song?.title ?: "Belum ada lagu",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (song != null) Color.Unspecified else Color.Gray
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = song?.artist ?: "Pilih lagu dari memori HP",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (song != null) {
                                    if (isPlaying) "▶️ Sedang diputar" else "⏸️ Dijeda"
                                } else "⏹️ Idle",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPlaying) Color(0xFF1DB954) else Color.Gray
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // --- Tombol Pilih Musik ---
                    Button(
                        onClick = {
                            MusicManager.initPlayer(context)

                            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Manifest.permission.READ_MEDIA_AUDIO
                            } else {
                                Manifest.permission.READ_EXTERNAL_STORAGE
                            }

                            if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                                permissionLauncher.launch(permission)
                            } else {
                                musicList = MusicManager.scanMusic(context)
                                if (musicList.isNotEmpty()) {
                                    showPlaylistSheet = true
                                } else {
                                    Toast.makeText(context, "Tidak ada musik di HP", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B9D)),
                        enabled = serviceRunning
                    ) {
                        Text("🎸 Pilih & Putar Musik dari HP")
                    }

                    Spacer(Modifier.height(12.dp))

                    // --- Kontrol Pemutar ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = {
                                MusicManager.prev(context)
                            },
                            enabled = serviceRunning && song != null,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) { Text("⏮") }

                        Button(
                            onClick = {
                                MusicManager.togglePlayPause(context)
                                isPlaying = !isPlaying
                            },
                            enabled = serviceRunning && song != null,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1DB954)),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                        ) { Text(if (isPlaying) "⏸" else "▶️") }

                        FilledTonalButton(
                            onClick = {
                                MusicManager.next(context)
                            },
                            enabled = serviceRunning && song != null,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) { Text("⏭") }
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            MusicManager.stop(context)
                            currentSong = null
                            isPlaying = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = serviceRunning && song != null
                    ) { Text("⏹ Stop & Reset ke Idle") }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "Tips:\n" +
                        "• Tap ⋮ (3-titik) kanan atas untuk Setelan\n" +
                        "• Atur warna di Setelan → Warna Island\n" +
                        "• Pastikan izin baca audio diberikan agar daftar lagu muncul",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )

            Spacer(Modifier.height(24.dp))

            // FOOTER
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                )
                Spacer(Modifier.height(12.dp))

                Text(
                    "Made by Aminsambung",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(4.dp))

                Text(
                    "Cyrcelland v1.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }

            Spacer(Modifier.height(40.dp))
        }
    }

    // ================= BOTTOM SHEET PLAYLIST =================
    if (showPlaylistSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlaylistSheet = false },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Pilih Lagu dari HP",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = { showPlaylistSheet = false }) {
                        Text("Tutup")
                    }
                }
                HorizontalDivider()

                LazyColumn {
                    itemsIndexed(musicList) { index, song ->
                        val active = currentSong == song
                        ListItem(
                            headlineContent = {
                                Text(
                                    song.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    color = if (active) Color(0xFF1DB954) else Color.Unspecified
                                )
                            },
                            supportingContent = {
                                Text(
                                    song.artist,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingContent = {
                                Text(
                                    if (active && isPlaying) "▶️" else "🎵",
                                    fontSize = 20.sp,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            },
                            trailingContent = {
                                if (active) {
                                    Text("NOW", fontSize = 10.sp, color = Color(0xFF1DB954), fontWeight = FontWeight.Bold)
                                }
                            },
                            modifier = Modifier.clickable {
                                MusicManager.playSong(context, index)
                                currentSong = song
                                isPlaying = true
                                showPlaylistSheet = false
                            }
                        )
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }

    // Timer update status overlay
    LaunchedEffect(Unit) {
        while (true) {
            hasOverlay = Settings.canDrawOverlays(context)
            delay(1000)
        }
    }
}

@Composable
private fun StatusRow(label: String, ok: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(if (ok) "🟢" else "🔴")
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
