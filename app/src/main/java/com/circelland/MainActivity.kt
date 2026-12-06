package com.example.circelland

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

// ============================================
// PALET WARNA PREMIUM
// ============================================
val BgDark = Color(0xFF0A0A0A) // Hitam pekat
val SurfaceDark = Color(0xFF1A1A1C) // Kartu abu gelap
val AccentNeon = Color(0xFF1DB954) // Hijau Spotify
val AccentGradientEnd = Color(0xFF14833B) // Hijau Gelap
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF8E8E93)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Memaksa aplikasi menggunakan tema gelap
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = BgDark,
                    surface = SurfaceDark,
                    primary = AccentNeon
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = BgDark) {
                    PremiumMainScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumMainScreen() {
    val context = LocalContext.current
    var hasOverlay by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var serviceRunning by remember { mutableStateOf(false) }
    
    var showPlaylistSheet by remember { mutableStateOf(false) }
    var musicList by remember { mutableStateOf<List<Song>>(emptyList()) }
    var currentSong by remember { mutableStateOf<Song?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            musicList = MusicManager.scanMusic(context)
            if (musicList.isNotEmpty()) showPlaylistSheet = true
        }
    }

    // Sinkronisasi state musik & overlay
    LaunchedEffect(Unit) {
        while (true) {
            hasOverlay = Settings.canDrawOverlays(context)
            val m = LandState.musicInfo.value
            if (!m.isEmpty) {
                isPlaying = m.isPlaying
                if (currentSong?.title != m.title) {
                    musicList.firstOrNull { it.title == m.title }?.let { currentSong = it }
                }
            } else {
                isPlaying = false
                currentSong = null
            }
            delay(800)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = AccentNeon)
                        Spacer(Modifier.width(8.dp))
                        Text("CircelLand", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = TextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        try { context.startActivity(Intent(context, SettingsActivity::class.java)) } catch (_: Exception) {}
                    }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(10.dp))

            // ================= KARTU NOW PLAYING (Eksklusif) =================
            val song = currentSong
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = if (song != null) listOf(AccentNeon, AccentGradientEnd) 
                                     else listOf(SurfaceDark, SurfaceDark)
                        )
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "NOW PLAYING",
                            color = if (song != null) Color.Black.copy(alpha = 0.6f) else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        if (song != null) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(Color.Black))
                        }
                    }
                    
                    Spacer(Modifier.height(24.dp))
                    
                    Text(
                        song?.title ?: "Belum ada lagu",
                        color = if (song != null) Color.Black else TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        song?.artist ?: "Pilih dari memori HP",
                        color = if (song != null) Color.Black.copy(alpha = 0.7f) else TextSecondary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(24.dp))

                    // Tombol Kontrol
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { MusicManager.prev(context) },
                            enabled = serviceRunning && song != null
                        ) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Prev", tint = if (song != null) Color.Black else TextSecondary)
                        }
                        
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(if (song != null) Color.Black else SurfaceDark)
                                .clickable(enabled = serviceRunning && song != null) {
                                    MusicManager.togglePlayPause(context)
                                    isPlaying = !isPlaying
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = if (song != null) AccentNeon else TextSecondary,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        IconButton(
                            onClick = { MusicManager.next(context) },
                            enabled = serviceRunning && song != null
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = if (song != null) Color.Black else TextSecondary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Tombol Pilih Lagu
            Button(
                onClick = {
                    MusicManager.initPlayer(context)
                    val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) 
                        Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
                    
                    if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(permission)
                    } else {
                        musicList = MusicManager.scanMusic(context)
                        if (musicList.isNotEmpty()) showPlaylistSheet = true
                        else Toast.makeText(context, "Musik tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark, contentColor = AccentNeon),
                enabled = serviceRunning
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Pilih Lagu", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(32.dp))

            // ================= KARTU SETUP =================
            Text("Layanan Sistem", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(20.dp)) {
                    // Status Overlay
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Izin Overlay", color = TextPrimary, fontWeight = FontWeight.Medium)
                        StatusBadge(isActive = hasOverlay)
                    }
                    Spacer(Modifier.height(16.dp))
                    Divider(color = Color.White.copy(alpha = 0.05f))
                    Spacer(Modifier.height(16.dp))
                    // Status Service
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Status Service", color = TextPrimary, fontWeight = FontWeight.Medium)
                        StatusBadge(isActive = serviceRunning)
                    }

                    Spacer(Modifier.height(24.dp))

                    if (!hasOverlay) {
                        Button(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentNeon, contentColor = Color.Black)
                        ) {
                            Text("Izinkan Overlay", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                if (!serviceRunning) {
                                    val intent = Intent(context, CircelLandService::class.java)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
                                    else context.startService(intent)
                                    serviceRunning = true
                                } else {
                                    context.stopService(Intent(context, CircelLandService::class.java))
                                    serviceRunning = false
                                    LandState.reset()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (serviceRunning) Color(0xFFFF453A) else AccentNeon, 
                                contentColor = if (serviceRunning) Color.White else Color.Black
                            )
                        ) {
                            Text(if (serviceRunning) "Matikan Service" else "Aktifkan CircelLand", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }

    // ================= BOTTOM SHEET PLAYLIST =================
    if (showPlaylistSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPlaylistSheet = false },
            sheetState = sheetState,
            containerColor = SurfaceDark,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Pustaka Musik",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )
                
                LazyColumn {
                    itemsIndexed(musicList) { index, song ->
                        val active = currentSong == song
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (active) Color.White.copy(alpha = 0.05f) else Color.Transparent)
                                .clickable {
                                    MusicManager.playSong(context, index)
                                    currentSong = song
                                    isPlaying = true
                                    showPlaylistSheet = false
                                }
                                .padding(horizontal = 24.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (active) "▶️" else "🎵",
                                fontSize = 18.sp,
                                modifier = Modifier.padding(end = 16.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    song.title,
                                    color = if (active) AccentNeon else TextPrimary,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 16.sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    song.artist,
                                    color = TextSecondary,
                                    fontSize = 13.sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusBadge(isActive: Boolean) {
    val color = if (isActive) AccentNeon else Color(0xFFFF453A)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = if (isActive) "AKTIF" else "MATI",
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}
