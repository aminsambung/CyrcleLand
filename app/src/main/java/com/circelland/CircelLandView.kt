package com.example.circelland

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// ============================================
// WARNA AKSEN
// ============================================
private val SpotifyGreen = Color(0xFF1DB954)
private val CameraDotGreen = Color(0xFF00E676)

// ============================================
// RADIUS ISLAND
// ============================================
private val PILL_CORNER_RADIUS = 18.dp
private val EXPAND_CORNER_RADIUS = 30.dp // Sudut Google Search

// ============================================
// STATE KHUSUS UI ISLAND
// ============================================
var isPlaylistExpanded = mutableStateOf(false)

@Composable
fun CircelLandUI() {
    val context = LocalContext.current
    val mode = LandState.mode.value
    val isCollapsed = LandState.shouldShowCollapsed()
    val playlistOpen = isPlaylistExpanded.value
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    // Animasi pergerakan kapsul horizontal
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(
        targetValue = dragOffset,
        animationSpec = if (dragOffset == 0f) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else {
            spring(stiffness = Spring.StiffnessHigh)
        },
        label = "drag_offset"
    )

    val rawAlpha = LandState.glassAlpha.value
    val borderAlpha = LandState.borderAlpha.value
    val colorTop = Color(LandState.islandColor.value)
    val colorBottom = Color(LandState.islandColorBottom.value)
    val useGradient = LandState.useGradient.value

    val glassAlpha = if (isDarkColor(LandState.islandColor.value)) {
        maxOf(rawAlpha, 0.6f)
    } else {
        rawAlpha
    }

    // DIMENSI DINAMIS (Gaya Google Search)
    val targetWidth = when {
        playlistOpen -> screenWidth - 32.dp // Lebar maksimal dengan margin
        isCollapsed -> 130.dp
        mode == IslandMode.IDLE -> 130.dp
        mode == IslandMode.MUSIC -> screenWidth - 32.dp // Melebar penuh
        else -> 130.dp
    }
    
    val targetHeight = when {
        playlistOpen -> 380.dp
        isCollapsed -> 36.dp
        mode == IslandMode.IDLE -> 36.dp
        mode == IslandMode.MUSIC -> 60.dp // Lebih tinggi & proporsional
        else -> 36.dp
    }

    // Menggunakan radius yang berbeda untuk Pill vs Expand
    val currentCornerRadius = if (isCollapsed || mode == IslandMode.IDLE) {
        PILL_CORNER_RADIUS
    } else {
        EXPAND_CORNER_RADIUS
    }
    
    // Animasi radius agar perubahan bentuk halus
    val animatedCornerRadius by animateDpAsState(
        targetValue = currentCornerRadius,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 350f),
        label = "corner_radius"
    )

    val width by animateDpAsState(
        targetValue = targetWidth,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 350f),
        label = "width"
    )
    val height by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 350f),
        label = "height"
    )

    val gradientColors = if (useGradient) {
        listOf(colorTop.copy(alpha = glassAlpha), colorBottom.copy(alpha = glassAlpha * 0.85f))
    } else {
        listOf(colorTop.copy(alpha = glassAlpha), colorTop.copy(alpha = glassAlpha * 0.85f))
    }

    val islandShape = RoundedCornerShape(animatedCornerRadius)

    Box(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .width(width)
                .height(height)
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .clip(islandShape)
                .background(brush = Brush.verticalGradient(colors = gradientColors))
                .border(
                    width = 0.5.dp,
                    color = Color.White.copy(
                        alpha = if (isDarkColor(LandState.islandColor.value)) maxOf(borderAlpha, 0.25f) else borderAlpha
                    ),
                    shape = islandShape
                )
                // ============================================
                // GESTURE: TAP & DOUBLE TAP
                // ============================================
                .pointerInput(mode, isCollapsed, playlistOpen) {
                    detectTapGestures(
                        onTap = {
                            LandState.resetCollapseTimer()
                            if (playlistOpen) {
                                // Tap saat playlist terbuka diabaikan
                            } else if (isCollapsed) {
                                LandState.toggleCollapse() // Buka pill jadi expand
                            } else {
                                if (mode == IslandMode.MUSIC) {
                                    MusicManager.togglePlayPause(context)
                                } else if (mode == IslandMode.IDLE) {
                                    if (!LandState.musicInfo.value.isEmpty) {
                                        LandState.updateMusic(LandState.musicInfo.value)
                                    }
                                }
                            }
                        },
                        onDoubleTap = {
                            LandState.resetCollapseTimer()
                            if (mode == IslandMode.MUSIC && !playlistOpen) LandState.toggleCollapse()
                        },
                        onLongPress = {
                            LandState.resetCollapseTimer()
                            if (mode == IslandMode.MUSIC && !playlistOpen) openMusicApp(context)
                        }
                    )
                }
                // ============================================
                // GESTURE: SWIPE VERTIKAL (PLAYLIST)
                // ============================================
                .pointerInput(mode, playlistOpen) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            LandState.resetCollapseTimer()
                            if (!playlistOpen) {
                                if (mode == IslandMode.MUSIC) {
                                    LandState.isManuallyCollapsed.value = false
                                    isPlaylistExpanded.value = true
                                }
                            } else {
                                isPlaylistExpanded.value = false
                            }
                        },
                        onVerticalDrag = { _, _ -> }
                    )
                }
                // ============================================
                // GESTURE: SWIPE HORIZONTAL (NEXT/PREV)
                // ============================================
                .pointerInput(mode, playlistOpen) {
                    if (!playlistOpen) {
                        var totalDrag = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { totalDrag = 0f },
                            onDragEnd = {
                                LandState.resetCollapseTimer()
                                if (mode == IslandMode.MUSIC) {
                                    when {
                                        totalDrag < -80f -> MusicManager.prev(context)
                                        totalDrag > 80f -> MusicManager.next(context)
                                    }
                                }
                                totalDrag = 0f
                                dragOffset = 0f 
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                totalDrag += dragAmount
                                val newOffset = dragOffset + (dragAmount * 0.5f)
                                dragOffset = newOffset.coerceIn(-150f, 150f) 
                            }
                        )
                    }
                },
            contentAlignment = Alignment.CenterStart // Konten di-align ke kiri
        ) {
            if (playlistOpen) {
                PlaylistContent(context)
            } else {
                if (isCollapsed) {
                    if (mode == IslandMode.MUSIC) MiniMusicContent() else IdleContent()
                } else {
                    if (mode == IslandMode.MUSIC) MusicContent(width) else IdleContent()
                }
            }
        }
    }
}

// ============================================
// PLAYLIST CONTENT
// ============================================
@Composable
private fun PlaylistContent(context: Context) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Daftar Lagu", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("✕", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.clickable {
                LandState.resetCollapseTimer()
                isPlaylistExpanded.value = false
            })
        }
        
        HorizontalDivider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)

        val musicList = MusicManager.songs
        if (musicList.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada lagu", color = Color.Gray, fontSize = 12.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                itemsIndexed(musicList) { index, song ->
                    val isCurrent = LandState.musicInfo.value.title == song.title
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isCurrent) Color.White.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable {
                                LandState.resetCollapseTimer()
                                MusicManager.playSong(context, index)
                                isPlaylistExpanded.value = false 
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isCurrent) "▶️" else "🎵",
                            fontSize = 14.sp,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                color = if (isCurrent) SpotifyGreen else Color.White,
                                fontSize = 13.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = song.artist,
                                color = Color.Gray,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================
// FUNGSI HELPER LAINNYA
// ============================================
private fun isDarkColor(colorLong: Long): Boolean {
    val r = ((colorLong shr 16) and 0xFF) / 255f
    val g = ((colorLong shr 8) and 0xFF) / 255f
    val b = (colorLong and 0xFF) / 255f
    return (0.299f * r + 0.587f * g + 0.114f * b) < 0.3f
}

@Composable
private fun IdleContent() {
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(CameraDotGreen))
        Text("• • •", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
    }
}

@Composable
private fun MiniMusicContent() {
    val music = LandState.musicInfo.value
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        RotatingAlbumArt(20.dp, music.isPlaying, music.albumArt, 0f)
        if (music.isPlaying) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val heights = listOf(5.dp, 9.dp, 5.dp)
                repeat(3) { i ->
                    Box(
                        Modifier.padding(horizontal = 1.dp).width(2.dp).height(heights[i])
                            .clip(RoundedCornerShape(1.dp)).background(SpotifyGreen)
                    )
                }
            }
        }
    }
}

// ============================================
// EXPANDED MUSIC CONTENT (Google Search Style)
// ============================================
@Composable
private fun MusicContent(containerWidth: Dp) {
    val music = LandState.musicInfo.value
    val albumSize = 44.dp
    val paddingEdges = 8.dp
    
    // State untuk Progress Bar & Animasi
    var progress by remember { mutableFloatStateOf(0f) }
    
    // Timer untuk update progress berdasarkan player
    LaunchedEffect(music.title, music.isPlaying) {
        while (true) {
            val player = MusicManager.player
            if (player != null && player.duration > 0) {
                progress = player.currentPosition.toFloat() / player.duration.toFloat()
            }
            delay(500) // Update tiap 0.5 detik
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        
        // 🔥 ANIMASI ALBUM ART BERJALAN SEBAGAI PROGRESS BAR
        // Album art berjalan dari kiri (8dp) ke kanan (containerWidth - albumSize - 8dp)
        val travelDistance = (containerWidth - albumSize - (paddingEdges * 2)).value
        val currentX = (progress * travelDistance).dp
        
        Box(
            modifier = Modifier
                .offset(x = paddingEdges + currentX, y = (60.dp - albumSize) / 2) // Center vertically
        ) {
            RotatingAlbumArt(
                size = albumSize,
                isPlaying = music.isPlaying,
                albumArt = music.albumArt,
                rotation = 0f // Tidak perlu rotasi karena fungsinya sebagai progress
            )
        }

        // Info Lagu (Di tengah, di belakang album art)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = albumSize + paddingEdges + 16.dp), // Hindari tabrakan dengan album art
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                music.title.ifEmpty { "Tidak ada lagu" },
                color = Color.White, fontSize = 14.sp,
                fontWeight = FontWeight.Bold, maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                music.artist.ifEmpty { "—" },
                color = Color.Gray, fontSize = 12.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }

        // Equalizer di ujung kanan (sebagai hiasan statis)
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = paddingEdges + 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (music.isPlaying) EqualizerBars()
        }
    }
}

// ============================================
// ALBUM ART
// ============================================
@Composable
private fun RotatingAlbumArt(size: Dp, isPlaying: Boolean, albumArt: Bitmap?, rotation: Float) {
    // Rotasi lambat opsional jika ingin tetap berputar
    val infinite = rememberInfiniteTransition(label = "rotate")
    val animatedRotation by infinite.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "rotation"
    )
    
    // Gunakan rotasi animasi jika lagu diputar, jika tidak gunakan 0
    val currentRotation = if (isPlaying) animatedRotation else 0f

    Box(
        modifier = Modifier.size(size)
            .graphicsLayer { rotationZ = currentRotation } // Berputar pelan
            .clip(CircleShape).background(SpotifyGreen),
        contentAlignment = Alignment.Center
    ) {
        if (albumArt != null && !albumArt.isRecycled) {
            Image(albumArt.asImageBitmap(), null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape))
        } else {
            Text("🎵", fontSize = (size.value * 0.5f).sp, color = Color.White)
        }
    }
}

@Composable
private fun EqualizerBars() {
    val infinite = rememberInfiniteTransition(label = "eq")
    val phase by infinite.animateFloat(
        0f, 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "phase"
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        repeat(3) { i ->
            val h = (6 + ((phase * 10 + i * 3) % 10)).dp
            Box(Modifier.padding(horizontal = 1.dp).width(3.dp).height(h)
                .clip(RoundedCornerShape(2.dp)).background(SpotifyGreen))
        }
    }
}

private fun openMusicApp(context: Context) {
    val packageName = LandState.musicInfo.value.packageName
    if (packageName.isNotEmpty()) {
        context.packageManager.getLaunchIntentForPackage(packageName)?.let { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            try { context.startActivity(intent); return } catch (_: Exception) {}
        }
    }
    val fallback = listOf(
        "com.spotify.music", "com.google.android.apps.youtube.music",
        "com.example.circelland"
    )
    for (pkg in fallback) {
        context.packageManager.getLaunchIntentForPackage(pkg)?.let { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            try { context.startActivity(intent); return } catch (_: Exception) {}
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A, widthDp = 400, heightDp = 500)
@Composable
fun PreviewMusic() {
    Box(Modifier.padding(20.dp)) {
        LandState.mode.value = IslandMode.MUSIC
        LandState.musicInfo.value = MusicInfo(
            title = "Perfect", artist = "Ed Sheeran", isPlaying = true
        )
        CircelLandUI()
    }
}
