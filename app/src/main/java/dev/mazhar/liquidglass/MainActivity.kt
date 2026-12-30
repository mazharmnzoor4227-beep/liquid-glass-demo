package dev.mazhar.liquidglass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import kotlinx.coroutines.delay
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GlassDemo() }
    }
}

/** Shared glass surface: real refraction + blur + vibrancy from AndroidLiquidGlass. */
fun Modifier.glass(backdrop: Backdrop, corner: Int, surface: Color = Color.White.copy(alpha = 0.16f)): Modifier =
    drawBackdrop(
        backdrop = backdrop,
        shape = { if (corner >= 999) Capsule() else RoundedRectangle(corner.dp) },
        effects = {
            vibrancy()
            blur(10f.dp.toPx())
            lens(18f.dp.toPx(), 36f.dp.toPx(), depthEffect = true, chromaticAberration = true)
        },
        onDrawSurface = { drawRect(surface) }
    )

@Composable
fun GlassDemo() {
    val backdrop = rememberLayerBackdrop()
    Box(Modifier.fillMaxSize()) {
        // Wallpaper layer that the glass refracts
        Box(
            Modifier
                .layerBackdrop(backdrop)
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1B1040), Color(0xFF4A148C), Color(0xFFAD1457), Color(0xFFFF6F00))
                    )
                )
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF00E5FF).copy(0.85f), Color.Transparent)),
                    radius = size.minDimension * 0.55f,
                    center = Offset(size.width * 0.85f, size.height * 0.16f)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFF4081).copy(0.9f), Color.Transparent)),
                    radius = size.minDimension * 0.6f,
                    center = Offset(size.width * 0.1f, size.height * 0.45f)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFEA00).copy(0.75f), Color.Transparent)),
                    radius = size.minDimension * 0.5f,
                    center = Offset(size.width * 0.8f, size.height * 0.78f)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF69F0AE).copy(0.7f), Color.Transparent)),
                    radius = size.minDimension * 0.42f,
                    center = Offset(size.width * 0.15f, size.height * 0.92f)
                )
            }
            BasicText(
                "LIQUID",
                style = TextStyle(Color.White.copy(alpha = 0.22f), 92.sp, FontWeight.Black),
                modifier = Modifier.align(Alignment.Center).offset(y = (-140).dp)
            )
            BasicText(
                "GLASS",
                style = TextStyle(Color.White.copy(alpha = 0.22f), 92.sp, FontWeight.Black),
                modifier = Modifier.align(Alignment.Center).offset(y = 150.dp)
            )
        }

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column {
                BasicText("Mazhar Glass", style = TextStyle(Color.White, 30.sp, FontWeight.Bold))
                BasicText(
                    "3 brand-new components — not in the original demo",
                    style = TextStyle(Color.White.copy(alpha = 0.85f), 14.sp)
                )
            }

            Label("1 · Glass Search Pill")
            GlassSearchPill(backdrop)

            Label("2 · Glass Music Player")
            GlassMusicPlayer(backdrop)

            Label("3 · Glass Notification Stack — tap to expand")
            GlassNotificationStack(backdrop)

            Spacer(Modifier.weight(1f))
            BasicText(
                "Test build · real refraction needs Android 13+",
                style = TextStyle(Color.White.copy(alpha = 0.75f), 12.sp),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun Label(text: String) {
    BasicText(text, style = TextStyle(Color.White, 15.sp, FontWeight.SemiBold))
}

/** NEW 1: search pill with live typing + clear button. */
@Composable
fun GlassSearchPill(backdrop: Backdrop) {
    var query by remember { mutableStateOf("") }
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .glass(backdrop, corner = 999)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(Modifier.size(22.dp)) {
            drawCircle(Color.White, radius = size.minDimension * 0.32f, center = Offset(size.width * 0.42f, size.height * 0.42f), style = Stroke(3f))
            drawLine(Color.White, Offset(size.width * 0.66f, size.height * 0.66f), Offset(size.width * 0.95f, size.height * 0.95f), strokeWidth = 3.5f)
        }
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                BasicText("Search apps, music, people…", style = TextStyle(Color.White.copy(alpha = 0.75f), 16.sp))
            }
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                textStyle = TextStyle(Color.White, 16.sp),
                cursorBrush = SolidColor(Color.White),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f))
                    .clickable { query = "" },
                contentAlignment = Alignment.Center
            ) {
                BasicText("×", style = TextStyle(Color.White, 18.sp, FontWeight.Bold))
            }
        } else {
            // mic
            Canvas(Modifier.size(22.dp)) {
                drawRoundRect(Color.White, topLeft = Offset(size.width * 0.36f, size.height * 0.08f), size = Size(size.width * 0.28f, size.height * 0.5f), cornerRadius = CornerRadius(20f, 20f))
                drawArc(Color.White, startAngle = 0f, sweepAngle = 180f, useCenter = false, topLeft = Offset(size.width * 0.18f, size.height * 0.3f), size = Size(size.width * 0.64f, size.height * 0.55f), style = Stroke(3f))
                drawLine(Color.White, Offset(size.width * 0.5f, size.height * 0.85f), Offset(size.width * 0.5f, size.height * 0.98f), strokeWidth = 3f)
            }
        }
    }
}

/** NEW 2: music player card — play/pause, animated equalizer, tap-to-seek progress. */
@Composable
fun GlassMusicPlayer(backdrop: Backdrop) {
    var playing by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0.32f) }
    var tick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(playing) {
        while (playing) {
            delay(120)
            tick += 0.55f
            progress += 0.004f
            if (progress >= 1f) progress = 0f
        }
    }

    Column(
        Modifier
            .fillMaxWidth()
            .glass(backdrop, corner = 34)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF), Color(0xFFFF4081)))),
                contentAlignment = Alignment.Center
            ) {
                BasicText("♪", style = TextStyle(Color.White, 34.sp, FontWeight.Bold))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                BasicText("Midnight Drive", style = TextStyle(Color.White, 18.sp, FontWeight.Bold))
                BasicText("Mazhar Ansari · Single", style = TextStyle(Color.White.copy(alpha = 0.8f), 13.sp))
            }
            // equalizer
            Row(
                Modifier.height(28.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                for (i in 0 until 5) {
                    val h = if (playing) 8f + 16f * (0.5f + 0.5f * sin(tick + i * 1.3f)) else 6f
                    Box(
                        Modifier
                            .width(4.dp)
                            .height(h.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White)
                    )
                }
            }
        }

        // progress track, tap to seek
        Box(
            Modifier
                .fillMaxWidth()
                .height(22.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset -> progress = (offset.x / size.width).coerceIn(0f, 1f) }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = 0.3f)))
            Box(Modifier.fillMaxWidth(progress).height(5.dp).clip(RoundedCornerShape(3.dp)).background(Color.White))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            BasicText("1:12", style = TextStyle(Color.White.copy(alpha = 0.85f), 12.sp))
            BasicText("3:45", style = TextStyle(Color.White.copy(alpha = 0.85f), 12.sp))
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkipButton(next = false)
            Spacer(Modifier.width(26.dp))
            Box(
                Modifier
                    .size(64.dp)
                    .glass(backdrop, corner = 999, surface = Color.White.copy(alpha = 0.28f))
                    .clickable { playing = !playing },
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(26.dp)) {
                    if (playing) {
                        drawRect(Color.White, topLeft = Offset(size.width * 0.18f, size.height * 0.12f), size = Size(size.width * 0.22f, size.height * 0.76f))
                        drawRect(Color.White, topLeft = Offset(size.width * 0.6f, size.height * 0.12f), size = Size(size.width * 0.22f, size.height * 0.76f))
                    } else {
                        val path = Path().apply {
                            moveTo(size.width * 0.28f, size.height * 0.1f)
                            lineTo(size.width * 0.28f, size.height * 0.9f)
                            lineTo(size.width * 0.9f, size.height * 0.5f)
                            close()
                        }
                        drawPath(path, Color.White)
                    }
                }
            }
            Spacer(Modifier.width(26.dp))
            SkipButton(next = true)
        }
    }
}

@Composable
private fun SkipButton(next: Boolean) {
    Canvas(Modifier.size(30.dp).clickable { }) {
        val dir = if (next) 1f else -1f
        val cx = size.width / 2f
        for (k in 0 until 2) {
            val base = cx + dir * (k * size.width * 0.34f - size.width * 0.3f)
            val path = Path().apply {
                moveTo(base, size.height * 0.18f)
                lineTo(base, size.height * 0.82f)
                lineTo(base + dir * size.width * 0.34f, size.height * 0.5f)
                close()
            }
            drawPath(path, Color.White)
        }
    }
}

private data class Note(val app: String, val title: String, val body: String, val time: String, val color: Color)

/** NEW 3: iPhone-style stacked notifications — tap to expand/collapse. */
@Composable
fun GlassNotificationStack(backdrop: Backdrop) {
    val notes = listOf(
        Note("M", "Muse", "Your glass components are ready", "now", Color(0xFF7C4DFF)),
        Note("W", "WhatsApp", "Bhai: launcher kab ban raha hai?", "5m", Color(0xFF00C853)),
        Note("G", "GitHub", "Build passed · liquid-glass-demo", "1h", Color(0xFF212121))
    )
    var expanded by remember { mutableStateOf(false) }
    val expand by animateFloatAsState(if (expanded) 1f else 0f, tween(450), label = "expand")

    Box(
        Modifier
            .fillMaxWidth()
            .height((86 + 156 * expand).dp)
            .clickable { expanded = !expanded }
    ) {
        notes.forEachIndexed { index, note ->
            val stackOffset = index * 10f * (1f - expand)
            val listOffset = index * 82f * expand
            val scale = 1f - index * 0.045f * (1f - expand)
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = (index * 10 * (1f - expand)).dp)
                    .offset(y = (stackOffset + listOffset).dp)
                    .height(76.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .glass(backdrop, corner = 26)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(note.color),
                    contentAlignment = Alignment.Center
                ) {
                    BasicText(note.app, style = TextStyle(Color.White, 19.sp, FontWeight.Bold))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    BasicText(note.title, style = TextStyle(Color.White, 15.sp, FontWeight.Bold))
                    BasicText(note.body, style = TextStyle(Color.White.copy(alpha = 0.85f), 13.sp), maxLines = 1)
                }
                BasicText(note.time, style = TextStyle(Color.White.copy(alpha = 0.8f), 12.sp))
            }
        }
    }
}
