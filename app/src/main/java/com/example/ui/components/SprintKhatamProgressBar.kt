package com.example.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.QuranParaEntity
import com.example.domain.SprintCalendarEngine
import com.example.domain.toBengali
import com.example.domain.toBengaliDigits
import com.example.ui.motion.AnimatedCounterText
import com.example.ui.motion.bouncyClickable
import com.example.ui.theme.LocalSemanticColors
import java.util.Locale

private val SmoothEaseOutCubic = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

data class KhatamProgressMetrics(
    val initialParasDone: Int,
    val srsChecksDone: Int,
    val totalUnitsOutOf45: Float,
    val khatamFraction: Float,   // 0f..1.5f
    val normalizedProgress: Float // 0f..1f
)

fun computeKhatamMetrics(paras: List<QuranParaEntity>): KhatamProgressMetrics {
    val initialDone = paras.count { it.initialCompleted }.coerceIn(0, 30)
    val srsDone = paras.sumOf { p ->
        listOf(p.rev1Done, p.rev3Done, p.rev7Done, p.rev21Done).count { it }
    }
    // 1st Khatam = 30 initial paras; +0.5 Khatam polish = 15 para-units earned via 1-3-7-21 revisions (4 checks = 1 unit)
    val polishUnits = (srsDone / 4f).coerceAtMost(15f)
    val totalUnits = (initialDone.toFloat() + polishUnits).coerceIn(0f, 45f)
    val khatamCount = totalUnits / 30f
    return KhatamProgressMetrics(
        initialParasDone = initialDone,
        srsChecksDone = srsDone,
        totalUnitsOutOf45 = totalUnits,
        khatamFraction = khatamCount,
        normalizedProgress = (totalUnits / 45f).coerceIn(0f, 1f)
    )
}

/**
 * Native Jetpack Compose Canvas dual-track visual progress component with smooth D3-style
 * cubic-bezier interpolation, phase/khatam milestone ticks, gradient fills, and live glowing markers.
 */
@Composable
fun SprintAndKhatamProgressCard(
    sprintDayNumber: Int,
    daysUntilExam: Long,
    quranParas: List<QuranParaEntity>,
    onClickSprint: (() -> Unit)? = null,
    onClickQuran: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val sprintProgress = (sprintDayNumber.toFloat() / SprintCalendarEngine.TOTAL_SPRINT_DAYS.toFloat())
        .coerceIn(0f, 1f)
    val khatam = remember(quranParas) { computeKhatamMetrics(quranParas) }

    val animatedSprint by animateFloatAsState(
        targetValue = sprintProgress,
        animationSpec = tween(durationMillis = 750, easing = SmoothEaseOutCubic),
        label = "sprint_bar_transition"
    )
    val animatedKhatam by animateFloatAsState(
        targetValue = khatam.normalizedProgress,
        animationSpec = tween(durationMillis = 820, easing = SmoothEaseOutCubic),
        label = "khatam_bar_transition"
    )

    val pulseTransition = rememberInfiniteTransition(label = "progress_tip_pulse")
    val tipGlowRadius by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tip_glow_scale"
    )

    val sprintPercent = (sprintProgress * 100f).toInt()
    val khatamFormatted = String.format(Locale.US, "%.2f", khatam.khatamFraction).toBengaliDigits()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("sprint_khatam_visual_progress")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Track 1: 43-Day Board Prep Sprint Countdown
            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (onClickSprint != null) Modifier.bouncyClickable(pressedScale = 0.98f, onClick = onClickSprint)
                        else Modifier
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "৪৩ দিনের বোর্ড স্প্রিন্ট",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedCounterText(
                            text = "দিন ${sprintDayNumber.toBengali()}/৪৩",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        InfoPill(
                            text = "${daysUntilExam.toBengali()} দিন বাকি",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Native Canvas Bar with Phase 1A / 1B / 2 / 3 milestone ticks
                MilestoneProgressTrack(
                    progress = animatedSprint,
                    milestones = listOf(15f / 43f, 24f / 43f, 36f / 43f),
                    gradientColors = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.tertiary
                    ),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    tickColor = MaterialTheme.colorScheme.outline,
                    tipGlowScale = tipGlowRadius
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "৮ ডিসে.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "ফেজ ১A",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sprintDayNumber >= 15) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "ফেজ ১B",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sprintDayNumber >= 24) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "ফেজ ২",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sprintDayNumber >= 36) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${sprintPercent.toBengali()}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Track 2: 1.5 Quran Khatam Progress (30 Initial Paras + 15 Polish Units)
            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (onClickQuran != null) Modifier.bouncyClickable(pressedScale = 0.98f, onClick = onClickQuran)
                        else Modifier
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoStories,
                            contentDescription = null,
                            tint = semantic.terracotta,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "১.৫ খতম কুরআন দোর",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedCounterText(
                            text = "$khatamFormatted / ১.৫ খতম",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = semantic.terracotta
                        )
                        InfoPill(
                            text = "${khatam.initialParasDone.toBengali()}/৩০ পারা",
                            containerColor = semantic.terracottaBg,
                            contentColor = semantic.terracotta
                        )
                    }
                }

                // Native Canvas Bar with 1.0 Khatam (30/45 = 66.7%) milestone tick
                MilestoneProgressTrack(
                    progress = animatedKhatam,
                    milestones = listOf(15f / 45f, 30f / 45f),
                    gradientColors = listOf(
                        semantic.terracotta,
                        semantic.goldText
                    ),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    tickColor = MaterialTheme.colorScheme.outline,
                    tipGlowScale = tipGlowRadius
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "০",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "০.৫ খতম",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (khatam.khatamFraction >= 0.5f) semantic.terracotta
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "১.০ খতম",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (khatam.khatamFraction >= 1f) FontWeight.Bold else FontWeight.Normal,
                        color = if (khatam.khatamFraction >= 1f) semantic.terracotta
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "১.৫ খতম",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (khatam.khatamFraction >= 1.5f) FontWeight.Bold else FontWeight.Normal,
                        color = if (khatam.khatamFraction >= 1.5f) semantic.terracotta
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneProgressTrack(
    progress: Float,
    milestones: List<Float>,
    gradientColors: List<Color>,
    trackColor: Color,
    tickColor: Color,
    tipGlowScale: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val barHeight = 10.dp.toPx()
        val topY = (size.height - barHeight) / 2f
        val corner = CornerRadius(barHeight / 2f, barHeight / 2f)

        // Base track
        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, topY),
            size = Size(size.width, barHeight),
            cornerRadius = corner
        )

        // Milestone tick notches along the track
        milestones.forEach { frac ->
            val x = (size.width * frac.coerceIn(0f, 1f))
            drawLine(
                color = tickColor.copy(alpha = 0.65f),
                start = Offset(x, topY - 3.dp.toPx()),
                end = Offset(x, topY + barHeight + 3.dp.toPx()),
                strokeWidth = 1.6.dp.toPx()
            )
        }

        // Smooth animated gradient fill
        val clamped = progress.coerceIn(0f, 1f)
        val fillWidth = (size.width * clamped).coerceAtLeast(if (clamped > 0f) barHeight else 0f)
        if (fillWidth > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = gradientColors,
                    startX = 0f,
                    endX = size.width
                ),
                topLeft = Offset(0f, topY),
                size = Size(fillWidth, barHeight),
                cornerRadius = corner
            )

            // Subtle pulsing leading marker dot
            val tipX = fillWidth.coerceIn(barHeight / 2f, size.width - barHeight / 2f)
            val centerY = size.height / 2f
            val tipColor = gradientColors.last()
            drawCircle(
                color = tipColor.copy(alpha = 0.24f),
                radius = (barHeight * 0.62f) * tipGlowScale,
                center = Offset(tipX, centerY)
            )
            drawCircle(
                color = Color.White,
                radius = barHeight * 0.42f,
                center = Offset(tipX, centerY)
            )
            drawCircle(
                color = tipColor,
                radius = barHeight * 0.26f,
                center = Offset(tipX, centerY)
            )
        }
    }
}
