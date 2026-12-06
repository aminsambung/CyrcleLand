package com.example.circelland

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// ============================================
// WARNA AKSEN
// ============================================
private val SpotifyGreen = Color(0xFF1DB954)
private val CameraDotGreen = Color(0xFF00E676)

// ============================================
// RADIUS ISLAND
// ============================================
private val ISLAND_CORNER_RADIUS = 24.dp

// ============================================
// MAIN UI (Diubah namanya menjadi CircelLandUI)
// ============================================
@Composable
fun CircelLandUI() {
    val context = LocalContext.current
    val mode = IslandState.mode.value
    val isCollapsed = IslandState.shouldShowCollapsed()

    // Animasi pergerakan kapsul saat di-swipe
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

    val rawAlpha = IslandState.glassAlpha.value
    val borderAlpha = IslandState.borderAlpha.value
    val colorTop = Color(IslandState.islandColor.value)
    val colorBottom = Color(IslandState.islandColorBottom.value)
    val useGradient = IslandState.useGradient.value

    val glassAlpha = if (isDarkColor(IslandState.islandColor.value)) {
        maxOf(rawAlpha, 0.6f)
    } else {
        rawAlpha
    }

    val targetWidth = when {
        isCollapsed -> 130.dp
        mode == IslandMode.IDLE -> 130.dp
        mode == IslandMode.MUSIC -> 340.dp
        else -> 130.dp
    }
    val targetHeight = when {
        isCollapsed -> 36.dp
        mode == IslandMode.IDLE -> 36.dp
        mode == IslandMode.MUSIC -> 72.dp
        else -> 36.dp
    }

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

    val islandShape = RoundedCornerShape(ISLAND_CORNER_RADIUS)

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
                        alpha = if (isDarkColor(IslandState.islandColor.value)) maxOf(borderAlpha, 0.25f) else borderAlpha
                    ),
                    shape = islandShape
                )
                .pointerInput(mode, isCollapsed) {
                    detectTapGestures(
                        onTap = {
                            if (isCollapsed) {
                                IslandState.toggleCollapse()
                            } else {
                                if (mode == IslandMode.MUSIC) {
                                    MediaControlBridge.playPause()
                                } else if (mode == IslandMode.IDLE) {
                                    if (!IslandState.musicInfo.value.isEmpty) {
                                        IslandState.showMusic()
                                    }
                                }
                            }
                        },
                        onDoubleTap = {
                            if (mode == IslandMode.MUSIC) IslandState.toggleCollapse()
                        },
                        onLongPress = {
                            if (mode == IslandMode.MUSIC) openMusicApp(context)
                        }
                    )
                }
                .pointerInput(mode) {
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onDragEnd = {
                            if (mode == IslandMode.MUSIC) {
                                when {
                                    totalDrag < -80f -> MediaControlBridge.skipPrevious()
                                    totalDrag > 80f -> MediaControlBridge.skipNext()
                                }
                            }
                            totalDrag = 0f
                            dragOffset = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            totalDrag += dragAmount
                            dragOffset += dragAmount * 0.5f
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (isCollapsed) {
                if (mode == IslandMode.MUSIC) MiniMusicContent() else IdleContent()
            } else {
                if (mode == IslandMode.MUSIC) MusicContent() else IdleContent()
            }
        }
    }
}

// ============================================
// HELPER — Deteksi warna gelap
// ============================================
private fun isDarkColor(colorLong: Long): Boolean {
    val r = ((colorLong shr 16) and 0xFF) / 255f
    val g = ((colorLong shr 8) and 0xFF) / 255f
    val b = (colorLong and 0xFF) / 255f
    return (0.299f * r + 0.587f * g + 0.114f * b) < 0.3f
}

// ============================================
// IDLE
// ============================================
@Composable
private fun IdleContent() {
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(CameraDotGreen))
        Text("• • •", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
    }
}

// ============================================
// MINI MUSIC
// ============================================
@Composable
private fun MiniMusicContent() {
    val music = IslandState.musicInfo.value
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        RotatingAlbumArt(20.dp, music.isPlaying, music.albumArt)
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
// MUSIC (expanded)
// ============================================
@Composable
private fun MusicContent() {
    val music = IslandState.musicInfo.value
    Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RotatingAlbumArt(46.dp, music.isPlaying, music.albumArt)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                music.title.ifEmpty { "Tidak ada lagu" },
                color = Color.White, fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                music.artist.ifEmpty { "—" },
                color = Color.Gray, fontSize = 11.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        if (music.isPlaying) EqualizerBars()
    }
}

// ============================================
// ROTATING ALBUM ART
// ============================================
@Composable
private fun RotatingAlbumArt(size: Dp, isPlaying: Boolean, albumArt: Bitmap?) {
    val infinite = rememberInfiniteTransition(label = "rotate")
    val rotation by infinite.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "rotation"
    )
    val currentRotation = if (isPlaying) rotation else 0f

    Box(
        modifier = Modifier.size(size).graphicsLayer { rotationZ = currentRotation }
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

// ============================================
// EQUALIZER BARS
// ============================================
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

// ============================================
// HELPER — Buka app musik
// ============================================
private fun openMusicApp(context: Context) {
    val packageName = IslandState.musicInfo.value.packageName
    if (packageName.isNotEmpty()) {
        context.packageManager.getLaunchIntentForPackage(packageName)?.let { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            try { context.startActivity(intent); return } catch (_: Exception) {}
        }
    }
    // Fallback jika tidak tahu package name
    val fallback = listOf(
        "com.spotify.music", "com.google.android.apps.youtube.music",
        "com.example.dynamicisland"
    )
    for (pkg in fallback) {
        context.packageManager.getLaunchIntentForPackage(pkg)?.let { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            try { context.startActivity(intent); return } catch (_: Exception) {}
        }
    }
}

// ============================================
// PREVIEW
// ============================================
@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A, widthDp = 400, heightDp = 200)
@Composable
fun PreviewMusic() {
    Box(Modifier.padding(20.dp)) {
        IslandState.mode.value = IslandMode.MUSIC
        IslandState.musicInfo.value = MusicInfo(
            title = "Perfect", artist = "Ed Sheeran", isPlaying = true
        )
        CircelLandUI()
    }
}
