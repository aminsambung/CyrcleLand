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
private val CameraOuterBlack = Color(0xFF0A0A0A)
private val SpotifyGreen = Color(0xFF1DB954)
private val CameraDotGreen = Color(0xFF00E676)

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

    val colorTop = Color(LandState.islandColor.value)
    val colorBottom = Color(LandState.islandColorBottom.value)
    val useGradient = LandState.useGradient.value
    val glassAlpha = if (isDarkColor(LandState.islandColor.value)) maxOf(LandState.glassAlpha.value, 0.6f) else LandState.glassAlpha.value

    // DIMENSI DINAMIS
    val targetWidth = when {
        playlistOpen -> screenWidth - 32.dp
        isCollapsed -> 44.dp // Ukuran lingkaran pill
        mode == IslandMode.IDLE -> 44.dp // Ukuran lingkaran idle
        mode == IslandMode.MUSIC -> screenWidth - 32.dp // Melebar saat mode music
        else -> 44.dp
    }
    
    val targetHeight = when {
        playlistOpen -> 380.dp
        isCollapsed -> 44.dp // Sama dengan lebar agar bulat sempurna
        mode == IslandMode.IDLE -> 44.dp
        mode == IslandMode.MUSIC -> 56.dp 
        else -> 44.dp
    }

    // Bentuk: Lingkaran sempurna (50%) saat pill, dan kapsul saat expanded
    val currentCornerRadius = if (isCollapsed || mode == IslandMode.IDLE) 50.dp else 28.dp
    
    val animatedCornerRadius by animateDpAsState(
        targetValue = currentCornerRadius,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 350f),
        label = "corner_radius"
    )

    val width by animateDpAsState(targetValue = targetWidth, animationSpec = spring(dampingRatio = 0.75f, stiffness = 350f), label = "width")
    val height by animateDpAsState(targetValue = targetHeight, animationSpec = spring(dampingRatio = 0.75f, stiffness = 350f), label = "height")

    val gradientColors = if (useGradient) {
        listOf(colorTop.copy(alpha = glassAlpha), colorBottom.copy(alpha = glassAlpha * 0.85f))
    } else {
        listOf(colorTop.copy(alpha = glassAlpha), colorTop.copy(alpha = glassAlpha * 0.85f))
    }

    val islandShape = RoundedCornerShape(animatedCornerRadius)

    Box(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        // Posisi diletakkan di tengah atas (Top Center)
        contentAlignment = Alignment.TopCenter 
    ) {
        Box(
            modifier = Modifier
                .width(width)
                .height(height)
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .clip(islandShape)
                // Efek kaca/lensa
                .background(brush = Brush.verticalGradient(colors = gradientColors))
                .border(
                    width = if (isCollapsed || mode == IslandMode.IDLE) 4.dp else 0.5.dp,
                    color = if (isCollapsed || mode == IslandMode.IDLE) CameraOuterBlack else Color.White.copy(alpha = LandState.borderAlpha.value),
                    shape = islandShape
                )
                .pointerInput(mode, isCollapsed, playlistOpen) {
                    detectTapGestures(
                        onTap = {
                            LandState.resetCollapseTimer()
                            if (playlistOpen) {
                                // Abaikan
                            } else if (isCollapsed) {
                                LandState.toggleCollapse()
                            } else {
                                if (mode == IslandMode.MUSIC) {
                                    MusicManager.togglePlayPause(context)
                                } else if (mode == IslandMode.IDLE) {
                                    if (!LandState.musicInfo.value.isEmpty) LandState.updateMusic(LandState.musicInfo.value)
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
            contentAlignment = Alignment.Center
        ) {
            if (playlistOpen) {
                PlaylistContent(context)
            } else {
                if (isCollapsed || mode == IslandMode.IDLE) {
                    // Mode Lensa Kamera / Vinyl
                    if (mode == IslandMode.MUSIC) MiniLensContent() else IdleLensContent()
                } else {
                    // Mode Expanded (Google Search Style)
                    if (mode == IslandMode.MUSIC) MusicTimelineContent(width) else IdleContent()
                }
            }
        }
    }
}

// ============================================
// MINI LENS CONTENT (Album Art Berputar di Dalam)
// ============================================
@Composable
private fun MiniLensContent() {
    val music = LandState.musicInfo.value
    
    // Kita menggunakan Box dengan padding 2.dp agar album art menutupi bagian dalam
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(2.dp) // Jarak antara border hitam luar dengan gambar
            .clip(CircleShape)
            .background(Color.DarkGray), // Warna dasar jika tidak ada album art
        contentAlignment = Alignment.Center
    ) {
        RotatingAlbumArt(
            size = 40.dp, 
            isPlaying = music.isPlaying, 
            albumArt = music.albumArt, 
            rotation = 0f,
            forceRound = true
        )
    }
}

// ============================================
// IDLE LENS CONTENT (Saat tidak ada lagu)
// ============================================
@Composable
private fun IdleLensContent() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(2.dp)
            .clip(CircleShape)
            .background(CameraOuterBlack),
        contentAlignment = Alignment.Center
    ) {
        // Titik hijau kecil di tengah sebagai indikator aktif
        Box(Modifier.size(8.dp).clip(CircleShape).background(CameraDotGreen))
    }
}

// ============================================
// MUSIC TIMELINE CONTENT (Mode Expanded)
// ============================================
@Composable
private fun MusicTimelineContent(containerWidth: Dp) {
    val music = LandState.musicInfo.value
    var progress by remember { mutableFloatStateOf(0f) }
    
    LaunchedEffect(music.title, music.isPlaying) {
        while (true) {
            val player = MusicManager.player
            if (player != null && player.duration > 0) {
                progress = player.currentPosition.toFloat() / player.duration.toFloat()
            }
            delay(500) 
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val albumSize = 40.dp
        val margin = 8.dp
        
        val travelWidthDp = containerWidth - (margin * 2) - albumSize
        val currentXDp = (progress * travelWidthDp.value).dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = albumSize + 24.dp),
            verticalArrangement = Arrangement.Center,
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
                color = Color.Gray, fontSize = 11.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = margin + currentXDp)
        ) {
            RotatingAlbumArt(
                size = albumSize,
                isPlaying = music.isPlaying,
                albumArt = music.albumArt,
                rotation = 0f
            )
        }
    }
}

// ============================================
// FUNGSI HELPER LAINNYA
// ============================================
@Composable
private fun PlaylistContent(context: Context) {
    Column(modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Daftar Lagu", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("✕", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.clickable {
                LandState.resetCollapseTimer(); isPlaylistExpanded.value = false
            })
        }
        HorizontalDivider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)

        val musicList = MusicManager.songs
        if (musicList.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada lagu", color = Color.Gray, fontSize = 12.sp)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                itemsIndexed(musicList) { index, song ->
                    val isCurrent = LandState.musicInfo.value.title == song.title
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(if (isCurrent) Color.White.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable {
                                LandState.resetCollapseTimer(); MusicManager.playSong(context, index); isPlaylistExpanded.value = false 
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = if (isCurrent) "▶️" else "🎵", fontSize = 14.sp, modifier = Modifier.padding(end = 12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title, color = if (isCurrent) SpotifyGreen else Color.White,
                                fontSize = 13.sp, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(text = song.artist, color = Color.Gray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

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
private fun RotatingAlbumArt(
    size: Dp, 
    isPlaying: Boolean, 
    albumArt: Bitmap?, 
    rotation: Float,
    forceRound: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "rotate")
    val animatedRotation by infinite.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(8000, easing = LinearEasing), repeatMode = RepeatMode.Restart), label = "rotation"
    )
    val currentRotation = if (isPlaying) animatedRotation else 0f

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer { rotationZ = currentRotation }
            .clip(if (forceRound) CircleShape else CircleShape) // Selalu bulat
            .background(if (forceRound) Color.Transparent else SpotifyGreen),
        contentAlignment = Alignment.Center
    ) {
        if (albumArt != null && !albumArt.isRecycled) {
            Image(albumArt.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
        } else {
            // Jika tidak ada album art, tampilkan icon musik
            Text("🎵", fontSize = (size.value * 0.5f).sp, color = Color.White)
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
    val fallback = listOf("com.spotify.music", "com.google.android.apps.youtube.music", "com.example.circelland")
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
        LandState.musicInfo.value = MusicInfo(title = "Perfect", artist = "Ed Sheeran", isPlaying = true)
        CircelLandUI()
    }
}
