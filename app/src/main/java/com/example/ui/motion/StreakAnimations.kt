package com.example.ui.motion

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.ErrorCategory
import com.example.data.model.TimerPreset
import com.example.domain.toBengali
import com.example.ui.theme.LocalSemanticColors

/**
 * Lightweight, 100% pure Compose Canvas Duolingo-style flame streak animation.
 * Uses layered vector paths, keyframed squash/stretch + flicker, and rising ember sparks.
 * Zero Lottie/video bloat — runs smoothly at 60fps even on 1GB RAM devices.
 */
@Composable
fun AnimatedStreakFlame(
    active: Boolean,
    size: Dp = 26.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "streak_flame_motion")

    val scalePulse by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1250
                1.00f at 0
                1.14f at 320 using FastOutSlowInEasing
                0.94f at 660 using FastOutSlowInEasing
                1.06f at 960 using FastOutSlowInEasing
                1.00f at 1250
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "flame_scale"
    )

    val flickerAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1250
                0f at 0
                -5.5f at 280 using FastOutSlowInEasing
                5.0f at 680 using FastOutSlowInEasing
                -2.5f at 980 using FastOutSlowInEasing
                0f at 1250
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "flame_rotate"
    )

    val emberProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flame_embers"
    )

    val activeWeight by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = AppMotion.spatialSpring(),
        label = "flame_active_weight"
    )

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val pivot = Offset(w * 0.5f, h * 0.92f)

        // Ambient radial warm glow behind active flame
        if (activeWeight > 0.05f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF9500).copy(alpha = 0.34f * activeWeight),
                        Color(0xFFFF4B00).copy(alpha = 0.08f * activeWeight),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.58f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.5f, h * 0.58f)
            )
        }

        val currentScaleX = if (active) scalePulse else 0.94f
        val currentScaleY = if (active) 0.96f + (scalePulse - 1f) * 1.25f else 0.94f
        val currentAngle = if (active) flickerAngle else 0f

        scale(scaleX = currentScaleX, scaleY = currentScaleY, pivot = pivot) {
            rotate(degrees = currentAngle, pivot = pivot) {
                drawLayeredFlame(active = active)
            }
        }

        // Tiny rising ember sparks when streak is active
        if (active) {
            val spark1Y = h * (0.28f - emberProgress * 0.26f)
            val spark1Alpha = (1f - emberProgress).coerceIn(0f, 1f) * 0.9f
            drawCircle(
                color = Color(0xFFFDE047).copy(alpha = spark1Alpha),
                radius = (w * 0.055f).coerceAtLeast(1.2f),
                center = Offset(w * (0.34f - emberProgress * 0.08f), spark1Y)
            )

            val phase2 = (emberProgress + 0.5f) % 1f
            val spark2Y = h * (0.30f - phase2 * 0.26f)
            val spark2Alpha = (1f - phase2).coerceIn(0f, 1f) * 0.85f
            drawCircle(
                color = Color(0xFFFB923C).copy(alpha = spark2Alpha),
                radius = (w * 0.048f).coerceAtLeast(1.1f),
                center = Offset(w * (0.68f + phase2 * 0.07f), spark2Y)
            )
        }
    }
}

private fun DrawScope.drawLayeredFlame(active: Boolean) {
    val w = size.width
    val h = size.height

    val outerPath = Path().apply {
        moveTo(w * 0.50f, h * 0.08f)
        cubicTo(
            w * 0.78f, h * 0.28f,
            w * 0.94f, h * 0.58f,
            w * 0.76f, h * 0.85f
        )
        cubicTo(
            w * 0.64f, h * 0.98f,
            w * 0.36f, h * 0.98f,
            w * 0.24f, h * 0.85f
        )
        cubicTo(
            w * 0.06f, h * 0.58f,
            w * 0.22f, h * 0.28f,
            w * 0.50f, h * 0.08f
        )
        close()
    }

    val innerPath = Path().apply {
        moveTo(w * 0.51f, h * 0.38f)
        cubicTo(
            w * 0.67f, h * 0.53f,
            w * 0.72f, h * 0.73f,
            w * 0.58f, h * 0.86f
        )
        cubicTo(
            w * 0.50f, h * 0.92f,
            w * 0.40f, h * 0.86f,
            w * 0.38f, h * 0.73f
        )
        cubicTo(
            w * 0.36f, h * 0.60f,
            w * 0.44f, h * 0.49f,
            w * 0.51f, h * 0.38f
        )
        close()
    }

    val outerBrush = if (active) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFFFA726), Color(0xFFFF5722)),
            startY = h * 0.08f,
            endY = h * 0.98f
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFD6D3D1), Color(0xFFA8A29E)),
            startY = h * 0.08f,
            endY = h * 0.98f
        )
    }

    val innerBrush = if (active) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFFFF176), Color(0xFFFFC107)),
            startY = h * 0.36f,
            endY = h * 0.92f
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFE7E5E4), Color(0xFFD6D3D1)),
            startY = h * 0.36f,
            endY = h * 0.92f
        )
    }

    drawPath(path = outerPath, brush = outerBrush)
    drawPath(path = innerPath, brush = innerBrush)
}

/**
 * 7-day visual streak momentum card with animated Canvas flame + milestone pills.
 */
@Composable
fun StreakMomentumCard(
    streakCount: Int,
    todayCompletedCount: Int,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val isActive = streakCount > 0
    val litDays = streakCount.coerceIn(0, 7)
    val dayLabels = listOf("১", "২", "৩", "৪", "৫", "৬", "৭")

    val borderColor by animateColorAsState(
        targetValue = if (isActive) semantic.terracotta.copy(alpha = 0.42f)
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = AppMotion.effectsSpring(),
        label = "streak_card_border"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("streak_momentum_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (isActive) semantic.terracottaBg
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {
                        AnimatedStreakFlame(active = isActive, size = 30.dp)
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            AnimatedCounterText(
                                text = "${streakCount.toBengali()} দিনের স্ট্রিক",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (streakCount >= 7) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = semantic.goldBg
                                ) {
                                    Text(
                                        text = "সাপ্তাহিক হিরো",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = semantic.goldText,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = when {
                                streakCount >= 7 -> "মাশাআল্লাহ! চমৎকার ধারাবাহিকতা বজায় আছে।"
                                streakCount > 0 -> "আজকের রুটিন শেষ করে স্ট্রিক আরও বাড়াও!"
                                todayCompletedCount > 0 -> "দারুণ শুরু! স্ট্রিক চালু হয়ে গেছে।"
                                else -> "আজ ১টি রুটিন ব্লক টিক দিয়ে স্ট্রিক জ্বালাও।"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 7-day flame progress row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dayLabels.forEachIndexed { idx, label ->
                    val lit = idx < litDays
                    val dotScale by animateFloatAsState(
                        targetValue = if (lit) 1.05f else 0.95f,
                        animationSpec = AppMotion.spatialSpring(),
                        label = "streak_dot_$idx"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .graphicsLayer {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                }
                                .clip(CircleShape)
                                .background(
                                    if (lit) Color(0xFFFF6D00).copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        ) {
                            if (lit) {
                                if (idx == litDays - 1) {
                                    AnimatedStreakFlame(active = true, size = 18.dp)
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "সম্পন্ন দিন",
                                        tint = Color(0xFFEA580C),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Curated free open-source Material Icons (Apache 2.0) mapped across all Madrasa subjects,
 * study sessions, routine blocks, and note categories for rapid visual scanning.
 */
object StudyIconMapper {

    fun subjectIcon(subjectId: String): ImageVector = when {
        subjectId.contains("nahu") -> Icons.Default.Translate
        subjectId.contains("sarf") -> Icons.Default.Spellcheck
        subjectId.contains("nurul") || subjectId.contains("izah") -> Icons.Default.Gavel
        subjectId.contains("seerat") -> Icons.Default.HistoryEdu
        subjectId.contains("mantiq") -> Icons.Default.Psychology
        subjectId.contains("irshad") -> Icons.Default.MenuBook
        subjectId.contains("adab") -> Icons.Default.AutoStories
        subjectId.contains("quran") -> Icons.Default.Mosque
        else -> Icons.Default.MenuBook
    }

    fun routineBlockIcon(blockId: String): ImageVector = when {
        blockId.contains("b1") || blockId.contains("morning") || blockId.contains("fajr") -> Icons.Default.WbTwilight
        blockId.contains("b2") || blockId.contains("noon") || blockId.contains("afternoon") -> Icons.Default.WbSunny
        blockId.contains("b3") || blockId.contains("night") || blockId.contains("maghrib") -> Icons.Default.NightsStay
        blockId.contains("quran") -> Icons.Default.Mosque
        else -> Icons.Default.BookmarkAdded
    }

    fun timerPresetIcon(preset: TimerPreset): ImageVector = when (preset) {
        TimerPreset.DEEP_STUDY -> Icons.Default.SelfImprovement
        TimerPreset.SHORT_BREAK -> Icons.Default.FreeBreakfast
        TimerPreset.ANTI_SLUMP -> Icons.Default.Bolt
        TimerPreset.QURAN_DAUR -> Icons.Default.Mosque
        TimerPreset.GAMING_NORMAL, TimerPreset.GAMING_BUSY -> Icons.Default.SportsEsports
    }

    fun errorCategoryIcon(category: ErrorCategory): ImageVector = when (category) {
        ErrorCategory.QAIDA_TARKIB -> Icons.Default.Translate
        ErrorCategory.TALIL -> Icons.Default.Spellcheck
        ErrorCategory.MASALA -> Icons.Default.Gavel
        ErrorCategory.DATE_YEAR -> Icons.Default.EventNote
        ErrorCategory.PARIBHASHA -> Icons.Default.Psychology
        ErrorCategory.MUTASHABIHAT -> Icons.Default.AutoAwesome
    }
}
