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
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val SpotifyGreen = Color(0xFF1DB954)
private val CameraDotGreen = Color(0xFF00E676)
private val CircleSize = 48.dp

var isPlaylistExpanded = mutableStateOf(false)

@Composable
fun CircelLandUI() {
    val context = LocalContext.current
    val mode = LandState.mode.value
    val isCollapsed = LandState.shouldShowCollapsed()
    val playlistOpen = isPlaylistExpanded.value
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    val isPlaying = LandState.musicInfo.value.isPlaying
    val musicExists = !LandState.musicInfo.value.isEmpty
    val currentPillStyle = LandState.pillStyle.value

    // Daftar gaya hewan (Termasuk Zebra)
    val isPetStyle = currentPillStyle in listOf(
        LandPreferences.PILL_STYLE_ZEBRA,
        LandPreferences.PILL_STYLE_CHICKEN,
        LandPreferences.PILL_STYLE_TREX,
        LandPreferences.PILL_STYLE_TURTLE
    )

    // ANIMASI BERJALAN (KIRI KE KANAN)
    val infiniteTransition = rememberInfiniteTransition(label = "moving_pet")
    val maxDistance = (screenWidth.value / 2) - 30f
    
    val animatedX by if (isPlaying && isCollapsed && isPetStyle) {
        infiniteTransition.animateFloat(
            initialValue = -maxDistance,
            targetValue = maxDistance,
            animationSpec = infiniteRepeatable(
                animation = tween(6000, easing = LinearEasing), 
                repeatMode = RepeatMode.Reverse
            ),
            label = "x_offset_pet"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    var dragOffset by remember { mutableFloatStateOf(0f) }
    val manualOffset by animateFloatAsState(
        targetValue = dragOffset,
        animationSpec = if (dragOffset == 0f) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else {
            spring(stiffness = Spring.StiffnessHigh)
        },
        label = "drag_offset"
    )

    val currentOffset = if (isPetStyle) {
        animatedX 
    } else if (isCollapsed || mode == IslandMode.IDLE) {
        animatedX + manualOffset
    } else {
        manualOffset
    }

    LaunchedEffect(currentOffset, isCollapsed) {
        LandState.pillXPosition.value = if (isCollapsed) currentOffset else 0f
    }

    val colorTop = Color(LandState.islandColor.value)
    val colorBottom = Color(LandState.islandColorBottom.value)
    val useGradient = LandState.useGradient.value
    val glassAlpha = if (isDarkColor(LandState.islandColor.value)) maxOf(LandState.glassAlpha.value, 0.6f) else LandState.glassAlpha.value

    val targetWidth = when {
        playlistOpen -> screenWidth - 32.dp
        // 🔥 Ukuran khusus untuk GIF Zebra (Rasio 600x404)
        isPetStyle && (isCollapsed || mode == IslandMode.IDLE) -> 80.dp 
        isCollapsed || mode == IslandMode.IDLE -> CircleSize
        mode == IslandMode.MUSIC -> screenWidth - 32.dp
        else -> CircleSize
    }
    
    val targetHeight = when {
        playlistOpen -> 380.dp
        // 🔥 Ukuran khusus untuk GIF Zebra
        isPetStyle && (isCollapsed || mode == IslandMode.IDLE) -> 54.dp 
        isCollapsed || mode == IslandMode.IDLE -> CircleSize
        mode == IslandMode.MUSIC -> 56.dp 
        else -> CircleSize
    }

    val currentCornerRadius = if (isCollapsed || mode == IslandMode.IDLE) CircleSize / 2 else 28.dp
    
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
        contentAlignment = Alignment.TopCenter 
    ) {
        Box(
            modifier = Modifier
                .width(width)
                .height(height)
                .offset { IntOffset(currentOffset.roundToInt(), 0) }
                .then(
                    if (isPetStyle && (isCollapsed || mode == IslandMode.IDLE)) {
                        Modifier // Transparan penuh untuk hewan
                    } else {
                        Modifier
                            .clip(islandShape)
                            .background(brush = Brush.verticalGradient(colors = gradientColors))
                            .border(
                                width = if (isCollapsed || mode == IslandMode.IDLE) 4.dp else 0.5.dp,
                                color = if (isCollapsed || mode == IslandMode.IDLE) colorTop else Color.White.copy(alpha = LandState.borderAlpha.value),
                                shape = islandShape
                            )
                    }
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
                                    if (musicExists) LandState.updateMusic(LandState.musicInfo.value)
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
                    if (!playlistOpen && !isPetStyle) {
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
                if (!musicExists && mode == IslandMode.IDLE) {
                    // Kosongkan
                } else if (isCollapsed || mode == IslandMode.IDLE) {
                    if (mode == IslandMode.MUSIC) {
                        PetOrLensContent(colorTop, currentPillStyle)
                    } else {
                        IdleLensContent()
                    }
                } else {
                    if (mode == IslandMode.MUSIC) MusicTimelineContent(width) else IdleContent()
                }
            }
        }
    }
}

// ============================================
// PET OR LENS CONTENT (Menggunakan GIF Coil)
// ============================================
@Composable
private fun PetOrLensContent(ringColor: Color, style: Int) {
    val music = LandState.musicInfo.value
    val context = LocalContext.current

    when (style) {
        LandPreferences.PILL_STYLE_ZEBRA -> {
            // 🔥 GIF ZEBRA
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(R.drawable.zebra) // Pastikan file bernama zebra.gif
                    .crossfade(true)
                    .build(),
                contentDescription = "Running Zebra",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        LandPreferences.PILL_STYLE_CHICKEN -> {
            // 🔥 GIF AYAM
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(R.drawable.chicken) // chicken.gif
                    .crossfade(true)
                    .build(),
                contentDescription = "Walking Chicken",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        LandPreferences.PILL_STYLE_TREX -> {
            // 🔥 GIF T-REX
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(R.drawable.trex) // trex.gif
                    .crossfade(true)
                    .build(),
                contentDescription = "Walking T-Rex",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        LandPreferences.PILL_STYLE_TURTLE -> {
            // 🔥 GIF KURA-KURA
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(R.drawable.turtle) // turtle.gif
                    .crossfade(true)
                    .build(),
                contentDescription = "Walking Turtle",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
        LandPreferences.PILL_STYLE_MINIMAL -> {
            Box(
                modifier = Modifier.fillMaxSize().padding(8.dp).clip(CircleShape).background(ringColor),
                contentAlignment = Alignment.Center
            ) {
                if (music.isPlaying) {
                    val infinite = rememberInfiniteTransition(label = "pulse")
                    val scale by infinite.animateFloat(0.8f, 1.2f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "scale")
                    Box(Modifier.size(8.dp).graphicsLayer { scaleX = scale; scaleY = scale }.clip(CircleShape).background(Color.White))
                }
            }
        }
        LandPreferences.PILL_STYLE_VINYL -> {
            Box(modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color.Black), contentAlignment = Alignment.Center) {
                if (music.albumArt != null && !music.albumArt.isRecycled) {
                    Image(music.albumArt.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                }
                Box(Modifier.size(10.dp).clip(CircleShape).background(Color.Black))
            }
        }
        else -> {
            // Lensa Kamera
            Box(
                modifier = Modifier.fillMaxSize().padding(5.dp).clip(CircleShape).background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (music.albumArt != null && !music.albumArt.isRecycled) {
                    RotatingAlbumArt(size = CircleSize - 10.dp, isPlaying = music.isPlaying, albumArt = music.albumArt, rotation = 0f, forceRound = true)
                } else {
                    Text("🎵", fontSize = 20.sp, color = Color.White)
                }
            }
        }
    }
}

// ============================================
// FUNGSI HELPER LAINNYA
// ============================================
@Composable
private fun IdleLensContent() {
    Box(
        modifier = Modifier.fillMaxSize().padding(5.dp).clip(CircleShape).background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(CameraDotGreen))
    }
}

@Composable
private fun MusicTimelineContent(containerWidth: Dp) {
    val music = LandState.musicInfo.value
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(music.title, music.isPlaying) {
        while (true) {
            val player = MusicManager.player
            if (player != null && player.duration > 0) progress = player.currentPosition.toFloat() / player.duration.toFloat()
            delay(500) 
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        val albumSize = 40.dp
        val margin = 8.dp
        val travelWidthDp = containerWidth - (margin * 2) - albumSize
        val currentXDp = (progress * travelWidthDp.value).dp

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = albumSize + 24.dp),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(music.title.ifEmpty { "Tidak ada lagu" }, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(music.artist.ifEmpty { "—" }, color = Color.Gray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(modifier = Modifier.align(Alignment.CenterStart).offset(x = margin + currentXDp)) {
            RotatingAlbumArt(size = albumSize, isPlaying = music.isPlaying, albumArt = music.albumArt, rotation = 0f)
        }
    }
}

@Composable
private fun PlaylistContent(context: Context) {
    Column(modifier = Modifier.fillMaxSize().padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Daftar Lagu", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("✕", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.clickable {
                LandState.resetCollapseTimer(); isPlaylistExpanded.value = false
            })
        }
        HorizontalDivider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)
        val musicList = MusicManager.songs
        if (musicList.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Belum ada lagu", color = Color.Gray, fontSize = 12.sp) }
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
                            Text(text = song.title, color = if (isCurrent) SpotifyGreen else Color.White, fontSize = 13.sp, fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(CameraDotGreen))
        Text("• • •", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
    }
}

@Composable
private fun RotatingAlbumArt(size: Dp, isPlaying: Boolean, albumArt: Bitmap?, rotation: Float, forceRound: Boolean = false) {
    val infinite = rememberInfiniteTransition(label = "rotate")
    val animatedRotation by infinite.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(8000, easing = LinearEasing), repeatMode = RepeatMode.Restart), label = "rotation"
    )
    val currentRotation = if (isPlaying) animatedRotation else 0f
    Box(
        modifier = Modifier.size(size).graphicsLayer { rotationZ = currentRotation }
            .clip(CircleShape).background(if (forceRound) Color.Transparent else SpotifyGreen),
        contentAlignment = Alignment.Center
    ) {
        if (albumArt != null && !albumArt.isRecycled) {
            Image(albumArt.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
        } else {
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
